# RabbitMQ Demo Application

## 📋 Overview

A production-ready Spring Boot application demonstrating RabbitMQ integration with automatic Docker Compose startup, multiple exchange patterns, dead letter queue handling, and REST API endpoints for testing.

## 🏗️ High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Client Layer                                 │
│                      HTTP/REST Clients                               │
└─────────────────────────────┬───────────────────────────────────────┘
                              │
┌─────────────────────────────▼───────────────────────────────────────┐
│                    Spring Boot Application                           │
│                                                                       │
│  ┌────────────────────────────────────────────────────────────┐     │
│  │          REST Controller (MessageController)               │     │
│  │  - GET  /api/messages/hello?text=...                      │     │
│  │  - POST /api/messages/send                                │     │
│  │  - GET  /api/messages/health                              │     │
│  └────────────────────┬───────────────────────────────────────┘     │
│                       │                                              │
│  ┌────────────────────▼────────────────────────────────┐            │
│  │         Message Producer (MessageProducer)          │            │
│  │  - sendHelloMessage()                               │            │
│  │  - sendMessageWithRoutingKey()                      │            │
│  └────────────────────┬────────────────────────────────┘            │
│                       │ RabbitTemplate                               │
└───────────────────────┼──────────────────────────────────────────────┘
                        │
┌───────────────────────▼──────────────────────────────────────────────┐
│                      RabbitMQ Broker (Docker)                         │
│                                                                       │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │                        Exchanges                              │   │
│  │                                                               │   │
│  │  ┌─────────────────┐  ┌──────────────────┐  ┌──────────────┐│   │
│  │  │ direct-exchange │  │ topic-exchange   │  │hello-        ││   │
│  │  │   (Direct)      │  │   (Topic)        │  │exchange-dlx  ││   │
│  │  └────────┬────────┘  └────────┬─────────┘  └──────┬───────┘│   │
│  └───────────┼──────────────────────┼────────────────────┼──────┘   │
│              │                      │                    │           │
│  ┌───────────▼──────────────────────▼────────────────────▼──────┐   │
│  │                          Queues                              │   │
│  │                                                               │   │
│  │  ┌─────────────────────────────┐  ┌─────────────────────┐   │   │
│  │  │     hello-queue             │  │ hello-queue-dlq     │   │   │
│  │  │    (3-10 consumers)         │  │  (Dead Letter)      │   │   │
│  │  └──────┬──────────────────────┘  └──────┬──────────────┘   │   │
│  └─────────┼─────────────────────────────────┼────────────────────┘   │
└────────────┼─────────────────────────────────┼────────────────────────┘
             │                                 │
┌────────────▼─────────────────────────────────▼────────────────────────┐
│                    Spring Boot Application                            │
│                                                                       │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │        Message Consumer (@RabbitListener)                    │   │
│  │                                                               │   │
│  │  - consumeHelloMessage()    → Process hello-queue           │   │
│  │  - consumeDeadLetterMessage() → Process DLQ                 │   │
│  │                                                               │   │
│  │  Each with:                                                  │   │
│  │    • Manual acknowledgment (basicAck/basicNack)             │   │
│  │    • Error handling → DLQ routing                           │   │
│  │    • 3-10 concurrent consumers                              │   │
│  └──────────────────────────────────────────────���───────────────┘   │
└───────────────────────────────────────────────────────────────────────┘
```

## 🔄 Message Flow Patterns

### 1. Direct Exchange Pattern (Exact Match)
```
HTTP GET/POST → Producer → direct-exchange → [routing: hello.msg] → hello-queue → Consumer
```
- **Use Case**: Targeted message delivery with exact routing key match
- **Routing Key**: `hello.msg` (exact match required)
- **Exchange**: direct-exchange

### 2. Topic Exchange Pattern (Pattern Match)
```
HTTP POST → Producer → topic-exchange → [routing: hello.*] → hello-queue → Consumer
```
- **Use Case**: Flexible message routing with wildcard patterns
- **Routing Key**: `hello.*` (matches hello.msg, hello.test, hello.custom, etc.)
- **Exchange**: topic-exchange

### 3. Dead Letter Queue Pattern (Error Handling)
```
Message → hello-queue → Consumer Error → hello-exchange-dlx → hello-queue-dlq → DLQ Consumer
```
- **Use Case**: Automatic error handling and message retry/logging
- **Trigger**: Exception thrown during message processing

## 📦 Component Architecture

### Layer 1: REST API
- **MessageController**: HTTP endpoints for message sending
- **Endpoints**: Health check, send message with routing

### Layer 2: Business Logic
- **MessageProducer**: Sends messages to RabbitMQ exchanges
- **MessageConsumer**: Receives and processes messages from queues

### Layer 3: RabbitMQ Configuration
- **RabbitConfig**: Defines exchanges, queues, and bindings
- **RabbitMQConfiguration**: Connection factory and retry settings
- **DockerComposeRunner**: Auto-starts RabbitMQ container on app startup
- **DockerComposeShutdownHandler**: Auto-stops container on app shutdown

### Layer 4: RabbitMQ Broker (Docker)
- **Exchanges**: direct-exchange (Direct), topic-exchange (Topic), hello-exchange-dlx (DLX)
- **Queues**: hello-queue, hello-queue-dlq
- **Bindings**: Connect exchanges to queues with routing rules

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Maven

### 1. Start Application
```bash
cd /Users/inderjeetseehat/IdeaProjects/rabitmq-demo
./mvnw spring-boot:run
```

Application will automatically:
- ✅ Start RabbitMQ container via Docker Compose
- ✅ Create exchanges, queues, and bindings
- ✅ Register 2 message listeners (hello-queue, hello-queue-dlq)
- ✅ Wait for RabbitMQ to be ready

### 2. Verify Application
```bash
curl http://localhost:8080/api/messages/health
# Response: "RabbitMQ Demo is running!"
```

### 3. Send Test Messages
```bash
# Send hello message
curl 'http://localhost:8080/api/messages/hello?text=Hello%20World'
# Response: "Message sent: Hello World"

# Send message with custom routing key
curl -X POST http://localhost:8080/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"routingKey":"hello.msg","message":"Test Message"}'
# Response: "Message sent with routing key: hello.msg"
```

### 4. Monitor Messages
- **Application Logs**: Watch console for message processing
- **RabbitMQ Console**: http://localhost:15672 (guest/guest)

## 📡 REST API Endpoints

### 1. Health Check
```
GET /api/messages/health
```
**Description**: Verify application is running

**Response**:
```
"RabbitMQ Demo is running!"
```

**Example**:
```bash
curl http://localhost:8080/api/messages/health
```

---

### 2. Send Hello Message
```
GET /api/messages/hello?text={message}
```
**Description**: Send a simple message to hello-queue

**Parameters**:
- `text` (query param, optional): Message text. Default: "Hello from RabbitMQ!"

**Response**:
```
"Message sent: {your_message}"
```

**Example**:
```bash
curl 'http://localhost:8080/api/messages/hello?text=Hello%20World'
```

**Message Flow**:
```
Request → Producer → hello-exchange → hello-queue → Consumer logs "Received message"
```

---

### 3. Send Message with Routing Key
```
POST /api/messages/send
Content-Type: application/json
```
**Description**: Send message with custom routing key

**Request Body**:
```json
{
  "routingKey": "hello.msg",
  "message": "Your message content"
}
```

**Response**:
```
"Message sent with routing key: {routing_key}"
```

**Example**:
```bash
curl -X POST http://localhost:8080/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{
    "routingKey": "hello.msg",
    "message": "Custom routed message"
  }'
```

**Message Flow**:
```
Request → Producer → direct-exchange or topic-exchange → [routing key match] → hello-queue → Consumer
```

**Valid Routing Keys**:
- `hello.msg` - Routes to hello-queue via direct-exchange (exact match)
- `hello.test` - Routes to hello-queue via topic-exchange (pattern match hello.*)
- `hello.custom` - Routes to hello-queue via topic-exchange (pattern match hello.*)
- `hello.*` - Any routing key starting with "hello." matches topic-exchange pattern

## 📊 Key Configuration

### RabbitMQ Infrastructure

| Component | Type | Purpose |
|-----------|------|---------|
| **direct-exchange** | Direct | Routes messages by exact key match |
| **topic-exchange** | Topic | Routes messages by wildcard pattern match |
| **hello-exchange-dlx** | Direct | Dead letter exchange for errors |
| **hello-queue** | Queue | Primary message processing queue |
| **hello-queue-dlq** | Queue | Stores failed messages |

### Message Processing Settings
```yaml
spring.rabbitmq.listener.simple:
  acknowledge-mode: manual      # Explicit message acknowledgment
  prefetch: 1                   # Fair distribution across consumers
  concurrency: 3                # Minimum 3 concurrent consumers
  max-concurrency: 10           # Maximum 10 concurrent consumers
```

## 🔧 Technology Stack

- **Spring Boot 4.0.3**: Application framework
- **Spring AMQP**: RabbitMQ integration
- **RabbitMQ 3.13**: Message broker
- **Docker Compose**: Container orchestration
- **Maven**: Build tool
- **Java 17**: Programming language

## 📁 Project Structure

```
src/main/java/com/sample/rabitmqdemo/
├── RabitmqDemoApplication.java          # Main application class
├── config/
│   ├── RabbitConfig.java                # RabbitMQ infrastructure setup
│   ├── RabbitMQConfiguration.java       # Connection configuration
│   ├── DockerComposeRunner.java         # Auto-start Docker Compose
│   ├── DockerComposeShutdownHandler.java # Auto-stop Docker Compose
│   └── ListenerStartupVerifier.java     # Diagnostic utility
├── producer/
│   └── MessageProducer.java             # Send messages to RabbitMQ
├── consumer/
│   └── MessageConsumer.java             # Receive messages from RabbitMQ
└── controller/
    └── MessageController.java           # REST API endpoints
```

## 🔍 Key Features

### ✅ Reliability
- **Manual Acknowledgment**: Messages explicitly acknowledged after processing
- **Dead Letter Queue**: Failed messages automatically routed to DLQ
- **Connection Pooling**: Automatic recovery on connection loss

### ✅ Scalability
- **Concurrent Consumers**: 3-10 parallel message processors per queue
- **Fair Distribution**: Prefetch=1 ensures even load distribution
- **Auto-Scaling**: Dynamically adjusts consumers based on load

### ✅ Observability
- **Comprehensive Logging**: All message flows tracked
- **Startup Verification**: Confirms listeners registered on startup
- **RabbitMQ Console**: Visual monitoring at http://localhost:15672

### ✅ Developer Experience
- **Auto-Start**: RabbitMQ starts automatically with application
- **REST API**: Easy testing via HTTP endpoints
- **Error Handling**: Automatic DLQ routing on failures

## 🚨 Troubleshooting

### Messages Not Being Processed
1. Check listener registration in startup logs
2. Verify RabbitMQ container running: `docker ps | grep rabbitmq`
3. Check for errors in application logs
4. Verify queues exist in RabbitMQ console

### Connection Issues
1. Ensure RabbitMQ container is running
2. Check port 5672 is accessible
3. Verify credentials (guest/guest)
4. Review connection logs

### Performance Issues
1. Adjust `max-concurrency` in application.yaml
2. Monitor queue depth in RabbitMQ console
3. Check consumer processing time in logs

## 🎯 Use Cases

### Direct Exchange
- Order processing with exact routing
- Task distribution to specific queues
- Command/query patterns with precise targeting

### Topic Exchange
- Flexible message routing with wildcards
- Event categorization (e.g., hello.error, hello.info, hello.warning)
- Multi-tenant routing patterns

### Error Handling
- Failed message tracking
- Retry mechanisms
- Alert generation

## 📈 Production Considerations

1. **Security**: Update default credentials (guest/guest)
2. **Monitoring**: Integrate with Prometheus/Grafana
3. **Persistence**: Configure RabbitMQ volume persistence
4. **High Availability**: Set up RabbitMQ cluster
5. **Rate Limiting**: Add rate limiting to REST endpoints
6. **Authentication**: Add OAuth2/JWT to REST APIs

## 🔗 Useful Links

- **RabbitMQ Console**: http://localhost:15672
- **Application Health**: http://localhost:8080/api/messages/health
- **RabbitMQ Documentation**: https://www.rabbitmq.com/documentation.html
- **Spring AMQP**: https://spring.io/projects/spring-amqp

---

**Built with ❤️ using Spring Boot and RabbitMQ**

