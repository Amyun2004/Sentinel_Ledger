Based on the directory structure and files you provided, here is a comprehensive `README.md` file tailored specifically to your project's architecture.

---

# Sentinel Ledger

Sentinel Ledger is a Java-based application designed for robust transaction processing and event-driven messaging. The project utilizes a structured backend architecture, integrating caching, messaging, and database migrations to securely manage financial ledgers.

## 🏗 Project Architecture & Features

Based on the repository structure, the application is broken down into several core domains:

* **RESTful API:** Exposes transaction-related endpoints via the `TransactionController.java`. Incoming and outgoing data is structured using Data Transfer Objects (DTOs) including `TransactionRequest.java`, `TransactionResponse.java`, and `ErrorResponse.java`.


* **Idempotency & Caching:** Prevents duplicate transaction processing by utilizing an `IdempotencyService.java`, configured to run alongside Redis via `RedisConfig.java`.


* **Event-Driven Messaging:** Uses Kafka (configured via `KafkaConfig.java`) to publish transaction events like the `TransactionCompletedEvent.java` using a dedicated `TransactionEventPublisher.java`.


* **Core Domain & Data Persistence:** Manages state through the `Transaction.java` and `TransactionStatus.java` domain models, persisted via the `TransactionRepository.java` and orchestrated by the `TransactionService.java`.


* **Automated Database Migrations:** Handles database schema versioning securely using SQL scripts, specifically `V1__create_transactions_table.sql` and `V2__alter_currency_to_varchar.sql`.


* **Centralized Error Handling:** Manages application exceptions cleanly through a `GlobalExceptionHandler.java`, catching specific issues like the `DuplicateTransactionException.java`.



## 🛠 Technology Stack

* **Language:** Java


* **Build Tool:** Maven (utilizing `pom.xml` and `mvnw` / `mvnw.cmd` wrappers)


* **Caching:** Redis


* **Message Broker:** Kafka


* **Containerization:** Docker (configured via `docker-compose.yml`)


* **Testing Infrastructure:** Testcontainers (`TestcontainersConfiguration.java`)



## 🚀 Getting Started

### Prerequisites

Ensure you have Java and Docker installed on your local environment.

### Running the Application

1. **Start Infrastructure:** Boot up the required external services (such as Redis and Kafka) using the provided Docker Compose file:


```bash
docker-compose up -d

```


2. **Build and Run:** Use the Maven wrapper to build and start the application from the root directory:


```bash
./mvnw spring-boot:run

```



### Running Tests

The project relies on Testcontainers for robust integration testing without needing a permanent local database. To execute the test suite via the `LedgerApplicationTests.java` and `TestLedgerApplication.java` classes, run:

```bash
./mvnw test

```
