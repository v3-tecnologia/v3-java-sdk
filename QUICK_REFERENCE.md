# V3 Java SDK - Quick Reference (Cheat Sheet)

## Client Creation

### Standard Initialization
```java
OrdersClient client = OrdersClientFactory.create(
    clientId, 
    clientSecret, 
    V3Environment.PRODUCTION);
```

### With Custom Timeout
```java
OrdersClient client = OrdersClientFactory.create(
    clientId, 
    clientSecret, 
    V3Environment.PRODUCTION, 
    60);  // 60 second timeout
```

### Spring Boot
```java
@Bean
public OrdersClient ordersClient(
        @Value("${v3.client-id}") String clientId,
        @Value("${v3.client-secret}") String clientSecret) {
    return OrdersClientFactory.create(clientId, clientSecret, V3Environment.PRODUCTION);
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

### Image Request
```java
var cmd = new RequestImageCommand.Builder().build();
```

### Video Request
```java
var cmd = new RequestVideoCommand.Builder().build();
```

---

## Order Operations

### Create Order
```java
var order = new Order.Builder()
    .deviceId("device-001")
    .command(cmd)
    .build();

client.create(order).match(
    response -> System.out.println("Created: " + response.getId()),
    error -> System.err.println("Error: " + error),
    errors -> System.err.println("Validation failed")
);
```

### Get Order
```java
client.get(orderId).match(
    order -> System.out.println("Got: " + order.getId()),
    error -> System.err.println("Not found"),
    errors -> {}
);
```

### Update Order
```java
client.update(orderId, newOrder).match(
    response -> System.out.println("Updated"),
    error -> System.err.println("Error"),
    errors -> {}
);
```

### Delete Order
```java
client.delete(orderId).match(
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
client.create(order)
    .flatMap(response -> client.get(response.getId()))
    .map(retrieved -> "ID: " + retrieved.getId())
    .match(
        msg -> System.out.println(msg),
        error -> System.err.println(error),
        errors -> {}
    );
```

### Convert Result
```java
Result.success(value)        // Create success
Result.failure("error msg")  // Create failure
Result.validation(["err1", "err2"])  // Validation failure
```

---

## Environment Variables

### Required
```bash
export V3_CLIENT_ID="your-client-id"
export V3_CLIENT_SECRET="your-client-secret"
```

### Optional
```bash
export V3_ENVIRONMENT="PRODUCTION"  # PRODUCTION, STAGING, DEVELOPMENT
```

### Spring Properties
```properties
v3.client-id=your-id
v3.client-secret=your-secret
v3.environment=PRODUCTION
```

---

## Common Patterns

### Reuse Clients
```java
// ✅ Create once
OrdersClient client = OrdersClientFactory.create(...);

// Use many times
client.create(order1);
client.create(order2);
client.get(id);
```

### Error Handling
```java
// ✅ Distinguish error types
result.match(
    success -> logger.info("Done: " + success),
    error -> logger.error("API error: " + error),      // Network/server
    errors -> logger.warn("Validation: " + errors)     // Input validation
);
```

### Building Commands Safely
```java
// ✅ Create helper methods
private RebootCommand createRebootCmd(Device device) {
    return new RebootCommand.Builder()
        .delay(calculateDelay(device))
        .build();
}
```

### Batch Operations
```java
// ✅ Process many orders
List<OrderResponse> responses = orders.stream()
    .map(client::create)
    .filter(Result::isSuccess)
    .map(r -> ((Result.Success<OrderResponse>) r).getValue())
    .collect(Collectors.toList());
```

---

## Available Commands

| Command | Parameters | Use Case |
|---------|-----------|----------|
| RebootCommand | delay (int) | Reboot device with delay |
| ConfigAudioCommand | enabled (bool), globalVolume (int) | Audio settings |
| AddWifiCommand | ssid, password | Add WiFi network |
| RequestImageCommand | (none) | Request current image |
| RequestVideoCommand | (none) | Request video stream |

---

## Environments

| Environment | URL | Use |
|-------------|-----|-----|
| PRODUCTION | https://api.v3.io | Real deployments |
| STAGING | https://staging-api.v3.io | Testing/QA |
| DEVELOPMENT | http://localhost:8080 | Local dev |

---

## Testing

### Mock Client
```java
OrdersClient mockClient = mock(OrdersClient.class);
when(mockClient.create(any()))
    .thenReturn(Result.success(new OrderResponse("123", "created")));
```

### Test Commands
```java
@Test
public void testRebootCommand() {
    var cmd = new RebootCommand.Builder().delay(5).build();
    assertEquals("REBOOT", cmd.getType());
    assertEquals(5, cmd.getDelay().intValue());
}
```

---

## Documentation

| Resource | Purpose |
|----------|---------|
| [README.md](README.md) | Overview & quick start |
| [docs/GUIDE.md](docs/GUIDE.md) | Comprehensive guide |
| [BEST_PRACTICES.md](BEST_PRACTICES.md) | Best practices |
| [docs/ADDING_COMMANDS.md](docs/ADDING_COMMANDS.md) | Create new commands |
| [SIMPLIFICATION_v1.1.1.md](SIMPLIFICATION_v1.1.1.md) | Auth changes |

---

## Version Info

- **Current**: v1.1.1
- **Java**: 8+ (compile with 11+)
- **Dependencies**: Jackson only

---

## Need Help?

1. **Quick questions**: See this cheat sheet
2. **How-to**: Check [docs/GUIDE.md](docs/GUIDE.md)
3. **Best practices**: Read [BEST_PRACTICES.md](BEST_PRACTICES.md)
4. **Add features**: Follow [docs/ADDING_COMMANDS.md](docs/ADDING_COMMANDS.md)
5. **Upgrading**: Read [SIMPLIFICATION_v1.1.1.md](SIMPLIFICATION_v1.1.1.md)

---

**Last updated**: June 17, 2026 | **Version**: 1.1.1
