# Flipkart Microservices - Technical Execution Guide

This document provides comprehensive step-by-step instructions for running each microservice in the Flipkart e-commerce application using Command Prompt. It covers the complete architecture, configuration requirements, service dependencies, and the end-to-end data flow from user request to system response.

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Infrastructure Prerequisites](#infrastructure-prerequisites)
3. [Service Launch Order](#service-launch-order)
4. [Detailed Service Instructions](#detailed-service-instructions)
5. [Configuration Examples](#configuration-examples)
6. [End-to-End Request Flow](#end-to-end-request-flow)
7. [API Endpoints Reference](#api-endpoints-reference)

---

## Architecture Overview

The Flipkart microservices application follows a **distributed architecture** with the following components:

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              CLIENT APPLICATIONS                                    │
│                          (Web, Mobile, External APIs)                               │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        API GATEWAY (Port: 8080)                                     │
│         Routes requests, validates JWT, applies filters, circuit breaker            │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                        │
        ┌───────────────────────────────┼───────────────────────────────┐
        ▼                               ▼                               ▼
┌───────────────────┐       ┌───────────────────┐       ┌───────────────────┐
│   USER SERVICE    │       │ CATALOG SERVICE   │       │  CART SERVICE    │
│     (8081)        │       │     (8082)         │       │    (8083)         │
│                   │       │                   │       │                   │
│ Authentication    │       │ Product Catalog   │       │ Shopping Cart     │
│ User Management  │       │ Categories         │       │ Cart Management   │
│ Address Book     │       │ Reviews/Ratings   │       │                   │
└───────────────────┘       └───────────────────┘       └───────────────────┘
        │                           │                           │
        └───────────────────────────┼───────────────────────────┘
                                    ▼
┌───────────────────┐       ┌───────────────────┐       ┌───────────────────┐
│  ORDER SERVICE   │       │  PAYMENT SERVICE  │       │                   │
│     (8084)        │       │     (8085)         │       │                   │
│                   │       │                   │       │                   │
│ Order Processing │       │ Payment Gateway   │       │                   │
│ Order History    │       │ Transaction Mgmt  │       │                   │
└───────────────────┘       └───────────────────┘       └───────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVICE REGISTRY (Eureka - Port: 8761)                          │
│              Service Discovery, Health Monitoring, Load Balancing                 │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONFIG SERVER (Port: 8888)                                      │
│              Centralized Configuration Management                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              INFRASTRUCTURE                                        │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐                   │
│  │   PostgreSQL    │  │     Redis       │  │     Kafka      │                   │
│  │    (5432)      │  │    (6379)       │  │    (9092)      │                   │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘                   │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## Infrastructure Prerequisites

### System Requirements

| Requirement | Version | Purpose |
|------------|---------|---------|
| Java JDK | 17 or higher | Runtime environment |
| Maven | 3.9+ | Build tool |
| Docker | Latest | Container runtime |
| Docker Compose | Latest | Container orchestration |
| PostgreSQL Client | Any | Database verification |

### Infrastructure Services (via Docker Compose)

Before starting any microservice, launch the infrastructure using Docker Compose:

```cmd
cd C:\Users\nagaraju.g\Documents\flipkart-microservices
docker-compose up -d
```

This starts the following infrastructure services:

| Service | Port | Image | Purpose |
|---------|------|-------|---------|
| PostgreSQL | 5432 | postgres:15-alpine | Primary database |
| Redis | 6379 | redis:7-alpine | Caching layer |
| Kafka | 9092 | confluentinc/cp-kafka:7.5.0 | Message broker |
| Zookeeper | 2181 | confluentinc/cp-zookeeper:7.5.0 | Kafka coordination |

### Database Setup

The docker-compose.yml automatically creates the following databases:
- `flipkart_user` - User Service data
- `flipkart_catalog` - Catalog Service data
- `flipkart_cart` - Cart Service data
- `flipkart_order` - Order Service data
- `flipkart_payment` - Payment Service data

---

## Service Launch Order

Services MUST be started in the following order to ensure proper dependency resolution:

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                           LAUNCH ORDER                                           │
├────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│   STEP 1: Service Registry (Eureka)           Port: 8761                      │
│   ┌─────────────────────────────────────────────────────────────────────────┐  │
│   │ Must start FIRST - All other services register with Eureka              │  │
│   └─────────────────────────────────────────────────────────────────────────┘  │
│                                    │                                            │
│                                    ▼                                            │
│   STEP 2: Config Server                     Port: 8888                         │
│   ┌─────────────────────────────────────────────────────────────────────────┐  │
│   │ Provides centralized configuration to all microservices                │  │
│   └─────────────────────────────────────────────────────────────────────────┘  │
│                                    │                                            │
│                                    ▼                                            │
│   STEP 3: API Gateway                        Port: 8080                        │
│   ┌─────────────────────────────────────────────────────────────────────────┐  │
│   │ Entry point for all client requests - routes to Eureka-registered      │  │
│   └─────────────────────────────────────────────────────────────────────────┘  │
│                                    │                                            │
│         ┌──────────────────────────┼──────────────────────────┐                │
│         ▼                          ▼                          ▼                │
│   STEP 4: User Service     STEP 5: Catalog      STEP 6: Cart                   │
│       Port: 8081              Service              Service                      │
│                            Port: 8082            Port: 8083                    │
│                                    │                                            │
│                                    ▼                                            │
│   STEP 7: Order Service              STEP 8: Payment Service                    │
│       Port: 8084                        Port: 8085                              │
│                                                                                 │
└────────────────────────────────────────────────────────────────────────────────┘
```

---

## Detailed Service Instructions

### Step 1: Build the Project

Before starting any service, compile the entire project:

```cmd
cd C:\Users\nagaraju.g\Documents\flipkart-microservices
mvn clean install -DskipTests
```

This creates JAR files in each service's `target` directory.

---

### Step 1: Service Registry (Eureka Server)

#### Purpose and Functionality
The **Service Registry** (Netflix Eureka) is the backbone of service discovery in this microservices architecture. It enables dynamic service registration and discovery, allowing services to locate each other without hardcoded URLs.

#### Business Problem Solved
- **Dynamic Service Discovery**: Services can find each other automatically as they scale up or down
- **Location Transparency**: No hardcoded hostnames or ports in configuration
- **Fault Tolerance**: Automatic removal of unhealthy service instances
- **Load Balancing**: Built-in integration with Ribbon for client-side load balancing

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8761 | Eureka server port |
| `eureka.instance.hostname` | localhost | Instance hostname |
| `eureka.client.register-with-eureka` | false | Server doesn't register with itself |
| `eureka.client.fetch-registry` | false | Server doesn't fetch registry |
| `eureka.server.enable-self-preservation` | false | Disable self-preservation mode |
| `eureka.server.eviction-interval-timer-in-ms` | 5000 | Cleanup interval for unhealthy instances |

#### Dependencies
- None (this is the foundational service)

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\service-registry\target\service-registry-1.0.0-SNAPSHOT.jar
```

#### Verification
Access the Eureka Dashboard at: `http://localhost:8761`

---

### Step 2: Config Server

#### Purpose and Functionality
The **Config Server** provides centralized configuration management for all microservices. It externalizes configuration from application code and stores them in a Git repository.

#### Business Problem Solved
- **Single Source of Truth**: All configurations stored centrally
- **Environment Consistency**: Same code, different configurations for dev/staging/production
- **Security**: Sensitive data not embedded in code
- **Hot Refresh**: Configuration changes without service restart

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8888 | Config server port |
| `spring.application.name` | config-server | Application name |
| `spring.cloud.config.server.git.uri` | https://github.com/flipkart-config/flipkart-config | Git repository URL |
| `spring.cloud.config.server.git.default-label` | main | Default branch |
| `spring.cloud.config.server.git.search-paths` | '{application}' | Configuration search path pattern |

#### Dependencies
- Service Registry (Eureka) - must be running on port 8761

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\config-server\target\config-server-1.0.0-SNAPSHOT.jar
```

#### Verification
Check health endpoint: `http://localhost:8888/actuator/health`

---

### Step 3: API Gateway

#### Purpose and Functionality
The **API Gateway** serves as the single entry point for all client requests. It handles cross-cutting concerns including authentication, request routing, rate limiting, and circuit breaker patterns.

#### Business Problem Solved
- **Unified Entry Point**: Clients connect to one URL instead of multiple services
- **Security Centralization**: JWT validation happens at the gateway
- **Protocol Translation**: Accepts REST and translates to internal protocols
- **Failure Isolation**: Circuit breaker prevents cascading failures

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8080 | Gateway port |
| `spring.application.name` | api-gateway | Application name |
| `eureka.client.service-url.defaultZone` | http://localhost:8761/eureka/ | Eureka server URL |
| `eureka.client.register-with-eureka` | true | Register with Eureka |
| `eureka.instance.prefer-ip-address` | true | Use IP instead of hostname |
| `resilience4j.circuitbreaker.config.default.slidingWindowSize` | 10 | Circuit breaker window |
| `resilience4j.circuitbreaker.config.default.failureRateThreshold` | 50 | Failure threshold percentage |

#### Route Configuration
The API Gateway routes requests as follows:

| Path Pattern | Service | Strip Prefix |
|--------------|---------|--------------|
| `/api/v1/users/**` | user-service | 1 |
| `/api/v1/products/**` | catalog-service | 1 |
| `/api/v1/categories/**` | catalog-service | 1 |
| `/api/v1/reviews/**` | catalog-service | 1 |
| `/api/v1/cart/**` | cart-service | 1 |
| `/api/v1/orders/**` | order-service | 1 |
| `/api/v1/payments/**` | payment-service | 1 |

#### Dependencies
- Service Registry (Eureka) - port 8761
- Config Server - port 8888

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar
```

#### Verification
- Gateway health: `http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

---

### Step 4: User Service

#### Purpose and Functionality
The **User Service** handles all user management and authentication operations. It is the identity provider for the entire application, managing user registration, login, profiles, and address books.

#### Business Problem Solved
- **Centralized Identity**: All user data in one place
- **Secure Authentication**: JWT-based stateless authentication
- **Profile Management**: Users can manage their profiles and addresses
- **Token Generation**: Issues JWT tokens for authenticated access

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8081 | Service port |
| `spring.application.name` | user-service | Application name |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/flipkart_user | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema update |
| `spring.jpa.properties.hibernate.dialect` | org.hibernate.dialect.PostgreSQLDialect | Hibernate dialect |
| `jwt.secret` | flipkart-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long | JWT signing key |
| `jwt.expiration` | 86400000 | Token validity (24 hours in ms) |
| `jwt.refresh-expiration` | 604800000 | Refresh token validity (7 days in ms) |

#### Dependencies
- Service Registry (Eureka) - port 8761
- PostgreSQL database (flipkart_user)

#### Database Schema
- **Users Table**: userId, email, password (encrypted), firstName, lastName, phoneNumber, isActive, createdAt, updatedAt
- **Addresses Table**: addressId, userId, addressType, streetAddress, landmark, city, state, pincode, country, phoneNumber, isDefault

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\user-service\target\user-service-1.0.0-SNAPSHOT.jar
```

---

### Step 5: Catalog Service

#### Purpose and Functionality
The **Catalog Service** manages the product catalog including products, categories, and reviews. It provides the shopping experience foundation with Redis caching for improved performance.

#### Business Problem Solved
- **Product Management**: CRUD operations for products
- **Category Organization**: Hierarchical category structure
- **Search & Filter**: Product search with pagination
- **Reviews & Ratings**: User-generated reviews and ratings
- **Performance**: Redis caching reduces database load

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8082 | Service port |
| `spring.application.name` | catalog-service | Application name |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/flipkart_catalog | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema update |
| `spring.data.redis.host` | localhost | Redis host |
| `spring.data.redis.port` | 6379 | Redis port |

#### Dependencies
- Service Registry (Eureka) - port 8761
- PostgreSQL database (flipkart_catalog)
- Redis cache

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\catalog-service\target\catalog-service-1.0.0-SNAPSHOT.jar
```

---

### Step 6: Cart Service

#### Purpose and Functionality
The **Cart Service** manages the shopping cart functionality, allowing users to add, update, and remove items before checkout. It maintains cart state persistently.

#### Business Problem Solved
- **Cart Persistence**: Shopping carts survive sessions
- **Item Management**: Add, update quantity, remove items
- **Price Calculation**: Automatic subtotal and total calculation
- **Inventory Validation**: Verifies product availability

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8083 | Service port |
| `spring.application.name` | cart-service | Application name |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/flipkart_cart | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema update |

#### Inter-Service Communication
The Cart Service communicates with:
- **Catalog Service**: Uses Feign client to verify product availability and get current prices

#### Dependencies
- Service Registry (Eureka) - port 8761
- PostgreSQL database (flipkart_cart)
- Catalog Service (for product verification)

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\cart-service\target\cart-service-1.0.0-SNAPSHOT.jar
```

---

### Step 7: Order Service

#### Purpose and Functionality
The **Order Service** handles order processing from creation through fulfillment. It coordinates between cart, user, and catalog services to create orders.

#### Business Problem Solved
- **Order Creation**: Process orders from cart items
- **Order Tracking**: Track order status through lifecycle
- **Inventory Coordination**: Coordinate with catalog for stock updates
- **Shipping Management**: Manage shipping addresses

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8084 | Service port |
| `spring.application.name` | order-service | Application name |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/flipkart_order | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema update |

#### Order Status Flow
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                      ↓
                   CANCELLED
```

#### Inter-Service Communication
The Order Service communicates with:
- **User Service**: Get shipping addresses via Feign client
- **Cart Service**: Get cart items for order creation
- **Catalog Service**: Update inventory after order placement

#### Dependencies
- Service Registry (Eureka) - port 8761
- PostgreSQL database (flipkart_order)
- User Service, Cart Service, Catalog Service

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\order-service\target\order-service-1.0.0-SNAPSHOT.jar
```

---

### Step 8: Payment Service

#### Purpose and Functionality
The **Payment Service** handles payment processing including multiple payment methods (credit/debit cards, UPI, digital wallets) and transaction management.

#### Business Problem Solved
- **Payment Processing**: Multiple payment methods supported
- **Transaction Management**: Complete payment transaction lifecycle
- **Payment Verification**: Verify and confirm payment status
- **Refund Processing**: Handle refunds when needed

#### Configuration Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| `server.port` | 8085 | Service port |
| `spring.application.name` | payment-service | Application name |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/flipkart_payment | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema update |

#### Payment Status Flow
```
PENDING → PROCESSING → COMPLETED/FAILED
                     ↓
                   REFUNDED
```

#### Inter-Service Communication
The Payment Service communicates with:
- **Order Service**: Verify order exists and update payment status

#### Dependencies
- Service Registry (Eureka) - port 8761
- PostgreSQL database (flipkart_payment)
- Order Service (for order verification)

#### Start Command

```cmd
java -jar C:\Users\nagaraju.g\Documents\flipkart-microservices\payment-service\target\payment-service-1.0.0-SNAPSHOT.jar
```

---

## Configuration Examples

### application.yml for User Service

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  datasource:
    url: jdbc:postgresql://localhost:5432/flipkart_user
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true

jwt:
  secret: flipkart-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long
  expiration: 86400000
  refresh-expiration: 604800000

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

### application.yml for Catalog Service

```yaml
server:
  port: 8082

spring:
  application:
    name: catalog-service
  datasource:
    url: jdbc:postgresql://localhost:5432/flipkart_catalog
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  data:
    redis:
      host: localhost
      port: 6379

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

---

## End-to-End Request Flow

### Complete E-Commerce Purchase Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         1. USER REGISTRATION                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► User Service ──────► PostgreSQL               │
│     │                │                    │                    │                    │
│     │ POST /api/v1/  │                    │                    │                    │
│     │ users/register │                    │                    │                    │
│     │────────────────│───────────────────│───────────────────│─────────────────►  │
│     │                │   Route to        │  Validate &       │  Create User      │
│     │                │   user-service    │  Save User        │  Record           │
│     │                │                    │                    │                    │
│     │ 201 Created    │                    │                    │                    │
│     │◄───────────────│◄───────────────────│◄───────────────────│◄──────────────────  │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           2. USER LOGIN                                             │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► User Service ──────► PostgreSQL              │
│     │                │                    │                    │                    │
│     │ POST /api/v1/  │                    │                    │                    │
│     │ users/login    │                    │                    │                    │
│     │────────────────│───────────────────│───────────────────│─────────────────►  │
│     │                │   Route to        │  Validate         │  Find User         │
│     │                │   user-service   │  Credentials      │  by Email          │
│     │                │                    │                    │                    │
│     │                │   Generate JWT   │                    │                    │
│     │                │◄──────────────────│                    │                    │
│     │                │                    │                    │                    │
│     │ 200 OK + JWT   │                    │                    │                    │
│     │ Token          │                    │                    │                    │
│     │◄───────────────│◄───────────────────│                    │                    │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        3. PRODUCT BROWSING                                          │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► Catalog Service ──────► Redis Cache           │
│     │                │                    │                    │                    │
│     │ GET /api/v1/   │  Validate JWT      │                    │                    │
│     │ products       │───────────────────│                    │                    │
│     │────────────────│                    │                    │                    │
│     │                │  Route to         │  Check Cache       │                    │
│     │                │  catalog-service  │───────────────────│                    │
│     │                │                    │                    │  Cache Hit/Miss   │
│     │                │                    │◄──────────────────│                    │
│     │                │                    │                    │                    │
│     │                │                    │  Query Database   │                    │
│     │                │                    │───────────────────│─────────────────►  │
│     │                │                    │                    │                    │
│     │                │                    │  Cache Results    │                    │
│     │                │                    │───────────────────│                    │
│     │                │                    │                    │                    │
│     │ 200 OK +       │                    │                    │                    │
│     │ Product List   │                    │                    │                    │
│     │◄───────────────│◄───────────────────│                    │                    │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         4. ADD TO CART                                              │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► Cart Service ──────► Catalog Service           │
│     │                │                    │                    │                    │
│     │ POST /api/v1/  │  Validate JWT      │  Verify Product    │                    │
│     │ cart/items     │  Extract userId   │  Exists           │                    │
│     │────────────────│───────────────────│───────────────────│─────────────────►  │
│     │                │  Route to         │                    │                    │
│     │                │  cart-service     │  Product Found    │                    │
│     │                │                    │◄──────────────────│                    │
│     │                │                    │                    │                    │
│     │                │                    │  Save to Cart     │                    │
│     │                │                    │───────────────────│─────────────────►  │
│     │                │                    │                    │  Create Cart      │
│     │                │                    │                    │  Item             │
│     │                │                    │                    │                    │
│     │ 201 Created    │                    │                    │                    │
│     │ CartItemResponse                    │                    │                    │
│     │◄───────────────│◄───────────────────│                    │                    │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         5. PLACE ORDER                                              │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► Order Service ─┬─► Cart Service              │
│     │                │                    │          │   Get Cart Items         │
│     │ POST /api/v1/  │  Validate JWT      │          │◄────────────────────────  │
│     │ orders         │  Extract userId    │          │                           │
│     │────────────────│───────────────────│──────────│─────────────────────────►  │
│     │                │  Route to         │  Get     │                           │
│     │                │  order-service    │  Cart    │                           │
│     │                │                    │◄─────────│                           │
│     │                │                    │          │                           │
│     │                │                    ├──────────┼──────────────────────────  │
│     │                │                    │          │                           │
│     │                │                    ├──────────┼──────────────────────────  │
│     │                │                    │  Get Shipping Address             │
│     │                │                    ├──────────┼─► User Service          │
│     │                │                    │          │   Get Address           │
│     │                │                    │          │◄────────────────────────  │
│     │                │                    │          │                           │
│     │                │                    │  Validate Stock                 │
│     │                │                    ├──────────┼─► Catalog Service       │
│     │                │                    │          │   Check Inventory        │
│     │                │                    │          │◄────────────────────────  │
│     │                │                    │          │                           │
│     │                │                    │  Create Order                   │
│     │                │                    ├──────────┼─► PostgreSQL             │
│     │                │                    │          │   Save Order             │
│     │                │                    │          │◄────────────────────────  │
│     │                │                    │          │                           │
│     │                │                    │  Update Inventory               │
│     │                │                    ├──────────┼─► Kafka (async)          │
│     │                │                    │          │   Publish Event         │
│     │                │                    │          │                           │
│     │ 201 Created   │                    │          │                           │
│     │ OrderResponse │                    │          │                           │
│     │◄───────────────│◄───────────────────│          │                           │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        6. PROCESS PAYMENT                                           │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  Client ──────► API Gateway ──────► Payment Service ─┬─► Order Service          │
│     │                │                    │          │   Verify Order           │
│     │ POST /api/v1/  │  Validate JWT      │          │◄────────────────────────  │
│     │ payments       │  Route to          │          │                           │
│     │────────────────│───────────────────│──────────│─────────────────────────►  │
│     │                │  payment-service  │  Order Exists & Unpaid             │
│     │                │                    │          │                           │
│     │                │                    │  Process Payment                  │
│     │                │                    │  (Simulate Gateway)               │
│     │                │                    │                    │                │
│     │                │                    │  Save Payment Record              │
│     │                │                    │───────────────────│────────────────│
│     │                │                    │                    │                │
│     │                │                    │  Update Order Payment Status      │
│     │                │                    ├──────────────────┼────────────────│
│     │                │                    │                   │                │
│     │                │                    │  Publish Payment Event             │
│     │                │                    │  (Kafka - async)                  │
│     │                │                    │                    │                │
│     │ 200 OK +      │                    │                    │                │
│     │ PaymentResponse                    │                    │                │
│     │◄───────────────│◄───────────────────│                    │                │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## API Endpoints Reference

### User Service (Port 8081)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/users/register` | Register new user | No |
| POST | `/api/v1/users/login` | User login | No |
| GET | `/api/v1/users/{userId}` | Get user by ID | Yes |
| GET | `/api/v1/users/email/{email}` | Get user by email | Yes |
| POST | `/api/v1/users/{userId}/addresses` | Add address | Yes |
| GET | `/api/v1/users/{userId}/addresses` | Get all addresses | Yes |
| DELETE | `/api/v1/users/{userId}/addresses/{addressId}` | Delete address | Yes |

### Catalog Service (Port 8082)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/v1/products` | List products (paginated) | Yes |
| GET | `/api/v1/products/{productId}` | Get product details | Yes |
| GET | `/api/v1/categories` | List categories | Yes |
| GET | `/api/v1/categories/{categoryId}` | Get category with products | Yes |
| POST | `/api/v1/reviews` | Add product review | Yes |
| GET | `/api/v1/reviews/product/{productId}` | Get product reviews | Yes |

### Cart Service (Port 8083)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/v1/cart` | Get user's cart | Yes |
| POST | `/api/v1/cart/items` | Add item to cart | Yes |
| PUT | `/api/v1/cart/items/{itemId}` | Update item quantity | Yes |
| DELETE | `/api/v1/cart/items/{itemId}` | Remove item from cart | Yes |
| DELETE | `/api/v1/cart` | Clear cart | Yes |

### Order Service (Port 8084)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/orders` | Place new order | Yes |
| GET | `/api/v1/orders` | Get user's order history | Yes |
| GET | `/api/v1/orders/{orderId}` | Get order details | Yes |
| PUT | `/api/v1/orders/{orderId}/cancel` | Cancel order | Yes |

### Payment Service (Port 8085)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/payments` | Process payment | Yes |
| GET | `/api/v1/payments/{paymentId}` | Get payment status | Yes |
| POST | `/api/v1/payments/{paymentId}/refund` | Process refund | Yes |

---

## Service Quick Reference

| # | Service | Port | Database | Command |
|---|---------|------|----------|---------|
| 1 | Service Registry | 8761 | N/A | `java -jar service-registry/target/service-registry-1.0.0-SNAPSHOT.jar` |
| 2 | Config Server | 8888 | N/A | `java -jar config-server/target/config-server-1.0.0-SNAPSHOT.jar` |
| 3 | API Gateway | 8080 | N/A | `java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar` |
| 4 | User Service | 8081 | flipkart_user | `java -jar user-service/target/user-service-1.0.0-SNAPSHOT.jar` |
| 5 | Catalog Service | 8082 | flipkart_catalog | `java -jar catalog-service/target/catalog-service-1.0.0-SNAPSHOT.jar` |
| 6 | Cart Service | 8083 | flipkart_cart | `java -jar cart-service/target/cart-service-1.0.0-SNAPSHOT.jar` |
| 7 | Order Service | 8084 | flipkart_order | `java -jar order-service/target/order-service-1.0.0-SNAPSHOT.jar` |
| 8 | Payment Service | 8085 | flipkart_payment | `java -jar payment-service/target/payment-service-1.0.0-SNAPSHOT.jar` |

---

## Troubleshooting

### Services Not Registering with Eureka
- Verify Service Registry is running on port 8761
- Check Eureka dashboard at http://localhost:8761
- Ensure network connectivity between services

### Database Connection Errors
- Verify PostgreSQL container is running: `docker ps`
- Check database credentials in application.yml
- Ensure databases are created (docker-compose handles this)

### Redis Connection Issues
- Verify Redis container is running: `docker ps`
- Check Redis host/port configuration in catalog-service

### Kafka Connection Errors
- Verify Kafka container is running: `docker ps`
- Check Kafka is accessible on port 9092
- Review Kafka logs: `docker logs flipkart-kafka`

---

*Document Version: 1.0*
*Last Updated: 2026-03-18*
