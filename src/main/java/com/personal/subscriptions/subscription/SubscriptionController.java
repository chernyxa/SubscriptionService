package com.personal.subscriptions.subscription;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final Clock clock;

    public SubscriptionController(SubscriptionService subscriptionService, Clock clock) {
        this.subscriptionService = subscriptionService;
        this.clock = clock;
    }

    @PostMapping("/subscriptions/activate")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionDto activate(@Valid @RequestBody ActivateRequest request) {
        return SubscriptionDto.from(subscriptionService.activate(
                request.userId(),
                request.type(),
                request.activationDate()
        ));
    }

    @PostMapping("/subscriptions/deactivate")
    public SubscriptionDto deactivate(@Valid @RequestBody DeactivateRequest request) {
        return SubscriptionDto.from(subscriptionService.deactivate(request.userId(), request.type()));
    }

    @PostMapping("/billing/run")
    public BillingResponse runBilling(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate billingDate = date == null ? LocalDate.now(clock) : date;
        return new BillingResponse(billingDate, subscriptionService.runBilling(billingDate));
    }

    public record ActivateRequest(
            @NotNull UUID userId,
            @NotNull SubscriptionType type,
            @NotNull LocalDate activationDate
    ) {
    }

    public record DeactivateRequest(
            @NotNull UUID userId,
            @NotNull SubscriptionType type
    ) {
    }

    public record SubscriptionDto(
            UUID id,
            UUID userId,
            SubscriptionType type,
            String name,
            BigDecimal price,
            SubscriptionStatus status,
            LocalDate activationDate,
            Instant deactivatedAt
    ) {
        static SubscriptionDto from(SubscriptionEntity subscription) {
            return new SubscriptionDto(
                    subscription.getId(),
                    subscription.getUserId(),
                    subscription.getType(),
                    subscription.getType().getTitle(),
                    subscription.getType().getPrice(),
                    subscription.getStatus(),
                    subscription.getActivationDate(),
                    subscription.getDeactivatedAt()
            );
        }
    }

    public record BillingResponse(LocalDate date, int invoicesCreated) {
    }
}
