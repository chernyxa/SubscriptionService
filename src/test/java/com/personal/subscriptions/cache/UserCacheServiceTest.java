package com.personal.subscriptions.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserCacheServiceTest {
    private static final UUID USER_ID = UUID.fromString("0b8b1784-b5ef-4b19-916e-b9d6f4d85847");

    @Test
    void appliesSubscriptionAndInvoiceEvents() {
        UserCacheService service = new UserCacheService(new MapCacheStorage(), objectMapper());

        service.handleEvent("""
                {
                  "eventType": "subscription.activated",
                  "subscriptionId": "9da1ff98-5f9c-4ba4-adde-5f7fce2b81ff",
                  "userId": "0b8b1784-b5ef-4b19-916e-b9d6f4d85847",
                  "type": "BASIC",
                  "name": "Basic",
                  "price": 100.00,
                  "activationDate": "2026-08-08"
                }
                """);
        service.handleEvent("""
                {
                  "eventType": "invoice.issued",
                  "invoiceId": "5f9fe71b-c63a-4f32-b81d-e9a240a99b3f",
                  "subscriptionId": "9da1ff98-5f9c-4ba4-adde-5f7fce2b81ff",
                  "userId": "0b8b1784-b5ef-4b19-916e-b9d6f4d85847",
                  "issuedDate": "2026-08-08",
                  "type": "BASIC",
                  "name": "Basic",
                  "price": 100.00,
                  "activationDate": "2026-08-08"
                }
                """);

        UserCacheService.UserInfoResponse info = service.getUserInfo(USER_ID, 0, 10);

        assertThat(info.activeSubscriptions()).hasSize(1);
        assertThat(info.invoices().content()).hasSize(1);
    }

    private ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private static class MapCacheStorage implements CacheStorage {
        private final Map<String, String> values = new HashMap<>();

        @Override
        public String get(String key) {
            return values.get(key);
        }

        @Override
        public void set(String key, String value) {
            values.put(key, value);
        }
    }
}
