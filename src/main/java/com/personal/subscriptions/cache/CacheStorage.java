package com.personal.subscriptions.cache;

public interface CacheStorage {
    String get(String key);

    void set(String key, String value);
}
