# V3 Java SDK

A fluent, modular Java SDK for the V3 API with minimal external dependencies and excellent integration with modern Java frameworks.

## Features

- **Fluent API**: Chainable, type-safe builders for constructing requests
- **Result Pattern**: Type-safe error handling without exception-based control flow
- **Modular Design**: Separate modules for core, auth, HTTP, and specific APIs
- **Minimal Dependencies**: Only Jackson for JSON (no Spring, no Guava, no other frameworks)
- **Java 8+ Compatible**: Compiled for Java 8, tested on Java 11+
- **Easy Integration**: Simple to use with Spring WebFlux, Micronaut, Quarkus, or standalone
- **Extensible**: Custom HTTP clients and authentication strategies can be plugged in

> **New in v1.1.1**: Simplified authentication! Just 3 lines to create a client with `OrdersClientFactory.create()`. [See what changed](SIMPLIFICATION_v1.1.1.md).

## Quick Start

### Installation

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>com.v3.sdk</groupId>
    <artifactId>v3-sdk-api-orders</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Basic Usage

```java
import com.v3.sdk.api.orders.OrdersClientFactory;
import com.v3.sdk.api.orders.models.Order;
import com.v3.sdk.api.orders.commands.RebootCommand;
import com.v3.sdk.core.V3Environment;

// SClient creation
String clientId = System.getenv("V3_CLIENT_ID");
String clientSecret = System.getenv("V3_CLIENT_SECRET");

var ordersClient = OrdersClientFactory.create(
    clientId,
    clientSecret,
    V3Environment.PRODUCTION);  // or STAGING, DEVELOPMENT

// Create typed command (not generic strings!)
var rebootCmd = new RebootCommand.Builder()
    .delay(10)
    .build();

// Use fluent API with typed Order
var order = new Order.Builder()
    .deviceId("device-001")
    .command(rebootCmd)  // Type-safe Command, not string payload!
    .build();

// Handle results with pattern matching using generic API
ordersClient.create(order)  // create() is generic across all APIs
    .match(
        response -> System.out.println("Created: " + response.getId()),
        error -> System.err.println("Error: " + error),
        errors -> System.err.println("Validation: " + Arrays.toString(errors))
    );
```

## Architecture

The SDK is organized into layers:

- **Core** (`v3-sdk-core`): Result<T> pattern, base configurations
- **HTTP** (`v3-sdk-http`): HTTP abstractions, Java 11 HttpClient implementation
- **Auth** (`v3-sdk-auth`): OAuth2 client credentials flow
- **APIs** (`v3-sdk-api-*`): Domain-specific clients (Orders, Management, Media)

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for detailed design documentation.

## Documentation

### Quick References
- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - Common code patterns (cheat sheet)
- **[DOCUMENTATION_GUIDE.md](DOCUMENTATION_GUIDE.md)** - Navigation guide for all docs
- **[VERSION_OVERVIEW.md](VERSION_OVERVIEW.md)** - Version history and comparison

### Getting Started
- **[docs/GUIDE.md](docs/GUIDE.md)** - Comprehensive usage guide with examples
- **[BEST_PRACTICES.md](BEST_PRACTICES.md)** - Recommended patterns and best practices

### Extension & Development  
- **[docs/ADDING_COMMANDS.md](docs/ADDING_COMMANDS.md)** - Create new command types
- **[docs/IMPLEMENTING_APIS.md](docs/IMPLEMENTING_APIS.md)** - Create new API clients
- **[DEVELOPMENT.md](DEVELOPMENT.md)** - Build and development setup

### Version Info
- **[SIMPLIFICATION_v1.1.1.md](SIMPLIFICATION_v1.1.1.md)** - Auth simplification details
- **[REFACTORING_LOG.md](REFACTORING_LOG.md)** - v1.0→v1.1 detailed changelog
- **[BEFORE_AFTER.md](BEFORE_AFTER.md)** - Visual code comparison

## Development

### Prerequisites

- Java 11+ (compatible with Java 8 runtime)
- Maven 3.6+
- Git

### Setup

```bash
git clone <repository-url>
cd v3-java-sdk
mvn clean install
```

### Building

```bash
# Build all modules
mvn clean package

# Build specific module
mvn clean package -pl core

# Run examples
mvn -pl examples/OrdersConsole.DirectClient exec:java
```

See [DEVELOPMENT.md](DEVELOPMENT.md) for comprehensive development guide.

## Project Structure

```
v3-java-sdk/
├── core/                      # Result<T>, base types, configurations
├── http/                      # HTTP abstractions and implementations
├── auth/                      # Authentication (OAuth2)
├── api-orders/               # Orders API client
├── api-management/           # Management API client
├── api-media/                # Media API client
├── examples/
│   └── OrdersConsole.DirectClient/    # Direct client example
├── docs/
│   ├── ARCHITECTURE.md       # Detailed architecture
│   ├── GUIDE.md              # Usage guide
│   └── TESTING.md            # Testing guide
└── pom.xml                   # Parent POM for all modules
```

## Key Concepts

### Typed Commands

All domain operations use typed command objects instead of generic strings:

```java
// ✓ Typed and type-safe
var rebootCmd = new RebootCommand.Builder().delay(10).build();
var audioCmd = new ConfigAudioCommand.Builder().enabled(true).globalVolume(75).build();
var wifiCmd = new AddWifiCommand.Builder().ssid("MyNet").password("pwd").build();

var order = new Order.Builder()
    .deviceId("dev-001")
    .command(rebootCmd)  // Type-safe!
    .build();
```

Benefits of typed commands:
- **Type Safety**: Compile-time checking, IDE autocomplete
- **Self-Documenting**: Clear what parameters each command accepts
- **Error Prevention**: Impossible to pass invalid configuration
- **Better IDE Support**: Full IntelliSense and refactoring

### Generic ClientApi Interface

All API clients implement the unified `ClientApi<T, R>` interface with standard methods:

```java
// Same methods for Orders, Management, Media clients!
ordersClient.create(order)        // Create new order
ordersClient.get(orderId)         // Retrieve order
ordersClient.update(orderId, order)  // Update order
ordersClient.delete(orderId)      // Delete order

// Management API uses same interface
managementClient.create(device)
managementClient.get(deviceId)
managementClient.update(deviceId, device)
managementClient.delete(deviceId)
```

Benefits:
- **Consistency**: Same API pattern across all SDK clients
- **Learnability**: Learn once, use everywhere
- **Extensibility**: New APIs follow the same pattern

### Result<T> Pattern

All API operations return `Result<T>` which can be:
- `Success<T>` - Successful result with value
- `Failure<T>` - Recoverable error with message
- `ValidationFailure<T>` - Validation error with multiple error messages

```java
var result = ordersClient.get(id);

// Pattern matching
result.match(
    order -> handleSuccess(order),
    error -> handleError(error),
    errors -> handleValidation(errors)
);

// Or use flatMap for chaining
var cmd = new RebootCommand.Builder().delay(5).build();
Result.success(new Order.Builder().deviceId("dev-1").command(cmd).build())
      .flatMap(order -> ordersClient.create(order))
      .map(response -> "Order " + response.getId() + " created")
      .getOrElse("Failed to create order");
```

### Fluent Builders

All models use fluent builders for construction:

```java
var order = new Order.Builder()
    .id(id)
    .deviceId("device-001")
    .command("reboot")
    .payload(payload)
    .build();
```

## Integration Examples

### Spring Boot / WebFlux

```java
@Configuration
public class V3SdkConfiguration {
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

### Micronaut

Similar dependency injection configuration using `@Factory` and `@Singleton` annotations.

### Standalone Usage

No Spring required - just instantiate directly:

```java
var client = OrdersClientFactory.create(
    clientId,
    clientSecret,
    V3Environment.PRODUCTION);
```

## Testing

Unit and integration tests are included. Run with:

```bash
mvn clean test
```

See [docs/TESTING.md](docs/TESTING.md) for testing strategy.

## SDK Clients

The SDK provides the following API clients, all implementing the generic `ClientApi` interface:

### Orders API

Create, retrieve, and manage orders with typed commands:

```java
// Create with type-safe command
var cmd = new RebootCommand.Builder().delay(10).build();
var order = new Order.Builder().deviceId("dev-001").command(cmd).build();
ordersClient.create(order);  // Generic create() method

// Get order
ordersClient.get(orderId);

// Update order  
ordersClient.update(orderId, order);

// Delete order
ordersClient.delete(orderId);
```

Available typed commands:
- `RebootCommand` - Device reboot with optional delay
- `ConfigAudioCommand` - Audio configuration (volume, enabled)
- `AddWifiCommand` - Add WiFi network (SSID, password)
- `RequestImageCommand` - Request device image
- `RequestVideoCommand` - Request device video
- Plus more domain-specific commands...

### Management API
- Device management (create, get, update, delete)
- Account management
- Billing and usage tracking
- (Implementation forthcoming)

### Media API
- Image streaming (create, get, update, delete)
- Video streaming
- Media playback
- (Implementation forthcoming)

## Configuration

Create a configuration object for SDK-wide settings:

```java
var options = new V3SdkOptions.Builder()
    .clientId(id)
    .clientSecret(secret)
    .environment("production")
    .timeoutSeconds(30)
    .maxRetries(3)
    .build();
```

## Performance Notes

- Token caching with automatic refresh
- Connection pooling via Java HttpClient
- Minimal object allocation
- No reflection-based JSON serialization (Jackson compiled mode)

## License

(To be specified)

## Support

For issues, questions, or contributions, please open an issue or pull request.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for version history.
