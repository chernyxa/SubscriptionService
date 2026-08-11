package com.personal.subscriptions.subscription;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, UUID> {
    Optional<SubscriptionEntity> findByUserIdAndStatus(UUID userId, SubscriptionStatus status);

    Optional<SubscriptionEntity> findByUserIdAndTypeAndStatus(
            UUID userId,
            SubscriptionType type,
            SubscriptionStatus status
    );

    List<SubscriptionEntity> findByStatusAndActivationDateLessThanEqual(
            SubscriptionStatus status,
            LocalDate activationDate
    );
}
