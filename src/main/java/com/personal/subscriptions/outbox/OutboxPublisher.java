package com.personal.subscriptions.outbox;

import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Clock clock;
    private final String exchange;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            RabbitTemplate rabbitTemplate,
            Clock clock,
            @Value("${app.rabbit.exchange}") String exchange
    ) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.clock = clock;
        this.exchange = exchange;
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.outbox-delay-ms}")
    public void publish() {
        var events = outboxRepository.findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                OutboxEventEntity.PENDING,
                Instant.now(clock)
        );

        for (OutboxEventEntity event : events) {
            try {
                rabbitTemplate.convertAndSend(exchange, event.getRoutingKey(), event.getPayload());
                event.published(clock);
            } catch (Exception exception) {
                log.warn("RabbitMQ is unavailable, event will be retried later");
                event.failed(exception.getMessage(), clock);
            }
        }
    }
}
