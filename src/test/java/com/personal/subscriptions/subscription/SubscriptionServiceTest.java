package com.personal.subscriptions.subscription;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.personal.subscriptions.outbox.OutboxRepository;
import com.personal.subscriptions.outbox.OutboxService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-08-08T10:00:00Z"), ZoneId.of("UTC"));
    private static final UUID USER_ID = UUID.fromString("0b8b1784-b5ef-4b19-916e-b9d6f4d85847");

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private OutboxRepository outboxRepository;

    @Test
    void activationDateCannotBeInPast() {
        SubscriptionService service = service();

        assertThatThrownBy(() -> service.activate(USER_ID, SubscriptionType.BASIC, LocalDate.parse("2026-08-07")))
                .isInstanceOf(ResponseStatusException.class);

        verify(subscriptionRepository, never()).saveAndFlush(any());
    }

    @Test
    void userCannotHaveTwoActiveSubscriptions() {
        SubscriptionService service = service();
        when(subscriptionRepository.findByUserIdAndStatus(USER_ID, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(subscription(LocalDate.parse("2026-08-08"))));

        assertThatThrownBy(() -> service.activate(USER_ID, SubscriptionType.PRO, LocalDate.parse("2026-08-08")))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void activationForTodayCreatesFirstInvoice() {
        SubscriptionService service = service();
        when(subscriptionRepository.findByUserIdAndStatus(USER_ID, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(subscriptionRepository.saveAndFlush(any(SubscriptionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(invoiceRepository.saveAndFlush(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.activate(USER_ID, SubscriptionType.PRO, LocalDate.parse("2026-08-08"));

        verify(invoiceRepository).saveAndFlush(any(InvoiceEntity.class));
    }

    @Test
    void billingDoesNotCreateDuplicates() {
        SubscriptionService service = service();
        SubscriptionEntity subscription = subscription(LocalDate.parse("2026-07-08"));
        LocalDate date = LocalDate.parse("2026-08-08");
        when(subscriptionRepository.findByStatusAndActivationDateLessThanEqual(SubscriptionStatus.ACTIVE, date))
                .thenReturn(List.of(subscription));
        when(invoiceRepository.existsBySubscriptionIdAndIssuedDate(subscription.getId(), date))
                .thenReturn(true);

        int created = service.runBilling(date);

        assertThat(created).isZero();
        verify(invoiceRepository, never()).saveAndFlush(any());
    }

    private SubscriptionService service() {
        return new SubscriptionService(
                subscriptionRepository,
                invoiceRepository,
                new OutboxService(outboxRepository, objectMapper(), CLOCK),
                CLOCK
        );
    }

    private SubscriptionEntity subscription(LocalDate date) {
        return SubscriptionEntity.create(USER_ID, SubscriptionType.BASIC, date, CLOCK);
    }

    private ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
}
