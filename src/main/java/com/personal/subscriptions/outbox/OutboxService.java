package com.personal.subscriptions.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OutboxService {
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public OutboxService(OutboxRepository outboxRepository, ObjectMapper objectMapper, Clock clock) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void addEvent(String type, UUID aggregateId, Map<String, Object> data) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventType", type);
        payload.put("eventId", UUID.randomUUID());
        payload.put("createdAt", Instant.now(clock));
        payload.putAll(data);

        try {
            outboxRepository.save(OutboxEventEntity.create(
                    type,
                    aggregateId,
                    objectMapper.writeValueAsString(payload),
                    clock
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot create outbox event", exception);
        }
    }
}
