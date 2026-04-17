# 📚 Booknest Backend Microservices Ecosystem

Welcome to the core backend engine of **Booknest**—a premium, enterprise-grade, highly scalable online bookstore. This repository houses the entire microservices ecosystem built using **Java 21**, **Spring Boot 3.5.x**, **Spring Cloud (2025.x)**, **PostgreSQL** for reliable persistent storage, and **Redis** for lightning-fast caching and performance.

---

## 🏛️ System Architecture Diagram

Below is the high-level representation of how client requests flow through the Booknest API Gateway, discover services via Eureka, and access individual PostgreSQL database stores and Redis cache clusters.

```mermaid
graph TD
    Client[🌐 Angular Frontend client] -->|API Request| Gateway[🚪 API Gateway :8080]
    Gateway -->|Service Discovery| Eureka[🔍 Eureka Service Registry :8761]
    
    Gateway -->|Proxy /auth| Auth[🔐 Auth Service :8081]
    Gateway -->|Proxy /books| Book[📖 Book Service :8082]
    Gateway -->|Proxy /cart| Cart[🛒 Cart Service :8083]
    Gateway -->|Proxy /wishlist| Wishlist[❤️ Wishlist Service :8084]
    Gateway -->|Proxy /orders| Order[📦 Order Service :8085]
    Gateway -->|Proxy /reviews| Review[⭐ Review Service :8086]
    Gateway -->|Proxy /wallet| Wallet[💳 Wallet Service :8088]
    Gateway -->|Proxy /notifications| Notification[🔔 Notification Service :8089]
    
    Auth -->|DB| AuthDB[(🐘 PostgreSQL: auth_service)]
    Book -->|DB| BookDB[(🐘 PostgreSQL: book_service)]
    Book -->|Cache| BookRedis[(⚡ Redis Cache)]
    Cart -->|DB| CartDB[(🐘 PostgreSQL: cart_service)]
    Cart -->|Cache| CartRedis[(⚡ Redis Cache)]
    Wishlist -->|DB| WishlistDB[(🐘 PostgreSQL: wishlist_service)]
    Wishlist -->|Cache| WishlistRedis[(⚡ Redis Cache)]
    Order -->|DB| OrderDB[(🐘 PostgreSQL: order_service)]
    Review -->|DB| ReviewDB[(🐘 PostgreSQL: review_service)]
    Wallet -->|DB| WalletDB[(🐘 PostgreSQL: wallet_service)]
```

---

## 🛠️ Microservices Breakdown & Port Mapping

| Service Name | Port | Database Name | Description | Key Tech Stack |
| :--- | :--- | :--- | :--- | :--- |
| **eureka-server** | `8761` | *N/A* | Netflix Eureka discovery registry for service registration and routing lookup. | Spring Cloud Netflix Eureka |
| **api-gateway** | `8080` | *N/A* | Main entry point that handles route mapping, CORS settings, JWT authentication filters, and aggregated Swagger docs. | Spring Cloud Gateway, JWT |
| **auth-service** | `8081` | `auth_service` | Manages user registration, secure login, role management, and JWT token signatures. | Spring Security, PostgreSQL, JPA |
| **book-service** | `8082` | `book_service` | Provides catalog listings, author/category management, book searching, and inventory details. | PostgreSQL, Redis Caching, Hibernate |
| **cart-service** | `8083` | `cart_service` | Temporarily saves items selected by the user, aggregates item prices, and clears items during orders. | PostgreSQL, Redis Caching |
| **wishlist-service** | `8084` | `wishlist_service` | Maintains persistent lists of favorite items per user with quick retrieval endpoints. | PostgreSQL, Redis Caching |
| **order-service** | `8085` | `order_service` | Manages order creation, checkout processes, invoices, status changes, and history. | PostgreSQL, JPA, REST Clients |
| **review-service** | `8086` | `review_service` | Handles ratings, stars, and text reviews left by book enthusiasts, calculating average feedback. | PostgreSQL, JPA |
| **wallet-service** | `8088` | `wallet_service` | Controls digital wallets per user, balance checks, deposits, and transaction logs. | PostgreSQL, JPA |
| **notification-service**| `8089` | *N/A* | Asynchronously triggers emails, SMS, or alerts when users place orders or register. | Spring Mail Starter, Java Mail |

---

## 🏗️ Git Branching Strategy & History

This repository is maintained using a structured **Git Flow** strategy:

1. **`main` Branch**: Contains stable, production-ready releases of the system.
2. **`dev` Branch**: The core integration branch where new features and services are aggregated.
3. **`feature/*` Branches**: Every microservice was developed in its own dedicated feature branch (e.g. `feature/auth-service`, `feature/book-service`) created off `dev`. All branches were subsequently merged into `dev` using non-fast-forward (`--no-ff`) merge commits to preserve branching logs, before `dev` was merged into `main`.

---

## ⚡ Setup & Launch Guide

### 1. Prerequisites
- **Java JDK 21** or higher.
- **Apache Maven 3.9+**.
- **PostgreSQL Database** running on `localhost:5432` with user `postgres` (password `postgres`).
- **Redis Server** running on `localhost:6379`.

### 2. Creating Databases
Ensure the databases exist prior to starting the applications. You can run the following SQL script in your PostgreSQL shell:
```sql
CREATE DATABASE auth_service;
CREATE DATABASE book_service;
CREATE DATABASE cart_service;
CREATE DATABASE wishlist_service;
CREATE DATABASE order_service;
CREATE DATABASE review_service;
CREATE DATABASE wallet_service;
```

### 3. Running Services (Order is Important!)
To start the ecosystem, launch the services in sequence. You can run `mvn spring-boot:run` in each service's root directory, or use the pre-built PowerShell runner script:

```powershell
# Run the automatic startup script
.\start-backend.ps1
```

If starting manually, boot in this order:
1. **eureka-server**: Wait until `http://localhost:8761/` is reachable.
2. **api-gateway**: Gateway initializes routing configurations.
3. **Database-backed Services**: Run `auth-service`, `book-service`, `wallet-service`, `wishlist-service`, `cart-service`, `order-service`, `review-service`, `notification-service`.

---

## 📄 Open API / Swagger Documentation
With the **API Gateway** running on port `8080`, all child microservices' Open API specifications are dynamically aggregated at:
👉 **`http://localhost:8080/swagger-ui.html`**

Use this unified portal to inspect endpoints, try out queries, and verify JSON payloads!
