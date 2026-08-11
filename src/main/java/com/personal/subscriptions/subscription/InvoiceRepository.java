package com.personal.subscriptions.subscription;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, UUID> {
    boolean existsBySubscriptionIdAndIssuedDate(UUID subscriptionId, LocalDate issuedDate);
}
