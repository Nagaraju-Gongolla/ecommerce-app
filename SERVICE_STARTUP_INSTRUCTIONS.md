# BuyNest E-Commerce Microservices - Service Startup Instructions

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Service Dependency Chain](#service-dependency-chain)
3. [Startup Sequence](#startup-sequence)
4. [Prerequisites](#prerequisites)
5. [Command Line Instructions](#command-line-instructions)
6. [IDE Setup Instructions](#ide-setup-instructions)
7. [Running Services in Parallel vs Sequential](#running-services-in-parallel-vs-sequential)
8. [Health Check Endpoints](#health-check-endpoints)
9. [Troubleshooting](#troubleshooting)

---

## Architecture Overview

This is a Spring Boot 3.2.0 microservices application using Spring Cloud 2023.0.0, Java 17, and Maven.

### Service Ports
| Service | Port | Description |
|---------|------|-------------|
| Service Registry (Eureka) | 8761 | Service discovery and registration |
| Config Server | 8888 | Centralized configuration management |
| API Gateway | 8080 | Main entry point for all API requests |
| User Service | 8081 | User authentication and management |
| Catalog Service | 8082 | Product catalog, categories, reviews |
| Cart Service | 8083 | Shopping cart management |
| Order Service | 8084 | Order processing and management |
| Payment Service | 8085 | Payment processing |

### Infrastructure Services
| Service | Port | Description |
|---------|------|-------------|
| PostgreSQL | 5432 | Primary database for all services |
| Redis | 6379 | Cache for catalog-service |
| Zookeeper | 2181 | Kafka dependency |
| Kafka | 9092 | Message broker |

---

## Service Dependency Chain

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           INFRASTRUCTURE LAYER                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │  PostgreSQL  │  │    Redis     │  │  Zookeeper   │  │    Kafka     │    │
│  │    :5432     │  │    :6379     │  │    :2181     │  │    :9092     │    │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘    │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         PLATFORM SERVICES LAYER                             │
│  ┌──────────────────────────────────────────────────────────────────┐      │
│  │                    SERVICE REGISTRY (Eureka)                      │      │
│  │                          Port: 8761                              │      │
│  │            All other services register with Eureka               │      │
│  └──────────────────────────────────────────────────────────────────┘      │
│                                    │                                        │
│                                    ▼                                        │
│  ┌──────────────────────────────────────────────────────────────────┐      │
│  │                       CONFIG SERVER                                │      │
│  │                          Port: 8888                               │      │
│  │              (Optional - centralized config management)         │      │
│  └──────────────────────────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         BUSINESS SERVICES LAYER                             │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐  ┌────────────┐            │
│  │User Service│  │Catalog Svc │  │Cart Service│  │Order Svc   │            │
│  │   :8081    │  │   :8082    │  │   :8083    │  │   :8084    │            │
│  └────────────┘  └────────────┘  └────────────┘  └────────────┘            │
│         │               │               │               │                  │
│         └───────────────┴───────────────┴───────────────┘                  │
│                                    │                                        │
│                                    ▼                                        │
│  ┌──────────────────────────────────────────────────────────────────┐      │
│  │                      PAYMENT SERVICE                             │      │
│  │                          Port: 8085                               │      │
│  └──────────────────────────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            API GATEWAY LAYER                                │
│  ┌──────────────────────────────────────────────────────────────────┐      │
│  │                      API GATEWAY                                  │      │
│  │                          Port: 8080                               │      │
│  │            (Routes requests to business services)               │      │
│  └──────────────────────────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Startup Sequence

### Tier 1: Infrastructure Services (Start First - Can Run in Parallel)
1. **PostgreSQL** - Database (port 5432)
2. **Redis** - Cache (port 6379)
3. **Zookeeper** - Kafka dependency (port 2181)
4. **Kafka** - Message broker (port 9092)

### Tier 2: Platform Services (Must Start Before Business Services)
1. **Service Registry (Eureka)** - Port 8761 ⭐ CRITICAL
   - All other services depend on registering with Eureka
   - Must be running before any business service starts

2. **Config Server** - Port 8888 (Optional)
   - Can start after Eureka
   - Provides centralized configuration

### Tier 3: Business Services (Can Start in Parallel After Eureka)
All these services can start simultaneously after Eureka is available:
- **User Service** - Port 8081
- **Catalog Service** - Port 8082 (depends on Redis)
- **Cart Service** - Port 8083
- **Order Service** - Port 8084
- **Payment Service** - Port 8085

### Tier 4: API Gateway (Start Last)
- **API Gateway** - Port 8080
  - Must start after all business services are registered with Eureka
  - Routes requests to the appropriate services

---

## Prerequisites

### Software Requirements
- Java 17 or higher
- Maven 3.8+
- Docker and Docker Compose (for infrastructure)
- PostgreSQL 15 (or use Docker)
- Redis 7 (or use Docker)

### Build All Services
```bash
# From the project root directory
cd d:/WorkSpace/gitRepos/ecommerce-app
mvn clean install -DskipTests
```

---

## Command Line Instructions

### Step 1: Start Infrastructure Services (Docker Compose)

```bash
# Navigate to project root
cd d:/WorkSpace/gitRepos/ecommerce-app

# Start all infrastructure services (PostgreSQL, Redis, Zookeeper, Kafka)
docker-compose up -d

# Verify containers are running
docker-compose ps
```

### Step 2: Build the Project

```bash
# From project root
cd d:/WorkSpace/gitRepos/ecommerce-app
mvn clean install -DskipTests
```

### Step 3: Start Services in Correct Order

#### 3.1 Start Service Registry (Eureka)
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/service-registry
java -jar target/service-registry-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/service-registry
mvn spring-boot:run
```
**URL:** http://localhost:8761

#### 3.2 Start Config Server (Optional)
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/config-server
java -jar target/config-server-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/config-server
mvn spring-boot:run
```
**URL:** http://localhost:8888

#### 3.3 Start Business Services (Can Run in Parallel)

**User Service:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/user-service
java -jar target/user-service-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/user-service
mvn spring-boot:run
```
**Port:** 8081 | **API Docs:** http://localhost:8081/api-docs

**Catalog Service:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/catalog-service
java -jar target/catalog-service-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/catalog-service
mvn spring-boot:run
```
**Port:** 8082 | **API Docs:** http://localhost:8082/api-docs

**Cart Service:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/cart-service
java -jar target/cart-service-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/cart-service
mvn spring-boot:run
```
**Port:** 8083 | **API Docs:** http://localhost:8083/api-docs

**Order Service:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/order-service
java -jar target/order-service-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/order-service
mvn spring-boot:run
```
**Port:** 8084 | **API Docs:** http://localhost:8084/api-docs

**Payment Service:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/payment-service
java -jar target/payment-service-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/payment-service
mvn spring-boot:run
```
**Port:** 8085 | **API Docs:** http://localhost:8085/api-docs

#### 3.4 Start API Gateway (Last)
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/api-gateway
java -jar target/api-gateway-1.0.0-SNAPSHOT.jar
```
**Or using Maven:**
```bash
cd d:/WorkSpace/gitRepos/ecommerce-app/api-gateway
mvn spring-boot:run
```
**Port:** 8080

### Alternative: Run All Services Using Maven Commands

You can also run services using Maven in separate terminals:

```bash
# Terminal 1 - Service Registry
cd d:/WorkSpace/gitRepos/ecommerce-app/service-registry && mvn spring-boot:run

# Terminal 2 - Config Server (optional)
cd d:/WorkSpace/gitRepos/ecommerce-app/config-server && mvn spring-boot:run

# Terminal 3 - User Service
cd d:/WorkSpace/gitRepos/ecommerce-app/user-service && mvn spring-boot:run

# Terminal 4 - Catalog Service
cd d:/WorkSpace/gitRepos/ecommerce-app/catalog-service && mvn spring-boot:run

# Terminal 5 - Cart Service
cd d:/WorkSpace/gitRepos/ecommerce-app/cart-service && mvn spring-boot:run

# Terminal 6 - Order Service
cd d:/WorkSpace/gitRepos/ecommerce-app/order-service && mvn spring-boot:run

# Terminal 7 - Payment Service
cd d:/WorkSpace/gitRepos/ecommerce-app/payment-service && mvn spring-boot:run

# Terminal 8 - API Gateway
cd d:/WorkSpace/gitRepos/ecommerce-app/api-gateway && mvn spring-boot:run
```

### Custom Ports via Command Line

If you need to run multiple instances or override ports:

```bash
# Override server port
java -jar target/service-name.jar --server.port=9000

# Using Maven
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9000
```

---

## IDE Setup Instructions

### Visual Studio Code

#### Prerequisites
1. Install VS Code from https://code.visualstudio.com/
2. Install extensions:
   - **Extension Pack for Java** (Microsoft)
   - **Spring Boot Extension Pack** (VMware)
   - **Maven for Java** (Microsoft)

#### Project Setup

1. **Open the Project:**
   - File → Open Folder → Select `d:/WorkSpace/gitRepos/ecommerce-app`
   - VS Code will detect the Maven multi-module project

2. **Build the Project:**
   - Open Command Palette (Ctrl+Shift+P)
   - Type "Maven: Build" and select it
   - Or use terminal: `mvn clean install -DskipTests`

#### Running Services

**Option 1: Using Spring Boot Dashboard (Recommended)**

1. Install "Spring Boot Extension Pack" if not already installed
2. Look for "Spring Boot Dashboard" in the left sidebar
3. Expand the project nodes to see all services
4. Right-click on a service and select "Start" or "Debug"

**Option 2: Using Run/Debug Configurations**

1. Click "Run and Debug" in the left sidebar (or press Ctrl+Shift+D)
2. Click "create a launch.json file" link
3. Select "Java" as the environment
4. Modify the generated launch.json:

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Service Registry",
            "request": "launch",
            "mainClass": "ServiceRegistryApplication",
            "projectName": "service-registry",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "Config Server",
            "request": "launch",
            "mainClass": "ConfigServerApplication",
            "projectName": "config-server",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "User Service",
            "request": "launch",
            "mainClass": "UserServiceApplication",
            "projectName": "user-service",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "Catalog Service",
            "request": "launch",
            "mainClass": "com.buynest.catalog.CatalogServiceApplication",
            "projectName": "catalog-service",
            "args": "",
            "env": {
                "SPRING_DATA_REDIS_HOST": "localhost",
                "SPRING_DATA_REDIS_PORT": "6379"
            },
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "Cart Service",
            "request": "launch",
            "mainClass": "com.buynest.cart.CartServiceApplication",
            "projectName": "cart-service",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "Order Service",
            "request": "launch",
            "mainClass": "OrderServiceApplication",
            "projectName": "order-service",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "Payment Service",
            "request": "launch",
            "mainClass": "PaymentServiceApplication",
            "projectName": "payment-service",
            "args": "",
            "console": "integratedTerminal"
        },
        {
            "type": "java",
            "name": "API Gateway",
            "request": "launch",
            "mainClass": "ApiGatewayApplication",
            "projectName": "api-gateway",
            "args": "",
            "console": "integratedTerminal"
        }
    ]
}
```

5. Save the file as `.vscode/launch.json`

6. **Start Debugging:**
   - Select a service from the dropdown in the Run and Debug panel
   - Press F5 to start debugging
   - Or click the green play button next to each configuration

#### Environment Variables Setup

Create a `.env` file in the project root for environment-specific settings:

```env
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/buynest_user
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# Redis Configuration
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379

# Eureka Configuration
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka/

# JWT Configuration
JWT_SECRET=buynest-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long
```

#### Debugging Tips

1. **Add Breakpoints:** Click in the left margin of any line in Java files
2. **View Variables:** Use the Debug Console (View → Debug Console)
3. **Step Through Code:** Use F10 (step over), F11 (step into), Shift+F11 (step out)
4. **Hot Reload:** Install Spring Boot LiveReload extension for automatic restarts

---

### IntelliJ IDEA

#### Prerequisites
1. Install IntelliJ IDEA Ultimate or Community from https://www.jetbrains.com/idea/
2. Ensure Java 17 is configured in Project Structure (File → Project Structure → SDKs)

#### Project Setup

1. **Import the Project:**
   - File → Open → Select `d:/WorkSpace/gitRepos/ecommerce-app`
   - Select "Open as Project"
   - IntelliJ will detect the Maven project automatically

2. **Build the Project:**
   - View → Tool Windows → Maven
   - Click "Reimport All Maven Projects"
   - Run: `mvn clean install -DskipTests`

#### Running Services

**Option 1: Using Run Configurations (Recommended)**

1. **Create Run Configurations for each service:**

   a. **Service Registry:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Service Registry"
      - Use classpath of module: "service-registry"
      - Main class: "ServiceRegistryApplication"
      - VM Options: (leave empty or add `-Xmx512m`)
      - Environment variables: (add if needed)

   b. **Config Server:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Config Server"
      - Use classpath of module: "config-server"
      - Main class: "ConfigServerApplication"

   c. **User Service:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "User Service"
      - Use classpath of module: "user-service"
      - Main class: "UserServiceApplication"

   d. **Catalog Service:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Catalog Service"
      - Use classpath of module: "catalog-service"
      - Main class: "com.buynest.catalog.CatalogServiceApplication"

   e. **Cart Service:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Cart Service"
      - Use classpath of module: "cart-service"
      - Main class: "com.buynest.cart.CartServiceApplication"

   f. **Order Service:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Order Service"
      - Use classpath of module: "order-service"
      - Main class: "OrderServiceApplication"

   g. **Payment Service:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "Payment Service"
      - Use classpath of module: "payment-service"
      - Main class: "PaymentServiceApplication"

   h. **API Gateway:**
      - Run → Edit Configurations...
      - Click "+" → Spring Boot
      - Name: "API Gateway"
      - Use classpath of module: "api-gateway"
      - Main class: "ApiGatewayApplication"

2. **Run a Service:**
   - Select the configuration from the dropdown in the top-right
   - Click the green play button or press Shift+F10

3. **Debug a Service:**
   - Select the configuration
   - Click the green bug button or press Shift+F9
   - Add breakpoints by clicking in the left margin

**Option 2: Using Spring Boot Run Dashboard**

1. If you have Spring Boot Assistant plugin, you'll see a Spring Boot dashboard
2. Right-click on services and select Run or Debug

#### Environment Configuration

**Using Application Configurations:**

1. Create environment-specific properties files:
   - `src/main/resources/application-dev.yml`
   - `src/main/resources/application-prod.yml`

2. Or pass environment variables in Run Configuration:
   - VM Options: `-Dspring.profiles.active=dev`
   - Environment Variables: `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/...`

**Using Spring Profiles:**

In Run Configuration VM Options:
```
-Dspring.profiles.active=dev
```

**Database and Service Configuration:**

Add to VM Options or Environment Variables:
```
# Database
-Dspring.datasource.url=jdbc:postgresql://localhost:5432/buynest_user
-Dspring.datasource.username=postgres
-Dspring.datasource.password=postgres

# Eureka
-Deureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# Redis
-Dspring.data.redis.host=localhost
-Dspring.data.redis.port=6379
```

#### Debugging Tips

1. **Conditional Breakpoints:** Right-click on a breakpoint → Condition → Enter condition
2. **Watch Variables:** Right-click on variable → Add to Watch
3. **Evaluate Expression:** Alt+F8 while debugging
4. **Hot Swap:** Enable "Allow auto-make to start" in Settings → Build, Execution, Deployment → Compiler

---

## Running Services in Parallel vs Sequential

### Can Run in Parallel (Independent Services)

| Group | Services | Reason |
|-------|----------|--------|
| Infrastructure | PostgreSQL, Redis, Zookeeper, Kafka | No dependencies between them |
| Business Services | User, Catalog, Cart, Order, Payment | All register independently with Eureka |

### Must Run Sequentially

| Order | Service | Reason |
|-------|---------|--------|
| 1 | Service Registry (Eureka) | All other services depend on it for service discovery |
| 2 | Config Server (optional) | Provides configuration to other services |
| 3 | Business Services | Need Eureka to be available to register |
| 4 | API Gateway | Routes to business services that must be registered |

### Recommended Startup Script (Windows .bat)

Create `start-services.bat`:

```batch
@echo off
echo Starting BuyNest E-Commerce Microservices...
echo.

echo [1/6] Starting Infrastructure Services...
docker-compose up -d
timeout /t 10 /nobreak

echo [2/6] Starting Service Registry (Eureka)...
start "Service Registry" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\service-registry && mvn spring-boot:run"
timeout /t 30 /nobreak

echo [3/6] Starting Business Services...
start "User Service" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\user-service && mvn spring-boot:run"
start "Catalog Service" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\catalog-service && mvn spring-boot:run"
start "Cart Service" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\cart-service && mvn spring-boot:run"
start "Order Service" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\order-service && mvn spring-boot:run"
start "Payment Service" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\payment-service && mvn spring-boot:run"
timeout /t 20 /nobreak

echo [4/6] Starting API Gateway...
start "API Gateway" cmd /k "cd /d d:\WorkSpace\gitRepos\ecommerce-app\api-gateway && mvn spring-boot:run"

echo.
echo All services started!
echo.
echo Service URLs:
echo - Service Registry: http://localhost:8761
echo - API Gateway:      http://localhost:8080
echo - User Service:     http://localhost:8081
echo - Catalog Service:  http://localhost:8082
echo - Cart Service:     http://localhost:8083
echo - Order Service:   http://localhost:8084
echo - Payment Service:  http://localhost:8085
echo.
pause
```

### Recommended Startup Script (Linux/Mac .sh)

Create `start-services.sh`:

```bash
#!/bin/bash

echo "Starting BuyNest E-Commerce Microservices..."
echo ""

echo "[1/6] Starting Infrastructure Services..."
docker-compose up -d
sleep 10

echo "[2/6] Starting Service Registry (Eureka)..."
cd service-registry
mvn spring-boot:run &
cd ..
sleep 30

echo "[3/6] Starting Business Services..."
cd user-service && mvn spring-boot:run &
cd ../catalog-service && mvn spring-boot:run &
cd ../cart-service && mvn spring-boot:run &
cd ../order-service && mvn spring-boot:run &
cd ../payment-service && mvn spring-boot:run &
cd ..
sleep 20

echo "[4/6] Starting API Gateway..."
cd api-gateway && mvn spring-boot:run &

echo ""
echo "All services started!"
echo ""
echo "Service URLs:"
echo "- Service Registry: http://localhost:8761"
echo "- API Gateway:      http://localhost:8080"
echo "- User Service:     http://localhost:8081"
echo "- Catalog Service:  http://localhost:8082"
echo "- Cart Service:     http://localhost:8083"
echo "- Order Service:    http://localhost:8084"
echo "- Payment Service:  http://localhost:8085"
```

---

## Health Check Endpoints

All services expose health endpoints via Spring Actuator:

| Service | Health URL | Additional Endpoints |
|---------|------------|---------------------|
| Service Registry | http://localhost:8761/actuator/health | info |
| Config Server | http://localhost:8888/actuator/health | info |
| API Gateway | http://localhost:8080/actuator/health | metrics, gateway |
| User Service | http://localhost:8081/actuator/health | info, metrics |
| Catalog Service | http://localhost:8082/actuator/health | info, metrics |
| Cart Service | http://localhost:8083/actuator/health | info, metrics |
| Order Service | http://localhost:8084/actuator/health | info, metrics |
| Payment Service | http://localhost:8085/actuator/health | info, metrics |

---

## Troubleshooting

### Common Issues

#### 1. Eureka Registration Failures
**Problem:** Services fail to register with Eureka
**Solution:**
- Ensure Service Registry is running first (port 8761)
- Check that `eureka.client.service-url.defaultZone` points to correct Eureka URL
- Wait 30-60 seconds for registration to complete

#### 2. Database Connection Errors
**Problem:** Cannot connect to PostgreSQL
**Solution:**
- Ensure PostgreSQL container is running: `docker-compose ps`
- Check database credentials in application.yml
- Verify database exists: `buynest_user`, `buynest_catalog`, `buynest_cart`, `buynest_order`, `buynest_payment`

#### 3. Redis Connection Errors (Catalog Service)
**Problem:** Cannot connect to Redis
**Solution:**
- Ensure Redis container is running: `docker-compose ps`
- Check Redis host/port configuration
- Default: localhost:6379

#### 4. Port Already in Use
**Problem:** Port already in use error
**Solution:**
- Find process using port: `netstat -ano | findstr <port>`
- Kill the process or run service on different port

#### 5. Maven Build Failures
**Problem:** Build fails with dependency errors
**Solution:**
- Run `mvn clean install` from project root
- Ensure all modules compile: `mvn compile`
- Check Maven is using Java 17: `mvn -version`

#### 6. Kafka/Zookeeper Issues
**Problem:** Kafka fails to start
**Solution:**
- Ensure Zookeeper is running first
- Check Kafka logs: `docker-compose logs kafka`
- Verify Zookeeper connection: port 2181

### Quick Fix Commands

```bash
# Check if ports are in use
netstat -ano | findstr "5432 6379 2181 9092 8761 8888 8080 8081 8082 8083 8084 8085"

# Stop all Docker containers
docker-compose down

# Restart infrastructure
docker-compose restart

# Clear Maven cache
mvn dependency:purge-local-repository

# Run with verbose logging
mvn spring-boot:run -Dspring-boot.run.arguments=--logging.level.root=DEBUG
```

---

## API Gateway Routes

The API Gateway routes requests as follows:

| Path | Service | Internal Route |
|------|---------|----------------|
| /api/v1/users/** | user-service | /users/** |
| /api/v1/products/** | catalog-service | /products/** |
| /api/v1/categories/** | catalog-service | /categories/** |
| /api/v1/reviews/** | catalog-service | /reviews/** |
| /api/v1/cart/** | cart-service | /cart/** |
| /api/v1/orders/** | order-service | /orders/** |
| /api/v1/payments/** | payment-service | /payments/** |

---

## Additional Resources

- **Eureka Dashboard:** http://localhost:8761
- **API Gateway:** http://localhost:8080
- **User Service API Docs:** http://localhost:8081/swagger-ui.html
- **Catalog Service API Docs:** http://localhost:8082/swagger-ui.html
- **Cart Service API Docs:** http://localhost:8083/swagger-ui.html
- **Order Service API Docs:** http://localhost:8084/swagger-ui.html
- **Payment Service API Docs:** http://localhost:8085/swagger-ui.html

---

*Last Updated: 2026-03-19*
