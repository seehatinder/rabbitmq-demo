package com.sample.rabitmqdemo.producer;

import com.sample.rabitmqdemo.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MessageProducer {
    private static final Logger logger = LoggerFactory.getLogger(MessageProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public MessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Send a simple message to hello queue
     */
    public void sendHelloMessage(String message) {
        logger.info("Sending message to {}: {}", RabbitConfig.DIRECT_EXCHANGE, message);
        rabbitTemplate.convertAndSend(RabbitConfig.DIRECT_EXCHANGE, "hello.msg", message);
    }

    /**
     * Send a message with custom routing key
     */
    public void sendMessageWithRoutingKey(String routingKey, String message) {
        logger.info("Sending message to {} with routing key {}: {}",
            RabbitConfig.TOPIC_EXCHANGE, routingKey, message);
        rabbitTemplate.convertAndSend(RabbitConfig.TOPIC_EXCHANGE, routingKey, message);
    }

}

