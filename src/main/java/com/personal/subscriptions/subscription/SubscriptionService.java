package com.personal.subscriptions.subscription;

import com.personal.subscriptions.outbox.OutboxService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final OutboxService outboxService;
    private final Clock clock;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            OutboxService outboxService,
            Clock clock
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
        this.outboxService = outboxService;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionEntity activate(UUID userId, SubscriptionType type, LocalDate activationDate) {
        if (activationDate.isBefore(LocalDate.now(clock))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Activation date cannot be in the past");
        }
        if (subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already has active subscription");
        }

        SubscriptionEntity subscription = subscriptionRepository.saveAndFlush(
                SubscriptionEntity.create(userId, type, activationDate, clock)
        );

        outboxService.addEvent("subscription.activated", subscription.getId(), Map.of(
                "subscriptionId", subscription.getId(),
                "userId", userId,
                "type", type.name(),
                "name", type.getTitle(),
                "price", type.getPrice(),
                "activationDate", activationDate
        ));

        if (activationDate.equals(LocalDate.now(clock))) {
            createInvoiceIfNeeded(subscription, activationDate);
        }

        return subscription;
    }

    @Transactional
    public SubscriptionEntity deactivate(UUID userId, SubscriptionType type) {
        SubscriptionEntity subscription = subscriptionRepository
                .findByUserIdAndTypeAndStatus(userId, type, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active subscription not found"));

        subscription.deactivate(clock);
        outboxService.addEvent("subscription.deactivated", subscription.getId(), Map.of(
                "subscriptionId", subscription.getId(),
                "userId", userId,
                "type", type.name()
        ));
        return subscription;
    }

    @Transactional
    public int runBilling(LocalDate date) {
        int count = 0;
        for (SubscriptionEntity subscription : subscriptionRepository
                .findByStatusAndActivationDateLessThanEqual(SubscriptionStatus.ACTIVE, date)) {
            if (createInvoiceIfNeeded(subscription, date)) {
                count++;
            }
        }
        return count;
    }

    boolean createInvoiceIfNeeded(SubscriptionEntity subscription, LocalDate date) {
        if (!isBillingDate(subscription.getActivationDate(), date)) {
            return false;
        }
        if (invoiceRepository.existsBySubscriptionIdAndIssuedDate(subscription.getId(), date)) {
            return false;
        }

        InvoiceEntity invoice = invoiceRepository.saveAndFlush(InvoiceEntity.create(subscription, date, clock));
        outboxService.addEvent("invoice.issued", invoice.getId(), Map.of(
                "invoiceId", invoice.getId(),
                "subscriptionId", invoice.getSubscriptionId(),
                "userId", invoice.getUserId(),
                "issuedDate", invoice.getIssuedDate(),
                "type", invoice.getSubscriptionType().name(),
                "name", invoice.getSubscriptionName(),
                "price", invoice.getPrice(),
                "activationDate", invoice.getActivationDate()
        ));
        return true;
    }

    private boolean isBillingDate(LocalDate activationDate, LocalDate date) {
        if (date.isBefore(activationDate)) {
            return false;
        }
        int expectedDay = Math.min(activationDate.getDayOfMonth(), date.lengthOfMonth());
        return date.getDayOfMonth() == expectedDay;
    }
}
