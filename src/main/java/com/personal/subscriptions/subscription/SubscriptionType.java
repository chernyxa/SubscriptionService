package com.personal.subscriptions.subscription;

import java.math.BigDecimal;

public enum SubscriptionType {
    BASIC("Basic", new BigDecimal("100.00")),
    PRO("PRO", new BigDecimal("200.00"));

    private final String title;
    private final BigDecimal price;

    SubscriptionType(String title, BigDecimal price) {
        this.title = title;
        this.price = price;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
