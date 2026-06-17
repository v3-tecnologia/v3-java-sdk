# SDK Usage Guide

## Table of Contents

1. [Installation](#installation)
2. [Basic Setup](#basic-setup)
3. [Creating Clients](#creating-clients)
4. [Working with Results](#working-with-results)
5. [Orders API](#orders-api)
6. [Error Handling](#error-handling)
7. [Integration Patterns](#integration-patterns)

## Installation

Add the modules you need to your `pom.xml`:

```xml
<!-- For Orders API -->
<dependency>
    <groupId>com.v3.sdk</groupId>
    <artifactId>v3-sdk-api-orders</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- If you need direct authentication control -->
<dependency>
    <groupId>com.v3.sdk</groupId>
    <artifactId>v3-sdk-auth</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- If you need custom HTTP implementations -->
<dependency>
    <groupId>com.v3.sdk</groupId>
    <artifactId>v3-sdk-http</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Basic Setup

### Setup: Create Your Client

```java
import com.v3.sdk.api.orders.OrdersClientFactory;
import com.v3.sdk.core.V3Environment;

String clientId = System.getenv("V3_CLIENT_ID");
String clientSecret = System.getenv("V3_CLIENT_SECRET");

// That's it! All auth and network details are handled internally
var ordersClient = OrdersClientFactory.create(
    clientId,
    clientSecret,
    V3Environment.PRODUCTION);  // or STAGING, DEVELOPMENT
```

No need to manually create authentication services, configure token endpoints, or manage base URLs. The `OrdersClientFactory.create()` method handles all that internally, making your code simpler and more maintainable.

## Creating Clients

### Simple Direct Client

```java
var ordersClient = OrdersClientFactory.create(
    clientId,
    clientSecret,
    V3Environment.PRODUCTION);
```

### With Custom Timeout

```java
var ordersClient = OrdersClientFactory.create(
    clientId,
    clientSecret,
    V3Environment.PRODUCTION,
    60);  // 60 second timeout (default: 30)
```

### Spring Boot Integration

```java
@Configuration
public class V3Configuration {
    
    @Bean
    public OrdersClient ordersClient(
            @Value("${v3.client-id}") String clientId,
            @Value("${v3.client-secret}") String clientSecret,
            @Value("${v3.environment:PRODUCTION}") String environment) {
        
        return OrdersClientFactory.create(
            clientId,
            clientSecret,
            V3Environment.valueOf(environment));
    }
}
```

Use it in your service:

```java
@Service
public class OrderService {
    private final OrdersClient ordersClient;
    
    public OrderService(OrdersClient ordersClient) {
        this.ordersClient = ordersClient;
    }
    
    public void createOrder(String deviceId, String command) {
        var order = new Order.Builder()
            .deviceId(deviceId)
            .command(command)
            .build();
        
        ordersClient.createOrder(order)
            .match(
                response -> logger.info("Created: " + response.getId()),
                error -> logger.error("Failed: " + error),
                errors -> logger.error("Validation: " + Arrays.toString(errors))
            );
    }
}
```

## Working with Results

All API methods return `Result<T>`. The Result type has three cases:

### Pattern Matching (Recommended)

```java
Result<Order> result = ordersClient.getOrder(orderId);

result.match(
    order -> {
        System.out.println("Order found: " + order.getId());
        return order;
    },
    error -> {
        System.err.println("Error: " + error);
        return null;
    },
    errors -> {
        System.err.println("Validation errors: ");
        for (String error : errors) {
            System.err.println("  - " + error);
        }
        return null;
    }
);
```

### Checking Success/Failure

```java
Result<Order> result = ordersClient.getOrder(orderId);

if (result.isSuccess()) {
    Order order = ((Result.Success<Order>) result).getValue();
    processOrder(order);
}
```

### Using getOrElse

```java
Order order = ordersClient.getOrder(orderId)
    .getOrElse(new Order.Builder().build());
// Returns default if failure
```

### Chaining Operations (flatMap)

```java
ordersClient.getOrder(orderId)
    .flatMap(order -> {
        order.setStatus("processing");
        return ordersClient.updateOrder(orderId, order);
    })
    .flatMap(response -> {
        var updatedOrder = new Order.Builder().id(response.getId()).build();
        return ordersClient.getOrder(response.getId());
    })
    .match(
        finalOrder -> System.out.println("Success: " + finalOrder),
        error -> System.err.println("Failed: " + error),
        errors -> System.err.println("Invalid: " + Arrays.toString(errors))
    );
```

### Mapping Results

```java
Result<String> orderIds = ordersClient.getOrder(orderId)
    .map(order -> order.getId());

orderIds.match(
    id -> System.out.println("ID: " + id),
    error -> System.err.println("Error: " + error),
    errors -> {}
);
```

## Orders API

### Create Order with Typed Command

```java
// Use typed command builder - type-safe!
var rebootCmd = new RebootCommand.Builder()
    .delay(10)
    .build();

var order = new Order.Builder()
    .deviceId("device-001")
    .command(rebootCmd)
    .build();

ordersClient.create(order)
    .match(
        response -> System.out.println("Created: " + response.getId()),
        error -> System.err.println("Error: " + error),
        errors -> {}
    );
```

### Available Typed Commands

```java
// Reboot with delay
var rebootCmd = new RebootCommand.Builder().delay(5).build();

// Configure audio
var audioCmd = new ConfigAudioCommand.Builder()
    .enabled(true)
    .globalVolume(75)
    .build();

// Add WiFi network
var wifiCmd = new AddWifiCommand.Builder()
    .ssid("MyNetwork")
    .password("SecurePassword123")
    .build();

// Request image
var imgCmd = new RequestImageCommand();

// Request video  
var videoCmd = new RequestVideoCommand();
```

### Generic API Methods

All clients use the same generic methods for consistency:

```java
// Create
ordersClient.create(order);
managementClient.create(device);
mediaClient.create(mediaFile);

// Retrieve
ordersClient.get(orderId);
managementClient.get(deviceId);
mediaClient.get(mediaId);

// Update
ordersClient.update(orderId, order);
managementClient.update(deviceId, device);
mediaClient.update(mediaId, mediaFile);

// Delete
ordersClient.delete(orderId);
managementClient.delete(deviceId);
mediaClient.delete(mediaId);
```

### Get Order

```java
ordersClient.get(orderId)
    .match(
        order -> {
            System.out.println("Order ID: " + order.getId());
            System.out.println("Status: " + order.getStatus());
            System.out.println("Device: " + order.getDeviceId());
            System.out.println("Command: " + order.getCommand().getType());
        },
        error -> System.err.println("Not found: " + error),
        errors -> {}
    );
```

### Update Order

```java
var updatedOrder = new Order.Builder()
    .id(orderId)
    .deviceId("device-002")
    .command(new RebootCommand.Builder().delay(20).build())
    .build();

ordersClient.update(orderId, updatedOrder)
    .match(
        response -> System.out.println("Updated: " + response.getId()),
        error -> System.err.println("Error: " + error),
        errors -> {}
    );
```

### Delete Order

```java
ordersClient.delete(orderId)
    .match(
        response -> System.out.println("Deleted: " + response.getId()),
        error -> System.err.println("Error: " + error),
        errors -> {}
    );
```

## Error Handling

### Validation Errors

Validation failures return specific error messages:

```java
Result<Order> result = ordersClient.createOrder(invalidOrder);

result.match(
    order -> {},
    error -> System.err.println("Single error: " + error),
    errors -> {
        System.err.println("Multiple validation errors:");
        for (String error : errors) {
            System.err.println("  • " + error);
        }
    }
);
```

### Network Errors

Network failures (timeouts, connection refused) return Failure:

```java
try {
    ordersClient.getOrder(id)
        .match(
            order -> handleOrder(order),
            error -> System.err.println("Network error: " + error),
            errors -> {}
        );
} catch (Exception e) {
    // Unexpected error
    logger.error("Unexpected exception", e);
}
```

### Recovery Patterns

```java
// Retry on transient failure
Result<Order> result = ordersClient.getOrder(id);
if (result.isFailure()) {
    result = ordersClient.getOrder(id); // Retry
}

// Fall back to default
Order order = ordersClient.getOrder(id)
    .getOrElse(new Order.Builder().build());

// Chain recovery
ordersClient.getOrder(primaryId)
    .flatMap(order -> {
        if (order == null) {
            return ordersClient.getOrder(fallbackId);
        }
        return Result.success(order);
    })
    .match(order -> process(order), error -> {}, errors -> {});
```

## Integration Patterns

### Async with CompletableFuture

```java
CompletableFuture.supplyAsync(() -> 
    ordersClient.getOrder(id)
).thenAccept(result -> 
    result.match(
        this::processOrder,
        this::logError,
        this::logValidation
    )
);
```

### With Reactor (Spring WebFlux)

```java
Mono.fromSupplier(() -> ordersClient.getOrder(id))
    .flatMap(result -> 
        result.isSuccess() 
            ? Mono.just(((Result.Success<Order>) result).getValue())
            : Mono.error(new RuntimeException("Failed"))
    )
    .subscribe(order -> logger.info("Got: " + order));
```

### Batch Operations

```java
List<String> orderIds = /* ... */;
List<Order> orders = orderIds.stream()
    .map(ordersClient::getOrder)
    .filter(Result::isSuccess)
    .map(result -> ((Result.Success<Order>) result).getValue())
    .collect(Collectors.toList());
```

### Exception Translation

```java
try {
    ordersClient.createOrder(order)
        .match(
            response -> handleSuccess(response),
            error -> {
                throw new OrderException("Create failed: " + error);
            },
            errors -> {
                throw new ValidationException(Arrays.asList(errors));
            }
        );
} catch (OrderException e) {
    logger.error("Order error", e);
    // Handle order-specific error
}
```

## Configuration via Environment Variables

```bash
export V3_CLIENT_ID=your_client_id
export V3_CLIENT_SECRET=your_client_secret
export V3_API_BASE_URL=https://api.v3.io
export V3_TOKEN_ENDPOINT=https://api.v3.io/oauth2/token
```

```java
var authService = new OAuth2AuthenticationService(
    System.getenv("V3_CLIENT_ID"),
    System.getenv("V3_CLIENT_SECRET"),
    System.getenv("V3_TOKEN_ENDPOINT")
);

var client = new OrdersClientFactory(
    System.getenv("V3_API_BASE_URL"),
    authService
).createClient();
```

## Logging

Add SLF4J/Logback to your project:

```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>2.0.7</version>
</dependency>
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.11</version>
</dependency>
```

Then create `logback.xml`:

```xml
<configuration>
    <appender name="console" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="console" />
    </root>
</configuration>
```

## Next Steps

- See [ARCHITECTURE.md](ARCHITECTURE.md) for design details
- Check [examples/](../examples/) for complete working examples
- Review [DEVELOPMENT.md](DEVELOPMENT.md) for contribution guidelines

## Best Practices

1. **Reuse clients**: Create once, use many times
2. **Handle all result cases**: Don't ignore errors silently
3. **Use fluent builders**: They're type-safe and readable
4. **Log appropriately**: Use logger for diagnostics
5. **Set timeouts**: Avoid infinite hangs
6. **Validate input**: Catch errors early
7. **Test error paths**: Not just the happy path

## Last Updated
2026-06-17
