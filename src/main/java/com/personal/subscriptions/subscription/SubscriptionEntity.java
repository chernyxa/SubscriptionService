package com.personal.subscriptions.subscription;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
public class SubscriptionEntity {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    @Column(name = "activation_date", nullable = false)
    private LocalDate activationDate;

    @Column(name = "deactivated_at")
    private Instant deactivatedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SubscriptionEntity() {
    }

    public static SubscriptionEntity create(UUID userId, SubscriptionType type, LocalDate activationDate, Clock clock) {
        SubscriptionEntity subscription = new SubscriptionEntity();
        subscription.id = UUID.randomUUID();
        subscription.userId = userId;
        subscription.type = type;
        subscription.status = SubscriptionStatus.ACTIVE;
        subscription.activationDate = activationDate;
        subscription.createdAt = Instant.now(clock);
        return subscription;
    }

    public void deactivate(Clock clock) {
        status = SubscriptionStatus.INACTIVE;
        deactivatedAt = Instant.now(clock);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public SubscriptionType getType() {
        return type;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public LocalDate getActivationDate() {
        return activationDate;
    }

    public Instant getDeactivatedAt() {
        return deactivatedAt;
    }
}
