package com.personal.subscriptions.subscription;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "invoices")
public class InvoiceEntity {
    @Id
    private UUID id;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_type", nullable = false, length = 20)
    private SubscriptionType subscriptionType;

    @Column(name = "subscription_name", nullable = false, length = 50)
    private String subscriptionName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "activation_date", nullable = false)
    private LocalDate activationDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected InvoiceEntity() {
    }

    public static InvoiceEntity create(SubscriptionEntity subscription, LocalDate date, Clock clock) {
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.id = UUID.randomUUID();
        invoice.subscriptionId = subscription.getId();
        invoice.userId = subscription.getUserId();
        invoice.issuedDate = date;
        invoice.subscriptionType = subscription.getType();
        invoice.subscriptionName = subscription.getType().getTitle();
        invoice.price = subscription.getType().getPrice();
        invoice.activationDate = subscription.getActivationDate();
        invoice.createdAt = Instant.now(clock);
        return invoice;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSubscriptionId() {
        return subscriptionId;
    }

    public UUID getUserId() {
        return userId;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }

    public String getSubscriptionName() {
        return subscriptionName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDate getActivationDate() {
        return activationDate;
    }
}
