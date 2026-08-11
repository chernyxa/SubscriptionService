package com.personal.subscriptions.subscription;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BillingJob {
    private final SubscriptionService subscriptionService;
    private final Clock clock;

    public BillingJob(SubscriptionService subscriptionService, Clock clock) {
        this.subscriptionService = subscriptionService;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.billing.cron}")
    public void run() {
        subscriptionService.runBilling(LocalDate.now(clock));
    }
}
