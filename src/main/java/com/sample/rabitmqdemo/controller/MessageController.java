package com.sample.rabitmqdemo.controller;

import com.sample.rabitmqdemo.producer.MessageProducer;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);
    private final MessageProducer messageProducer;

    public MessageController(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    /**
     * Send a simple hello message
     * GET /api/messages/hello?text=YourMessage
     */
    @GetMapping("/hello")
    public String sendHello(@RequestParam(defaultValue = "Hello from RabbitMQ!") String text) {
        logger.info("Received request to send hello message: {}", text);
        messageProducer.sendHelloMessage(text);
        return "Message sent: " + text;
    }

    /**
     * Send a message with custom routing key
     * POST /api/messages/send
     * Body: { "routingKey": "hello.custom", "message": "Your message" }
     */
    @PostMapping("/send")
    public String sendMessage(@RequestBody MessageRequest request) {
        logger.info("Received request to send message with routing key: {}", request.getRoutingKey());
        messageProducer.sendMessageWithRoutingKey(request.getRoutingKey(), request.getMessage());
        return "Message sent with routing key: " + request.getRoutingKey();
    }


    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public String health() {
        return "RabbitMQ Demo is running!";
    }

    // Request DTO
    public static class MessageRequest {
        private String routingKey;
        private String message;

        // Getters and Setters
        public String getRoutingKey() {
            return routingKey;
        }

        public void setRoutingKey(String routingKey) {
            this.routingKey = routingKey;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

