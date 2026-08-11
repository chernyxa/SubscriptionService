package com.personal.subscriptions.cache;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserCacheService {
    private final CacheStorage cacheStorage;
    private final ObjectMapper objectMapper;

    public UserCacheService(CacheStorage cacheStorage, ObjectMapper objectMapper) {
        this.cacheStorage = cacheStorage;
        this.objectMapper = objectMapper;
    }

    public UserInfoResponse getUserInfo(UUID userId, int page, int size) {
        UserInfo info = read(userId);
        int from = Math.min(page * size, info.invoices().size());
        int to = Math.min(from + size, info.invoices().size());
        List<InvoiceInfo> content = info.invoices().subList(from, to);
        int totalPages = info.invoices().isEmpty() ? 0 : (int) Math.ceil((double) info.invoices().size() / size);

        return new UserInfoResponse(
                info.userId(),
                info.activeSubscriptions(),
                new InvoicePage(content, page, size, info.invoices().size(), totalPages)
        );
    }

    @RabbitListener(queues = "${app.rabbit.cache-queue}")
    public void handleEvent(String payload) {
        try {
            JsonNode event = objectMapper.readTree(payload);
            String eventType = event.path("eventType").asText();
            UUID userId = UUID.fromString(event.path("userId").asText());
            UserInfo info = read(userId);

            if ("subscription.activated".equals(eventType)) {
                List<SubscriptionInfo> subscriptions = new ArrayList<>(info.activeSubscriptions());
                UUID subscriptionId = UUID.fromString(event.path("subscriptionId").asText());
                subscriptions.removeIf(item -> item.subscriptionId().equals(subscriptionId));
                subscriptions.add(new SubscriptionInfo(
                        subscriptionId,
                        event.path("type").asText(),
                        event.path("name").asText(),
                        event.path("price").decimalValue(),
                        LocalDate.parse(event.path("activationDate").asText())
                ));
                save(new UserInfo(userId, subscriptions, info.invoices()));
            }

            if ("subscription.deactivated".equals(eventType)) {
                UUID subscriptionId = UUID.fromString(event.path("subscriptionId").asText());
                List<SubscriptionInfo> subscriptions = new ArrayList<>(info.activeSubscriptions());
                subscriptions.removeIf(item -> item.subscriptionId().equals(subscriptionId));
                save(new UserInfo(userId, subscriptions, info.invoices()));
            }

            if ("invoice.issued".equals(eventType)) {
                List<InvoiceInfo> invoices = new ArrayList<>(info.invoices());
                UUID invoiceId = UUID.fromString(event.path("invoiceId").asText());
                invoices.removeIf(item -> item.invoiceId().equals(invoiceId));
                invoices.add(new InvoiceInfo(
                        invoiceId,
                        UUID.fromString(event.path("subscriptionId").asText()),
                        LocalDate.parse(event.path("issuedDate").asText()),
                        event.path("type").asText(),
                        event.path("name").asText(),
                        event.path("price").decimalValue(),
                        LocalDate.parse(event.path("activationDate").asText())
                ));
                invoices.sort(Comparator.comparing(InvoiceInfo::issuedDate).reversed());
                save(new UserInfo(userId, info.activeSubscriptions(), invoices));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot update user cache", exception);
        }
    }

    private UserInfo read(UUID userId) {
        try {
            String value = cacheStorage.get(key(userId));
            if (value == null) {
                return new UserInfo(userId, new ArrayList<>(), new ArrayList<>());
            }
            return objectMapper.readValue(value, UserInfo.class);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot read cache", exception);
        }
    }

    private void save(UserInfo info) {
        try {
            cacheStorage.set(key(info.userId()), objectMapper.writeValueAsString(info));
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot save cache", exception);
        }
    }

    private String key(UUID userId) {
        return "user:" + userId;
    }

    public record UserInfo(UUID userId, List<SubscriptionInfo> activeSubscriptions, List<InvoiceInfo> invoices) {
    }

    public record SubscriptionInfo(
            UUID subscriptionId,
            String type,
            String name,
            BigDecimal price,
            LocalDate activationDate
    ) {
    }

    public record InvoiceInfo(
            UUID invoiceId,
            UUID subscriptionId,
            LocalDate issuedDate,
            String type,
            String name,
            BigDecimal price,
            LocalDate activationDate
    ) {
    }

    public record UserInfoResponse(UUID userId, List<SubscriptionInfo> activeSubscriptions, InvoicePage invoices) {
    }

    public record InvoicePage(List<InvoiceInfo> content, int page, int size, long totalElements, int totalPages) {
    }
}
