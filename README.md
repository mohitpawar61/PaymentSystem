# 💳 Payment System

A **Spring Boot** microservice for handling course payments, order creation, and Razorpay payment verification, with **Apache Kafka** for event-driven enrollment notifications.

> ⚠️ **Status: Work In Progress** — The project structure and architecture are fully scaffolded. Service and controller implementations are currently under active development.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Getting Started](#-getting-started)
- [Configuration](#-configuration)
- [API Endpoints](#-api-endpoints)
- [DTOs & Models](#-dtos--models)
- [Kafka Integration](#-kafka-integration)
- [Payment Flow](#-payment-flow)

---

## 📖 Overview

The Payment System is a backend microservice that manages the **end-to-end payment lifecycle** for an online course platform. It integrates with **Razorpay** to create payment orders and verify transactions, and uses **Apache Kafka** to publish enrollment events after a successful payment — allowing downstream services (e.g., a notification or enrollment service) to react asynchronously.

---

## ✨ Features

- 🛒 Create Razorpay payment orders for course purchases
- ✅ Verify Razorpay payment signatures after checkout
- 📚 Fetch the course catalog for display to users
- 📨 Publish enrollment notifications to Kafka on successful payment
- 🔁 Decoupled, event-driven enrollment processing via Kafka topics
- 🌐 RESTful API with Spring MVC

---

## 🛠 Tech Stack

| Layer             | Technology                              |
|-------------------|-----------------------------------------|
| Language          | Java 21                                 |
| Framework         | Spring Boot 4.1                         |
| Web               | Spring MVC (spring-boot-starter-webmvc) |
| Messaging         | Apache Kafka (spring-boot-starter-kafka)|
| Payment Gateway   | Razorpay                                |
| Build Tool        | Maven                                   |

---

## 🏗 Architecture

```
Client (Frontend / Mobile App)
           │
           ▼
  ┌────────────────────┐
  │  PaymentController  │   REST API layer
  │  /api/payment/**    │
  └────────┬───────────┘
           │
  ┌────────▼───────────┐
  │   PaymentService    │   Core business logic
  │                     │   ├─► Razorpay Order Creation
  │                     │   ├─► Razorpay Signature Verification
  │                     │   └─► Kafka Event Publishing
  └────────┬───────────┘
           │
  ┌────────▼─────────────┐      ┌───────────────────────────┐
  │  CourseCatalogService │      │   Apache Kafka             │
  │  (course listing)     │      │   Topic: enrollment-events │
  └──────────────────────┘      │   Producer → downstream    │
                                 │   consumers (notification, │
                                 │   enrollment services)     │
                                 └───────────────────────────┘
```

---

## 📁 Project Structure

```
PaymentSystem/
├── pom.xml
└── src/
    └── main/
        ├── java/com/cfs/paymentsystem/
        │   ├── PaymentSystemApplication.java        # Spring Boot entry point
        │   ├── config/
        │   │   └── PaymentConfig.java               # Razorpay / Kafka config beans
        │   ├── controller/
        │   │   └── PaymentController.java           # REST endpoints (orders & verification)
        │   ├── dto/
        │   │   ├── CreateOrderRequest.java          # Request DTO — create payment order
        │   │   ├── CreateOrderResponse.java         # Response DTO — Razorpay order details
        │   │   ├── PaymentVerificationRequest.java  # Request DTO — verify payment
        │   │   └── PaymentVerificationResponse.java # Response DTO — verification result
        │   ├── model/
        │   │   ├── Course.java                      # Course model (id, title, price, etc.)
        │   │   └── EnrollmentNotification.java      # Kafka event payload for enrollment
        │   └── service/
        │       ├── CourseCatalogService.java        # Fetches available courses
        │       └── PaymentService.java              # Razorpay integration + Kafka publishing
        └── resources/
            └── application.properties               # Application configuration
```

---

## 📋 Prerequisites

- **Java 21+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/)
- **Apache Kafka** — [Download](https://kafka.apache.org/downloads) (or use Docker)
- **Razorpay Account** — [Sign up](https://razorpay.com/) and get your API Key & Secret

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/mohitpawar61/PaymentSystem.git
cd PaymentSystem
```

### 2. Start Kafka (via Docker — easiest)

```bash
# Start Zookeeper
docker run -d --name zookeeper \
  -p 2181:2181 \
  -e ZOOKEEPER_CLIENT_PORT=2181 \
  confluentinc/cp-zookeeper:latest

# Start Kafka broker
docker run -d --name kafka \
  -p 9092:9092 \
  --link zookeeper \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  confluentinc/cp-kafka:latest
```

Or start Kafka locally:
```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka broker
bin/kafka-server-start.sh config/server.properties
```

### 3. Configure `application.properties`

```properties
spring.application.name=PaymentSystem

# Razorpay
razorpay.key-id=YOUR_RAZORPAY_KEY_ID
razorpay.key-secret=YOUR_RAZORPAY_KEY_SECRET

# Kafka
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer

# Kafka Topic
kafka.topic.enrollment=enrollment-events
```

### 4. Create Kafka Topic

```bash
bin/kafka-topics.sh --create \
  --topic enrollment-events \
  --bootstrap-server localhost:9092 \
  --partitions 3 \
  --replication-factor 1
```

### 5. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The application starts at: **`http://localhost:8080`**

---

## 🔧 Configuration

### Key Properties Reference

| Property                                     | Description                           | Example                         |
|----------------------------------------------|---------------------------------------|---------------------------------|
| `razorpay.key-id`                            | Razorpay API Key ID                   | `rzp_test_xxxxxxxxxxxxxxxx`     |
| `razorpay.key-secret`                        | Razorpay API Key Secret               | `your_secret_here`              |
| `spring.kafka.bootstrap-servers`             | Kafka broker address                  | `localhost:9092`                |
| `spring.kafka.producer.key-serializer`       | Kafka message key serializer          | `StringSerializer`              |
| `spring.kafka.producer.value-serializer`     | Kafka message value serializer        | `JsonSerializer`                |
| `kafka.topic.enrollment`                     | Topic name for enrollment events      | `enrollment-events`             |

### PaymentConfig

The `PaymentConfig` class initializes:
- The **Razorpay client** bean using Key ID and Secret from properties
- Any custom **Kafka producer** factory configuration

---

## 📡 API Endpoints

### Payment

| Method | Endpoint                       | Description                                     |
|--------|--------------------------------|-------------------------------------------------|
| GET    | `/api/payment/courses`         | Get all available courses from the catalog      |
| POST   | `/api/payment/create-order`    | Create a Razorpay payment order for a course    |
| POST   | `/api/payment/verify`          | Verify a completed Razorpay payment             |

---

## 📦 DTOs & Models

### `CreateOrderRequest`

Sent by the client to initiate a payment order.

| Field      | Type    | Description                          |
|------------|---------|--------------------------------------|
| `courseId` | String  | ID of the course to purchase         |
| `amount`   | Integer | Amount in paise (₹1 = 100 paise)    |
| `currency` | String  | Currency code, e.g. `INR`            |

### `CreateOrderResponse`

Returned after a Razorpay order is successfully created.

| Field      | Type    | Description                               |
|------------|---------|-------------------------------------------|
| `orderId`  | String  | Razorpay-generated order ID               |
| `amount`   | Integer | Order amount in paise                     |
| `currency` | String  | Currency code                             |
| `keyId`    | String  | Razorpay Key ID (needed by frontend)      |

### `PaymentVerificationRequest`

Sent by the client after Razorpay checkout completes.

| Field                | Type   | Description                               |
|----------------------|--------|-------------------------------------------|
| `razorpayOrderId`    | String | Razorpay order ID from checkout response  |
| `razorpayPaymentId`  | String | Razorpay payment ID from checkout response|
| `razorpaySignature`  | String | HMAC-SHA256 signature returned by Razorpay|
| `courseId`           | String | Course ID the user paid for               |

### `PaymentVerificationResponse`

Returned after signature verification.

| Field      | Type    | Description                              |
|------------|---------|------------------------------------------|
| `success`  | boolean | `true` if payment signature is valid     |
| `message`  | String  | Human-readable status message            |
| `courseId` | String  | The course the user is enrolled into     |

### `Course` (Model)

Represents a course in the catalog.

| Field         | Type   | Description              |
|---------------|--------|--------------------------|
| `id`          | String | Unique course identifier |
| `title`       | String | Course title             |
| `description` | String | Short description        |
| `price`       | Double | Price in INR             |

### `EnrollmentNotification` (Kafka Event Payload)

Published to Kafka after a payment is verified successfully.

| Field       | Type   | Description                          |
|-------------|--------|--------------------------------------|
| `courseId`  | String | The purchased course ID              |
| `userId`    | String | The user who completed the purchase  |
| `paymentId` | String | Razorpay payment ID for reference    |
| `timestamp` | String | ISO timestamp of enrollment trigger  |

---

## 📨 Kafka Integration

After a payment is verified, `PaymentService` publishes an `EnrollmentNotification` to the Kafka topic `enrollment-events`. This decouples the payment service from downstream concerns:

```
PaymentService  ──► [Kafka: enrollment-events] ──► Enrollment Service
                                               ──► Email Notification Service
                                               ──► Analytics / Reporting Service
```

### Sample Kafka Message (JSON)

```json
{
  "courseId": "COURSE_101",
  "userId": "USER_456",
  "paymentId": "pay_xxxxxxxxxxxx",
  "timestamp": "2026-06-27T10:30:00"
}
```

### Consuming the Topic (for downstream services)

```java
@KafkaListener(topics = "enrollment-events", groupId = "enrollment-group")
public void handleEnrollment(EnrollmentNotification notification) {
    // Grant course access, send email, etc.
}
```

---

## 💳 Payment Flow

```
1. Client fetches course list
   GET /api/payment/courses
        │
        ▼
2. User picks a course → client requests order creation
   POST /api/payment/create-order
   { courseId, amount, currency }
        │
        ▼
3. Backend calls Razorpay Orders API → gets orderId
   Returns: { orderId, amount, currency, keyId }
        │
        ▼
4. Frontend opens Razorpay Checkout popup
   User completes payment (UPI / Card / NetBanking / Wallet)
        │
        ▼
5. Razorpay returns to frontend:
   { razorpayOrderId, razorpayPaymentId, razorpaySignature }
        │
        ▼
6. Frontend sends details to backend for verification
   POST /api/payment/verify
   { razorpayOrderId, razorpayPaymentId, razorpaySignature, courseId }
        │
        ▼
7. Backend verifies HMAC-SHA256 signature
   expected = HMAC_SHA256(keySecret, orderId + "|" + paymentId)

   ┌────────────────────────────┐
   │   Signature matches?       │
   └────┬───────────────────────┘
        │ YES                    NO
        ▼                         ▼
8. Publish EnrollmentNotification  Return { success: false,
   to Kafka topic:                          message: "Payment verification failed" }
   enrollment-events
        │
        ▼
9. Return { success: true, courseId }
   → Downstream services enroll user, send email, etc.
```

---

## 👨‍💻 Author

**Mohit Pawar**
- GitHub: [@mohitpawar61](https://github.com/mohitpawar61)


# NotificationService

A lightweight Spring Boot microservice that listens for **course enrollment events** on Kafka and sends **confirmation emails** to students once their payment is successful. Built as part of a larger course-selling / e-learning platform (event-driven microservices architecture).

## Overview

When a student successfully enrolls in and pays for a course, the main application publishes an `EnrollmentNotification` event to a Kafka topic. `NotificationService` consumes that event asynchronously and sends the student a payment/enrollment confirmation email — decoupling notification delivery from the core enrollment/payment flow.

## Features

- Event-driven architecture using **Apache Kafka** (consumer)
- Automated **enrollment confirmation emails** via SMTP (Gmail)
- JSON message deserialization with type-safe Kafka listener
- Configurable, toggleable mail sending (`app.mail.enabled`) — useful for local dev/testing without spamming real inboxes
- Externalized, type-safe configuration using `@ConfigurationProperties`
- Clean separation of concerns: config, model, service, consumer layers

## Tech Stack

| Layer            | Technology                          |
|-------------------|--------------------------------------|
| Language           | Java 21                             |
| Framework          | Spring Boot 4.1.0                   |
| Messaging          | Apache Kafka (Spring Kafka)         |
| Email              | Spring Boot Starter Mail (JavaMailSender, SMTP) |
| Serialization      | Jackson (JSON)                      |
| Build Tool         | Maven                               |

## Architecture Flow

```
[Main App / Enrollment-Payment Service]
        │  publishes EnrollmentNotification event
        ▼
   Kafka Topic: course-enrollment-notification
        ▼
 [NotificationConsumer] (@KafkaListener)
        ▼
   [EmailService] --> SMTP (Gmail) --> Student's Inbox
```

## Project Structure

```
src/main/java/com/cfs/notificationservice
├── config/
│   └── AppProperties.java        # Externalized config (Kafka topic, mail settings)
├── model/
│   └── EnrollmentNotification.java  # Kafka event payload (Java record)
└── service/
    ├── EmailService.java         # Builds and sends confirmation emails
    └── NotificationConsumer.java # Kafka listener that triggers email sending
```

## Kafka Event Payload

The service consumes messages of type `EnrollmentNotification`:

```json
{
  "studentName": "John Doe",
  "email": "john@example.com",
  "courseId": "CSE101",
  "courseTitle": "Java Backend Development",
  "amountInPaise": 499900,
  "razorpayOrderId": "order_XXXXXXXX",
  "razorpayPaymentId": "pay_XXXXXXXX",
  "paidAt": "2026-07-01T10:15:30Z"
}
```

## Prerequisites

- Java 21+
- Maven 3.9+
- A running Kafka broker (default expected at `localhost:9092`)
- A Gmail account with an **App Password** generated (do not use your normal account password)

## Configuration

Set the following in `src/main/resources/application.properties` (or better, as environment variables):

```properties
spring.application.name=NotificationService
server.port=8081

# Mail
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
app.mail.enabled=true
app.mail.from=${spring.mail.username}

# Kafka
app.kafka.topic=course-enrollment-notification
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.use.type.headers=false
spring.kafka.consumer.properties.spring.json.value.default.type=com.cfs.notificationservice.model.EnrollmentNotification
```

> ⚠️ **Never commit real credentials.** Use environment variables or a secrets manager in production, and add `application.properties` (or a `.env` file) to `.gitignore` if it contains secrets.

## Getting Started

```bash
# Clone the repository
git clone https://github.com/mohitpawar61/NotificationService.git
cd NotificationService

# Set required environment variables
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password

# Make sure Kafka is running locally (or update bootstrap-servers)

# Build and run
mvn clean install
mvn spring-boot:run
```

The service will start on `http://localhost:8081` and begin listening on the `course-enrollment-notification` Kafka topic.

## How It Works

1. `NotificationConsumer` listens on the configured Kafka topic using `@KafkaListener`.
2. On receiving an `EnrollmentNotification` message, it logs the event and delegates to `EmailService`.
3. `EmailService` checks if mail sending is enabled (`app.mail.enabled`), builds a `SimpleMailMessage` with enrollment details, and sends it via `JavaMailSender`.
4. Success/failure is logged for observability.

## Future Improvements

- Add retry & dead-letter-topic handling for failed email deliveries
- Support HTML email templates (Thymeleaf) instead of plain text
- Add SMS/push notification channels
- Add unit and integration tests (Kafka embedded test broker)
- Add Dockerfile and docker-compose for local Kafka + service setup

## License

This project currently has no license specified. Add one (e.g., MIT) if you plan to open-source it.

