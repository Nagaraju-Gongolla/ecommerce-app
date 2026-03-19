# Flipkart E-Commerce Microservices - Technical Design Document

## Document Information

| Property | Value |
|----------|-------|
| Version | 1.0 |
| Date | 2026-03-18 |
| Status | Production Ready |
| Classification | Technical Architecture |

---

# Table of Contents

1. [High-Level Design (HLD)](#high-level-design-hld)
   - [1.1 System Architecture Overview](#11-system-architecture-overview)
   - [1.2 Technology Stack](#12-technology-stack)
   - [1.3 Microservices Topology](#13-microservices-topology)
   - [1.4 Component Interactions](#14-component-interactions)
2. [Low-Level Design (LLD)](#low-level-design-lld)
   - [2.1 Service Specifications](#21-service-specifications)
   - [2.2 API Specifications](#22-api-specifications)
   - [2.3 Database Schema Designs](#23-database-schema-designs)
   - [2.4 Integration Points](#24-integration-points)
3. [Security Architecture](#security-architecture)
4. [Scalability and Performance](#scalability-and-performance)
5. [Deployment Architecture](#deployment-architecture)

---

# High-Level Design (HLD)

## 1.1 System Architecture Overview

The Flipkart E-Commerce application follows a **Microservices Architecture Pattern** with the following characteristics:

```
┌─────────────────────────────────────────────────────────────────────────────────────────────┐
│                                    CLIENT LAYER                                           │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐    │
│  │   Web Browser   │  │  Mobile App     │  │  External API   │  │  Admin Portal   │    │
│  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘    │
└───────────┼─────────────────────┼─────────────────────┼─────────────────────┼────────────┘
            │                     │                     │                     │
            └─────────────────────┴──────────┬──────────┴─────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────┐
│                                 EDGE LAYER                                                │
│  ┌─────────────────────────────────────────────────────────────────────────────────────┐  │
│  │                            API GATEWAY (Port 8080)                                  │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │  │
│  │  │ Rate Limiter │  │ Auth Filter  │  │ Circuit      │  │ Request      │          │  │
│  │  │              │  │              │  │ Breaker      │  │ Transformer  │          │  │
│  │  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘          │  │
│  └─────────────────────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────┐
│                              SERVICE DISCOVERY LAYER                                       │
│  ┌─────────────────────────────────────────────────────────────────────────────────────┐    │
│  │                    SERVICE REGISTRY (Eureka - Port 8761)                          │    │
│  │         Service Registration │ Health Monitoring │ Load Balancing               │    │
│  └─────────────────────────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────┐
│                               MICROSERVICES LAYER                                         │
│                                                                                           │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐ │
│  │   USER SERVICE   │  │CATALOG SERVICE  │  │  CART SERVICE  │  │  ORDER SERVICE │ │
│  │     (8081)      │  │     (8082)      │  │     (8083)      │  │     (8084)      │ │
│  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘ │
│           │                    │                    │                    │          │
│           └────────────────────┼────────────────────┴────────────────────┘          │
│                                │                                                          │
│                                ▼                                                          │
│  ┌─────────────────┐  ┌─────────────────┐                                              │
│  │PAYMENT SERVICE  │  │CONFIG SERVER    │                                              │
│  │     (8085)      │  │     (8888)      │                                              │
│  └─────────────────┘  └─────────────────┘                                              │
│                                                                                           │
└─────────────────────────────────────────────────────────────────────────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────┐
│                                 DATA LAYER                                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │
│  │  PostgreSQL  │  │    Redis     │  │    Kafka     │  │    CDN      │               │
│  │   (5432)    │  │    (6379)    │  │    (9092)    │  │   (Optional)│               │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘               │
└─────────────────────────────────────────────────────────────────────────────────────────────┘
```

### Architectural Patterns Applied

| Pattern | Implementation | Purpose |
|---------|---------------|---------|
| API Gateway | Spring Cloud Gateway | Single entry point, routing, filtering |
| Service Discovery | Netflix Eureka | Dynamic service registration and discovery |
| Circuit Breaker | Resilience4j | Fault tolerance and failure isolation |
| Centralized Config | Spring Cloud Config | Externalized configuration management |
| Database per Service | PostgreSQL (5 databases) | Data isolation and autonomy |
| Event-Driven | Apache Kafka | Asynchronous communication |
| Caching | Redis | Performance optimization |
| JWT Authentication | jjwt library | Stateless authentication |

---

## 1.2 Technology Stack

### Core Framework

| Component | Technology | Version |
|-----------|------------|---------|
| Application Framework | Spring Boot | 3.2.0 |
| Cloud Framework | Spring Cloud | 2023.0.0 |
| Programming Language | Java | 17 |
| Build Tool | Maven | 3.9+ |

### Service Infrastructure

| Component | Technology | Version |
|-----------|------------|---------|
| Service Discovery | Netflix Eureka | Included in Spring Cloud |
| API Gateway | Spring Cloud Gateway | Included in Spring Cloud |
| Configuration Server | Spring Cloud Config | Included in Spring Cloud |
| REST Client | OpenFeign | Included in Spring Cloud |

### Communication

| Component | Technology | Version |
|-----------|------------|---------|
| Synchronous Communication | REST (OpenFeign) | Built-in |
| Asynchronous Messaging | Apache Kafka | 7.5.0 |
| Circuit Breaker | Resilience4j | 2.1.0 |
| Retry Mechanism | Resilience4j Retry | 2.1.0 |

### Data Layer

| Component | Technology | Version |
|-----------|------------|---------|
| Primary Database | PostgreSQL | 15 |
| Cache | Redis | 7 |
| ORM Framework | Hibernate | 6.x (via Spring Data JPA) |

### Security

| Component | Technology | Version |
|-----------|------------|---------|
| Authentication | JWT (jjwt) | 0.12.3 |
| API Documentation | SpringDoc OpenAPI | 2.3.0 |
| Validation | Spring Validation | Built-in |

### Infrastructure & DevOps

| Component | Technology | Purpose |
|-----------|------------|---------|
| Containerization | Docker | Application packaging |
| Orchestration | Docker Compose | Local development |
| IDE | VSCode/IntelliJ | Development |

---

## 1.3 Microservices Topology

### Identified Microservices

Based on the codebase analysis, the following 8 microservices have been identified:

| # | Service Name | Port | Database | Purpose |
|---|-------------|------|----------|---------|
| 1 | Service Registry | 8761 | N/A | Service discovery and registration |
| 2 | Config Server | 8888 | N/A | Centralized configuration management |
| 3 | API Gateway | 8080 | N/A | Entry point, routing, security |
| 4 | User Service | 8081 | flipkart_user | Authentication, user management |
| 5 | Catalog Service | 8082 | flipkart_catalog | Products, categories, reviews |
| 6 | Cart Service | 8083 | flipkart_cart | Shopping cart management |
| 7 | Order Service | 8084 | flipkart_order | Order processing |
| 8 | Payment Service | 8085 | flipkart_payment | Payment processing |

### Proposed Additional Services

Based on industry best practices for e-commerce platforms, the following additional services are recommended:

| # | Service Name | Purpose | Priority |
|---|-------------|---------|----------|
| 9 | Inventory Service | Stock management, reservations | High |
| 10 | Shipping Service | Shipping calculation, tracking | High |
| 11 | Notification Service | Email/SMS/Push notifications | Medium |
| 12 | Search Service | Product search, recommendations | Medium |

---

## 1.4 Component Interactions

### Synchronous Communication Flow

```
┌─────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Client │────▶│API Gateway  │────▶│ User Service│────▶│  Database  │
└─────────┘     └─────────────┘     └─────────────┘     └─────────────┘
                           │                  │
                           │                  ▼
                           │           ┌─────────────┐
                           │           │Cart Service │
                           │           └─────────────┘
                           │                  │
                           ▼                  ▼
                    ┌─────────────┐     ┌─────────────┐
                    │Order Service│◀───▶│  Catalog   │
                    └─────────────┘     │  Service   │
                           │            └─────────────┘
                           ▼
                    ┌─────────────┐
                    │  Payment    │
                    │  Service    │
                    └─────────────┘
```

### Asynchronous Communication Flow

```
┌─────────────┐     ┌───────────┐     ┌─────────────┐     ┌─────────────┐
│Order Service│────▶│   Kafka   │────▶│Notification │────▶│  External   │
│             │     │  Broker   │     │  Service    │     │  Services   │
│ (Producer)  │     │  (9092)   │     │ (Consumer)  │     │  (Email,    │
└─────────────┘     └───────────┘     └─────────────┘     │   SMS)      │
                            │                              └─────────────┘
                            ▼
                     ┌─────────────┐
                     │Inventory    │
                     │  Service    │
                     │(Consumer)   │
                     └─────────────┘
```

### Inter-Service Dependencies

```
                    ┌─────────────────┐
                    │Service Registry│
                    │   (Eureka)     │
                    └────────┬────────┘
                             │
          ┌──────────────────┼──────────────────┐
          │                  │                  │
          ▼                  ▼                  ▼
   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐
   │API Gateway  │   │Config Server│   │User Service │
   └─────────────┘   └─────────────┘   └──────┬──────┘
          │                  │                  │
          │                  │                  ▼
          │                  │           ┌─────────────┐
          │                  │           │Catalog Svc  │
          │                  │           └──────┬──────┘
          │                  │                  │
          │                  │           ┌──────┴──────┐
          │                  │           │             │
          ▼                  ▼           ▼             ▼
   ┌─────────────────────────────────────────────────────────┐
   │                    Business Services                     │
   │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌────────┐ │
   │  │  Cart    │  │  Order   │  │ Payment  │  │Shipping│ │
   │  │ Service  │  │ Service  │  │ Service │  │Service │ │
   │  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────────┘ │
   │       │             │             │                    │
   └───────┼─────────────┼─────────────┼────────────────────┘
           │             │             │
           ▼             ▼             ▼
      ┌─────────┐  ┌─────────┐  ┌─────────┐
      │Database │  │Database │  │Database │
      └─────────┘  └─────────┘  └─────────┘
```

---

# Low-Level Design (LLD)

## 2.1 Service Specifications

### 2.1.1 Service Registry (Eureka Server)

#### Responsibilities
- Central service registry for all microservices
- Service registration and discovery
- Health monitoring of registered services
- Load balancing coordination

#### Business Logic Boundaries
- Does not contain business logic
- Pure infrastructure service
- Maintains service instance registry

#### Configuration
```yaml
server:
  port: 8761

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 5000
```

---

### 2.1.2 API Gateway

#### Responsibilities
- Single entry point for all client requests
- JWT token validation and authentication
- Request routing to appropriate microservices
- Rate limiting and throttling
- Circuit breaker implementation
- Request/response transformation
- Logging and monitoring

#### Business Logic Boundaries
- Authentication/Authorization validation
- Request routing based on path patterns
- Cross-cutting concerns handling

#### Route Configuration
| Path Pattern | Service | Strip Prefix |
|--------------|---------|--------------|
| `/api/v1/users/**` | user-service | 1 |
| `/api/v1/products/**` | catalog-service | 1 |
| `/api/v1/categories/**` | catalog-service | 1 |
| `/api/v1/reviews/**` | catalog-service | 1 |
| `/api/v1/cart/**` | cart-service | 1 |
| `/api/v1/orders/**` | order-service | 1 |
| `/api/v1/payments/**` | payment-service | 1 |

---

### 2.1.3 User Service

#### Responsibilities
- User registration and authentication
- JWT token generation and validation
- User profile management
- Address book management
- Login credential validation

#### Domain Boundaries
- User entity management
- Authentication tokens
- User addresses

#### Business Logic
- Password encryption (BCrypt)
- JWT token generation with expiration
- Email uniqueness validation
- Profile CRUD operations

---

### 2.1.4 Catalog Service

#### Responsibilities
- Product catalog management
- Category hierarchy management
- Product search and filtering
- User reviews and ratings
- Product caching for performance

#### Domain Boundaries
- Products
- Categories
- Reviews/Ratings

#### Business Logic
- Product CRUD operations
- Category tree management
- Review submission and retrieval
- Redis caching for product listings

---

### 2.1.5 Cart Service

#### Responsibilities
- Shopping cart persistence
- Add/remove/update cart items
- Cart total calculation
- Product availability verification

#### Domain Boundaries
- Cart entity
- Cart items

#### Business Logic
- Cart item quantity management
- Price calculation (subtotal, total)
- Cart persistence across sessions

---

### 2.1.6 Order Service

#### Responsibilities
- Order creation from cart
- Order status management
- Order history tracking
- Inventory coordination

#### Domain Boundaries
- Order entity
- Order items
- Order status workflow

#### Order Status Flow
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                      ↓
                   CANCELLED
```

---

### 2.1.7 Payment Service

#### Responsibilities
- Payment processing
- Transaction management
- Payment verification
- Refund processing

#### Domain Boundaries
- Payment entity
- Transaction records
- Payment methods

#### Payment Status Flow
```
PENDING → PROCESSING → COMPLETED/FAILED
                        ↓
                     REFUNDED
```

---

## 2.2 API Specifications

### 2.2.1 User Service API

#### OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: User Service API
  version: 1.0.0
  description: User authentication and management API

servers:
  - url: http://localhost:8080/api/v1/users
    description: API Gateway Server

paths:
  /register:
    post:
      summary: Register a new user
      operationId: registerUser
      tags:
        - Authentication
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/UserRegistrationRequest'
      responses:
        '201':
          description: User registered successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ApiResponse'
        '400':
          description: Invalid request
        '409':
          description: User already exists

  /login:
    post:
      summary: User login
      operationId: loginUser
      tags:
        - Authentication
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/UserLoginRequest'
      responses:
        '200':
          description: Login successful
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/JwtResponse'
        '401':
          description: Invalid credentials

  /{userId}:
    get:
      summary: Get user by ID
      operationId: getUserById
      tags:
        - User Management
      security:
        - bearerAuth: []
      parameters:
        - name: userId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: User found
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/UserResponse'
        '404':
          description: User not found

  /{userId}/addresses:
    get:
      summary: Get all addresses for user
      operationId: getUserAddresses
      tags:
        - Address Management
      security:
        - bearerAuth: []
      parameters:
        - name: userId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Addresses retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/AddressResponse'

    post:
      summary: Add address for user
      operationId: addUserAddress
      tags:
        - Address Management
      security:
        - bearerAuth: []
      parameters:
        - name: userId
          in: path
          required: true
          schema:
            type: string
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/AddressRequest'
      responses:
        '201':
          description: Address created
        '400':
          description: Invalid request

  /{userId}/addresses/{addressId}:
    delete:
      summary: Delete user address
      operationId: deleteUserAddress
      tags:
        - Address Management
      security:
        - bearerAuth: []
      parameters:
        - name: userId
          in: path
          required: true
          schema:
            type: string
        - name: addressId
          in: path
          required: true
          schema:
            type: string
      responses:
        '204':
          description: Address deleted
        '404':
          description: Address not found

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

  schemas:
    UserRegistrationRequest:
      type: object
      required:
        - email
        - password
        - firstName
        - lastName
      properties:
        email:
          type: string
          format: email
        password:
          type: string
          format: password
        firstName:
          type: string
        lastName:
          type: string
        phoneNumber:
          type: string

    UserLoginRequest:
      type: object
      required:
        - email
        - password
      properties:
        email:
          type: string
          format: email
        password:
          type: string
          format: password

    UserResponse:
      type: object
      properties:
        userId:
          type: string
        email:
          type: string
        firstName:
          type: string
        lastName:
          type: string
        phoneNumber:
          type: string
        isActive:
          type: boolean

    JwtResponse:
      type: object
      properties:
        token:
          type: string
        userId:
          type: string
        email:
          type: string

    AddressRequest:
      type: object
      required:
        - addressType
        - streetAddress
        - city
        - state
        - pincode
        - country
      properties:
        addressType:
          type: string
          enum: [HOME, OFFICE, OTHER]
        streetAddress:
          type: string
        landmark:
          type: string
        city:
          type: string
        state:
          type: string
        pincode:
          type: string
        country:
          type: string
        phoneNumber:
          type: string
        isDefault:
          type: boolean

    AddressResponse:
      type: object
      properties:
        addressId:
          type: string
        addressType:
          type: string
        streetAddress:
          type: string
        landmark:
          type: string
        city:
          type: string
        state:
          type: string
        pincode:
          type: string
        country:
          type: string
        phoneNumber:
          type: string
        isDefault:
          type: boolean

    ApiResponse:
      type: object
      properties:
        success:
          type: boolean
        message:
          type: string
        data:
          type: object
```

---

### 2.2.2 Catalog Service API

#### OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: Catalog Service API
  version: 1.0.0
  description: Product catalog and inventory API

servers:
  - url: http://localhost:8080/api/v1
    description: API Gateway Server

paths:
  /products:
    get:
      summary: Get all products
      operationId: getProducts
      tags:
        - Products
      security:
        - bearerAuth: []
      parameters:
        - name: page
          in: query
          schema:
            type: integer
            default: 0
        - name: size
          in: query
          schema:
            type: integer
            default: 20
        - name: categoryId
          in: query
          schema:
            type: string
        - name: search
          in: query
          schema:
            type: string
      responses:
        '200':
          description: Products retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/ProductResponse'

  /products/{productId}:
    get:
      summary: Get product by ID
      operationId: getProductById
      tags:
        - Products
      security:
        - bearerAuth: []
      parameters:
        - name: productId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Product found
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ProductResponse'
        '404':
          description: Product not found

  /categories:
    get:
      summary: Get all categories
      operationId: getCategories
      tags:
        - Categories
      security:
        - bearerAuth: []
      responses:
        '200':
          description: Categories retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/CategoryResponse'

  /categories/{categoryId}:
    get:
      summary: Get category by ID
      operationId: getCategoryById
      tags:
        - Categories
      security:
        - bearerAuth: []
      parameters:
        - name: categoryId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Category found
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CategoryResponse'

  /reviews:
    post:
      summary: Add product review
      operationId: addReview
      tags:
        - Reviews
      security:
        - bearerAuth: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/ReviewRequest'
      responses:
        '201':
          description: Review created

  /reviews/product/{productId}:
    get:
      summary: Get reviews for product
      operationId: getProductReviews
      tags:
        - Reviews
      security:
        - bearerAuth: []
      parameters:
        - name: productId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Reviews retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/ReviewResponse'

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer

  schemas:
    ProductRequest:
      type: object
      required:
        - name
        - description
        - price
        - categoryId
      properties:
        name:
          type: string
        description:
          type: string
        price:
          type: number
          format: double
        categoryId:
          type: string
        stock:
          type: integer
        images:
          type: array
          items:
            type: string
        specifications:
          type: object

    ProductResponse:
      type: object
      properties:
        productId:
          type: string
        name:
          type: string
        description:
          type: string
        price:
          type: number
        categoryId:
          type: string
        stock:
          type: integer
        images:
          type: array
          items:
            type: string
        averageRating:
          type: number

    CategoryRequest:
      type: object
      required:
        - name
      properties:
        name:
          type: string
        description:
          type: string
        parentCategoryId:
          type: string

    CategoryResponse:
      type: object
      properties:
        categoryId:
          type: string
        name:
          type: string
        description:
          type: string
        parentCategoryId:
          type: string

    ReviewRequest:
      type: object
      required:
        - productId
        - rating
      properties:
        productId:
          type: string
        rating:
          type: integer
          minimum: 1
          maximum: 5
        comment:
          type: string

    ReviewResponse:
      type: object
      properties:
        reviewId:
          type: string
        productId:
          type: string
        userId:
          type: string
        rating:
          type: integer
        comment:
          type: string
        createdAt:
          type: string
          format: date-time
```

---

### 2.2.3 Cart Service API

#### OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: Cart Service API
  version: 1.0.0
  description: Shopping cart management API

servers:
  - url: http://localhost:8080/api/v1/cart
    description: API Gateway Server

paths:
  /:
    get:
      summary: Get user's cart
      operationId: getCart
      tags:
        - Cart
      security:
        - bearerAuth: []
      responses:
        '200':
          description: Cart retrieved
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CartResponse'

    delete:
      summary: Clear cart
      operationId: clearCart
      tags:
        - Cart
      security:
        - bearerAuth: []
      responses:
        '204':
          description: Cart cleared

  /items:
    post:
      summary: Add item to cart
      operationId: addToCart
      tags:
        - Cart Items
      security:
        - bearerAuth: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/AddToCartRequest'
      responses:
        '201':
          description: Item added to cart
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CartItemResponse'

  /items/{itemId}:
    put:
      summary: Update cart item quantity
      operationId: updateCartItem
      tags:
        - Cart Items
      security:
        - bearerAuth: []
      parameters:
        - name: itemId
          in: path
          required: true
          schema:
            type: string
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                quantity:
                  type: integer
                  minimum: 1
      responses:
        '200':
          description: Item updated

    delete:
      summary: Remove item from cart
      operationId: removeFromCart
      tags:
        - Cart Items
      security:
        - bearerAuth: []
      parameters:
        - name: itemId
          in: path
          required: true
          schema:
            type: string
      responses:
        '204':
          description: Item removed

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer

  schemas:
    AddToCartRequest:
      type: object
      required:
        - productId
        - quantity
      properties:
        productId:
          type: string
        quantity:
          type: integer
          minimum: 1

    CartItemResponse:
      type: object
      properties:
        itemId:
          type: string
        productId:
          type: string
        productName:
          type: string
        price:
          type: number
        quantity:
          type: integer
        subtotal:
          type: number

    CartResponse:
      type: object
      properties:
        cartId:
          type: string
        userId:
          type: string
        items:
          type: array
          items:
            $ref: '#/components/schemas/CartItemResponse'
        itemCount:
          type: integer
        subtotal:
          type: number
        total:
          type: number
```

---

### 2.2.4 Order Service API

#### OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: Order Service API
  version: 1.0.0
  description: Order processing and management API

servers:
  - url: http://localhost:8080/api/v1/orders
    description: API Gateway Server

paths:
  /:
    post:
      summary: Place new order
      operationId: placeOrder
      tags:
        - Orders
      security:
        - bearerAuth: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/OrderRequest'
      responses:
        '201':
          description: Order placed
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/OrderResponse'

    get:
      summary: Get user's orders
      operationId: getOrders
      tags:
        - Orders
      security:
        - bearerAuth: []
      parameters:
        - name: page
          in: query
          schema:
            type: integer
            default: 0
        - name: size
          in: query
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Orders retrieved
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/OrderResponse'

  /{orderId}:
    get:
      summary: Get order by ID
      operationId: getOrderById
      tags:
        - Orders
      security:
        - bearerAuth: []
      parameters:
        - name: orderId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Order found
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/OrderResponse'
        '404':
          description: Order not found

  /{orderId}/cancel:
    put:
      summary: Cancel order
      operationId: cancelOrder
      tags:
        - Orders
      security:
        - bearerAuth: []
      parameters:
        - name: orderId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Order cancelled

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer

  schemas:
    OrderRequest:
      type: object
      required:
        - addressId
        - paymentMethod
      properties:
        addressId:
          type: string
        paymentMethod:
          type: string
          enum: [CARD, UPI, WALLET]

    OrderResponse:
      type: object
      properties:
        orderId:
          type: string
        orderNumber:
          type: string
        userId:
          type: string
        items:
          type: array
          items:
            $ref: '#/components/schemas/OrderItemResponse'
        shippingAddress:
          type: object
        orderStatus:
          type: string
        paymentStatus:
          type: string
        totalAmount:
          type: number
        createdAt:
          type: string
          format: date-time

    OrderItemResponse:
      type: object
      properties:
        orderItemId:
          type: string
        productId:
          type: string
        productName:
          type: string
        quantity:
          type: integer
        price:
          type: number
        subtotal:
          type: number
```

---

### 2.2.5 Payment Service API

#### OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: Payment Service API
  version: 1.0.0
  description: Payment processing API

servers:
  - url: http://localhost:8080/api/v1/payments
    description: API Gateway Server

paths:
  /:
    post:
      summary: Process payment
      operationId: processPayment
      tags:
        - Payments
      security:
        - bearerAuth: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/PaymentRequest'
      responses:
        '200':
          description: Payment processed
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/PaymentResponse'

  /{paymentId}:
    get:
      summary: Get payment status
      operationId: getPaymentStatus
      tags:
        - Payments
      security:
        - bearerAuth: []
      parameters:
        - name: paymentId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Payment status retrieved
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/PaymentResponse'

  /{paymentId}/refund:
    post:
      summary: Process refund
      operationId: processRefund
      tags:
        - Payments
      security:
        - bearerAuth: []
      parameters:
        - name: paymentId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Refund processed

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer

  schemas:
    PaymentRequest:
      type: object
      required:
        - orderId
        - paymentMethod
        - amount
      properties:
        orderId:
          type: string
        paymentMethod:
          type: string
          enum: [CARD, UPI, WALLET]
        amount:
          type: number
        cardDetails:
          type: object
          properties:
            cardNumber:
              type: string
            expiryMonth:
              type: string
            expiryYear:
              type: string
            cvv:
              type: string
        upiId:
          type: string
        walletId:
          type: string

    PaymentResponse:
      type: object
      properties:
        paymentId:
          type: string
        orderId:
          type: string
        transactionId:
          type: string
        amount:
          type: number
        paymentMethod:
          type: string
        paymentStatus:
          type: string
        gatewayResponse:
          type: object
        createdAt:
          type: string
          format: date-time
```

---

## 2.3 Database Schema Designs

### 2.3.1 User Service Database (flipkart_user)

#### ER Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              users                                           │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ user_id            │ UUID        │ NOT NULL                           │
│    │ email              │ VARCHAR(255)│ NOT NULL, UNIQUE                   │
│    │ password           │ VARCHAR(255)│ NOT NULL                           │
│    │ first_name         │ VARCHAR(100)│ NOT NULL                           │
│    │ last_name          │ VARCHAR(100)│ NOT NULL                           │
│    │ phone_number       │ VARCHAR(20) │                                     │
│    │ is_active          │ BOOLEAN     │ DEFAULT TRUE                       │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
                                      │
                                      │ 1:N
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                             addresses                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ address_id         │ UUID        │ NOT NULL                           │
│FK  │ user_id            │ UUID        │ NOT NULL → users(user_id)         │
│    │ address_type       │ VARCHAR(20) │ NOT NULL (HOME, OFFICE, OTHER)    │
│    │ street_address     │ VARCHAR(500)│ NOT NULL                           │
│    │ landmark           │ VARCHAR(200)│                                     │
│    │ city               │ VARCHAR(100)│ NOT NULL                           │
│    │ state              │ VARCHAR(100)│ NOT NULL                           │
│    │ pincode            │ VARCHAR(10) │ NOT NULL                           │
│    │ country            │ VARCHAR(100)│ NOT NULL                           │
│    │ phone_number       │ VARCHAR(20) │                                     │
│    │ is_default         │ BOOLEAN     │ DEFAULT FALSE                      │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
```

#### Table: users

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| user_id | UUID | PK, NOT NULL | Primary key, auto-generated |
| email | VARCHAR(255) | NOT NULL, UNIQUE | User email address |
| password | VARCHAR(255) | NOT NULL | BCrypt encrypted password |
| first_name | VARCHAR(100) | NOT NULL | First name |
| last_name | VARCHAR(100) | NOT NULL | Last name |
| phone_number | VARCHAR(20) | NULLABLE | Contact number |
| is_active | BOOLEAN | DEFAULT TRUE | Account active status |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_users_email` on `email` (UNIQUE)
- `idx_users_active` on `is_active`

**Normalization:** 3NF (Third Normal Form)

#### Table: addresses

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| address_id | UUID | PK, NOT NULL | Primary key |
| user_id | UUID | FK → users(user_id) | Foreign key to users |
| address_type | VARCHAR(20) | NOT NULL | HOME, OFFICE, OTHER |
| street_address | VARCHAR(500) | NOT NULL | Street address |
| landmark | VARCHAR(200) | NULLABLE | Nearby landmark |
| city | VARCHAR(100) | NOT NULL | City |
| state | VARCHAR(100) | NOT NULL | State |
| pincode | VARCHAR(10) | NOT NULL | Postal code |
| country | VARCHAR(100) | NOT NULL | Country |
| phone_number | VARCHAR(20) | NULLABLE | Contact number |
| is_default | BOOLEAN | DEFAULT FALSE | Default address flag |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_addresses_user_id` on `user_id`
- `idx_addresses_default` on `(user_id, is_default)`

**Foreign Key Constraints:**
- `fk_address_user` FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE

**Relationships:**
- One User has Many Addresses (1:N)

---

### 2.3.2 Catalog Service Database (flipkart_catalog)

#### Proposed ER Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                             categories                                       │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ category_id        │ UUID        │ NOT NULL                           │
│FK  │ parent_category_id │ UUID        │ NULLABLE → categories(category_id)│
│    │ name               │ VARCHAR(100)│ NOT NULL, UNIQUE                   │
│    │ description        │ TEXT        │                                     │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
                                      │
                                      │ 1:N
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              products                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ product_id         │ UUID        │ NOT NULL                           │
│FK  │ category_id        │ UUID        │ NOT NULL → categories(category_id)│
│    │ name               │ VARCHAR(255)│ NOT NULL                           │
│    │ description        │ TEXT        │                                     │
│    │ price              │ DECIMAL(10,2)│ NOT NULL                          │
│    │ stock              │ INTEGER     │ DEFAULT 0                          │
│    │ images             │ JSONB       │                                     │
│    │ specifications     │ JSONB       │                                     │
│    │ is_active          │ BOOLEAN     │ DEFAULT TRUE                       │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
                              │
                              │ 1:N
                              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              reviews                                         │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ review_id          │ UUID        │ NOT NULL                           │
│FK  │ product_id         │ UUID        │ NOT NULL → products(product_id)   │
│FK  │ user_id            │ UUID        │ NOT NULL                           │
│    │ rating             │ INTEGER     │ NOT NULL (1-5)                     │
│    │ comment            │ TEXT        │                                     │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
```

#### Table: categories

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| category_id | UUID | PK, NOT NULL | Primary key |
| parent_category_id | UUID | FK → categories(category_id) | Self-referencing FK |
| name | VARCHAR(100) | NOT NULL, UNIQUE | Category name |
| description | TEXT | NULLABLE | Category description |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_categories_parent` on `parent_category_id`
- `idx_categories_name` on `name` (UNIQUE)

**Relationships:**
- Self-referential (parent-child hierarchy)

#### Table: products

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| product_id | UUID | PK, NOT NULL | Primary key |
| category_id | UUID | FK → categories(category_id) | Foreign key |
| name | VARCHAR(255) | NOT NULL | Product name |
| description | TEXT | NULLABLE | Product description |
| price | DECIMAL(10,2) | NOT NULL | Product price |
| stock | INTEGER | DEFAULT 0 | Available stock |
| images | JSONB | NULLABLE | Array of image URLs |
| specifications | JSONB | NULLABLE | Product specifications |
| is_active | BOOLEAN | DEFAULT TRUE | Active status |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_products_category` on `category_id`
- `idx_products_name` on `name`
- `idx_products_price` on `price`
- `idx_products_active` on `is_active`

**Denormalization:** images and specifications stored as JSONB for flexibility

#### Table: reviews

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| review_id | UUID | PK, NOT NULL | Primary key |
| product_id | UUID | FK → products(product_id) | Foreign key |
| user_id | UUID | NOT NULL | User who wrote review |
| rating | INTEGER | NOT NULL (1-5) | Rating value |
| comment | TEXT | NULLABLE | Review comment |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |

**Indexes:**
- `idx_reviews_product` on `product_id`
- `idx_reviews_user` on `user_id`

---

### 2.3.3 Cart Service Database (flipkart_cart)

#### Proposed ER Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                               carts                                          │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ cart_id            │ UUID        │ NOT NULL                           │
│FK  │ user_id            │ UUID        │ NOT NULL, UNIQUE                   │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
                                      │
                                      │ 1:N
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            cart_items                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ cart_item_id       │ UUID        │ NOT NULL                           │
│FK  │ cart_id            │ UUID        │ NOT NULL → carts(cart_id)         │
│    │ product_id         │ UUID        │ NOT NULL                           │
│    │ quantity           │ INTEGER     │ NOT NULL, DEFAULT 1                │
│    │ price_at_add       │ DECIMAL(10,2)│ NOT NULL                          │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
```

#### Table: carts

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| cart_id | UUID | PK, NOT NULL | Primary key |
| user_id | UUID | FK, UNIQUE | Associated user |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Denormalization:** One cart per user (UNIQUE constraint on user_id)

#### Table: cart_items

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| cart_item_id | UUID | PK, NOT NULL | Primary key |
| cart_id | UUID | FK → carts(cart_id) | Foreign key |
| product_id | UUID | NOT NULL | Product reference |
| quantity | INTEGER | NOT NULL, DEFAULT 1 | Item quantity |
| price_at_add | DECIMAL(10,2) | NOT NULL | Price at time of adding |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_cart_items_cart` on `cart_id`
- `idx_cart_items_product` on `product_id`

**Denormalization:** Store price at time of adding to cart (price_at_add)

---

### 2.3.4 Order Service Database (flipkart_order)

#### Proposed ER Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                               orders                                         │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ order_id           │ UUID        │ NOT NULL                           │
│    │ order_number       │ VARCHAR(50) │ NOT NULL, UNIQUE                   │
│FK  │ user_id            │ UUID        │ NOT NULL                           │
│FK  │ address_id         │ UUID        │ NOT NULL                           │
│    │ order_status       │ VARCHAR(20) │ NOT NULL                           │
│    │ payment_status     │ VARCHAR(20) │ NOT NULL                           │
│    │ payment_method     │ VARCHAR(20) │ NOT NULL                           │
│    │ total_amount       │ DECIMAL(10,2)│ NOT NULL                          │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
                                      │
                                      │ 1:N
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            order_items                                       │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ order_item_id      │ UUID        │ NOT NULL                           │
│FK  │ order_id           │ UUID        │ NOT NULL → orders(order_id)        │
│    │ product_id         │ UUID        │ NOT NULL                           │
│    │ product_name       │ VARCHAR(255)│ NOT NULL                           │
│    │ quantity           │ INTEGER     │ NOT NULL                           │
│    │ price              │ DECIMAL(10,2)│ NOT NULL                          │
│    │ subtotal           │ DECIMAL(10,2)│ NOT NULL                          │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
```

#### Table: orders

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| order_id | UUID | PK, NOT NULL | Primary key |
| order_number | VARCHAR(50) | NOT NULL, UNIQUE | Human-readable order number |
| user_id | UUID | NOT NULL | Customer ID |
| address_id | UUID | NOT NULL | Shipping address reference |
| order_status | VARCHAR(20) | NOT NULL | PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED |
| payment_status | VARCHAR(20) | NOT NULL | PENDING, PAID, FAILED, REFUNDED |
| payment_method | VARCHAR(20) | NOT NULL | CARD, UPI, WALLET |
| total_amount | DECIMAL(10,2) | NOT NULL | Order total |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_orders_user` on `user_id`
- `idx_orders_status` on `order_status`
- `idx_orders_number` on `order_number` (UNIQUE)
- `idx_orders_created` on `created_at`

#### Table: order_items

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| order_item_id | UUID | PK, NOT NULL | Primary key |
| order_id | UUID | FK → orders(order_id) | Foreign key |
| product_id | UUID | NOT NULL | Product reference |
| product_name | VARCHAR(255) | NOT NULL | Product name (denormalized) |
| quantity | INTEGER | NOT NULL | Quantity ordered |
| price | DECIMAL(10,2) | NOT NULL | Price at time of order |
| subtotal | DECIMAL(10,2) | NOT NULL | Line item total |

**Denormalization:** Store product name at time of order

---

### 2.3.5 Payment Service Database (flipkart_payment)

#### Proposed ER Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                             payments                                         │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ payment_id         │ UUID        │ NOT NULL                           │
│FK  │ order_id          │ UUID        │ NOT NULL                           │
│    │ transaction_id    │ VARCHAR(100)│ NOT NULL, UNIQUE                   │
│    │ amount            │ DECIMAL(10,2)│ NOT NULL                          │
│    │ payment_method   │ VARCHAR(20) │ NOT NULL                           │
│    │ payment_status   │ VARCHAR(20) │ NOT NULL                           │
│    │ gateway_response │ JSONB       │                                     │
│    │ created_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
│    │ updated_at         │ TIMESTAMP   │ DEFAULT CURRENT_TIMESTAMP          │
└────┴────────────────────┴─────────────┴─────────────────────────────────────┘
```

#### Table: payments

| Field Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| payment_id | UUID | PK, NOT NULL | Primary key |
| order_id | UUID | NOT NULL | Reference to order |
| transaction_id | VARCHAR(100) | NOT NULL, UNIQUE | Gateway transaction ID |
| amount | DECIMAL(10,2) | NOT NULL | Payment amount |
| payment_method | VARCHAR(20) | NOT NULL | CARD, UPI, WALLET |
| payment_status | VARCHAR(20) | NOT NULL | PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED |
| gateway_response | JSONB | NULLABLE | Gateway response data |
| created_at | TIMESTAMP | DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | DEFAULT NOW() | Last update timestamp |

**Indexes:**
- `idx_payments_order` on `order_id` (UNIQUE)
- `idx_payments_transaction` on `transaction_id` (UNIQUE)
- `idx_payments_status` on `payment_status`

---

## 2.4 Integration Points

### 2.4.1 REST API Integrations

| From Service | To Service | Endpoint | Purpose |
|--------------|------------|----------|---------|
| API Gateway | User Service | lb://user-service | Authentication |
| API Gateway | Catalog Service | lb://catalog-service | Products, Categories |
| API Gateway | Cart Service | lb://cart-service | Cart Operations |
| API Gateway | Order Service | lb://order-service | Order Management |
| API Gateway | Payment Service | lb://payment-service | Payment Processing |
| Cart Service | Catalog Service | lb://catalog-service | Product Verification |
| Order Service | User Service | lb://user-service | Get Shipping Address |
| Order Service | Cart Service | lb://cart-service | Get Cart Items |
| Order Service | Catalog Service | lb://catalog-service | Update Inventory |
| Payment Service | Order Service | lb://order-service | Update Payment Status |

### 2.4.2 Feign Client Configuration

```java
@FeignClient(name = "catalog-service")
public interface ProductClient {
    
    @GetMapping("/products/{productId}")
    ProductResponse getProduct(@PathVariable("productId") String productId);
    
    @GetMapping("/products/verify")
    List<ProductResponse> verifyProducts(@RequestParam("productIds") List<String> productIds);
}
```

### 2.4.3 Circuit Breaker Configuration

```yaml
resilience4j:
  circuitbreaker:
    config:
      default:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
        eventConsumerBufferSize: 10
  retry:
    config:
      default:
        maxAttempts: 3
        waitDuration: 500ms
        enableExponentialBackoff: true
        exponentialBackoffMultiplier: 2
```

### 2.4.4 Kafka Topics

| Topic Name | Producer | Consumer | Purpose |
|------------|----------|----------|---------|
| order.created | Order Service | Inventory Service, Notification Service | Order creation event |
| order.paid | Payment Service | Notification Service | Payment success event |
| inventory.updated | Order Service | Catalog Service | Stock update event |
| payment.refunded | Payment Service | Notification Service | Refund event |

---

# Security Architecture

## Authentication

### JWT Token Structure

```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user-id",
    "email": "user@example.com",
    "role": "USER",
    "iat": 1234567890,
    "exp": 1234571490
  },
  "signature": "base64-encoded-signature"
}
```

### Token Configuration

| Parameter | Value | Description |
|-----------|-------|-------------|
| Algorithm | HS256 | HMAC-SHA256 |
| Token Validity | 24 hours (86400000ms) | Access token |
| Refresh Token Validity | 7 days (604800000ms) | Refresh token |
| Secret Key | 256-bit minimum | Signing key |

## Authorization

### Role-Based Access Control (RBAC)

| Role | Permissions |
|------|-------------|
| USER | Read products, Manage cart, Place orders |
| ADMIN | Full access to all services |
| SYSTEM | Internal service-to-service communication |

---

# Scalability and Performance

## Caching Strategy

| Cache Layer | Technology | TTL | Purpose |
|-------------|------------|-----|---------|
| Application Cache | Redis | 1 hour | Product catalog |
| Session Cache | Redis | 24 hours | User sessions |
| API Response Cache | Redis | 5 minutes | Frequently accessed data |

## Database Optimization

| Strategy | Implementation |
|----------|---------------|
| Connection Pooling | HikariCP (default in Spring Boot) |
| Query Optimization | Indexes on frequently queried columns |
| Read Replicas | PostgreSQL streaming replication |
| Sharding | Application-level horizontal partitioning |

## Horizontal Scaling

```
                    ┌─────────────┐
                    │ Load Balancer│
                    └──────┬──────┘
                           │
     ┌─────────┬───────────┼───────────┬─────────┐
     │         │           │           │         │
     ▼         ▼           ▼           ▼         ▼
┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐
│Service │ │Service │ │Service │ │Service │ │Service │
│Instance│ │Instance│ │Instance│ │Instance│ │Instance│
│   1   │ │   2   │ │   3   │ │   4   │ │   N   │
└────────┘ └────────┘ └────────┘ └────────┘ └────────┘
```

---

# Deployment Architecture

## Docker Configuration

### Dockerfile Template

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Environment Configuration

| Environment | Database | Redis | Kafka | Features |
|-------------|----------|-------|-------|----------|
| Development | localhost | localhost | localhost | Debug logging, H2 fallback |
| Staging | staging-db | staging-redis | staging-kafka | Full config |
| Production | prod-db-cluster | prod-redis-cluster | prod-kafka-cluster | Optimized, Monitoring |

## CI/CD Pipeline

```
┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│  Code   │───▶│  Build  │───▶│  Test   │───▶│ Deploy  │───▶│ Monitor │
│ Commit  │    │ Maven   │    │ JUnit   │    │ Docker  │    │Prometheus│
└─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
```

---

# Appendix

## API Endpoints Quick Reference

| Service | Endpoint | Method | Auth |
|---------|----------|--------|------|
| User | /api/v1/users/register | POST | No |
| User | /api/v1/users/login | POST | No |
| User | /api/v1/users/{userId} | GET | Yes |
| User | /api/v1/users/{userId}/addresses | GET/POST | Yes |
| Catalog | /api/v1/products | GET | Yes |
| Catalog | /api/v1/products/{productId} | GET | Yes |
| Catalog | /api/v1/categories | GET | Yes |
| Catalog | /api/v1/reviews | POST | Yes |
| Cart | /api/v1/cart | GET | Yes |
| Cart | /api/v1/cart/items | POST | Yes |
| Order | /api/v1/orders | POST | Yes |
| Order | /api/v1/orders/{orderId} | GET | Yes |
| Payment | /api/v1/payments | POST | Yes |

---

*End of Technical Design Document*
