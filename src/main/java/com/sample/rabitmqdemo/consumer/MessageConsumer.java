package com.sample.rabitmqdemo.consumer;

import com.sample.rabitmqdemo.config.RabbitConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MessageConsumer {
    private static final Logger logger = LoggerFactory.getLogger(MessageConsumer.class);

    /**
     * Listen to messages from hello-queue
     */
    @RabbitListener(queues = RabbitConfig.QUEUE_HELLO)
    public void consumeHelloMessage(@Payload String message,
                                    Channel channel,
                                    @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        logger.info("Received message from {}: {}", RabbitConfig.QUEUE_HELLO, message);
        try {
            // Process the message
            processMessage(message);

            // Acknowledge the message manually
            channel.basicAck(deliveryTag, false);
            logger.info("Message processed successfully: {}", message);
        } catch (Exception e) {
            logger.error("Error processing message: {}. Error: {}", message, e.getMessage(), e);
            try {
                // Reject the message and send to DLQ
                channel.basicNack(deliveryTag, false, false);
                logger.warn("Message rejected and sent to DLQ: {}", message);
            } catch (Exception nackException) {
                logger.error("Error sending message to DLQ", nackException);
            }
        }
    }


    /**
     * Listen to messages from dead letter queue
     */
    @RabbitListener(queues = RabbitConfig.QUEUE_DLQ)
    public void consumeDeadLetterMessage(@Payload String message,
                                         Channel channel,
                                         @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        logger.warn("Received message from DLQ {}: {}", RabbitConfig.QUEUE_DLQ, message);
        try {
            // Handle dead letter messages - log, store in database, alert, etc.
            logger.warn("Processing dead letter message: {}", message);
            // Add your DLQ handling logic here

            channel.basicAck(deliveryTag, false);
            logger.warn("Dead letter message acknowledged: {}", message);
        } catch (Exception e) {
            logger.error("Error processing DLQ message: {}. Error: {}", message, e.getMessage(), e);
            try {
                channel.basicAck(deliveryTag, false);
            } catch (Exception ackException) {
                logger.error("Error acknowledging DLQ message", ackException);
            }
        }
    }

    /**
     * Process the received message
     */
    private void processMessage(String message) {
        logger.debug("Processing message: {}", message);
        // Add your business logic here
        // Example: You can add validation, transformation, storage, etc.

        // Simulate business logic
        if (message != null && !message.isEmpty()) {
            logger.debug("Message is valid and ready for processing");
            // Add your actual business logic here
        }
    }
}

