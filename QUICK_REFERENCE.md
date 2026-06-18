# V3 Java SDK - Quick Reference

## Client Creation

### Standard Initialization
```java
import br.com.v3.sdk.core.V3Client;
import br.com.v3.sdk.core.V3ClientFactory;
import br.com.v3.sdk.core.V3Environment;

V3Client client = V3ClientFactory.create(
    tenant,                     // e.g., "acme"
    secret,
    V3Environment.SANDBOX       // or PRODUCTION, DEVELOPMENT
);
```

### With Custom Timeout
```java
V3Client client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION,
    60   // 60 second timeout
);
```

### Spring Boot
```java
@Bean
public V3Client v3Client(
        @Value("${v3.tenant}") String tenant,
        @Value("${v3.secret}") String secret,
        @Value("${v3.environment:PRODUCTION}") String environment) {
    return V3ClientFactory.create(
        tenant,
        secret,
        V3Environment.valueOf(environment)
    );
}
```

---

## Creating Commands

### Reboot
```java
var cmd = new RebootCommand.Builder()
    .delay(10)
    .build();
```

### Audio Config
```java
var cmd = new ConfigAudioCommand.Builder()
    .enabled(true)
    .globalVolume(75)
    .build();
```

### WiFi
```java
var cmd = new AddWifiCommand.Builder()
    .ssid("NetworkName")
    .password("SecurePass123")
    .build();
```

---

## Order Operations

### Device-Scoped Wrapper (Recommended)
```java
import br.com.v3.sdk.api.device.Device;

Device device = Device.of(client, "device-001");

var order = new Order.Builder()
    .command(cmd)
    .build();

device.orders().apply(order).match(
    response -> System.out.println("Created: " + response.getId()),
    error -> System.err.println("Error: " + error),
    errors -> System.err.println("Validation failed")
);
```

### Get Order
```java
device.orders().get(orderId).match(
    order -> System.out.println("Got: " + order.getId()),
    error -> System.err.println("Not found"),
    errors -> {}
);
```

### Update Order
```java
device.orders().update(orderId, newOrder).match(
    response -> System.out.println("Updated"),
    error -> System.err.println("Error"),
    errors -> {}
);
```

### Delete Order
```java
device.orders().delete(orderId).match(
    response -> System.out.println("Deleted"),
    error -> System.err.println("Error"),
    errors -> {}
);
```

---

## Result Pattern

### Extract Success
```java
result.match(
    data -> doSomething(data),
    error -> {},
    errors -> {}
);
```

### Chain Operations
```java
device.orders().apply(order)
    .flatMap(response -> device.orders().get(response.getId()))
    .map(retrieved -> "ID: " + retrieved.getId())
    .match(
        msg -> System.out.println(msg),
        error -> System.err.println(error),
        errors -> {}
    );
```

### Convert Result
```java
Result.success(value);                  // Create success
Result.failure("error msg");          // Create failure
Result.validationFailure("err1");     // Validation failure
```

### Bridge to Reactive APIs
```java
Mono.fromFuture(device.orders().get(orderId).toCompletableFuture())
    .subscribe(order -> System.out.println(order.getId()));
```

---

## Environment Variables

### Required
```bash
export V3_TENANT="golfleet"
export V3_SECRET="your-secret"
```

### Optional
```bash
export V3_ENVIRONMENT="PRODUCTION"  # PRODUCTION, SANDBOX, DEVELOPMENT
```

---

## Common Patterns

### Reuse Client
```java
V3Client client = V3ClientFactory.create(...);

Device device1 = Device.of(client, "device-001");
Device device2 = Device.of(client, "device-002");

device1.orders().apply(order1);
device2.orders().apply(order2);
device1.orders().get(id);
```

### Batch Operations
```java
List<OrderResponse> responses = orders.stream()
    .map(order -> device.orders().apply(order))
    .filter(Result::isSuccess)
    .map(r -> ((Result.Success<OrderResponse>) r).getValue())
    .collect(Collectors.toList());
```

---

## Environments

| Environment | URL | Use |
|-------------|-----|-----|
| PRODUCTION | https://{tenant}.v3control.com | Real deployments |
| SANDBOX | https://{tenant}.v3sandbox.com | Testing/QA |
| DEVELOPMENT | http://localhost:8080 | Local dev |

---

## Version Info

- Current: v1.1.1
- Java: 11+
- Dependencies: Jackson only

---

Last updated: June 17, 2026 | Version: 1.1.1
