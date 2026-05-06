<<<<<<< HEAD
# BuyNest E-Commerce Microservices Application

A comprehensive BuyNest e-commerce application replica built with Spring Boot microservices architecture. This application demonstrates a production-ready e-commerce platform with complete user authentication, product catalog, shopping cart, order processing, and payment handling.

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Microservices Detailed Explanation](#microservices-detailed-explanation)
   - [Service Registry (Eureka)](#1-service-registry-eureka)
   - [API Gateway](#2-api-gateway)
   - [Config Server](#3-config-server)
   - [User Service](#4-user-service)
   - [Catalog Service](#5-catalog-service)
   - [Cart Service](#6-cart-service)
   - [Order Service](#7-order-service)
   - [Payment Service](#8-payment-service)
3. [Shared Modules](#shared-modules)
4. [Inter-Service Communication Flow](#inter-service-communication-flow)
5. [Architectural Patterns and Rationale](#architectural-patterns-and-rationale)
6. [Configuration Properties Reference](#configuration-properties-reference)
7. [End-to-End Flow Documentation](#end-to-end-flow-documentation)
8. [Getting Started](#getting-started)
9. [API Endpoints Reference](#api-endpoints-reference)
10. [Technology Stack](#technology-stack)

---

## Architecture Overview

This application follows a **microservices architecture** pattern with the following components:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          CLIENT APPLICATIONS                            │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                         API GATEWAY (Port 8080)                        │
│              Routes requests, applies filters, handles                   │
│              cross-cutting concerns (auth, logging, rate limiting)      │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
        ┌───────────────┐ ┌───────────────┐ ┌───────────────┐
        │  USER SERVICE  │ │  CATALOG SVC   │ │  CART SERVICE │
        │    (8081)      │ │    (8082)      │ │    (8083)     │
        └───────────────┘ └───────────────┘ └───────────────┘
                    │               │               │
                    └───────────────┼───────────────┘
                                    ▼
        ┌───────────────┐ ┌───────────────┐
        │  ORDER SVC     │ │  PAYMENT SVC  │
        │    (8084)      │ │    (8085)     │
        └───────────────┘ └───────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────┐
│                    SERVICE REGISTRY (Eureka - 8761)                    │
│              All services register themselves for discovery            │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────┐
│                    CONFIG SERVER (Port 8888)                           │
│              Centralized configuration management                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────────────┐
│                          INFRASTRUCTURE                                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │  PostgreSQL │  │    Redis    │  │    Kafka    │  │   Docker    │    │
│  │   (5432)    │  │   (6379)    │  │   (9092)    │  │  Compose    │    │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
```

### Service Port Mapping

| Service | Port | Database | Purpose |
|---------|------|----------|---------|
| Service Registry | 8761 | N/A | Service discovery |
| Config Server | 8888 | N/A | Configuration management |
| API Gateway | 8080 | N/A | Entry point, routing |
| User Service | 8081 | buynest_user | Authentication, user management |
| Catalog Service | 8082 | buynest_catalog | Products, categories, reviews |
| Cart Service | 8083 | buynest_cart | Shopping cart |
| Order Service | 8084 | buynest_order | Order processing |
| Payment Service | 8085 | buynest_payment | Payment processing |

---

## Microservices Detailed Explanation

### 1. Service Registry (Eureka)

**Purpose**: Service Registry serves as the central **service discovery** mechanism in this microservices architecture. It follows the Netflix Eureka pattern for service registration and discovery.

**Key Responsibilities**:
- **Service Registration**: Each microservice registers itself with Eureka on startup
- **Service Discovery**: Enables services to locate each other without hardcoded URLs
- **Health Monitoring**: Eureka performs health checks on registered services
- **Load Balancing**: Works with Ribbon to provide client-side load balancing

**Key Components**:
- Eureka Server (Netflix Eureka Server)
- Service Registry Application (Self-registration)
- Embedded Eureka Dashboard

**Configuration Details**:
```yaml
server:
  port: 8761

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 5000
```

**Why Eureka?**
- Dynamic service discovery without hardcoded hostnames
- Built-in load balancing through integration with Ribbon
- Self-preservation mode protects against network failures
- Native Spring Cloud integration

---

### 2. API Gateway

**Purpose**: API Gateway serves as the **single entry point** for all client requests. It handles cross-cutting concerns and routes requests to appropriate microservices.

**Key Responsibilities**:
- **Request Routing**: Directs incoming requests to the appropriate microservice
- **Authentication & Authorization**: Validates JWT tokens before forwarding requests
- **Rate Limiting**: Implements rate limiting to prevent abuse
- **Request/Response Transformation**: Converts protocols and formats
- **Logging & Monitoring**: Centralized request logging
- **Circuit Breaker Integration**: Protects against cascading failures

**Key Components**:
- Spring Cloud Gateway (replaced Netflix Zuul)
- Route Definitions (application.yml)
- Gateway Filters (authentication, logging)
- Resilience4j Circuit Breaker

**Route Configuration**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/v1/users/**
          filters:
            - StripPrefix=1

        - id: catalog-service
          uri: lb://catalog-service
          predicates:
            - Path=/api/v1/products/**,/api/v1/categories/**,/api/v1/reviews/**
          filters:
            - StripPrefix=1

        - id: cart-service
          uri: lb://cart-service
          predicates:
            - Path=/api/v1/cart/**

        - id: order-service
          uri: lb://order-service
          predicates:
            - Path=/api/v1/orders/**

        - id: payment-service
          uri: lb://payment-service
          predicates:
            - Path=/api/v1/payments/**
```

**Why API Gateway?**
- Single entry point simplifies client code
- Centralized security implementation
- Reduces network latency by routing efficiently
- Enables A/B testing and canary releases
- Provides unified API documentation

---

### 3. Config Server

**Purpose**: Config Server provides **centralized configuration management** for all microservices. It externalizes configuration from application code.

**Key Responsibilities**:
- **Centralized Configuration**: Stores configurations in Git repository
- **Environment-specific Configs**: Supports dev, staging, production environments
- **Configuration Refresh**: Enables runtime configuration updates without restart
- **Encryption**: Supports encryption of sensitive properties

**Key Components**:
- Spring Cloud Config Server
- Git-backed configuration repository
- Environment-based configuration profiles
- Spring Cloud Bus for configuration refresh

**Configuration Details**:
```yaml
server:
  port: 8888

spring:
  application:
    name: config-server
  cloud:
    config:
      server:
        git:
          uri: https://github.com/buynest-config/buynest-config
          default-label: main
          search-paths: '{application}'
```

**Why Config Server?**
- Single source of truth for all configurations
- Environment-specific configurations without code changes
- Sensitive data encryption
- Version control for configuration changes
- Hot refresh capability with Spring Cloud Bus

---

### 4. User Service

**Purpose**: User Service handles all **user management and authentication** operations. It is the core identity provider for the entire application.

**Key Responsibilities**:
- **User Registration**: Create new user accounts with validation
- **User Login**: Authenticate users and generate JWT tokens
- **Profile Management**: Retrieve and update user profiles
- **Address Book**: Manage multiple shipping addresses per user
- **Token Management**: Generate and validate JWT tokens for authentication

**Key Components**:

**Entities**:
- [`User`](user-service/src/main/java/com/buynest/user/entity/User.java) - Core user entity with fields: userId, email, password (encrypted), firstName, lastName, phoneNumber, isActive, timestamps
- [`Address`](user-service/src/main/java/com/buynest/user/entity/Address.java) - Address entity with: addressId, addressType, streetAddress, landmark, city, state, pincode, country, phoneNumber, isDefault

**Controllers**:
- [`UserController`](user-service/src/main/java/com/buynest/user/controller/UserController.java) - REST endpoints for user operations

**Services**:
- [`UserService`](user-service/src/main/java/com/buynest/user/service/UserService.java) - Business logic for user operations

**Repositories**:
- UserRepository - JPA repository for User entity
- AddressRepository - JPA repository for Address entity

**Database**: PostgreSQL (buynest_user database)

**Configuration Details**:
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/buynest_user
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update

jwt:
  secret: buynest-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long
  expiration: 86400000        # 24 hours in milliseconds
  refresh-expiration: 604800000  # 7 days in milliseconds
```

**API Endpoints**:
- `POST /api/v1/users/register` - User registration
- `POST /api/v1/users/login` - User login (returns JWT)
- `GET /api/v1/users/{userId}` - Get user profile
- `GET /api/v1/users/email/{email}` - Get user by email
- `POST /api/v1/users/{userId}/addresses` - Add address
- `GET /api/v1/users/{userId}/addresses` - Get all addresses
- `DELETE /api/v1/users/{userId}/addresses/{addressId}` - Delete address

---

### 5. Catalog Service

**Purpose**: Catalog Service manages the **product catalog** including products, categories, and reviews. It provides the shopping experience foundation.

**Key Responsibilities**:
- **Product Management**: CRUD operations for products
- **Category Management**: Hierarchical category structure
- **Product Search**: Search and filter products
- **Reviews & Ratings**: User reviews and ratings system
- **Caching**: Redis caching for improved performance

**Key Components**:

**Entities** (implied from DTOs):
- Product - productId, name, description, price, category, stock, images, specifications
- Category - categoryId, name, parentCategory, description
- Review - reviewId, productId, userId, rating, comment, createdAt

**Services**:
- ProductService - Product business logic
- CategoryService - Category management
- ReviewService - Review management

**Caching**:
- Redis integration for product listings
- TTL-based cache expiration

**Database**: PostgreSQL (buynest_catalog database)

**Configuration Details**:
```yaml
server:
  port: 8082

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/buynest_catalog
  jpa:
    hibernate:
      ddl-auto: update
  data:
    redis:
      host: localhost
      port: 6379

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

**API Endpoints**:
- `GET /api/v1/products` - List products (with pagination, filters)
- `GET /api/v1/products/{productId}` - Get product details
- `GET /api/v1/categories` - List categories
- `GET /api/v1/categories/{categoryId}` - Get category with products
- `POST /api/v1/reviews` - Add product review
- `GET /api/v1/reviews/product/{productId}` - Get product reviews

---

### 6. Cart Service

**Purpose**: Cart Service manages the **shopping cart** functionality, allowing users to add, update, and remove items before checkout.

**Key Responsibilities**:
- **Cart Management**: Create and maintain user shopping carts
- **Item Operations**: Add, update quantity, remove items
- **Cart Persistence**: Store cart data persistently
- **Price Calculation**: Calculate subtotals, totals
- **Inventory Validation**: Verify product availability

**Key Components**:

**DTOs**:
- [`AddToCartRequest`](common-dto/src/main/java/com/buynest/dto/cart/AddToCartRequest.java) - Request to add item
- [`CartItemResponse`](common-dto/src/main/java/com/buynest/dto/cart/CartItemResponse.java) - Cart item representation
- [`CartResponse`](common-dto/src/main/java/com/buynest/dto/cart/CartResponse.java) - Complete cart

**Services**:
- CartService - Cart business logic
- CartItemService - Individual item operations

**Database**: PostgreSQL (buynest_cart database)

**Configuration Details**:
```yaml
server:
  port: 8083

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/buynest_cart
  jpa:
    hibernate:
      ddl-auto: update
```

**API Endpoints**:
- `GET /api/v1/cart` - Get user's cart
- `POST /api/v1/cart/items` - Add item to cart
- `PUT /api/v1/cart/items/{itemId}` - Update item quantity
- `DELETE /api/v1/cart/items/{itemId}` - Remove item from cart
- `DELETE /api/v1/cart` - Clear cart

---

### 7. Order Service

**Purpose**: Order Service handles **order processing** from creation through fulfillment and tracking.

**Key Responsibilities**:
- **Order Creation**: Process orders from cart
- **Order Management**: Track order status and history
- **Inventory Coordination**: Coordinate with catalog for stock updates
- **Shipping Integration**: Manage shipping addresses and tracking
- **Order History**: Provide order history to users

**Key Components**:

**DTOs**:
- [`OrderRequest`](common-dto/src/main/java/com/buynest/dto/order/OrderRequest.java) - Order placement request
- [`OrderResponse`](common-dto/src/main/java/com/buynest/dto/order/OrderResponse.java) - Order details
- [`OrderItemResponse`](common-dto/src/main/java/com/buynest/dto/order/OrderItemResponse.java) - Individual order item

**Entities** (implied):
- Order - orderId, orderNumber, userId, items, shippingAddress, paymentMethod, orderStatus, paymentStatus, totals
- OrderItem - orderItemId, productId, quantity, price

**Order Status Flow**:
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                      ↓
                   CANCELLED
```

**Database**: PostgreSQL (buynest_order database)

**Configuration Details**:
```yaml
server:
  port: 8084

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/buynest_order
  jpa:
    hibernate:
      ddl-auto: update
```

**API Endpoints**:
- `POST /api/v1/orders` - Place new order
- `GET /api/v1/orders` - Get user's order history
- `GET /api/v1/orders/{orderId}` - Get order details
- `PUT /api/v1/orders/{orderId}/cancel` - Cancel order

---

### 8. Payment Service

**Purpose**: Payment Service handles **payment processing** including multiple payment methods and transaction management.

**Key Responsibilities**:
- **Payment Processing**: Process various payment methods
- **Transaction Management**: Handle payment transactions
- **Payment Verification**: Verify payment status
- **Refund Processing**: Handle refunds
- **Transaction History**: Maintain payment records

**Key Components**:

**DTOs**:
- [`PaymentRequest`](common-dto/src/main/java/com/buynest/dto/payment/PaymentRequest.java) - Payment request
- [`PaymentResponse`](common-dto/src/main/java/com/buynest/dto/payment/PaymentResponse.java) - Payment result

**Supported Payment Methods**:
- Credit/Debit Card
- UPI (Unified Payments Interface)
- Digital Wallet

**Payment Status Flow**:
```
PENDING → PROCESSING → COMPLETED/FAILED
           ↓
         REFUNDED
```

**Database**: PostgreSQL (buynest_payment database)

**Configuration Details**:
```yaml
server:
  port: 8085

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/buynest_payment
  jpa:
    hibernate:
      ddl-auto: update
```

**API Endpoints**:
- `POST /api/v1/payments` - Process payment
- `GET /api/v1/payments/{paymentId}` - Get payment status
- `POST /api/v1/payments/{paymentId}/refund` - Process refund

---

## Shared Modules

### Common DTO Module

**Purpose**: Shared Data Transfer Objects used across all microservices for consistent API contracts.

**Location**: `common-dto/`

**Key DTOs**:

**User DTOs**:
- [`UserRegistrationRequest`](common-dto/src/main/java/com/buynest/dto/user/UserRegistrationRequest.java) - Registration payload
- [`UserLoginRequest`](common-dto/src/main/java/com/buynest/dto/user/UserLoginRequest.java) - Login credentials
- [`UserResponse`](common-dto/src/main/java/com/buynest/dto/user/UserResponse.java) - User data
- [`JwtResponse`](common-dto/src/main/java/com/buynest/dto/user/JwtResponse.java) - JWT token response
- [`AddressRequest`](common-dto/src/main/java/com/buynest/dto/user/AddressRequest.java) - Address input
- [`AddressResponse`](common-dto/src/main/java/com/buynest/dto/user/AddressResponse.java) - Address data

**Catalog DTOs**:
- [`ProductRequest`](common-dto/src/main/java/com/buynest/dto/catalog/ProductRequest.java) - Product input
- [`ProductResponse`](common-dto/src/main/java/com/buynest/dto/catalog/ProductResponse.java) - Product data
- [`CategoryRequest`](common-dto/src/main/java/com/buynest/dto/catalog/CategoryRequest.java) - Category input
- [`CategoryResponse`](common-dto/src/main/java/com/buynest/dto/catalog/CategoryResponse.java) - Category data
- [`ReviewRequest`](common-dto/src/main/java/com/buynest/dto/catalog/ReviewRequest.java) - Review input
- [`ReviewResponse`](common-dto/src/main/java/com/buynest/dto/catalog/ReviewResponse.java) - Review data

**Cart DTOs**:
- [`AddToCartRequest`](common-dto/src/main/java/com/buynest/dto/cart/AddToCartRequest.java) - Add to cart payload
- [`CartItemResponse`](common-dto/src/main/java/com/buynest/dto/cart/CartItemResponse.java) - Cart item
- [`CartResponse`](common-dto/src/main/java/com/buynest/dto/cart/CartResponse.java) - Full cart

**Order DTOs**:
- [`OrderRequest`](common-dto/src/main/java/com/buynest/dto/order/OrderRequest.java) - Order placement
- [`OrderResponse`](common-dto/src/main/java/com/buynest/dto/order/OrderResponse.java) - Order data
- [`OrderItemResponse`](common-dto/src/main/java/com/buynest/dto/order/OrderItemResponse.java) - Order item

**Payment DTOs**:
- [`PaymentRequest`](common-dto/src/main/java/com/buynest/dto/payment/PaymentRequest.java) - Payment details
- [`PaymentResponse`](common-dto/src/main/java/com/buynest/dto/payment/PaymentResponse.java) - Payment result

**Common DTOs**:
- [`ApiResponse`](common-dto/src/main/java/com/buynest/dto/ApiResponse.java) - Standard API response wrapper

### Common Utils Module

**Purpose**: Shared utilities and common functionality used across all microservices.

**Location**: `common-utils/`

**Key Components**:

**JWT Utilities** ([`JwtUtils.java`](common-utils/src/main/java/com/buynest/utils/JwtUtils.java)):
- Token generation with user claims
- Token validation and parsing
- Extract user information from tokens
- Configurable expiration times

**Exception Handling**:
- [`GlobalExceptionHandler`](common-utils/src/main/java/com/buynest/exception/GlobalExceptionHandler.java) - Centralized exception handling
- [`BadRequestException`](common-utils/src/main/java/com/buynest/exception/BadRequestException.java) - 400 errors
- [`ResourceNotFoundException`](common-utils/src/main/java/com/buynest/exception/ResourceNotFoundException.java) - 404 errors

---

## Inter-Service Communication Flow

### Service Discovery Flow

```
┌──────────────────┐     Register      ┌──────────────────┐
│  User Service    │ ──────────────────→│  Eureka Server  │
│                  │                     │                  │
│  Instance ID:    │                     │  APP: user-svc   │
│  user-service    │                     │  HOST: localhost │
│  PORT: 8081      │                     │  PORT: 8081       │
└──────────────────┘                     └──────────────────┘
         │                                       │
         │ ←───────────── heartbeat ──────────── │
         │                                       │
         ▼                                       ▼
┌──────────────────┐                     ┌──────────────────┐
│ Catalog Service  │ ──────────────────→ │  Eureka Server   │
│                  │                     │                  │
│  APP: catalog-   │                     │  APP: catalog-   │
│  service         │                     │  service          │
└──────────────────┘                     └──────────────────┘
```

### Request Routing Flow

```
Client Request
      │
      ▼
┌─────────────────────────┐
│    API Gateway (8080)   │
│                         │
│  1. Validate JWT        │
│  2. Extract route       │
│  3. Apply filters       │
└─────────────────────────┘
      │
      │ lb://user-service (Service Discovery)
      ▼
┌─────────────────────────┐
│  Eureka Server (8761)   │
│                         │
│  Returns:               │
│  user-service:8081      │
└─────────────────────────┘
      │
      ▼
┌─────────────────────────┐
│  User Service (8081)    │
│                         │
│  Process request        │
│  Return response        │
└─────────────────────────┘
```

### Synchronous Communication (REST)

Services communicate synchronously using **OpenFeign** clients:

1. **Cart Service → Catalog Service**: Verify product availability and prices
2. **Order Service → User Service**: Get shipping addresses
3. **Order Service → Cart Service**: Get cart items for order creation
4. **Order Service → Catalog Service**: Update inventory after order

```java
// Example Feign Client
@FeignClient(name = "catalog-service")
public interface ProductClient {
    @GetMapping("/products/{productId}")
    ProductResponse getProduct(@PathVariable("productId") String productId);
}
```

### Asynchronous Communication (Kafka)

Services can communicate asynchronously using **Apache Kafka** for:

- Order notifications
- Inventory updates
- Payment status updates
- Analytics events

```
┌─────────────┐    Publish    ┌─────────────┐    Consume    ┌─────────────┐
│ Order       │ ────────────→ │    Kafka    │ ────────────→ │ Inventory   │
│ Service     │   "order      │   Broker    │   "order      │ Service     │
│             │    created"   │   (9092)    │    created"   │             │
└─────────────┘               └─────────────┘               └─────────────┘
```

---

## Architectural Patterns and Rationale

### 1. Database Per Service Pattern

**Pattern**: Each microservice owns its own database schema.

**Databases Created**:
- `buynest_user` - User Service
- `buynest_catalog` - Catalog Service
- `buynest_cart` - Cart Service
- `buynest_order` - Order Service
- `buynest_payment` - Payment Service

**Rationale**:
- **Loose Coupling**: Services are independent; database failures don't cascade
- **Scalability**: Each service can scale based on its specific needs
- **Technology Flexibility**: Different services can use different databases if needed
- **Data Isolation**: Business domain boundaries are enforced at data level
- **Team Autonomy**: Teams can work independently on their services

### 2. Service Discovery (Eureka)

**Pattern**: Dynamic service registration and discovery.

**Rationale**:
- **Dynamic Scaling**: New instances can be added without configuration changes
- **Location Transparency**: No hardcoded hostnames or ports
- **Fault Tolerance**: Automatic removal of unhealthy instances
- **Load Balancing**: Built-in integration with Ribbon for client-side load balancing

### 3. API Gateway Pattern

**Pattern**: Single entry point for all clients.

**Rationale**:
- **Cross-cutting Concerns**: Security, logging, rate limiting in one place
- **Simplified Client**: Clients don't need to know about service locations
- **Protocol Translation**: Can accept REST and translate to internal protocols
- **API Versioning**: Can manage multiple API versions simultaneously

### 4. Circuit Breaker Pattern

**Implementation**: Resilience4j integration in API Gateway.

**Rationale**:
- **Failure Isolation**: Prevents cascading failures between services
- **Graceful Degradation**: System continues to function with reduced features
- **Fast Failures**: Failed calls fail quickly instead of hanging
- **Recovery**: Automatic recovery when service becomes healthy

### 5. Centralized Configuration

**Pattern**: External configuration management via Config Server.

**Rationale**:
- **Environment Consistency**: Same code, different configurations
- **Security**: Sensitive data not in code repositories
- **Change Management**: Configuration changes without redeployment
- **Audit Trail**: Configuration changes are versioned in Git

### 6. JWT Authentication

**Pattern**: Stateless token-based authentication.

**Rationale**:
- **Scalability**: No session storage needed; tokens are self-contained
- **Cross-domain**: Works across multiple services seamlessly
- **Performance**: Token validation is fast (no database lookup)
- **Mobile-friendly**: Easy to store and send from mobile clients

---

## Configuration Properties Reference

### Service Registry (Eureka)

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8761 | Eureka server port |
| `eureka.instance.hostname` | localhost | Instance hostname |
| `eureka.client.register-with-eureka` | false | Server doesn't register with itself |
| `eureka.client.fetch-registry` | false | Server doesn't fetch registry |
| `eureka.server.enable-self-preservation` | false | Disable self-preservation mode |
| `eureka.server.eviction-interval-timer-in-ms` | 5000 | Cleanup interval |

### API Gateway

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8080 | Gateway port |
| `spring.cloud.gateway.routes` | [...] | Route definitions |
| `eureka.client.service-url.defaultZone` | http://localhost:8761/eureka/ | Eureka URL |
| `resilience4j.circuitbreaker.config.default.*` | ... | Circuit breaker settings |

### User Service

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8081 | Service port |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/buynest_user | Database URL |
| `spring.datasource.username` | postgres | Database username |
| `spring.datasource.password` | postgres | Database password |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate auto schema |
| `jwt.secret` | buynest-secret-key... | JWT signing key |
| `jwt.expiration` | 86400000 | Token validity (24h) |
| `jwt.refresh-expiration` | 604800000 | Refresh token validity (7d) |

### Catalog Service

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8082 | Service port |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/buynest_catalog | Database URL |
| `spring.data.redis.host` | localhost | Redis host |
| `spring.data.redis.port` | 6379 | Redis port |

### Cart Service

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8083 | Service port |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/buynest_cart | Database URL |

### Order Service

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8084 | Service port |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/buynest_order | Database URL |

### Payment Service

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | 8085 | Service port |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/buynest_payment | Database URL |

---

## End-to-End Flow Documentation

### Complete E-Commerce Flow

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        1. USER REGISTRATION                                 │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway              User Service         Database
   │                                  │                        │                   │
   │  POST /api/v1/users/register    │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Route to user-service │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Validate & Save  │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Return User      │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │  201 Created + UserResponse      │                        │                   │
   │◄─────────────────────────────────                        │                   │

┌─────────────────────────────────────────────────────────────────────────────┐
│                           2. USER LOGIN                                      │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway              User Service         Database
   │                                  │                        │                   │
   │  POST /api/v1/users/login       │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Route to user-service │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Validate         │
   │                                  │                        │ credentials       │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Return User      │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │  Generate JWT Token    │                   │
   │                                  │◄──────────────────────│                   │
   │                                  │                        │                   │
   │  200 OK + JWT Token + userId    │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                      3. PRODUCT BROWSING                                     │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway           Catalog Service       Redis Cache
   │                                  │                        │                   │
   │  GET /api/v1/products           │                        │                   │
   │  Authorization: Bearer <JWT>    │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Validate JWT          │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Check cache      │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Cache miss       │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │                        │  Query products   │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Cache results    │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │  200 OK + Product List          │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                        4. ADD TO CART                                        │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway              Cart Service       Catalog Service
   │                                  │                        │                   │
   │  POST /api/v1/cart/items        │                        │                   │
   │  Authorization: Bearer <JWT>    │                        │                   │
   │  {productId, quantity}          │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Validate JWT          │                   │
   │                                  │  Extract userId       │                   │
   │                                  │  Route to cart-service │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Verify product   │
   │                                  │                        │───────────────────→│
   │                                  │                        │   (Feign Call)    │
   │                                  │                        │                   │
   │                                  │                        │  Product exists   │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │                        │  Save to cart     │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │  201 Created + CartItemResponse │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                      5. VIEW CART                                           │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway              Cart Service       Database
   │                                  │                        │                   │
   │  GET /api/v1/cart              │                        │                   │
   │  Authorization: Bearer <JWT>    │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Validate JWT          │                   │
   │                                  │  Extract userId       │                   │
   │                                  │  Route to cart-service │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Get cart by      │
   │                                  │                        │  userId           │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Cart items       │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │  Calculate totals      │                   │
   │                                  │                        │                   │
   │  200 OK + CartResponse         │                        │                   │
   │  {items[], subtotal, total}    │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                       6. PLACE ORDER                                        │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway              Order Service        User Service
   │                                  │                        │                   │
   │  POST /api/v1/orders           │                        │                   │
   │  Authorization: Bearer <JWT>    │                        │                   │
   │  {addressId, paymentMethod}    │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Validate JWT          │                   │
   │                                  │  Extract userId       │                   │
   │                                  │  Route to order-service│                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Get cart items   │
   │                                  │                        │───────────────────→│
   │                                  │                        │  (Feign Call)     │
   │                                  │                        │                   │
   │                                  │                        │  Cart data        │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │                        │  Get shipping     │
   │                                  │                        │  address          │
   │                                  │                        │───────────────────→│
   │                                  │                        │  (Feign Call)     │
   │                                  │                        │                   │
   │                                  │                        │  Address data     │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │                        │  Validate stock   │
   │                                  │                        │───────────────────→│
   │                                  │                        │  Catalog Service  │
   │                                  │                        │                   │
   │                                  │                        │  Create order    │
   │                                  │                        │  in database      │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Update inventory │
   │                                  │                        │  (async via       │
   │                                  │                        │   Kafka)          │
   │                                  │                        │                   │
   │  201 Created + OrderResponse   │                        │                   │
   │  {orderId, orderNumber,        │                        │                   │
   │   status, total}               │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                     7. PROCESS PAYMENT                                       │
└─────────────────────────────────────────────────────────────────────────────┘

Client                           API Gateway            Payment Service       Order Service
   │                                  │                        │                   │
   │  POST /api/v1/payments         │                        │                   │
   │  Authorization: Bearer <JWT>   │                        │                   │
   │  {orderId, paymentMethod,     │                        │                   │
   │   amount, cardDetails/        │                        │                   │
   │   wallet/upi}                 │                        │                   │
   │─────────────────────────────────→                        │                   │
   │                                  │  Validate JWT          │                   │
   │                                  │  Route to payment-svc  │                   │
   │                                  │───────────────────────→                   │
   │                                  │                        │                   │
   │                                  │                        │  Verify order     │
   │                                  │                        │  exists & unpaid  │
   │                                  │                        │───────────────────→│
   │                                  │                        │  (Feign Call)     │
   │                                  │                        │                   │
   │                                  │                        │  Order data       │
   │                                  │                        │◄──────────────────│
   │                                  │                        │                   │
   │                                  │                        │  Process payment │
   │                                  │                        │  (simulate        │
   │                                  │                        │   gateway call)   │
   │                                  │                        │                   │
   │                                  │                        │  Save payment     │
   │                                  │                        │  record           │
   │                                  │                        │───────────────────→│
   │                                  │                        │                   │
   │                                  │                        │  Update order     │
   │                                  │                        │  payment status   │
   │                                  │                        │───────────────────→│
   │                                  │                        │  (Feign Call)     │
   │                                  │                        │                   │
   │  200 OK + PaymentResponse      │                        │                   │
   │  {paymentId, transactionId,    │                        │                   │
   │   status, gateway response}   │                        │                   │
   │◄─────────────────────────────────                        │                   │


┌─────────────────────────────────────────────────────────────────────────────┐
│                      8. ORDER COMPLETION                                      │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│  Payment Success Flow:                                                       │
│  Payment Service → Order Service: Update payment status to "PAID"           │
│  Order Service → Kafka: Publish "order paid" event                         │
│  Inventory Service (consumer): Deduct inventory                              │
│  Notification Service (consumer): Send confirmation email                   │
│                                                                             │
│  Payment Failure Flow:                                                      │
│  Payment Service → Order Service: Update payment status to "FAILED"         │
│  Order Service: Update order status to "PAYMENT_FAILED"                    │
│  Cart Service: Optionally restore cart items                                │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Getting Started

### Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.9+
- **Docker**: For containerized infrastructure
- **Docker Compose**: For orchestrating containers

### Running the Application

#### 1. Start Infrastructure Services

```bash
cd buynest-microservices
docker-compose up -d
```

This starts:
- PostgreSQL (port 5432)
- Redis (port 6379)
- Kafka (port 9092)
- Zookeeper (port 2181)

#### 2. Build the Project

```bash
mvn clean install -DskipTests
```

#### 3. Start Services in Order

**Terminal 1 - Service Registry:**
```bash
java -jar service-registry/target/service-registry-1.0.0-SNAPSHOT.jar
```

**Terminal 2 - Config Server:**
```bash
java -jar config-server/target/config-server-1.0.0-SNAPSHOT.jar
```

**Terminal 3 - API Gateway:**
```bash
java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar
```

**Terminal 4 - User Service:**
```bash
java -jar user-service/target/user-service-1.0.0-SNAPSHOT.jar
```

**Terminal 5 - Catalog Service:**
```bash
java -jar catalog-service/target/catalog-service-1.0.0-SNAPSHOT.jar
```

**Terminal 6 - Cart Service:**
```bash
java -jar cart-service/target/cart-service-1.0.0-SNAPSHOT.jar
```

**Terminal 7 - Order Service:**
```bash
java -jar order-service/target/order-service-1.0.0-SNAPSHOT.jar
```

**Terminal 8 - Payment Service:**
```bash
java -jar payment-service/target/payment-service-1.0.0-SNAPSHOT.jar
```

### Accessing Services

| Service | URL |
|---------|-----|
| API Gateway | http://localhost:8080 |
| Eureka Dashboard | http://localhost:8761 |
| Swagger UI | http://localhost:8080/swagger-ui.html |

---

## API Endpoints Reference

### User Service (Port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/users/register` | Register new user |
| POST | `/api/v1/users/login` | User login |
| GET | `/api/v1/users/{userId}` | Get user by ID |
| GET | `/api/v1/users/email/{email}` | Get user by email |
| POST | `/api/v1/users/{userId}/addresses` | Add address |
| GET | `/api/v1/users/{userId}/addresses` | Get addresses |
| DELETE | `/api/v1/users/{userId}/addresses/{addressId}` | Delete address |

### Catalog Service (Port 8082)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/products` | List products |
| GET | `/api/v1/products/{productId}` | Get product details |
| GET | `/api/v1/categories` | List categories |
| POST | `/api/v1/reviews` | Add review |

### Cart Service (Port 8083)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/cart` | Get cart |
| POST | `/api/v1/cart/items` | Add to cart |
| PUT | `/api/v1/cart/items/{itemId}` | Update quantity |
| DELETE | `/api/v1/cart/items/{itemId}` | Remove item |

### Order Service (Port 8084)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/orders` | Place order |
| GET | `/api/v1/orders` | Get orders |
| GET | `/api/v1/orders/{orderId}` | Get order details |

### Payment Service (Port 8085)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/payments` | Process payment |
| GET | `/api/v1/payments/{paymentId}` | Get payment status |

---

## Technology Stack

### Core Framework
- **Spring Boot** 3.2.0 - Application framework
- **Spring Cloud** 2023.0.0 - Cloud-native patterns

### Service Infrastructure
- **Netflix Eureka** - Service discovery
- **Spring Cloud Gateway** - API Gateway
- **Spring Cloud Config** - Configuration management

### Communication
- **OpenFeign** - REST client for inter-service calls
- **Resilience4j** - Circuit breaker and retry patterns
- **Apache Kafka** - Asynchronous messaging

### Data
- **PostgreSQL** - Primary database
- **Redis** - Caching layer

### Security
- **Spring Security** - Authentication/Authorization
- **JWT (jjwt)** - Token-based authentication

### Documentation
- **SpringDoc OpenAPI** - Swagger/OpenAPI documentation

### Build Tools
- **Maven** - Build and dependency management
- **Docker** - Containerization

---

## License

This project is for educational purposes.
=======
# ecommerce-app
its a backend ecommerce code
>>>>>>> f16850a17b09be53e3c3f440f54e15eef1c148bd
