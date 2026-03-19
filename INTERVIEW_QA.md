# Flipkart E-Commerce Microservices - Interview Questions & Answers

## Document Information

| Property | Value |
|----------|-------|
| Version | 1.0 |
| Date | 2026-03-18 |
| Purpose | Interview Preparation Guide |

---

# Table of Contents

1. [Spring Boot Core Annotations](#1-spring-boot-core-annotations)
2. [Spring MVC Annotations](#2-spring-mvc-annotations)
3. [Spring Boot Configuration Annotations](#3-spring-boot-configuration-annotations)
4. [Transaction Management](#4-transaction-management)
5. [AOP Annotations](#5-aop-annotations)
6. [Exception Handling Annotations](#6-exception-handling-annotations)
7. [Validation Annotations](#7-validation-annotations)
8. [Design Patterns](#8-design-patterns)
9. [Transaction Management Interview Questions](#9-transaction-management-interview-questions)
10. [Logging and Tracing](#10-logging-and-tracing)
11. [Microservices Architecture](#11-microservices-architecture)
12. [Security](#12-security)
13. [REST API Best Practices](#13-rest-api-best-practices)
14. [Docker and Kubernetes](#14-docker-and-kubernetes)
15. [Database & JPA/Hibernate](#15-database--jpahibernate)
16. [Testing](#16-testing)
17. [Performance Optimization](#17-performance-optimization)
18. [Scenario-Based Questions](#18-scenario-based-questions)

---

# 1. Spring Boot Core Annotations

## 1.1 @SpringBootApplication

**Q: What is @SpringBootApplication and what does it consist of?**

A: `@SpringBootApplication` is the primary annotation that marks the main class of a Spring Boot application. It is a convenience annotation that combines three annotations:

```java
@SpringBootApplication
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

It is equivalent to:

```java
@Configuration
@EnableAutoConfiguration
@ComponentScan
public @interface SpringBootApplication {
    // configuration
}
```

**Composition:**

1. **@Configuration**: Marks the class as a source of bean definitions. Similar to XML configuration file, but in code. Classes annotated with @Configuration can have @Bean annotated methods.

2. **@EnableAutoConfiguration**: Tells Spring Boot to automatically configure the application based on the dependencies present in the classpath. It attempts to configure beans automatically based on properties in `application.yml`.

3. **@ComponentScan**: Tells Spring to scan components, configurations, and services from the specified package. By default, it scans the package where @SpringBootApplication is located and all its sub-packages.

---

## 1.2 Stereotype Annotations

### @Component

**Q: What is @Component and how is it used?**

A: `@Component` is a generic stereotype annotation that marks a class as a Spring-managed component. Spring will automatically detect these classes during classpath scanning.

```java
@Component
public class EmailService {
    public void sendEmail(String to, String message) {
        // email sending logic
    }
}
```

**When to use:** For classes that don't fall into other more specific stereotypes.

---

### @Service

**Q: What is @Service and how does it differ from @Component?**

A: `@Service` is a specialization of `@Component` that marks a class as a service layer component. It has the same functionality as @Component but provides better semantics for the business layer.

```java
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public User findById(String userId) {
        return userRepository.findById(userId);
    }
}
```

**Difference:** Functionally they are identical. @Service is used for:
- Better code readability
- Self-documentation
- Future tooling support (AOP, testing)

---

### @Repository

**Q: What is @Repository and why is it important?**

A: `@Repository` is a specialization of @Component that marks a class as a Data Access Object (DAO). It has special exception translation functionality.

```java
@Repository
public class UserRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public User findByEmail(String email) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
            .setParameter("email", email)
            .getSingleResult();
    }
}
```

**Key Features:**
- Automatic exception translation: Converts database exceptions to Spring's DataAccessException
- Enables Spring Data exception translation functionality
- Semantic meaning for data access layer

---

### @Controller vs @RestController

**Q: What is the difference between @Controller and @RestController?**

A: Both are used to mark classes as web controllers, but with important differences:

| Aspect | @Controller | @RestController |
|--------|-------------|----------------|
| Return Type | View name (String) or ModelAndView | Data (JSON/XML) |
| Response | View rendering + @ResponseBody | Direct HTTP response |
| Use Case | Traditional MVC with JSP/Thymeleaf | REST APIs |
| Response Body | Must add @ResponseBody for each method | Automatically serialized |

**@Controller Example:**
```java
@Controller
@RequestMapping("/users")
public class UserController {
    
    @GetMapping("/{id}")
    public String getUser(@PathVariable String id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "userView"; // Returns view name
    }
    
    @GetMapping("/json/{id}")
    @ResponseBody
    public User getUserJson(@PathVariable String id) {
        return userService.findById(id); // Returns JSON
    }
}
```

**@RestController Example:**
```java
@RestController
@RequestMapping("/api/v1/users")
public class UserRestController {
    
    @GetMapping("/{id}")
    public User getUser(@PathVariable String id) {
        return userService.findById(id); // Automatically returns JSON
    }
}
```

**@RestController = @Controller + @ResponseBody on all methods**

---

# 2. Spring MVC Annotations

## 2.1 Request Mapping Annotations

### @RequestMapping

**Q: Explain @RequestMapping and its attributes.**

A: `@RequestMapping` is used to map HTTP requests to handler methods. It can be used at class or method level.

```java
@RestController
@RequestMapping("/api/v1/users")  // Class-level mapping
public class UserController {
    
    @RequestMapping(
        value = "/register",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE,
        headers = "X-API-Version=1"
    )
    public ResponseEntity<UserResponse> register(@RequestBody UserRegistrationRequest request) {
        // implementation
        return ResponseEntity.ok(userResponse);
    }
}
```

**Attributes:**
- `value/path`: URL path pattern
- `method`: HTTP method (GET, POST, PUT, DELETE, etc.)
- `consumes`: Media types the handler can consume
- `produces`: Media types the handler can produce
- `headers`: Headers that must be present
- `params`: Request parameters that must be present

---

### @GetMapping, @PostMapping, @PutMapping, @DeleteMapping

**Q: What are the HTTP method-specific mapping annotations?**

A: These are shortcut annotations for specific HTTP methods:

```java
@GetMapping("/users")        // = @RequestMapping(method = RequestMethod.GET)
@PostMapping("/users")      // = @RequestMapping(method = RequestMethod.POST)
@PutMapping("/users/{id}")  // = @RequestMapping(method = RequestMethod.PUT)
@DeleteMapping("/users/{id}")// = @RequestMapping(method = RequestMethod.DELETE)
@PatchMapping("/users/{id}")// = @RequestMapping(method = RequestMethod.PATCH)
```

---

### @PathVariable

**Q: How do you extract URL path parameters using @PathVariable?**

A: `@PathVariable` binds a method parameter to a URI template variable.

```java
@GetMapping("/users/{userId}/addresses/{addressId}")
public AddressResponse getAddress(
    @PathVariable String userId,
    @PathVariable String addressId
) {
    return addressService.findById(userId, addressId);
}

// With type conversion and default values
@GetMapping("/users/{userId}")
public User getUser(
    @PathVariable UUID userId,
    @PathVariable(required = false) String optionalParam
) {
    return userService.findById(userId);
}
```

---

### @RequestBody

**Q: Explain @RequestBody and its configuration.**

A: `@RequestBody` binds the HTTP request body to a method parameter, automatically deserializing JSON/XML to Java objects.

```java
@PostMapping("/users/register")
public ResponseEntity<ApiResponse<UserResponse>> register(
    @RequestBody UserRegistrationRequest request  // JSON → Java Object
) {
    User user = mapper.map(request, User.class);
    User savedUser = userService.save(user);
    return ResponseEntity.ok(ApiResponse.success(savedUser));
}
```

**Configuration:**
```java
@PostMapping(value = "/users/upload", 
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<Void> upload(
    @RequestBody String requestBody,
    @RequestHeader("Authorization") String authHeader
) {
    // Custom processing
}
```

---

### @ResponseBody

**Q: What does @ResponseBody do?**

A: `@ResponseBody` indicates that a method's return type should be serialized directly to the HTTP response body (instead of being interpreted as a view name).

```java
@Controller
public class UserController {
    
    @GetMapping("/users/{id}")
    @ResponseBody
    public User getUser(@PathVariable String id) {
        return userService.findById(id); // Serialized to JSON
    }
}
```

With `@RestController`, it's automatically applied to all methods.

---

# 3. Spring Boot Configuration Annotations

## 3.1 @Configuration

**Q: What is @Configuration in Spring Boot?**

A: `@Configuration` indicates that a class declares one or more @Bean methods and may be processed by the Spring container to generate bean definitions.

```java
@Configuration
public class AppConfig {
    
    @Bean
    public UserService userService() {
        return new UserService();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
```

**Key Points:**
- Classes annotated with @Configuration are themselves beans
- @Configuration classes can have @Bean methods
- Configuration classes should not be final
- Should use @Bean only for third-party components

---

## 3.2 @Bean

**Q: Explain @Bean annotation and its lifecycle.**

A: `@Bean` indicates that a method produces a bean to be managed by the Spring container.

```java
@Configuration
public class DatabaseConfig {
    
    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://localhost:5432/flipkart_user");
        dataSource.setUsername("postgres");
        dataSource.setPassword("postgres");
        dataSource.setMaximumPoolSize(10);
        return dataSource;
    }
    
    @Bean
    @Scope("prototype")
    public ObjectFactory<CustomObject> customObjectFactory() {
        return () -> new CustomObject();
    }
}
```

**Lifecycle Methods:**
```java
@Bean(initMethod = "init", destroyMethod = "cleanup")
public MyService myService() {
    return new MyService();
}
```

---

## 3.3 Dependency Injection Annotations

### @Autowired

**Q: How does @Autowired work in Spring?**

A: `@Autowired` marks a constructor, field, setter method, or config method for Spring to inject dependencies automatically.

**Field Injection (Not Recommended):**
```java
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
}
```

**Constructor Injection (Recommended):**
```java
@Service
public class UserService {
    private final UserRepository userRepository;
    
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

**Setter Injection:**
```java
@Service
public class UserService {
    private UserRepository userRepository;
    
    @Autowired
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

---

### @Qualifier

**Q: When do you use @Qualifier?**

A: `@Qualifier` is used to specify which bean to inject when multiple beans of the same type exist.

```java
@Configuration
public class CacheConfig {
    
    @Bean
    @Qualifier("redisCache")
    public CacheManager redisCacheManager() {
        return new RedisCacheManager();
    }
    
    @Bean
    @Qualifier("ehCacheManager")
    public CacheManager ehCacheManager() {
        return new EhCacheManager();
    }
}

@Service
public class ProductService {
    
    @Autowired
    @Qualifier("redisCache")
    private CacheManager cacheManager;
}
```

---

### @Value

**Q: How do you inject property values using @Value?**

A: `@Value` is used to inject values from properties files, environment variables, or system properties.

```java
@Service
public class UserService {
    
    @Value("${app.name}")
    private String applicationName;
    
    @Value("${database.url}")
    private String databaseUrl;
    
    @Value("${database.username:defaultUser}")  // with default value
    private String username;
    
    @Value("#{systemProperties['user.region']}")
    private String region;
    
    @Value("${app.feature.enabled:true}")
    private boolean featureEnabled;
}
```

**application.yml:**
```yaml
app:
  name: flipkart-user-service
  feature:
    enabled: true
```

---

### @PropertySource

**Q: How do you load custom property files?**

A: `@PropertySource` is used to add a property file to Spring's Environment.

```java
@Configuration
@PropertySource("classpath:application.properties")
@PropertySource("file:/config/custom.properties")
public class AppConfig {
    @Value("${custom.property}")
    private String customProperty;
}
```

**With YAML support:**
```java
@Configuration
@PropertySource("classpath:custom-config.yaml")
public class YAMLConfig {
    // Requires YAML factory
}
```

---

# 4. Transaction Management

## 4.1 @Transactional

**Q: Explain @Transactional annotation and its propagation levels.**

A: `@Transactional` indicates that a method should be executed within a transaction.

```java
@Service
public class OrderService {
    
    @Transactional
    public Order createOrder(OrderRequest request) {
        // This runs in a transaction
        Order order = orderRepository.save(order);
        inventoryService.updateStock(order.getItems());
        paymentService.processPayment(order.getPaymentInfo());
        return order;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void processWithAllExceptions() {
        // Rolls back for all exceptions
    }
}
```

### Transaction Propagation Levels:

| Propagation | Behavior |
|-------------|----------|
| **REQUIRED** (Default) | Use current transaction; create new if none exists |
| **REQUIRES_NEW** | Always create new transaction; suspend current if exists |
| **NESTED** | Use savepoint if transaction exists; create new if none |
| **SUPPORTS** | Execute within transaction if exists; non-transactional otherwise |
| **NOT_SUPPORTED** | Execute non-transactional; suspend current if exists |
| **MANDATORY** | Must execute within transaction; throw exception if none |
| **NEVER** | Must NOT execute transactionally; throw exception if transaction exists |

**Example - REQUIRES_NEW:**
```java
@Service
public class AuditService {
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String action) {
        // Always commits independently
        auditRepository.save(action);
    }
}
```

---

## 4.2 Transaction Isolation Levels

**Q: Explain transaction isolation levels.**

A: Isolation level defines how changes made by one transaction are visible to other concurrent transactions.

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read |
|-----------------|------------|--------------------|--------------|
| **READ_UNCOMMITTED** | Possible | Possible | Possible |
| **READ_COMMITTED** | Not Possible | Possible | Possible |
| **REPEATABLE_READ** | Not Possible | Not Possible | Possible |
| **SERIALIZABLE** | Not Possible | Not Possible | Not Possible |

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public Order getOrder(String orderId) {
    // Implementation
}
```

**PostgreSQL Default:** READ_COMMITTED
**MySQL Default:** REPEATABLE_READ

---

## 4.3 @EnableTransactionManagement

**Q: What does @EnableTransactionManagement do?**

A: Enables Spring's annotation-driven transaction management capability.

```java
@Configuration
@EnableTransactionManagement
public class PersistenceConfig {
    
    @Bean
    public DataSource dataSource() {
        return new HikariDataSource();
    }
    
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
```

**In Spring Boot:** Auto-configured, no need to add explicitly.

---

# 5. AOP Annotations

## 5.1 @Aspect

**Q: What is @Aspect in Spring AOP?**

A: `@Aspect` marks a class as an Aspect - a modularization of a cross-cutting concern.

```java
@Aspect
@Component
public class LoggingAspect {
    
    @Before("execution(* com.flipkart.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("Executing: " + joinPoint.getSignature());
    }
}
```

---

## 5.2 Pointcut Expressions

**Q: Explain common pointcut expressions.**

A: Pointcut expressions define which join points to intercept:

```java
@Aspect
@Component
public class ServiceAspect {
    
    // Method execution in service package
    @Pointcut("execution(* com.flipkart.service.*.*(..))")
    public void serviceMethods() {}
    
    // All methods in a class
    @Pointcut("execution(* com.flipkart.service.UserService.*(..))")
    public void userServiceMethods() {}
    
    // Methods with specific annotation
    @Pointcut("@annotation(com.flipkart.annotation.Transactional)")
    public void annotatedMethods() {}
    
    // Bean names matching pattern
    @Pointcut("bean(*Service)")
    public void serviceBeans() {}
    
    // Within a package
    @Pointcut("within(com.flipkart.service..*)")
    public void inServicePackage() {}
    
    // Combined pointcuts
    @Pointcut("serviceMethods() && !userServiceMethods()")
    public void otherServiceMethods() {}
}
```

---

## 5.3 Advice Annotations

**Q: Explain @Before, @After, and @Around advice types.**

A: Advice annotations define when to execute the advice:

```java
@Aspect
@Component
public class PerformanceAspect {
    
    // @Before: Runs before method execution
    @Before("execution(* com.flipkart.service.*.*(..))")
    public void beforeAdvice(JoinPoint joinPoint) {
        System.out.println("Before: " + joinPoint.getSignature());
    }
    
    // @After: Runs after method execution (finally)
    @After("execution(* com.flipkart.service.*.*(..))")
    public void afterAdvice(JoinPoint joinPoint) {
        System.out.println("After: " + joinPoint.getSignature());
    }
    
    // @AfterReturning: Runs after successful execution
    @AfterReturning(pointcut = "execution(* com.flipkart.service.*.*(..))", returning = "result")
    public void afterReturningAdvice(JoinPoint joinPoint, Object result) {
        System.out.println("Returned: " + result);
    }
    
    // @AfterThrowing: Runs on exception
    @AfterThrowing(pointcut = "execution(* com.flipkart.service.*.*(..))", throwing = "exception")
    public void afterThrowingAdvice(JoinPoint joinPoint, Exception exception) {
        System.out.println("Exception: " + exception.getMessage());
    }
    
    // @Around: Complete control over execution
    @Around("execution(* com.flipkart.service.*.*(..))")
    public Object aroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        
        Object result = joinPoint.proceed();  // Execute method
        
        long duration = System.currentTimeMillis() - start;
        System.out.println("Method " + joinPoint.getSignature() + " took " + duration + "ms");
        
        return result;
    }
}
```

---

## 5.4 @EnableAspectJAutoProxy

**Q: What does @EnableAspectJAutoProxy do?**

A: Enables support for handling aspects marked with @Aspect.

```java
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
    
    @Bean
    public LoggingAspect loggingAspect() {
        return new LoggingAspect();
    }
}
```

---

# 6. Exception Handling Annotations

## 6.1 @ExceptionHandler

**Q: How do you handle exceptions in Spring MVC?**

A: Use @ExceptionHandler to handle specific exceptions:

```java
@RestController
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse> handleBadRequest(BadRequestException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGeneral(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("Internal server error"));
    }
}
```

---

## 6.2 @ControllerAdvice

**Q: What is @ControllerAdvice and how is it used?**

A: `@ControllerAdvice` is a global exception handler that applies to all @Controller classes.

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
            .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error("Validation failed", errors));
    }
    
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
```

---

## 6.3 @ResponseStatus

**Q: How does @ResponseStatus work?**

A: Specifies the HTTP status code to use when handling exceptions.

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

// Usage
throw new ResourceNotFoundException("User not found with id: " + userId);
```

---

# 7. Validation Annotations

## 7.1 Bean Validation Annotations

**Q: Explain the validation annotations used in Spring Boot.**

A: Spring Boot uses Jakarta Bean Validation (JSR-380) for input validation.

```java
public class UserRegistrationRequest {
    
    @NotNull(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be 8-100 characters")
    private String password;
    
    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;
    
    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number")
    private String phoneNumber;
}
```

**Validation Annotations:**

| Annotation | Purpose |
|------------|---------|
| @NotNull | Value cannot be null |
| @NotEmpty | Cannot be null or empty (collections) |
| @NotBlank | Cannot be null, empty, or whitespace |
| @Size | Size constraints (min/max) |
| @Min/@Max | Numeric value constraints |
| @Pattern | Regex pattern matching |
| @Email | Email format validation |
| @DecimalMin/@DecimalMax | Decimal value constraints |
| @Past/@Future | Date must be in past/future |
| @Valid | Nested object validation |

**Using Validation:**
```java
@PostMapping("/register")
public ResponseEntity<ApiResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
    // If validation fails, MethodArgumentNotValidException is thrown
    return ResponseEntity.ok(ApiResponse.success(userService.register(request)));
}
```

---

## 7.2 @Valid vs @Validated

**Q: What is the difference between @Valid and @Validated?**

A: Both trigger validation, but with different scopes:

| @Valid | @Validated |
|--------|------------|
| Used on method parameters | Used on class or method |
| Validates only annotated fields | Enables validation groups |
| Triggers cascading validation | Enables method-level validation |
| From javax.validation | From org.springframework.validation |

```java
@RestController
@Validated  // Enables method-level validation
public class UserController {
    
    @GetMapping("/users/{id}")
    public User getUser(@PathVariable @NotNull UUID id) {
        // Method parameter validation enabled by @Validated
        return userService.findById(id);
    }
}
```

---

# 8. Design Patterns

## 8.1 Singleton Pattern

**Q: How is Singleton pattern implemented in Spring?**

A: Spring beans are singletons by default - one instance per Spring container.

```java
// Spring manages singleton
@Service
public class UserService {
    // One instance per application context
}

@Configuration
public class AppConfig {
    
    @Bean
    public DatabaseConfig databaseConfig() {
        // This is also a singleton
        return new DatabaseConfig();
    }
}

// Connection pool is typically singleton
@Component
public class DatabaseConnectionPool {
    private static DatabaseConnectionPool instance;
    
    private DatabaseConnectionPool() {}
    
    public static synchronized DatabaseConnectionPool getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionPool();
        }
        return instance;
    }
}
```

---

## 8.2 Factory Pattern

**Q: Explain Factory pattern in Spring.**

A: Factory pattern delegates object creation to factory classes.

```java
// Factory Interface
public interface PaymentGateway {
    PaymentResponse processPayment(PaymentRequest request);
}

// Concrete Factories
@Service
public class CreditCardPaymentGateway implements PaymentGateway {
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // Credit card processing logic
        return new PaymentResponse();
    }
}

@Service
public class UpiPaymentGateway implements PaymentGateway {
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // UPI processing logic
        return new PaymentResponse();
    }
}

// Factory Class
@Component
public class PaymentGatewayFactory {
    
    @Autowired
    private Map<String, PaymentGateway> gateways;
    
    public PaymentGateway getGateway(String type) {
        PaymentGateway gateway = gateways.get(type + "PaymentGateway");
        if (gateway == null) {
            throw new IllegalArgumentException("Unknown payment type: " + type);
        }
        return gateway;
    }
}
```

---

## 8.3 Builder Pattern

**Q: How is Builder pattern used in the project?**

A: Lombok's @Builder annotation generates builder pattern automatically.

```java
// Using Lombok @Builder
@Data
@Builder
public class UserResponse {
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private boolean isActive;
}

// Usage
UserResponse response = UserResponse.builder()
    .userId(user.getUserId())
    .email(user.getEmail())
    .firstName(user.getFirstName())
    .lastName(user.getLastName())
    .isActive(user.isActive())
    .build();
```

---

## 8.4 Strategy Pattern

**Q: Explain Strategy pattern implementation.**

A: Defines algorithms family, makes them interchangeable.

```java
// Strategy Interface
public interface DiscountStrategy {
    BigDecimal calculateDiscount(BigDecimal amount);
}

// Concrete Strategies
@Component
public class PercentageDiscountStrategy implements DiscountStrategy {
    @Value("${discount.percentage:10}")
    private BigDecimal percentage;
    
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(percentage).divide(BigDecimal.valueOf(100));
    }
}

@Component
public class FixedDiscountStrategy implements DiscountStrategy {
    @Value("${discount.fixed:50}")
    private BigDecimal fixedAmount;
    
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return fixedAmount.min(amount);
    }
}

// Context
@Service
public class PricingService {
    
    @Autowired
    private DiscountStrategy discountStrategy;
    
    public BigDecimal calculatePrice(BigDecimal originalPrice) {
        BigDecimal discount = discountStrategy.calculateDiscount(originalPrice);
        return originalPrice.subtract(discount);
    }
}
```

---

## 8.5 Repository Pattern

**Q: What is the Repository pattern in Spring Data JPA?**

A: Repository pattern abstracts data access, providing collection-like interface.

```java
// Repository Interface
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByIsActiveTrue();
    
    @Query("SELECT u FROM User u WHERE u.firstName LIKE %:name%")
    List<User> searchByName(@Param("name") String name);
    
    @Modifying
    @Query("UPDATE User u SET u.isActive = :active WHERE u.userId = :userId")
    int updateActiveStatus(@Param("userId") String userId, @Param("active") boolean active);
}

// Usage
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
```

---

## 8.6 Service Layer Pattern

**Q: Explain Service Layer pattern.**

A: Business logic is encapsulated in service classes, separated from controllers and repositories.

```java
// Service Layer
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    
    public UserResponse register(UserRegistrationRequest request) {
        // Business logic
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already registered");
        }
        
        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .build();
        
        User saved = userRepository.save(user);
        
        return UserResponse.builder()
            .userId(saved.getUserId())
            .email(saved.getEmail())
            .build();
    }
}
```

---

## 8.7 DTO Pattern

**Q: Explain DTO (Data Transfer Object) pattern.**

A: DTOs transfer data between layers, hiding internal entity structure.

```java
// Entity
@Entity
@Table(name = "users")
public class User {
    @Id
    private String userId;
    private String email;
    private String password;  // Sensitive - don't expose
    private String firstName;
    private String lastName;
    @OneToMany(mappedBy = "user")
    private List<Address> addresses;
}

// DTO - Only exposes needed fields
public class UserResponse {
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private List<AddressResponse> addresses;
}

// Request DTO
public class UserRegistrationRequest {
    @NotNull @Email
    private String email;
    
    @NotNull @Size(min = 8)
    private String password;
    
    @NotNull
    private String firstName;
    
    @NotNull
    private String lastName;
}
```

---

# 9. Transaction Management Interview Questions

## 9.1 ACID Properties

**Q: What are ACID properties in transactions?**

A: ACID is a set of properties ensuring reliable database transactions:

- **Atomicity**: All operations succeed or all fail together. A transaction is atomic.
- **Consistency**: Database moves from one valid state to another. All constraints satisfied.
- **Isolation**: Concurrent transactions appear sequential. Intermediate states not visible.
- **Durability**: Once committed, changes persist even system failure.

---

## 9.2 Distributed Transactions

**Q: How do you handle distributed transactions in microservices?**

A: Use Saga Pattern for distributed transactions:

```java
// Order Service - Orchestrator
@Service
public class OrderSaga {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private PaymentServiceClient paymentService;
    
    @Autowired
    private InventoryServiceClient inventoryService;
    
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        // Step 1: Create order in PENDING state
        Order order = orderService.createOrder(request);
        
        try {
            // Step 2: Reserve inventory
            inventoryService.reserveInventory(order.getItems());
            
            // Step 3: Process payment
            PaymentResponse payment = paymentService.processPayment(
                PaymentRequest.builder()
                    .orderId(order.getOrderId())
                    .amount(order.getTotalAmount())
                    .build()
            );
            
            // Step 4: Confirm order
            return orderService.confirmOrder(order.getOrderId());
            
        } catch (Exception e) {
            // Compensating transactions
            paymentService.refund(order.getOrderId());
            inventoryService.releaseInventory(order.getItems());
            orderService.cancelOrder(order.getOrderId());
            throw e;
        }
    }
}
```

**Saga Patterns:**
- **Choreography**: Services emit and listen to events
- **Orchestration**: Central orchestrator manages the flow

---

## 9.3 Two-Phase Commit (2PC)

**Q: Explain Two-Phase Commit protocol.**

A: 2PC is a distributed transaction protocol:

**Phase 1 (Prepare):**
- Coordinator asks all participants to prepare
- Participants lock resources and log prepare status
- Participants say "ready" or "abort"

**Phase 2 (Commit):**
- If all "ready", coordinator sends "commit"
- If any "abort", coordinator sends "abort"
- Participants commit or rollback

**Limitation:** Not suitable for microservices (blocking, not scalable).

---

## 9.4 Transaction Rollback Strategies

**Q: How does transaction rollback work with checked exceptions?**

A: By default, Spring rolls back only on unchecked exceptions (RuntimeException). For checked exceptions, use:

```java
@Transactional(rollbackFor = Exception.class)  // Rollback for all exceptions

@Transactional(rollbackFor = {BusinessException.class, ValidationException.class})

// Or programmatic rollback
@Service
public class OrderService {
    
    @Transactional
    public void processOrder(Order order) {
        try {
            orderRepository.save(order);
            paymentService.processPayment(order.getPayment());
        } catch (PaymentException e) {
            TransactionAspect.currentTransactionStatus().setRollbackOnly();
            throw new BusinessException("Payment failed", e);
        }
    }
}
```

---

# 10. Logging and Tracing

## 10.1 Logging in Microservices

**Q: How is logging implemented in the project?**

A: Use SLF4J with Logback (Spring Boot default):

```java
@RestController
@RequiredArgsConstructor
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String userId) {
        log.info("Fetching user with id: {}", userId);
        
        try {
            UserResponse response = userService.findById(userId);
            log.debug("User found: {}", response);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            log.warn("User not found: {}", userId);
            throw e;
        } catch (Exception e) {
            log.error("Error fetching user: {}", userId, e);
            throw e;
        }
    }
}
```

---

## 10.2 Correlation ID Propagation

**Q: How do you trace requests across services using correlation IDs?**

A: Use a filter to propagate correlation IDs:

```java
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
    
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) {
        
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        MDC.put("correlationId", correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
```

**Logback configuration:**
```xml
<pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] [%X{correlationId}] %-5level %logger{36} - %msg%n</pattern>
```

**Feign Client with Correlation ID:**
```java
@FeignClient(name = "order-service")
public interface OrderClient {
    
    @GetMapping("/orders/{orderId}")
    OrderResponse getOrder(
        @PathVariable("orderId") String orderId,
        @RequestHeader("X-Correlation-ID") String correlationId
    );
}
```

---

## 10.3 ELK Stack Setup

**Q: How to set up centralized logging with ELK stack?**

A: Elasticsearch, Logstash, Kibana stack:

**Logstash Configuration:**
```conf
input {
  beats {
    port => 5044
  }
  
  kafka {
    bootstrap_servers => "localhost:9092"
    topics => ["app-logs"]
  }
}

filter {
  json {
    source => "message"
  }
  
  date {
    match => ["timestamp", "yyyy-MM-dd HH:mm:ss"]
  }
}

output {
  elasticsearch {
    hosts => ["localhost:9200"]
    index => "flipkart-%{service}-%{+YYYY.MM.dd}"
  }
}
```

---

## 10.4 Log Levels

**Q: Explain log levels and when to use each.**

| Level | Use Case |
|-------|----------|
| TRACE | Very detailed, entry/exit of methods |
| DEBUG | Debugging information, variable values |
| INFO | Normal operation, significant events |
| WARN | Potential issues, unusual conditions |
| ERROR | Errors that allow continuation |
| FATAL | Critical errors causing shutdown |

```java
public class UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    public void processUser(String userId) {
        log.trace("Entering processUser with userId: {}", userId);  // Very detailed
        
        log.debug("Processing user data for: {}", userId);  // Debug info
        
        log.info("User processing completed for: {}", userId);  // Normal operation
        
        log.warn("User {} has no active addresses", userId);  // Warning
        
        try {
            // process
        } catch (Exception e) {
            log.error("Failed to process user: {}", userId, e);  // Error
        }
    }
}
```

---

# 11. Microservices Architecture

## 11.1 API Gateway Implementation

**Q: How is API Gateway implemented in the project?**

A: Using Spring Cloud Gateway:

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
            - Path=/api/v1/products/**
          filters:
            - StripPrefix=1
            - name: CircuitBreaker
              args:
                name: resilience4j.circuitbreaker
                fallbackUri: forward:/fallback

logging:
  level:
    org.springframework.cloud.gateway: DEBUG
```

---

## 11.2 Service Discovery with Eureka

**Q: How does Eureka enable service discovery?**

A: Services register themselves, and clients discover them:

**Server (Eureka):**
```yaml
eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
```

**Client (Service):**
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
```

**Client Usage (Feign):**
```java
@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/users/{userId}")
    UserResponse getUser(@PathVariable("userId") String userId);
}
```

---

## 11.3 Circuit Breaker with Resilience4j

**Q: Explain circuit breaker pattern with Resilience4j.**

A: Circuit breaker prevents cascading failures:

```java
@CircuitBreaker(name = "catalogService", fallbackMethod = "getProductFallback")
public ProductResponse getProduct(String productId) {
    return productClient.getProduct(productId);
}

public ProductResponse getProductFallback(String productId, Exception e) {
    log.warn("Circuit breaker triggered for product: {}", productId);
    return ProductResponse.builder()
        .productId(productId)
        .name("Default Product")
        .description("Service temporarily unavailable")
        .build();
}
```

**Configuration:**
```yaml
resilience4j:
  circuitbreaker:
    config:
      default:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
```

---

## 11.4 Message Broker (Kafka)

**Q: How is Kafka used for asynchronous communication?**

A: Kafka enables event-driven communication:

**Producer:**
```java
@Service
@RequiredArgsConstructor
public class OrderEventPublisher {
    
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    
    @Value("${kafka.topic.order-events}")
    private String topic;
    
    public void publishOrderCreated(Order order) {
        OrderEvent event = OrderEvent.builder()
            .orderId(order.getOrderId())
            .userId(order.getUserId())
            .totalAmount(order.getTotalAmount())
            .eventType("ORDER_CREATED")
            .timestamp(LocalDateTime.now())
            .build();
        
        kafkaTemplate.send(topic, order.getOrderId(), event);
    }
}
```

**Consumer:**
```java
@Service
public class InventoryEventConsumer {
    
    @KafkaListener(topics = "${kafka.topic.order-events}", groupId = "inventory-group")
    public void handleOrderEvent(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        
        if ("ORDER_CREATED".equals(event.getEventType())) {
            inventoryService.reserveStock(event.getOrderId(), event.getItems());
        }
    }
}
```

---

# 12. Security

## 12.1 JWT Implementation

**Q: How is JWT authentication implemented?**

A: JWT tokens for stateless authentication:

**JWT Utility:**
```java
@Component
public class JwtUtils {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("email", user.getEmail());
        
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(user.getUserId())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(SignatureAlgorithm.HS256, jwtSecret)
            .compact();
    }
    
    public String getUserIdFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }
    
    public boolean validateToken(String token, UserDetails userDetails) {
        final String userId = getUserIdFromToken(token);
        return (userId.equals(userDetails.getUserId()) && !isTokenExpired(token));
    }
}
```

**JWT Filter:**
```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) {
        
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                String userId = jwtUtils.getUserIdFromToken(token);
                
                if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(userId);
                    
                    UsernamePasswordAuthenticationToken auth = 
                        new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                logger.error("JWT validation failed", e);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

---

## 12.2 Role-Based Access Control

**Q: How is RBAC implemented?**

A: Using Spring Security:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/users/register", "/api/v1/users/login").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}

// Method-level security
@RestController
public class AdminController {
    
    @GetMapping("/api/v1/admin/users")
    @Secured("ROLE_ADMIN")
    public List<User> getAllUsers() {
        return userService.findAll();
    }
    
    @DeleteMapping("/api/v1/admin/users/{id}")
    @RolesAllowed("ROLE_ADMIN")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 12.3 CORS Configuration

**Q: How do you configure CORS?**

A: Cross-Origin Resource Sharing:

```java
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        config.setAllowCredentials(true);
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("https://flipkart.com");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setMaxAge(3600L);
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

---

# 13. REST API Best Practices

## 13.1 API Versioning

**Q: What API versioning strategies are used?**

A: Multiple strategies available:

```java
// URL Path Versioning (used in project)
@RestController
@RequestMapping("/api/v1/users")
public class UserControllerV1 { }

@RestController
@RequestMapping("/api/v2/users")
public class UserControllerV2 { }

// Header Versioning
@RestController
@RequestMapping("/users")
public class UserController {
    
    @GetMapping(produces = "application/vnd.company.app-v1+json")
    public UserResponseV1 getUserV1() { }
    
    @GetMapping(produces = "application/vnd.company.app-v2+json")
    public UserResponseV2 getUserV2() { }
}
```

---

## 13.2 Pagination and Sorting

**Q: How is pagination implemented?**

A: Using Spring Data:

```java
@GetMapping("/users")
public Page<UserResponse> getUsers(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDir
) {
    Sort sort = sortDir.equalsIgnoreCase("desc") 
        ? Sort.by(sortBy).descending() 
        : Sort.by(sortBy).ascending();
    
    Pageable pageable = PageRequest.of(page, size, sort);
    Page<User> users = userRepository.findAll(pageable);
    
    return users.map(this::toUserResponse);
}
```

**Response:**
```json
{
  "content": [...],
  "totalElements": 100,
  "totalPages": 5,
  "size": 20,
  "number": 0
}

**Request example:**
```
GET /api/v1/users?page=0&size=20&sortBy=createdAt&sortDir=desc
```

---

## 13.3 HATEOAS Implementation

**Q: What is HATEOAS and how is it implemented?**

A: Hypermedia as the Engine of Application State - includes links in responses:

```java
@RestController
@RequestMapping("/api/v1")
public class UserController {
    
    @GetMapping("/users/{id}")
    public EntityModel<UserResponse> getUser(@PathVariable String id) {
        User user = userService.findById(id);
        
        UserResponse response = mapper.map(user, UserResponse.class);
        
        EntityModel<UserResponse> resource = EntityModel.of(response);
        resource.add(linkTo(methodOn(UserController.class).getUser(id)).withSelfRel());
        resource.add(linkTo(methodOn(AddressController.class).getAddresses(id)).withRel("addresses"));
        
        return resource;
    }
}
```

**Response:**
```json
{
  "userId": "123",
  "email": "user@example.com",
  "_links": {
    "self": {
      "href": "/api/v1/users/123"
    },
    "addresses": {
      "href": "/api/v1/users/123/addresses"
    }
  }
}
```

---

## 13.4 Rate Limiting

**Q: How is rate limiting implemented in the gateway?**

A: Using Redis-based rate limiter:

```java
@Component
public class RateLimiterFilter {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String clientId = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        String key = "rate_limit:" + clientId;
        
        return redisTemplate.opsForValue().increment(key)
            .flatMap(count -> {
                if (count == 1) {
                    redisTemplate.expire(key, Duration.ofMinutes(1));
                }
                
                if (count > 100) {  // 100 requests per minute
                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                    return exchange.getResponse().setComplete();
                }
                
                return chain.filter(exchange);
            });
    }
}
```

---

# 14. Docker and Kubernetes

## 14.1 Docker Configuration

**Q: How is Docker used in the project?**

A: Each service has a Dockerfile:

```dockerfile
# Build stage
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add maven && mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 14.2 Docker Compose

**Q: How is Docker Compose used?**

A: Infrastructure services:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_MULTIPLE_DATABASES: flipkart_user,flipkart_catalog
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"

volumes:
  postgres-data:
```

---

# 15. Database & JPA/Hibernate

## 15.1 Entity Relationships

**Q: Explain JPA entity relationships.**

A: One-to-One, One-to-Many, Many-to-Many:

```java
// One-to-One
@Entity
public class User {
    @Id
    private String userId;
    
    @OneToOne(mappedBy = "user")
    private UserProfile profile;
}

// One-to-Many
@Entity
public class User {
    @Id
    private String userId;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Address> addresses;
}

// Many-to-Many
@Entity
public class Product {
    @Id
    private String productId;
    
    @ManyToMany
    @JoinTable(
        name = "product_categories",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories;
}
```

---

## 15.2 Lazy vs Eager Loading

**Q: What is the difference between lazy and eager loading?**

A:

| Type | Behavior | Use Case |
|------|----------|----------|
| Eager | Loads immediately with parent | When always needed |
| Lazy | Loads on demand | Better performance |

```java
// Eager - loads addresses immediately
@OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
private List<Address> addresses;

// Lazy - loads when accessed (default)
@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
private List<Address> addresses;
```

---

## 15.3 N+1 Problem

**Q: What is N+1 problem and how to solve it?**

A: N+1 occurs when fetching entities with relationships:

```java
// Problem: Executes N+1 queries
List<User> users = userRepository.findAll();
for (User user : users) {
    System.out.println(user.getAddresses().size());  // N additional queries
}

// Solution 1: Join Fetch
@Query("SELECT u FROM User u LEFT JOIN FETCH u.addresses")
List<User> findAllWithAddresses();

// Solution 2: Entity Graph
@EntityGraph(attributePaths = {"addresses"})
List<User> findAll();

// Solution 3: Batch Fetching
@BatchSize(size = 10)
@OneToMany(mappedBy = "user")
private List<Address> addresses;
```

---

## 15.4 Hibernate Second-Level Cache

**Q: How is Hibernate second-level cache used?**

A:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        cache:
          use_second_level_cache: true
          region.factory_class: org.hibernate.cache.jcache.JCacheRegionFactory
```

```java
@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Product {
    @Id
    private String productId;
    
    @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
    private String name;
}
```

---

# 16. Testing

## 16.1 Unit Testing

**Q: How do you write unit tests?**

A: Using JUnit and Mockito:

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    void testFindByEmail_Success() {
        // Arrange
        User user = User.builder()
            .userId("123")
            .email("test@example.com")
            .build();
        
        when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
        
        // Act
        Optional<User> result = userService.findByEmail("test@example.com");
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
    }
}
```

---

## 16.2 Integration Testing

**Q: How do you write integration tests?**

A: Using @SpringBootTest:

```java
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testRegisterUser_Success() throws Exception {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
            .email("test@example.com")
            .password("password123")
            .firstName("John")
            .lastName("Doe")
            .build();
        
        mockMvc.perform(post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.email").value("test@example.com"));
    }
}
```

---

# 17. Performance Optimization

## 17.1 Connection Pooling

**Q: How is connection pooling optimized?**

A: HikariCP configuration:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      pool-name: FlipkartHikariCP
```

---

## 17.2 Query Optimization

**Q: How do you optimize database queries?**

A: Indexing strategies:

```java
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_created_at", columnList = "createdAt")
})
public class User {
    // Fields
}
```

---

# 18. Scenario-Based Questions

## 18.1 Handling High Concurrency

**Q: How would you handle high concurrency in e-commerce?**

A: Multiple strategies:

1. **Database connection pooling**
2. **Caching with Redis**
3. **Asynchronous processing**
4. **Load balancing**
5. **Circuit breakers**

```java
@Service
public class InventoryService {
    
    @Cacheable(value = "inventory", key = "#productId")
    public ProductInventory getInventory(String productId) {
        return inventoryRepository.findByProductId(productId);
    }
    
    @Transactional
    public void reserveStock(String productId, int quantity) {
        // Optimistic locking
        ProductInventory inventory = inventoryRepository.findByProductId(productId);
        
        if (inventory.getStock() < quantity) {
            throw new InsufficientStockException("Stock not available");
        }
        
        inventory.setStock(inventory.getStock() - quantity);
        inventoryRepository.save(inventory);
    }
}
```

---

## 18.2 Handling Partial Failures

**Q: How do you handle partial failures in distributed systems?**

A: Retry with exponential backoff + circuit breaker:

```java
@Retry(name = "paymentService", maxAttempts = 3)
@CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
public PaymentResponse processPayment(PaymentRequest request) {
    return paymentClient.process(request);
}

public PaymentResponse paymentFallback(PaymentRequest request, Exception e) {
    return PaymentResponse.builder()
        .status("PENDING")
        .message("Payment is being processed. Please check status later.")
        .build();
}
```

---

## 18.3 Designing for Scalability

**Q: How would you design for scalability?**

A:

- **Stateless services** - No session affinity
- **Database per service** - Data isolation
- **Caching** - Reduce DB load
- **Asynchronous** - Non-blocking
- **Auto-scaling** - Kubernetes HPA

---

*End of Interview Questions Document*