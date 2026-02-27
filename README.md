# Bank Account Management System

A robust, event-driven Bank Account Management System built with **Spring Boot 3**, **MySQL**, and **Docker**. This system implements **Event Sourcing** and **CQRS** (Command Query Responsibility Segregation) patterns to manage bank accounts, transactions, and account history with high auditability.

## 🚀 Features

- **Event Sourcing**: Every state change is captured as a distinct event in the `events` table.
- **CQRS**: Separate models for commands (write) and queries (read - projections).
- **Audit Trail**: Complete transaction history and event stream for every account.
- **Authentication**: Secured with Basic Authentication for all API endpoints.
- **Microservice Ready**: Fully containerized using Docker Compose.

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 3.4.2
- **Database**: MySQL 8.0
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose
- **Security**: Spring Security (Basic Auth)

## ⚙️ Setup & Installation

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

## 🔒 Authentication
All endpoints are secured.
- **Default Username**: `admin`
- **Default Password**: `admin123`

## 📑 API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| **POST** | `/api/accounts` | Create a new bank account |
| **GET** | `/api/accounts/{id}` | Get account balance and status |
| **POST** | `/api/accounts/{id}/deposit` | Deposit money into an account |
| **POST** | `/api/accounts/{id}/withdraw` | Withdraw money from an account |
| **GET** | `/api/accounts/{id}/history` | Get detailed transaction history |
| **DELETE** | `/api/accounts/{id}` | Close a bank account |
| **GET** | `/actuator/health` | System health check |

### Sample Request (Create Account)
```json
{
  "accountId": "acc-12345",
  "ownerName": "John Doe",
  "initialBalance": 1000.0,
  "currency": "USD"
}
```

## 📂 Project Structure

- `src/main/java`: Core logic and package structure (`com.sirinethi.bankaccount`).
- `docker-compose.yml`: Orchestration for app and database services.
- `seeds/init.sql`: Automatic database schema initialization.
- `.env`: Environment variables for configuration.

---
Developed as a demonstration of modern backend architecture patterns.
