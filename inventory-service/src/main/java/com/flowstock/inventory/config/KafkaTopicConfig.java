package com.flowstock.inventory.config;

import com.flowstock.inventory.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic inventoryEventsTopic() {
        return TopicBuilder.name(Topics.INVENTORY_EVENTS).partitions(3).replicas(1).build();
    }

    /** Dead-letter topic for order events that repeatedly fail processing. */
    @Bean
    public NewTopic orderEventsDlt() {
        return TopicBuilder.name(Topics.ORDER_EVENTS + ".DLT").partitions(3).replicas(1).build();
    }
}
