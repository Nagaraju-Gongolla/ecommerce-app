# JWT Secret Configuration Guide for Multi-Environment Spring Boot

This guide explains how to properly configure JWT secret keys across different environments (development, staging, production) in your Java Spring Boot application.

## Current Configuration Analysis

### Existing Configuration Files

| File | Purpose | JWT Config |
|------|---------|------------|
| `application.yml` | Default config | Present |
| `application-dev.yml` | Development | Missing (to be added) |
| `application-prod.yml` | Production | Missing (to be added) |

### Current JWT Properties (application.yml)
```yaml
jwt:
  secret: buynest-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long
  expiration: 86400000
  refresh-expiration: 604800000
```

---

## JWT Secret Key Requirements

### Minimum Requirements
- **Algorithm:** HS256 (HMAC SHA-256)
- **Minimum Key Length:** 256 bits (32 characters)
- **Recommended Key Length:** 512 bits (64 characters) for enhanced security

### Generating a Secure Secret Key

```bash
# Using OpenSSL (Linux/Mac)
openssl rand -base64 64

# Using Python
python3 -c "import secrets; print(secrets.token_urlsafe(64))"
```

---

## Environment-Specific Configuration

### 1. Development Environment

**File:** `user-service/src/main/resources/application-dev.yml`

```yaml
jwt:
  secret: dev-buynest-secret-key-for-jwt-token-must-be-at-least-256-bits-long
  expiration: 86400000        # 24 hours
  refresh-expiration: 604800000 # 7 days
```

**Characteristics:**
- Less strict security (can be shared with team)
- Short-lived tokens for easier testing
- Verbose logging for debugging

### 2. Staging Environment

**File:** `user-service/src/main/resources/application-staging.yml`

```yaml
jwt:
  secret: ${JWT_SECRET_STAGING}
  expiration: 3600000          # 1 hour
  refresh-expiration: 86400000 # 24 hours
```

**Characteristics:**
- Environment variable for secret
- Moderate token lifetime
- Reduced logging

### 3. Production Environment

**File:** `user-service/src/main/resources/application-prod.yml`

```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 1800000          # 30 minutes (more secure)
  refresh-expiration: 86400000 # 24 hours
```

**Characteristics:**
- ALWAYS use environment variables
- Short access token lifetime
- Minimal logging
- Secret rotation supported

---

## Configuration Methods

### Method 1: Application YML Files

**application.yml (Default - NOT for production)**
```yaml
jwt:
  secret: buynest-secret-key-for-jwt-token-generation-must-be-at-least-256-bits-long
  expiration: 86400000
  refresh-expiration: 604800000
```

**application-prod.yml (Production)**
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 1800000
  refresh-expiration: 86400000
```

### Method 2: Environment Variables (Recommended)

#### Linux/Mac
```bash
export JWT_SECRET="your-256-bit-secret-key-here"
export JWT_EXPIRATION=1800000
export JWT_REFRESH_EXPIRATION=86400000
```

#### Windows (Command Prompt)
```cmd
set JWT_SECRET=your-256-bit-secret-key-here
set JWT_EXPIRATION=1800000
set JWT_REFRESH_EXPIRATION=86400000
```

#### Windows (PowerShell)
```powershell
$env:JWT_SECRET = "your-256-bit-secret-key-here"
$env:JWT_EXPIRATION = "1800000"
$env:JWT_REFRESH_EXPIRATION = "86400000"
```

### Method 3: Java System Properties

```bash
java -jar user-service.jar \
  --jwt.secret=your-256-bit-secret-key \
  --jwt.expiration=1800000 \
  --jwt.refresh-expiration=86400000
```

---

## Secure Secret Storage Best Practices

### 1. Environment Variables (Simplest)
```yaml
# application-prod.yml
jwt:
  secret: ${JWT_SECRET}
```

Set in production:
```bash
export JWT_SECRET="your-secret-key"
```

### 2. Docker Secrets
```yaml
# docker-compose.yml
services:
  user-service:
    environment:
      - JWT_SECRET=${JWT_SECRET}
    secrets:
      - jwt_secret

secrets:
  jwt_secret:
    file: ./secrets/jwt_secret.txt
```

### 3. Kubernetes Secrets
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: jwt-secret
type: Opaque
stringData:
  jwt.secret: your-secret-key
---
apiVersion: apps/v1
kind: Deployment
spec:
  template:
    spec:
      containers:
      - name: user-service
        env:
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: jwt-secret
              key: jwt.secret
```

---

## Configuration Priority Order

Spring Boot loads configuration in this order (later overrides earlier):

1. `application.yml` (lowest priority)
2. `application-{profile}.yml`
3. OS environment variables
4. Java system properties
5. Command-line arguments (highest priority)

---

## Running with Different Profiles

### Development
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Production
```bash
java -jar user-service.jar --spring.profiles.active=prod
```

### Staging
```bash
java -jar user-service.jar --spring.profiles.active=staging
```

---

## Updating Configuration Files

### Add JWT to application-dev.yml

Update the application-dev.yml file to include JWT configuration:

```yaml
jwt:
  secret: dev-buynest-secret-key-for-jwt-token-must-be-at-least-256-bits-long
  expiration: 86400000
  refresh-expiration: 604800000
```

### Add JWT to application-prod.yml

Update the application-prod.yml file to include JWT configuration with environment variables:

```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 1800000
  refresh-expiration: 86400000
```

---

## Troubleshooting

### "Invalid secret key" Error

This error occurs when:
1. The secret key is less than 256 bits
2. The secret key contains invalid characters
3. The key is not properly encoded

**Solution:**
- Ensure the key is at least 32 characters
- Use only base64-encoded characters
- Regenerate the key using a secure random generator

### Token Expiration Issues

If tokens expire too quickly:
- Check `jwt.expiration` setting (in milliseconds)
- 3600000 = 1 hour
- 86400000 = 24 hours

### Configuration Not Loading

Check the order of configuration:
1. Verify application.yml has base config
2. Verify application-{profile}.yml has profile-specific config
3. Verify environment variables are set correctly
4. Verify system properties are passed correctly

---

## Summary

| Environment | JWT Secret Source | Token Lifetime | Security Level |
|-------------|------------------|-----------------|----------------|
| Development | Hardcoded | 24 hours | Low |
| Staging | Environment variable | 1 hour | Medium |
| Production | Environment variable | 30 minutes | High |

### Key Best Practices
1. NEVER commit secrets to version control
2. Use environment variables in production
3. Rotate secrets periodically
4. Use different secrets for each environment
5. Keep token lifetime short in production
