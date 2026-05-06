# User-Service API Testing Guide (Postman)

This guide provides step-by-step instructions for testing the user-service API endpoints using Postman.

## Prerequisites

1. **Postman** - Download and install from https://www.postman.com/
2. **User Service Running** - Ensure the user-service is running on port 8081
3. **Service Registry (Optional)** - Eureka running on port 8761 for service discovery

---

## Environment Setup

### 1. Create a New Environment in Postman

1. Open Postman
2. Click **Environments** → **+ New Environment**
3. Name it `BuyNest Local`
4. Add the following variables:

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| `baseUrl` | http://localhost:8081 | http://localhost:8081 |
| `jwtToken` | | |

5. Click **Save**

---

## API Endpoints Overview

### Base URL
```
{{baseUrl}}
```

### Available Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/users/register` | Register a new user | No |
| POST | `/api/v1/users/login` | User login | No |
| GET | `/api/v1/users/{userId}` | Get user by ID | No |
| GET | `/api/v1/users/email/{email}` | Get user by email | No |
| GET | `/api/v1/users/{userId}/addresses` | Get all user addresses | No |
| POST | `/api/v1/users/{userId}/addresses` | Add address to user | No |
| DELETE | `/api/v1/users/{userId}/addresses/{addressId}` | Delete address | No |
| GET | `/actuator/health` | Health check | No |
| GET | `/api-docs` | OpenAPI documentation | No |

---

## Testing Endpoints

### 1. Register a New User

**Request:**
- **Method:** POST
- **URL:** `{{baseUrl}}/api/v1/users/register`
- **Headers:** 
  - `Content-Type: application/json`
- **Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890"
}
```

**Expected Response (201 Created):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": "uuid-string",
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "active": true,
    "createdAt": "2026-03-23T12:00:00",
    "updatedAt": "2026-03-23T12:00:00"
  },
  "timestamp": "2026-03-23T12:00:00",
  "status": "201 CREATED"
}
```

**Test Cases:**
| Test | Input | Expected Result |
|------|-------|-----------------|
| Valid registration | New email | Success (201) |
| Duplicate email | Existing email | Error (400) |
| Missing required fields | No email/password | Error (400) |

---

### 2. User Login

**Request:**
- **Method:** POST
- **URL:** `{{baseUrl}}/api/v1/users/login`
- **Headers:**
  - `Content-Type: application/json`
- **Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "userId": "uuid-string",
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "expiresIn": 3600
  },
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

**Test Cases:**
| Test | Input | Expected Result |
|------|-------|-----------------|
| Valid login | Correct credentials | Success with token (200) |
| Invalid password | Wrong password | Error (400) |
| Non-existent user | Unknown email | Error (400) |

**Save the Token:**
After successful login, copy the `token` value and save it to the `jwtToken` environment variable for subsequent requests.

---

### 3. Get User by ID

**Request:**
- **Method:** GET
- **URL:** `{{baseUrl}}/api/v1/users/{userId}`
- **Path Parameters:**
  - `userId` - The user ID (e.g., from registration response)

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "userId": "uuid-string",
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "active": true,
    "createdAt": "2026-03-23T12:00:00",
    "updatedAt": "2026-03-23T12:00:00"
  },
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

**Test Cases:**
| Test | Input | Expected Result |
|------|-------|-----------------|
| Valid userId | Existing user ID | Success (200) |
| Invalid userId | Non-existent ID | Error (404) |

---

### 4. Get User by Email

**Request:**
- **Method:** GET
- **URL:** `{{baseUrl}}/api/v1/users/email/{email}`
- **Path Parameters:**
  - `email` - The user's email address

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "userId": "uuid-string",
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "active": true,
    "createdAt": "2026-03-23T12:00:00",
    "updatedAt": "2026-03-23T12:00:00"
  },
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

---

### 5. Add Address to User

**Request:**
- **Method:** POST
- **URL:** `{{baseUrl}}/api/v1/users/{userId}/addresses`
- **Headers:**
  - `Content-Type: application/json`
- **Path Parameters:**
  - `userId` - The user ID
- **Body:**
```json
{
  "addressLine1": "123 Main Street",
  "addressLine2": "Apt 4B",
  "city": "New York",
  "state": "NY",
  "postalCode": "10001",
  "country": "USA",
  "addressType": "SHIPPING",
  "default": true,
  "phoneNumber": "+1234567890"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Address added successfully",
  "data": {
    "addressId": "uuid-string",
    "userId": "uuid-string",
    "addressLine1": "123 Main Street",
    "addressLine2": "Apt 4B",
    "city": "New York",
    "state": "NY",
    "postalCode": "10001",
    "country": "USA",
    "addressType": "SHIPPING",
    "default": true
  },
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

---

### 6. Get All User Addresses

**Request:**
- **Method:** GET
- **URL:** `{{baseUrl}}/api/v1/users/{userId}/addresses`
- **Path Parameters:**
  - `userId` - The user ID

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Addresses retrieved successfully",
  "data": [
    {
      "addressId": "uuid-string",
      "userId": "uuid-string",
      "addressLine1": "123 Main Street",
      "addressLine2": "Apt 4B",
      "city": "New York",
      "state": "NY",
      "postalCode": "10001",
      "country": "USA",
      "addressType": "SHIPPING",
      "default": true
    }
  ],
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

---

### 7. Delete Address

**Request:**
- **Method:** DELETE
- **URL:** `{{baseUrl}}/api/v1/users/{userId}/addresses/{addressId}`
- **Path Parameters:**
  - `userId` - The user ID
  - `addressId` - The address ID to delete

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Address deleted successfully",
  "data": null,
  "timestamp": "2026-03-23T12:00:00",
  "status": "200 OK"
}
```

---

## Actuator Health Endpoints

### Health Check

**Request:**
- **Method:** GET
- **URL:** `{{baseUrl}}/actuator/health`

**Expected Response (200 OK):**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP"
    },
    "eureka": {
      "status": "UP",
      "details": {
        "applications": {
          "USER-SERVICE": "UP"
        }
      }
    }
  }
}
```

---

## Postman Collection

### Import Collection (Manual)

Create a new collection named `BuyNest User Service` and add the following requests:

1. **Register User**
2. **Login**
3. **Get User By ID**
4. **Get User By Email**
5. **Add Address**
6. **Get Addresses**
7. **Delete Address**
8. **Health Check**

### Example Collection JSON

```json
{
  "info": {
    "name": "BuyNest User Service",
    "description": "API endpoints for User Service",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8081"
    }
  ],
  "item": [
    {
      "name": "Register User",
      "request": {
        "method": "POST",
        "url": "{{baseUrl}}/api/v1/users/register",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\",\n  \"password\": \"password123\",\n  \"firstName\": \"Test\",\n  \"lastName\": \"User\",\n  \"phoneNumber\": \"+1234567890\"\n}"
        }
      }
    },
    {
      "name": "Login",
      "request": {
        "method": "POST",
        "url": "{{baseUrl}}/api/v1/users/login",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\",\n  \"password\": \"password123\"\n}"
        }
      }
    },
    {
      "name": "Get User By ID",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/api/v1/users/{{userId}}"
      }
    },
    {
      "name": "Get User By Email",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/api/v1/users/email/{{email}}"
      }
    },
    {
      "name": "Add Address",
      "request": {
        "method": "POST",
        "url": "{{baseUrl}}/api/v1/users/{{userId}}/addresses",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"addressLine1\": \"123 Main St\",\n  \"city\": \"New York\",\n  \"state\": \"NY\",\n  \"postalCode\": \"10001\",\n  \"country\": \"USA\",\n  \"addressType\": \"SHIPPING\",\n  \"default\": true\n}"
        }
      }
    },
    {
      "name": "Get Addresses",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/api/v1/users/{{userId}}/addresses"
      }
    },
    {
      "name": "Delete Address",
      "request": {
        "method": "DELETE",
        "url": "{{baseUrl}}/api/v1/users/{{userId}}/addresses/{{addressId}}"
      }
    },
    {
      "name": "Health Check",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/actuator/health"
      }
    }
  ]
}
```

---

## Common Response Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Access denied |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error - Server error |

---

## Troubleshooting

### Connection Refused
- Ensure user-service is running on port 8081
- Check if any other application is using port 8081

### 403 Forbidden
- The security configuration may be blocking the endpoint
- Currently, all endpoints are publicly accessible (no auth required for testing)

### 404 Not Found
- Verify the endpoint URL is correct
- Check the API docs at `http://localhost:8081/api-docs`

### Database Connection Error
- Ensure PostgreSQL is running on port 5432
- Check database credentials in `application.yml`
