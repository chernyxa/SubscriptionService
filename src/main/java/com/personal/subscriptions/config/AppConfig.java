package com.personal.subscriptions.config;

import java.time.Clock;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    TopicExchange subscriptionExchange(@Value("${app.rabbit.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    Queue userCacheQueue(@Value("${app.rabbit.cache-queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    Binding cacheBinding(Queue userCacheQueue, TopicExchange subscriptionExchange) {
        return BindingBuilder.bind(userCacheQueue).to(subscriptionExchange).with("#");
    }
}
