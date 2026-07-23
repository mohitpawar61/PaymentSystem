# 💳 Payment System - Event-Driven Course Payment Platform

A **Java Spring Boot multi-module backend system** that lets students purchase online courses via **Razorpay**, verifies payments server-side with HMAC-SHA256 signature validation, and publishes enrollment events to **Apache Kafka** so a separate **NotificationService** can send confirmation emails — a real, working example of event-driven microservice communication.

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Event--Driven-231F20?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Razorpay](https://img.shields.io/badge/Razorpay-Payment%20Gateway-02042B?logo=razorpay&logoColor=white)](https://razorpay.com/)
[![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![REST API](https://img.shields.io/badge/API-REST-blue)](#-api-documentation)
![License](https://img.shields.io/badge/License-Educational-blue)
![Status](https://img.shields.io/badge/Status-Active%20Development-yellow)


---

## 📌 Table of Contents

- [Honest Project Status](#-honest-project-status)
- [Live Demo](#-live-demo)
- [Problem Statement](#-problem-statement)
- [Key Features](#-key-features)
- [Tech Stack](#-tech-stack)
- [System Architecture](#-system-architecture)
- [Database Design](#-database-design)
- [API Documentation](#-api-documentation)
- [Project Structure](#-project-structure)
- [Authentication & Authorization](#-authentication--authorization)
- [Application Workflow](#-application-workflow)
- [Screenshots](#-screenshots)
- [Installation Guide](#-installation-guide)
- [Environment Variables](#-environment-variables)
- [Docker Support](#-docker-support)
- [Testing](#-testing)
- [Performance Optimizations](#-performance-optimizations)
- [Exception Handling](#-exception-handling)
- [Logging](#-logging)
- [Security Features](#-security-features)
- [Challenges Faced](#-challenges-faced)
- [Future Improvements](#-future-improvements)
- [Learning Outcomes](#-learning-outcomes)
- [Resume Highlights](#-resume-highlights)
- [ATS Keywords](#-ats-keywords)
- [Folder Tree](#-folder-tree)
- [License](#-license)
- [Author](#-author)
- [Contact](#-contact)

---

## ⚠️ Honest Project Status

This README documents **only what exists in the repository today**. To keep this useful and credible for recruiters and reviewers, please note upfront:

| Area | Status |
|---|---|
| Payment order creation & verification (Razorpay) | ✅ Implemented |
| Kafka event publishing on successful payment | ✅ Implemented |
| Kafka consumer + email notification service | ✅ Implemented |
| In-memory course catalog | ✅ Implemented (hardcoded list, **not a database**) |
| Frontend / UI | ❌ Not present in this repository (backend-only) |
| Relational/NoSQL database | ❌ Not present — courses live in an in-memory `List` |
| Spring Security / JWT / login / roles | ❌ Not implemented — there is currently **no authentication layer** |
| Docker / docker-compose | ❌ Not present in this repository |
| Automated tests | ⚠️ Minimal — only the default Spring Boot `contextLoads()` smoke test in `NotificationService`; the `PaymentSystem` module has no test sources |
| CI/CD pipeline | ❌ Not present |

Sections below that correspond to missing pieces are kept in the README (as requested) but are explicitly labeled **"Not implemented"** with an explanation of what real-world implementation would involve, rather than inventing functionality that isn't in the code.

---

## 🚀 Live Demo

No hosted/live demo (no deployed URL, no Swagger UI, no hosted frontend) — this is a backend-only Spring Boot service intended to be run locally (see [Installation Guide](#-installation-guide)).

### ▶️ Demo Video

[![Watch the Demo](https://img.shields.io/badge/▶️_Watch_Demo-Google_Drive-4285F4?style=for-the-badge&logo=googledrive&logoColor=white)](https://drive.google.com/file/d/1td7QRMGYbnZi3-bMAi2C7d8LZUldnyHH/view?usp=drive_link)

A walkthrough video demonstrating the Razorpay checkout flow, signature verification, and Kafka-driven enrollment email is available on Google Drive: **[Watch Demo](https://drive.google.com/file/d/1td7QRMGYbnZi3-bMAi2C7d8LZUldnyHH/view?usp=drive_link)**

> GitHub doesn't render Google Drive video previews inline, so the badge above links out to the file. Make sure Drive sharing is set to **"Anyone with the link can view"** so recruiters aren't blocked by a permission request.

---

## 🎯 Problem Statement

Online course platforms need a reliable way to:
1. Let a student pick a course and pay for it securely.
2. Prove that a payment actually happened and wasn't tampered with in transit (payment signature spoofing).
3. Trigger downstream actions — like enrolling the student and emailing a receipt — **without making the payment API wait** on slow operations like SMTP calls.

`PaymentSystem` solves this by isolating payment processing into its own Spring Boot service that talks to **Razorpay** for order creation and cryptographic signature verification, and decouples "what happens after a successful payment" by publishing an event to **Kafka**. A second microservice, `NotificationService`, independently consumes that event and emails the student — so the payment API responds fast and doesn't fail if the email server is slow or down.

---

## ✨ Key Features

- 🛒 **Course catalog API** — exposes a fixed set of courses with price (in paise) and description
- 🧾 **Razorpay order creation** — creates a real Razorpay order (`amount`, `currency`, `receipt`, `notes`) for a selected course
- 🔐 **Server-side payment verification** — recomputes the Razorpay signature using **HMAC-SHA256** and compares it against the client-supplied signature (prevents forged "payment succeeded" calls)
- 📨 **Event-driven enrollment via Kafka** — publishes an `EnrollmentNotification` record to a Kafka topic only after signature verification succeeds
- 📬 **Independent NotificationService** — a separate Spring Boot microservice consumes the Kafka event and sends a confirmation email via Gmail SMTP
- 🧵 **Toggleable email sending** (`app.mail.enabled`) — lets the notification service run in "dry mode" without spamming real inboxes during development
- 🌍 **CORS configuration** — explicit allowed-origin patterns for local frontend development
- ⚙️ **Externalized, type-safe configuration** — `@ConfigurationProperties` classes (`AppProperties`) for Razorpay, Kafka, CORS, and mail settings
- 🧯 **Centralized exception handling** — a single `@ExceptionHandler` maps bad input / Razorpay errors to HTTP 400 with a JSON error body
- 🧱 **Two-module Maven project** — `PaymentSystem` (payment API + Kafka producer) and `NotificationService` (Kafka consumer + email), each independently runnable

---

## 🛠 Tech Stack

**Frontend:**
Not present in this repository. The `/api/config` endpoint (which returns the Razorpay `keyId`) implies the project is designed to be paired with a client-side app using Razorpay Checkout.js, but no frontend code exists here.

**Backend:**
- Java 21
- Spring Boot 4.0.6 (`PaymentSystem`) / Spring Boot 4.1.0 (`NotificationService`)
- Spring Web MVC (`spring-boot-starter-webmvc`) — REST controllers
- Spring for Apache Kafka (`spring-boot-starter-kafka`) — producer in `PaymentSystem`, consumer in `NotificationService`
- Spring Boot Starter Mail (`JavaMailSender`) — SMTP email delivery in `NotificationService`
- Jackson (`jackson-databind`) — JSON serialization for Kafka message payloads

**Database:**
None. The course catalog is a hardcoded, in-memory `List<Course>` inside `CourseCatalogService`. There is no JPA, Hibernate, or SQL/NoSQL dependency in either `pom.xml`.

**Security:**
No Spring Security dependency, no JWT, no login/roles. Payment integrity is protected only by **HMAC-SHA256 signature verification** of Razorpay callbacks (see [Security Features](#-security-features)).

**Cloud/Deployment:**
Not present — no Dockerfile, docker-compose, Kubernetes manifests, or cloud provider configuration in the repository.

**Tools:**
- Maven (with Maven Wrapper `mvnw` / `mvnw.cmd`)
- Razorpay Java SDK (`com.razorpay:razorpay-java:1.4.8`)

**Testing:**
- JUnit 5 via `spring-boot-starter-webmvc-test` / `spring-boot-starter-kafka-test` / `spring-boot-starter-mail-test` (declared as test dependencies)
- Only one actual test exists: `NotificationServiceApplicationTests#contextLoads()` in `NotificationService`. `PaymentSystem` has no `src/test` directory.

**Architecture:**
Two independently deployable Spring Boot services communicating asynchronously through Apache Kafka (event-driven microservices pattern), each with its own `pom.xml`, `application.properties`, and Maven wrapper.

---

## 🏗 System Architecture

`PaymentSystem` owns the payment lifecycle and acts as a **Kafka producer**. `NotificationService` is a completely separate process/module that acts as a **Kafka consumer** — the two only communicate through the `course-enrollment-notification` Kafka topic, not through direct HTTP calls.

```mermaid
flowchart LR
    Client["Client App<br/>(not included in repo)"]

    subgraph PS["PaymentSystem service — :8080"]
        Controller["PaymentController<br/>/api/**"]
        Service["PaymentService"]
        Catalog["CourseCatalogService<br/>(in-memory course list)"]
        Config["PaymentConfig<br/>(Razorpay client, CORS, Kafka topic bean)"]
    end

    Razorpay[("Razorpay API")]
    Kafka[["Kafka Topic:<br/>course-enrollment-notification"]]

    subgraph NS["NotificationService — :8081"]
        Consumer["NotificationConsumer<br/>@KafkaListener"]
        EmailSvc["EmailService"]
    end

    SMTP[("Gmail SMTP")]

    Client -->|GET /api/courses| Controller
    Client -->|GET /api/config| Controller
    Client -->|POST /api/payments/orders| Controller
    Client -->|POST /api/payments/verify| Controller

    Controller --> Service
    Service --> Catalog
    Service -->|create order| Razorpay
    Service -->|HMAC-SHA256 verify + publish event| Kafka
    Config -.configures.- Service

    Kafka -->|consume EnrollmentNotification| Consumer
    Consumer --> EmailSvc
    EmailSvc -->|send confirmation email| SMTP
```

**Design notes actually reflected in the code:**
- `PaymentConfig` registers the Kafka topic as a Spring bean (`NewTopic`) so it's auto-created on broker startup if auto-topic-creation is enabled.
- `PaymentController` throws `RazorpayException` up to a shared `@ExceptionHandler`, which returns HTTP 400 with a JSON `{"message": "..."}` body — there is no global `@ControllerAdvice` class; the handler lives directly inside `PaymentController`.
- The Kafka message value type is registered via `spring.kafka.producer.properties.spring.json.type.mapping=enrollment:com.cfs.paymentsystem.model.EnrollmentNotification` on the producer side, and `spring.kafka.consumer.properties.spring.json.value.default.type=...EnrollmentNotification` on the consumer side — the two services deserialize into their **own separate** `EnrollmentNotification` record (duplicated, not shared as a library).

---

## 🗄 Database Design

**There is no database in this project.** No JPA/Hibernate starter, no JDBC driver, and no `@Entity` classes exist in either module. Course data is defined as a static in-memory list inside `CourseCatalogService`:

```java
private final List<Course> courses = List.of(
    new Course("Java-Spring", "Java Spring boot", "Build production ready REST APIs with spring boot", 4900),
    new Course("kafka-basics", "kafka basics", "Learn producer, consumer, topics", 900),
    new Course("Full-Stack Web-Dev", "Full-Stack Web", "HTML , CSS , JS , APIs and deployment", 5000)
);
```

Since there's no persistent schema, an ER diagram would misrepresent the project. Instead, here is the actual **in-memory domain model** (the Java `record` types that move data through the system):

```mermaid
classDiagram
    class Course {
        +String id
        +String title
        +String description
        +int amountInPaise
    }

    class CreateOrderRequest {
        +String studentName
        +String email
        +String courseId
    }

    class CreateOrderResponse {
        +String keyId
        +String orderId
        +int amountInPaise
        +String currency
        +String courseId
        +String courseTitle
        +String studentName
        +String email
    }

    class PaymentVerificationRequest {
        +String razorpayOrderId
        +String razorpayPaymentId
        +String razorpaySignature
        +String courseId
        +String studentName
        +String email
    }

    class PaymentVerificationResponse {
        +boolean verified
        +String message
    }

    class EnrollmentNotification {
        +String studentName
        +String email
        +String courseId
        +String courseTitle
        +int amountInPaise
        +String razorpayOrderId
        +String razorpayPaymentId
    }

    CreateOrderRequest --> Course : references courseId
    CreateOrderResponse --> Course : derived from
    PaymentVerificationRequest --> EnrollmentNotification : produces on success
```

> If this project were extended with real persistence, the natural next step would be a `courses`, `orders`, and `payments` table (with a foreign key from `payments` to `orders`, and `orders` to `courses`) — but that schema does not exist in the current codebase and is intentionally not documented as if it did.

---

## 📡 API Documentation

Base path: `http://localhost:8080/api` (default `server.port=8080`, configurable in `application.properties`).

### `GET /api/courses`

Returns the full in-memory course catalog.

| | |
|---|---|
| **Method** | `GET` |
| **Request Body** | None |
| **Response Body** | `List<Course>` |

**Response example:**
```json
[
  { "id": "Java-Spring", "title": "Java Spring boot", "description": "Build production ready REST APIs with spring boot", "amountInPaise": 4900 },
  { "id": "kafka-basics", "title": "kafka basics", "description": "Learn producer, consumer, topics", "amountInPaise": 900 },
  { "id": "Full-Stack Web-Dev", "title": "Full-Stack Web", "description": "HTML , CSS , JS , APIs and deployment", "amountInPaise": 5000 }
]
```

| Status Code | Meaning |
|---|---|
| `200 OK` | Catalog returned successfully |

---

### `GET /api/config`

Returns the public Razorpay Key ID so a frontend can initialize Razorpay Checkout.

| | |
|---|---|
| **Method** | `GET` |
| **Request Body** | None |
| **Response Body** | `Map<String, String>` |

**Response example:**
```json
{ "razorpayKeyId": "rzp_test_xxxxxxxxxxxxxxxx" }
```

| Status Code | Meaning |
|---|---|
| `200 OK` | Config returned successfully |

---

### `POST /api/payments/orders`

Creates a Razorpay order for a selected course.

| | |
|---|---|
| **Method** | `POST` |
| **Request Body** | `CreateOrderRequest` |
| **Response Body** | `CreateOrderResponse` |

**Request example:**
```json
{
  "studentName": "Jane Doe",
  "email": "jane@example.com",
  "courseId": "Java-Spring"
}
```

**Response example:**
```json
{
  "keyId": "rzp_test_xxxxxxxxxxxxxxxx",
  "orderId": "order_XXXXXXXXXXXXXX",
  "amountInPaise": 4900,
  "currency": "INR",
  "courseId": "Java-Spring",
  "courseTitle": "Java Spring boot",
  "studentName": "Jane Doe",
  "email": "jane@example.com"
}
```

| Status Code | Meaning |
|---|---|
| `200 OK` | Order created successfully via Razorpay |
| `400 Bad Request` | Invalid `courseId`, or `RazorpayException` from the Razorpay API |

---

### `POST /api/payments/verify`

Verifies the Razorpay payment signature and, if valid, publishes an enrollment event to Kafka.

| | |
|---|---|
| **Method** | `POST` |
| **Request Body** | `PaymentVerificationRequest` |
| **Response Body** | `PaymentVerificationResponse` |

**Request example:**
```json
{
  "razorpayOrderId": "order_XXXXXXXXXXXXXX",
  "razorpayPaymentId": "pay_XXXXXXXXXXXXXX",
  "razorpaySignature": "5f4dcc3b5aa765d61d8327deb882cf99...",
  "courseId": "Java-Spring",
  "studentName": "Jane Doe",
  "email": "jane@example.com"
}
```

**Response example (success):**
```json
{ "verified": true, "message": "Payment verified, Notification sent" }
```

**Response example (failure):**
```json
{ "message": "payment signature verification failed" }
```

| Status Code | Meaning |
|---|---|
| `200 OK` | Signature valid → `EnrollmentNotification` published to Kafka |
| `400 Bad Request` | Signature mismatch (`IllegalArgumentException`) or invalid `courseId` |

> Note on current behavior: the controller always constructs `new PaymentVerificationResponse(true, "Payment verified, Notification sent")` on the success path — verification failure short-circuits earlier by throwing an exception (handled by the `@ExceptionHandler`), so `verified: false` is never actually returned in a `200` body in the current implementation.

---

## 📁 Project Structure

```
PaymentSystem-master/
├── pom.xml                          # Parent build for the PaymentSystem module
├── mvnw / mvnw.cmd                  # Maven wrapper (PaymentSystem)
├── README.md
├── src/main/java/com/cfs/paymentsystem/
│   ├── PaymentSystemApplication.java     # @SpringBootApplication entry point
│   ├── config/
│   │   ├── PaymentConfig.java            # RazorpayClient bean, CORS mapping, Kafka topic bean
│   │   └── AppProperties.java            # @ConfigurationProperties (razorpay / kafka / cors)
│   ├── controller/
│   │   └── PaymentController.java        # REST endpoints + exception handler
│   ├── dto/
│   │   ├── CreateOrderRequest.java
│   │   ├── CreateOrderResponse.java
│   │   ├── PaymentVerificationRequest.java
│   │   └── PaymentVerificationResponse.java
│   ├── model/
│   │   ├── Course.java                   # In-memory course record
│   │   └── EnrollmentNotification.java   # Kafka event payload (producer side)
│   └── service/
│       ├── CourseCatalogService.java     # Hardcoded course catalog
│       └── PaymentService.java           # Razorpay order creation, signature verify, Kafka publish
├── src/main/resources/
│   └── application.properties            # Razorpay keys, Kafka, CORS config
└── NotificationService/                  # Independent Maven module / microservice
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    ├── src/main/java/com/cfs/notificationservice/
    │   ├── NotificationServiceApplication.java
    │   ├── config/
    │   │   ├── NotificationConfig.java       # @EnableKafka
    │   │   └── AppProperties.java            # @ConfigurationProperties (kafka / mail)
    │   ├── model/
    │   │   └── EnrollmentNotification.java   # Kafka event payload (consumer side, includes paidAt)
    │   └── service/
    │       ├── EmailService.java             # Builds & sends SimpleMailMessage via JavaMailSender
    │       └── NotificationConsumer.java     # @KafkaListener that triggers EmailService
    ├── src/main/resources/
    │   └── application.properties            # SMTP + Kafka consumer config
    └── src/test/java/com/cfs/notificationservice/
        └── NotificationServiceApplicationTests.java   # Default contextLoads() smoke test
```

---

## 🔐 Authentication & Authorization

**Not implemented in this repository.** There is no `spring-boot-starter-security` dependency, no JWT library, no login endpoint, and no role-based access control anywhere in the code — every endpoint under `/api/**` is publicly accessible to any client that satisfies the CORS policy.

**JWT:** Not used.
**Spring Security:** Not a dependency in either `pom.xml`.
**Role-based Access:** Not implemented — there is no concept of "user" or "role" in the codebase.
**Token Flow:** None. The only integrity check in the system is the **Razorpay HMAC-SHA256 signature verification** performed in `PaymentService.isValidSignature()`, which proves a payment callback genuinely came from Razorpay — this is payment integrity, not user authentication.

If this project were extended for production use, adding Spring Security with JWT-based stateless authentication (and tying `email`/`studentName` to an authenticated principal instead of trusting client-supplied request fields) would be the logical next step — but that work has not been done here.

---

## 🔄 Application Workflow

There is no login step (see above), so the workflow starts from course discovery through to enrollment notification:

```mermaid
sequenceDiagram
    actor Student
    participant FE as Client (not in repo)
    participant PC as PaymentController
    participant PS as PaymentService
    participant RZP as Razorpay API
    participant K as Kafka Topic
    participant NC as NotificationConsumer
    participant ES as EmailService

    Student->>FE: Browses courses
    FE->>PC: GET /api/courses
    PC-->>FE: List<Course>

    FE->>PC: GET /api/config
    PC-->>FE: { razorpayKeyId }

    Student->>FE: Selects a course, enters name/email
    FE->>PC: POST /api/payments/orders
    PC->>PS: createOrder(request)
    PS->>RZP: orders.create(amount, currency, notes)
    RZP-->>PS: order id
    PS-->>PC: CreateOrderResponse
    PC-->>FE: { keyId, orderId, amountInPaise, ... }

    FE->>Student: Opens Razorpay Checkout popup
    Student->>RZP: Completes payment (UPI/Card/Netbanking)
    RZP-->>FE: razorpayOrderId, razorpayPaymentId, razorpaySignature

    FE->>PC: POST /api/payments/verify
    PC->>PS: verifyAndNotify(request)
    PS->>PS: HMAC-SHA256(orderId + "|" + paymentId) == signature ?
    alt signature valid
        PS->>K: publish EnrollmentNotification
        PS-->>PC: success
        PC-->>FE: { verified: true, message }
        K-->>NC: consume EnrollmentNotification
        NC->>ES: sendEnrollmentEmail(notification)
        ES-->>Student: Confirmation email (via Gmail SMTP)
    else signature invalid
        PS-->>PC: throws IllegalArgumentException
        PC-->>FE: 400 { message: "payment signature verification failed" }
    end
```

---

## 🖼 Screenshots

No frontend/UI exists in this repository, so there are no application screenshots to show. Placeholders below are for when/if a client is built:

| Screen | Preview |
|---|---|
| Course catalog page | _placeholder — add screenshot here_ |
| Razorpay checkout popup | _placeholder — add screenshot here_ |
| Payment success confirmation | _placeholder — add screenshot here_ |
| Enrollment confirmation email | _placeholder — add screenshot here_ |

---

## ⚙️ Installation Guide

### Prerequisites

- **Java 21+** — [Download](https://adoptium.net/)
- **Maven 3.9+** (or use the bundled `mvnw` wrapper — no separate install required)
- **Apache Kafka** broker reachable at `localhost:9092` (default) — [Download](https://kafka.apache.org/downloads)
- **Razorpay account** (test mode is fine) for a Key ID / Key Secret — [Sign up](https://razorpay.com/)
- **Gmail account with an App Password** (for `NotificationService` to send email) — a normal Gmail password will **not** work with SMTP

### 1. Clone the repository

```bash
git clone https://github.com/mohitpawar61/PaymentSystem.git
cd PaymentSystem
```

### 2. Start Kafka

```bash
# Using Docker (no docker-compose file is provided in this repo — run manually)
docker run -d --name zookeeper -p 2181:2181 -e ZOOKEEPER_CLIENT_PORT=2181 confluentinc/cp-zookeeper:latest
docker run -d --name kafka -p 9092:9092 --link zookeeper \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  confluentinc/cp-kafka:latest
```

### 3. Configure application properties

Update `src/main/resources/application.properties` (PaymentSystem) and `NotificationService/src/main/resources/application.properties` with your **own** Razorpay and Gmail credentials — see [Environment Variables](#-environment-variables). ⚠️ Do **not** commit real secrets (see [Security Features](#-security-features) for why this matters).

### 4. Run the Backend (PaymentSystem — port 8080)

```bash
./mvnw clean install
./mvnw spring-boot:run
```

### 5. Run the Frontend

Not applicable — no frontend exists in this repository.

### 6. Run the Database

Not applicable — no database is used; the course catalog is in-memory.

### 7. Run NotificationService (port 8081)

```bash
cd NotificationService
./mvnw clean install
./mvnw spring-boot:run
```

---

## 🔑 Environment Variables

The repository currently sets these directly in `application.properties` files (which is a security issue — see [Challenges Faced](#-challenges-faced)). For local development, prefer overriding via environment variables or `-D` system properties instead of editing the committed files.

**`PaymentSystem/src/main/resources/application.properties`**

| Property | Description | Example |
|---|---|---|
| `server.port` | HTTP port | `8080` |
| `spring.kafka.bootstrap-servers` | Kafka broker address | `localhost:9092` |
| `app.razorpay.api.key-id` | Razorpay public Key ID | `rzp_test_xxxxxxxxxxxxxxxx` |
| `app.razorpay.api.key-secret` | Razorpay secret key | `your_secret_here` |
| `app.kafka.topic` | Kafka topic used for enrollment events | `course-enrollment-notification` |
| `app.cors.allowed-origin-patterns` | Comma-separated allowed CORS origins | `http://localhost:*,http://127.0.0.1:*` |

**`NotificationService/src/main/resources/application.properties`**

| Property | Description | Example |
|---|---|---|
| `server.port` | HTTP port | `8081` |
| `spring.kafka.bootstrap-servers` | Kafka broker address | `localhost:9092` |
| `app.kafka.topic` | Topic to consume from (must match producer) | `course-enrollment-notification` |
| `spring.mail.host` | SMTP host | `smtp.gmail.com` |
| `spring.mail.port` | SMTP port | `587` |
| `spring.mail.username` | Sender Gmail address | `your-email@gmail.com` |
| `spring.mail.password` | Gmail **App Password** (not your login password) | `xxxx xxxx xxxx xxxx` |
| `app.mail.enabled` | Toggle actual email sending on/off | `true` / `false` |
| `app.mail.from` | "From" address on outgoing mail | `${spring.mail.username}` |

---

## 🐳 Docker Support

**Not present in this repository.** There is no `Dockerfile` and no `docker-compose.yml`. The README instructions above show how to run Kafka via Docker manually as a convenience, but the `PaymentSystem` and `NotificationService` applications themselves are not containerized in the current codebase. Adding a `Dockerfile` per module and a `docker-compose.yml` (app + Kafka + Zookeeper) would be a natural next step — listed under [Future Improvements](#-future-improvements).

---

## 🧪 Testing

- **Automated tests:** Only one exists — `NotificationServiceApplicationTests#contextLoads()`, the default Spring Boot smoke test that just verifies the application context starts. The `PaymentSystem` module has **no test sources at all**.
- **No Swagger/OpenAPI:** There is no `springdoc-openapi` or Swagger dependency in either `pom.xml`, so there is no auto-generated interactive API docs page.

**Manual testing via Postman/cURL** (recommended, since no Swagger UI exists):

```bash
# 1. List courses
curl http://localhost:8080/api/courses

# 2. Get Razorpay key for frontend
curl http://localhost:8080/api/config

# 3. Create an order
curl -X POST http://localhost:8080/api/payments/orders \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Jane Doe","email":"jane@example.com","courseId":"Java-Spring"}'

# 4. Verify a payment (after completing checkout on the Razorpay side)
curl -X POST http://localhost:8080/api/payments/verify \
  -H "Content-Type: application/json" \
  -d '{"razorpayOrderId":"order_xxx","razorpayPaymentId":"pay_xxx","razorpaySignature":"sig_xxx","courseId":"Java-Spring","studentName":"Jane Doe","email":"jane@example.com"}'
```

---

## ⚡ Performance Optimizations

The codebase is intentionally small and does not contain explicit performance-tuning code (no caching layer, no async annotations, no connection pooling config beyond Spring Boot defaults). The one architectural choice that does help performance/resilience:

- **Asynchronous decoupling via Kafka** — publishing to Kafka after verification means the `/api/payments/verify` call does not block on SMTP/email delivery; `NotificationService` processes emails independently and can be scaled or restarted without affecting the payment API.

---

## 🧯 Exception Handling

Handled centrally inside `PaymentController` via a single `@ExceptionHandler`:

```java
@ExceptionHandler({IllegalArgumentException.class, RazorpayException.class})
public ResponseEntity<Map<String,String>> handleBadReq(Exception ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", ex.getMessage()));
}
```

- `IllegalArgumentException` is thrown for: an unknown `courseId` (`CourseCatalogService.findById`), or a failed signature check (`PaymentService.verifyAndNotify`).
- `RazorpayException` is thrown when the Razorpay SDK call to create an order fails.
- Both are mapped to `400 Bad Request` with a `{"message": "..."}` body. There is no global `@ControllerAdvice`, no custom exception hierarchy, and no handling for unexpected `500`-level errors beyond Spring Boot's default error page/response.

---

## 📝 Logging

- **PaymentService** currently uses `System.out.println` statements ("Sending notification to kafka", "Notification sent") rather than a logging framework — this is a known gap, not a design choice.
- **NotificationConsumer** also uses `System.out.println` for received messages.
- **EmailService** (in `NotificationService`) is the one class that uses proper SLF4J logging (`org.slf4j.Logger`) for info-level logs on mail sent/skipped events.
- No structured logging, log aggregation, or correlation IDs are configured.

---

## 🔒 Security Features

**What actually protects this system:**
- ✅ **HMAC-SHA256 signature verification** of every Razorpay payment callback before it's trusted (`PaymentService.isValidSignature` / `hmacSha256`), preventing forged "payment succeeded" requests.
- ✅ **Explicit CORS allow-list** (`app.cors.allowed-origin-patterns`) restricting which origins may call the API, rather than a wildcard `*`.

**What is missing / a real concern in the current repo:**
- ⚠️ **Hardcoded credentials committed to source control.** Both `application.properties` files in this repository contain literal values for `app.razorpay.api.key-id`, `app.razorpay.api.key-secret`, `spring.mail.username`, and `spring.mail.password` (a Gmail App Password) rather than environment-variable placeholders. This is a real security issue in the current codebase — these values should be rotated and moved to environment variables or a secrets manager, and the properties files should be excluded from version control (they are **not** currently listed in `.gitignore`).
- ❌ No authentication/authorization layer (see [Authentication & Authorization](#-authentication--authorization)).
- ❌ No HTTPS/TLS termination configured at the application level (expected to be handled by a reverse proxy in production, but not documented or configured here).
- ❌ No rate limiting or request throttling on the payment endpoints.

---

## 🧩 Challenges Faced

Based on what the code reveals about the design decisions made:

1. **Decoupling payment confirmation from email delivery.** Sending email synchronously inside the payment-verification request would make the API slow and fragile (a down SMTP server would break checkout). **Solution implemented:** publish an `EnrollmentNotification` event to Kafka and let a separate `NotificationService` consume it independently.
2. **Trusting client-supplied payment results.** A client could claim "payment succeeded" without actually paying. **Solution implemented:** never trust the client's claim — recompute the Razorpay HMAC-SHA256 signature server-side from the secret key and compare it to what the client sent.
3. **Avoiding real-email spam during development.** Every Kafka message would otherwise trigger a real email. **Solution implemented:** the `app.mail.enabled` flag in `NotificationService` lets email sending be switched off in non-production environments.
4. **Sharing a message contract between two independent services without a shared library.** Both services define their own `EnrollmentNotification` record independently (the `NotificationService` version adds a `paidAt` field), relying on matching JSON structure and `spring.json.value.default.type` configuration rather than a shared JAR — a pragmatic but coupling-prone approach that would need hardening (e.g., a shared schema/contract or Avro/Schema Registry) at larger scale.
5. **Secrets management was not solved.** As noted in [Security Features](#-security-features), real credentials are currently committed to the repository — this remains an open issue rather than a solved challenge.

---

## 🔮 Future Improvements

- Add a real database (PostgreSQL/MySQL) for courses, orders, and payment records instead of the in-memory list
- Add Spring Security with JWT-based authentication and role-based access control
- Add a `Dockerfile` per module and a `docker-compose.yml` for one-command local startup (app + Kafka + Zookeeper)
- Replace `System.out.println` calls with SLF4J logging throughout `PaymentSystem`
- Add unit and integration tests for `PaymentController`, `PaymentService`, and `NotificationConsumer` (including an embedded Kafka broker for integration tests)
- Add retry / dead-letter-topic handling for failed email deliveries in `NotificationService`
- Replace plain-text emails with HTML templates (e.g., Thymeleaf)
- Add OpenAPI/Swagger documentation for the REST API
- Move secrets out of `application.properties` into environment variables or a secrets manager, and add those files to `.gitignore`
- Build the frontend client (currently entirely absent) to actually exercise `/api/config` and drive Razorpay Checkout

---

## 📚 Learning Outcomes

Building and documenting this project involved working with:
- Integrating a third-party payment gateway SDK (Razorpay) and understanding its order-creation and signature-verification contract
- Implementing HMAC-SHA256 cryptographic verification using Java's `javax.crypto` APIs
- Designing an event-driven microservices interaction using Spring Kafka producers and consumers across two independently deployable services
- Using Java `record` types as lightweight, immutable DTOs and Kafka message payloads
- Externalizing configuration with `@ConfigurationProperties` and `@Value`
- Configuring CORS explicitly at the Spring MVC level
- Recognizing, in hindsight, real-world gaps (hardcoded secrets, missing auth, missing tests) that matter in production systems — and being able to articulate them honestly rather than gloss over them

---

## 🏆 Resume Highlights

- Built a two-module, event-driven Spring Boot backend integrating the **Razorpay** payment gateway for order creation and payment processing
- Implemented **HMAC-SHA256 server-side signature verification** to cryptographically validate payment callbacks and prevent client-side spoofing
- Designed an **Apache Kafka** producer/consumer pipeline connecting a payment service to an independent email-notification microservice
- Built a standalone **NotificationService** microservice using Spring Kafka and `JavaMailSender` for asynchronous, decoupled email delivery
- Used **Java 21 records** as immutable DTOs and Kafka event payloads across service boundaries
- Implemented centralized REST exception handling mapping domain and third-party SDK exceptions to structured `400` responses
- Configured environment-specific behavior (CORS origins, toggleable email sending) via Spring Boot `@ConfigurationProperties`
- Structured the codebase as two independently buildable/runnable Maven modules, each with its own dependency set and configuration
- Practiced honest technical self-review by identifying and documenting real security and testing gaps (hardcoded credentials, missing authentication, minimal test coverage) rather than hiding them

---

## 🔎 ATS Keywords

Java, Java 21, Spring Boot, Spring Web MVC, REST API, RESTful Services, Microservices, Apache Kafka, Spring Kafka, Event-Driven Architecture, Kafka Producer, Kafka Consumer, Razorpay, Payment Gateway Integration, HMAC-SHA256, Payment Signature Verification, JSON, Jackson, Maven, Maven Wrapper, JavaMailSender, SMTP Email Integration, DTO Design, Java Records, Exception Handling, CORS Configuration, `@ConfigurationProperties`, Backend Development, API Design, Full Stack Java Developer, Distributed Systems, Asynchronous Processing, Software Engineering.

---

## 🌳 Folder Tree

```
PaymentSystem-master/
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
├── src/
│   └── main/
│       ├── java/com/cfs/paymentsystem/
│       │   ├── PaymentSystemApplication.java
│       │   ├── config/{PaymentConfig.java, AppProperties.java}
│       │   ├── controller/PaymentController.java
│       │   ├── dto/{CreateOrderRequest.java, CreateOrderResponse.java, PaymentVerificationRequest.java, PaymentVerificationResponse.java}
│       │   ├── model/{Course.java, EnrollmentNotification.java}
│       │   └── service/{CourseCatalogService.java, PaymentService.java}
│       └── resources/application.properties
└── NotificationService/
    ├── .gitattributes
    ├── .gitignore
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/cfs/notificationservice/
        │   │   ├── NotificationServiceApplication.java
        │   │   ├── config/{NotificationConfig.java, AppProperties.java}
        │   │   ├── model/EnrollmentNotification.java
        │   │   └── service/{EmailService.java, NotificationConsumer.java}
        │   └── resources/application.properties
        └── test/java/com/cfs/notificationservice/NotificationServiceApplicationTests.java
```

---

## 📄 License

 MIT License

Copyright (c) 2026 Mohit Pawar

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

---

## 👨‍💻 Author

**Mohit Pawar**
GitHub: [@mohitpawar61](https://github.com/mohitpawar61)

---

## 📬 Contact

For questions, feedback, or collaboration, reach out via the GitHub profile linked above.
