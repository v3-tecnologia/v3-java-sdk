# V3 Java SDK

A fluent, modular Java SDK for the V3 API with minimal external dependencies and excellent integration with modern Java frameworks.

> **Note**: Client creation now requires tenant name. See [TENANT_AWARE_CONFIGURATION.md](docs/TENANT_AWARE_CONFIGURATION.md) for details on how URLs are built dynamically based on your tenant.

## Features

- **Fluent API**: Chainable, type-safe builders for constructing requests
- **Result Pattern**: Type-safe error handling without exception-based control flow
- **Modular Design**: Separate modules for core, auth, HTTP, and specific APIs
- **Minimal Dependencies**: Only Jackson for JSON (no Spring, no Guava, no other frameworks)
- **Java 11+ Compatible**: Uses Java 11 HttpClient and modern Java APIs
- **Easy Integration**: Simple to use with Spring WebFlux, Micronaut, Quarkus, or standalone
- **Extensible**: Custom HTTP clients and authentication strategies can be plugged in
- **Tenant-Aware**: Dynamically builds URLs based on environment (PRODUCTION, SANDBOX, DEVELOPMENT) and tenant

## Quick Start

### Installation

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>br.com.v3.sdk</groupId>
    <artifactId>v3-java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Basic Usage

```java
import br.com.v3.sdk.api.device.Device;
import br.com.v3.sdk.api.orders.models.Order;
import br.com.v3.sdk.api.orders.commands.RebootCommand;
import br.com.v3.sdk.core.V3ClientFactory;
import br.com.v3.sdk.core.V3Environment;

// Simple client creation - auth is handled internally
String tenant = System.getenv("V3_TENANT");         // e.g., "acme"
String secret = System.getenv("V3_SECRET");

var client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION);  // or SANDBOX, DEVELOPMENT

// Create typed command
var rebootCmd = new RebootCommand.Builder()
    .delay(10)
    .build();

Device device = Device.of(client, "device-001");

// Use fluent public API with typed Order
var order = new Order.Builder()
    .command(rebootCmd)  // Type-safe Command, not string payload!
    .build();

// Handle results with pattern matching
device.orders().apply(order)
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
- **Public SDK** (`v3-java-sdk`): Entity-first public API (Device, Driver, Fleet, Team)
- **APIs** (`v3-sdk-api-*`): Domain-specific clients (Orders, Management, Media)

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for detailed design documentation.

## Documentation

### Quick References
- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - Common code patterns (cheat sheet)

### Getting Started
- **[docs/GUIDE.md](docs/GUIDE.md)** - Comprehensive usage guide with examples

### Extension & Development  
- **[docs/ADDING_COMMANDS.md](docs/ADDING_COMMANDS.md)** - Create new command types
- **[DEVELOPMENT.md](DEVELOPMENT.md)** - Build and development setup

## Development

### Prerequisites

- Java 11+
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
mvn -pl examples/orders-example exec:java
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
├── api-public/               # Public entity-first SDK module (v3-java-sdk artifact)
├── examples/
│   └── orders-example/       # Direct client example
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

var order = new Order.Builder().command(rebootCmd).build();
```

Benefits of typed commands:
- **Type Safety**: Compile-time checking, IDE autocomplete
- **Self-Documenting**: Clear what parameters each command accepts
- **Error Prevention**: Impossible to pass invalid configuration
- **Better IDE Support**: Full IntelliSense and refactoring

### Unified public API

Public integrations should use entities and facades (for example, `Device`):

```java
Device device = Device.of(client, deviceId);
device.orders().apply(order);
device.orders().get(orderId);
device.orders().update(orderId, order);
device.orders().delete(orderId);
```

Benefits:
- **Consistency**: One execution model across APIs
- **Composability**: Works naturally with `map/flatMap/match`
- **Extensibility**: New operations fit existing flow without expanding client surface

### Result<T> Pattern

All API operations return `Result<T>` which can be:
- `Success<T>` - Successful result with value
- `Failure<T>` - Recoverable error with message
- `ValidationFailure<T>` - Validation error with multiple error messages

```java
var device = Device.of(client, "dev-1");
var result = device.orders().get(id);

// Pattern matching
result.match(
    order -> handleSuccess(order),
    error -> handleError(error),
    errors -> handleValidation(errors)
);

// Or use flatMap for chaining
var cmd = new RebootCommand.Builder().delay(5).build();
Result.success(new Order.Builder().command(cmd).build())
    .flatMap(order -> device.orders().apply(order))
      .map(response -> "Order " + response.getId() + " created")
      .getOrElse("Failed to create order");
```

### Fluent Builders

All models use fluent builders for construction:

```java
var order = new Order.Builder()
    .id(id)
    .deviceId("device-001")
    .command(new RebootCommand.Builder().delay(10).build())
    .build();
```

## Integration Examples

### Spring Boot / WebFlux

```java
@Configuration
public class V3SdkConfiguration {
    @Bean
    public V3Client v3Client(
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

### Micronaut

Similar dependency injection configuration using `@Factory` and `@Singleton` annotations.

### Standalone Usage

No Spring required - just instantiate directly:

```java
var client = V3ClientFactory.create(
    tenant,
    secret,
    V3Environment.PRODUCTION);
```

## Testing

Unit and integration tests are included. Run with:

```bash
mvn clean test
```

See [docs/TESTING.md](docs/TESTING.md) for testing strategy.

## SDK Clients

The SDK provides typed operations for each API module, all executed through `V3Client.apply(...)`.

### Orders API

Create, retrieve, and manage orders with typed commands:

```java
// Create with type-safe command through public Device API
var cmd = new RebootCommand.Builder().delay(10).build();
var order = new Order.Builder().command(cmd).build();
var device = Device.of(client, "dev-001");
device.orders().apply(order);
device.orders().get(orderId);
device.orders().update(orderId, order);
device.orders().delete(orderId);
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

Create your client from tenant, secret, and environment:

```java
var client = V3ClientFactory.create(
    System.getenv("V3_TENANT"),
    System.getenv("V3_SECRET"),
    V3Environment.PRODUCTION,
    30
);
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
