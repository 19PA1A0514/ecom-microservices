package com.ecom.order.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "order.exchange";
    public static final String ORDER_CREATED_KEY = "order.created";

    /** Declared here too (idempotent) so publishing works even before any consumer has started. */
    @Bean
    TopicExchange orderExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /** Send events as JSON instead of Java serialization. */
    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
