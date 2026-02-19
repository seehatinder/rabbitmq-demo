package com.sample.rabitmqdemo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class RabbitConfig {
    private static final Logger logger = LoggerFactory.getLogger(RabbitConfig.class);

    // Queue names
    public static final String QUEUE_HELLO = "hello-queue";
    public static final String QUEUE_DLQ = "hello-queue-dlq";

    // Exchange names
    public static final String DIRECT_EXCHANGE = "direct-exchange";


    // Define topic exchange for custom routing key
    public static final String TOPIC_EXCHANGE = "topic-exchange";

    // Routing keys
    public static final String DIRECT_ROUTING_KEY = "hello.msg";  // Direct Exchange uses exact match, not wildcards
    public static final String TOPIC_ROUTING_KEY = "hello.*";  // Topic Exchange uses wildcard routing keys

    // Dead Letter Exchange and Routing Key
    public static final String EXCHANGE_DLX = "hello-exchange-dlx";
    static final String ROUTING_KEY_DLQ = "hello.dlq";

    // ==================== Direct Exchange Configuration ====================

    /**
     * Direct Exchange - for routing messages based on exact routing key matching
     */
    @Bean
    public DirectExchange helloExchange() {
        logger.info("Creating Direct Exchange: {}", DIRECT_EXCHANGE);
        return new DirectExchange(DIRECT_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange topicExchange() {
        logger.info("Creating Topic Exchange: {}", TOPIC_EXCHANGE);
        return new TopicExchange(TOPIC_EXCHANGE, true, false);
    }


    /**
     * Primary queue for processing messages
     */
    @Bean
    public Queue helloQueue() {
        logger.info("Creating Queue: {}", QUEUE_HELLO);
        return QueueBuilder.durable(QUEUE_HELLO)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_DLQ)
                .build();
    }

    /**
     * Binding between direct exchange and hello queue
     */
    @Bean
    public Binding directBinding(Queue helloQueue, DirectExchange helloExchange) {
        logger.info("Creating Direct Binding: {} -> {} -> {}", DIRECT_EXCHANGE, DIRECT_ROUTING_KEY, QUEUE_HELLO);
        return BindingBuilder.bind(helloQueue)
                .to(helloExchange)
                .with(DIRECT_ROUTING_KEY);
    }

    @Bean
    public Binding topicBinding(Queue helloQueue, TopicExchange topicExchange) {
        logger.info("Creating Topic Binding: {} -> {} -> {}", TOPIC_EXCHANGE, TOPIC_ROUTING_KEY, QUEUE_HELLO);
        return BindingBuilder.bind(helloQueue)
                .to(topicExchange)
                .with(TOPIC_ROUTING_KEY);
    }

    // ==================== Dead Letter Exchange Configuration ====================

    /**
     * Dead Letter Exchange - for handling failed messages
     */
    @Bean
    public DirectExchange dlxExchange() {
        logger.info("Creating Dead Letter Exchange: {}", EXCHANGE_DLX);
        return new DirectExchange(EXCHANGE_DLX, true, false);
    }

    /**
     * Dead Letter Queue - for storing failed messages
     */
    @Bean
    public Queue dlq() {
        logger.info("Creating Dead Letter Queue: {}", QUEUE_DLQ);
        return QueueBuilder.durable(QUEUE_DLQ)
                .build();
    }

    /**
     * Binding between DLX and DLQ
     */
    @Bean
    public Binding dlqBinding(Queue dlq, DirectExchange dlxExchange) {
        logger.info("Creating Binding: {} -> {} -> {}", EXCHANGE_DLX, ROUTING_KEY_DLQ, QUEUE_DLQ);
        return BindingBuilder.bind(dlq)
                .to(dlxExchange)
                .with(ROUTING_KEY_DLQ);
    }

}

