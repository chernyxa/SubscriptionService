package com.personal.subscriptions.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEventEntity {
    public static final String PENDING = "PENDING";
    public static final String PUBLISHED = "PUBLISHED";

    @Id
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "routing_key", nullable = false, length = 100)
    private String routingKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected OutboxEventEntity() {
    }

    public static OutboxEventEntity create(String eventType, UUID aggregateId, String payload, Clock clock) {
        OutboxEventEntity event = new OutboxEventEntity();
        event.id = UUID.randomUUID();
        event.eventType = eventType;
        event.aggregateId = aggregateId;
        event.routingKey = eventType;
        event.payload = payload;
        event.status = PENDING;
        event.attempts = 0;
        event.createdAt = Instant.now(clock);
        event.nextAttemptAt = event.createdAt;
        return event;
    }

    public void published(Clock clock) {
        status = PUBLISHED;
        publishedAt = Instant.now(clock);
        lastError = null;
    }

    public void failed(String error, Clock clock) {
        attempts++;
        lastError = error == null ? null : error.substring(0, Math.min(1000, error.length()));
        nextAttemptAt = Instant.now(clock).plusSeconds(30);
    }

    public UUID getId() {
        return id;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public String getPayload() {
        return payload;
    }
}
