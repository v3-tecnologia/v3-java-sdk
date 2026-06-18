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

Add the public SDK artifact to your `pom.xml`:

```xml
<dependency>
    <groupId>br.com.v3.sdk</groupId>
    <artifactId>v3-java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Basic Setup

### Setup: Create Your Client

```java
import br.com.v3.sdk.api.device.Device;
import br.com.v3.sdk.core.V3ClientFactory;
import br.com.v3.sdk.core.V3Environment;

String tenant = System.getenv("V3_TENANT");         // e.g., "acme"
String secret = System.getenv("V3_SECRET");

// That's it! All auth and network details are handled internally
var client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION);  // or SANDBOX, DEVELOPMENT
```

No need to manually create authentication services, configure token endpoints, or manage base URLs. The `V3ClientFactory.create()` method handles all that internally, making your code simpler and more maintainable.

## Creating Clients

### Simple Direct Client

```java
var client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION);
```

### With Custom Timeout

```java
var client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION,
    60);  // 60 second timeout (default: 30)
```

### Spring Boot Integration

```java
@Configuration
public class V3Configuration {
    
    @Bean
    public V3Client client(
            @Value("${v3.tenant}") String tenant,
            @Value("${v3.secret}") String secret,
            @Value("${v3.environment:PRODUCTION}") String environment) {
        
        return V3ClientFactory.create(
            tenant,
            secret,
            V3Environment.valueOf(environment));
    }
}
```

Use it in your service:

```java
@Service
public class OrderService {
    private final V3Client client;
    
    public OrderService(V3Client client) {
        this.client = client;
    }
    
    public void createOrder(String deviceId) {
        Device device = Device.of(client, deviceId);

        var order = new Order.Builder()
            .command(new RebootCommand.Builder().delay(10).build())
            .build();

        device.orders().apply(order)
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
Device device = Device.of(client, "device-001");
Result<Order> result = device.orders().get(orderId);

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
Result<Order> result = device.orders().get(orderId);

if (result.isSuccess()) {
    Order order = ((Result.Success<Order>) result).getValue();
    processOrder(order);
}
```

### Using getOrElse

```java
Order order = device.orders().get(orderId)
    .getOrElse(new Order.Builder().build());
// Returns default if failure
```

### Chaining Operations (flatMap)

```java
device.orders().get(orderId)
    .flatMap(order -> {
        var updatedOrder = new Order.Builder()
            .id(order.getId())
            .status("processing")
            .deviceId(order.getDeviceId())
            .command(order.getCommand())
            .build();
        return device.orders().update(orderId, updatedOrder);
    })
    .flatMap(response -> {
        return device.orders().get(response.getId());
    })
    .match(
        finalOrder -> System.out.println("Success: " + finalOrder),
        error -> System.err.println("Failed: " + error),
        errors -> System.err.println("Invalid: " + Arrays.toString(errors))
    );
```

### Mapping Results

```java
Result<String> orderIds = device.orders().get(orderId)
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
    .command(rebootCmd)
    .build();

Device device = Device.of(client, "device-001");

device.orders().apply(order)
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

Public Device operations keep client API single and fluent:

```java
Device device = Device.of(client, "device-001");

device.orders().apply(order);
device.orders().get(orderId);
device.orders().update(orderId, updatedOrder);
device.orders().delete(orderId);
```

### Get Order

```java
device.orders().get(orderId)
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

device.orders().update(orderId, updatedOrder)
    .match(
        response -> System.out.println("Updated: " + response.getId()),
        error -> System.err.println("Error: " + error),
        errors -> {}
    );
```

### Delete Order

```java
device.orders().delete(orderId)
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
Result<OrderResponse> result = device.orders().apply(invalidOrder);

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
    device.orders().get(id)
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
Result<Order> result = device.orders().get(id);
if (result.isFailure()) {
    result = device.orders().get(id); // Retry
}

// Fall back to default
Order order = device.orders().get(id)
    .getOrElse(new Order.Builder().build());

// Chain recovery
device.orders().get(primaryId)
    .flatMap(order -> {
        if (order == null) {
            return device.orders().get(fallbackId);
        }
        return Result.success(order);
    })
    .match(order -> process(order), error -> {}, errors -> {});
```

## Integration Patterns

### Async with CompletableFuture

```java
CompletableFuture.supplyAsync(() -> 
    device.orders().get(id)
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
Mono.defer(() -> Mono.fromFuture(
    device.orders().get(id).toCompletableFuture()
    ))
    .subscribe(order -> logger.info("Got: " + order));
```

`Result<T>` is synchronous by design. Use `toCompletableFuture()` to bridge into reactive APIs.

### With RxJava

```java
Single.fromFuture(device.orders().get(id).toCompletableFuture())
    .subscribe(
        order -> logger.info("Got: " + order.getId()),
        error -> logger.error("Failed", error)
    );
```

### Batch Operations

```java
List<String> orderIds = /* ... */;
Device device = Device.of(client, "device-001");
List<Order> orders = orderIds.stream()
    .map(id -> device.orders().get(id))
    .filter(Result::isSuccess)
    .map(result -> ((Result.Success<Order>) result).getValue())
    .collect(Collectors.toList());
```

### Exception Translation

```java
try {
    device.orders().apply(order)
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
export V3_TENANT=your_tenant
export V3_SECRET=your_secret
export V3_ENVIRONMENT=PRODUCTION
```

```java
var client = V3ClientFactory.create(
    System.getenv("V3_TENANT"),
    System.getenv("V3_SECRET"),
    V3Environment.fromString(System.getenv("V3_ENVIRONMENT"))
);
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
