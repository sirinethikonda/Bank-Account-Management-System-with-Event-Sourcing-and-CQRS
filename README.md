# Bank Account Management System

A robust, event-driven Bank Account Management System built with **Spring Boot 3**, **MySQL**, and **Docker**. This system implements **Event Sourcing** and **CQRS** (Command Query Responsibility Segregation) patterns to manage bank accounts, transactions, and account history with high auditability.

##  Features

- **Event Sourcing**: Every state change is captured as a distinct event in the `events` table.
- **CQRS**: Separate models for commands (write) and queries (read - projections).
- **Audit Trail**: Complete transaction history and event stream for every account.
- **Authentication**: Secured with Basic Authentication for all API endpoints.
- **Microservice Ready**: Fully containerized using Docker Compose.

##  Tech Stack

- **Backend**: Java 21, Spring Boot 3.4.2
- **Database**: MySQL 8.0
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose
- **Security**: Spring Security (Basic Auth)

##  Setup & Installation

### Prerequisites
- Docker & Docker Compose installed.
- (Optional) Java 21 and Maven for local development.

### Running with Docker (Recommended)
1. Clone the repository.
2. Ensure Docker Desktop is running.
3. Run the following command in the project root:
   ```bash
   docker-compose up -d --build
   ```
4. The application will be available at `http://localhost:8080`.


## 🏗️ Architecture (ES / CQRS)

This project strictly adheres to **Command Query Responsibility Segregation (CQRS)** and **Event Sourcing (ES)** paradigms. 

```mermaid
graph TD
    Client((Client))

    %% Write Side (Commands)
    subgraph Command Side [Write Model]
        Client -- "POST /api/accounts\n(Commands)" --> Controller[REST Controller]
        Controller --> CommandHandler[Command Service]
        CommandHandler -- "Load Aggregate\n(Replay Events)" --> EventStore[(Event Store - MySQL)]
        CommandHandler -- "Validate & Apply" --> Aggregate[BankAccount Aggregate]
        Aggregate -- "Generate New Events" --> CommandHandler
        CommandHandler -- "Persist Event" --> EventStore
        CommandHandler -- "Publish" --> EventBus((Event Bus))
    end

    %% Read Side (Queries)
    subgraph Query Side [Read Model / Projections]
        EventBus -- "Listen for Events" --> Projectors[Projectors]
        Projectors -- "Update Read Models" --> ReadDB[(Projections DB - MySQL)]
        ReadDB -.-> |account_summaries| ReadDB
        ReadDB -.-> |transaction_history| ReadDB
        
        Client -- "GET /api/accounts\n(Queries)" --> QueryController[Query Controller]
        QueryController --> QueryService[Query Service]
        QueryService -- "Fetch Data" --> ReadDB
    end

    %% Snapshotting
    subgraph Snapshotting
        EventStore -- "Every 50 events" --> SnapshotService[Snapshot Generator]
        SnapshotService -- "Save Snapshot" --> SnapshotDB[(Snapshot Store)]
        SnapshotDB -- "Fast Load" --> CommandHandler
    end
```

##  Detailed API Endpoints

> **Base URL:** `http://localhost:8080`
> **Auth:** Basic Authentication (`admin` / `admin123`)

### 1. Commands (Write Operations)

| Action | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Create Account** | `POST` | `/api/accounts` | Creates a new account. Produces `AccountCreatedEvent`. |
| **Deposit Money** | `POST` | `/api/accounts/{accountId}/deposit` | Deposits money. Produces `MoneyDepositedEvent`. |
| **Withdraw Money** | `POST` | `/api/accounts/{accountId}/withdraw` | Withdraws money. Ensures sufficient funds. |
| **Close Account** | `POST` | `/api/accounts/{accountId}/close` | Closes account. Balance *must* be strictly 0. |

**Example Command Payload (Deposit):**
```json
{
  "amount": 500.00,
  "description": "Salary deposit",
  "transactionId": "txn-dep-001"
}
```

### 2. Queries (Read Operations)

| Action | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Get Account Summary** | `GET` | `/api/accounts/{accountId}` | Retrieves current balance, status, and currency. |
| **Get Event History** | `GET` | `/api/accounts/{accountId}/events` | Retrieves full JSON event stream log. |
| **Get Balance At Time**| `GET` | `/api/accounts/{accountId}/balance-at/{timestamp}`| Time-travel temporal query (Iso-8601). |
| **Get Transactions** | `GET` | `/api/accounts/{accountId}/transactions` | Paginated `?page=1&pageSize=10` history. |

### 3. Administrative / Projection Control

| Action | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Rebuild Projections** | `POST` | `/api/projections/rebuild` | Truncates read models and rebuilds synchronously. |
| **Projection Status** | `GET` | `/api/projections/status` | Displays event lag between write and read DBs. |
| **Health Check** | `GET` | `/actuator/health` | Spring Boot Actuator status. |

##  Postman API Testing Gallery

*(Click to expand or view in full resolution)*

<div align="center">
  <table style="border: none; text-align: center;">
    <tr>
      <td width="25%">
        <b>Create Account</b><br>
        <img src="screenshots/image8.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>Deposit Money</b><br>
        <img src="screenshots/image7.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>Account Summary</b><br>
        <img src="screenshots/image6.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>Withdraw Money</b><br>
        <img src="screenshots/image5.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
    </tr>
    <tr>
      <td width="25%">
        <b>Get Events</b><br>
        <img src="screenshots/image3.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>Get Transactions</b><br>
        <img src="screenshots/image4.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>Balance At Time</b><br>
        <img src="screenshots/image2.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
      <td width="25%">
        <b>System Health Check</b><br>
        <img src="screenshots/image1.png" style="width:100%; border-radius: 8px; box-shadow: 2px 2px 5px rgba(0,0,0,0.2)"/>
      </td>
    </tr>
  </table>
</div>

##  Project Structure

- `src/main/java`: Core logic and package structure (`com.sirinethi.bankaccount`).
- `docker-compose.yml`: Orchestration for app and database services.
- `seeds/init.sql`: Automatic database schema initialization.
- `.env`: Environment variables for configuration.

---
Developed as a demonstration of modern backend architecture patterns.
