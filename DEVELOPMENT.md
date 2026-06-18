# Development Guide

## Prerequisites

- Java 11 or later
- Maven 3.6.0 or later
- Git

## Local Setup

```bash
# Clone the repository
git clone <repository-url>
cd v3-java-sdk

# Install dependencies and build
mvn clean install

# Run all tests
mvn test

# Build all artifacts
mvn package
```

## Project Structure

```
v3-java-sdk/
├── core/                      # Core abstractions (Result<T>, configurations)
├── http/                      # HTTP client abstraction and Java HttpClient impl
├── auth/                      # OAuth2 authentication service
├── api-orders/               # Orders API implementation
├── api-management/           # Management API (scaffold)
├── api-media/                # Media API (scaffold)
├── api-public/               # Public entity-first SDK module
├── examples/
│   └── orders-example/       # Direct usage example
├── docs/
│   ├── ARCHITECTURE.md       # Detailed architecture
│   ├── GUIDE.md              # API usage guide
│   └── TESTING.md            # Testing strategy
└── pom.xml                   # Parent/aggregator POM
```

## Building

### Build entire project
```bash
mvn clean package
```

### Build specific module
```bash
mvn -pl core clean package
mvn -pl api-orders clean package
```

### Build without tests
```bash
mvn clean package -DskipTests
```

## Running Examples

### Orders Console (Direct Client)
```bash
export V3_CLIENT_ID=your_client_id
export V3_CLIENT_SECRET=your_client_secret

mvn -pl examples/orders-example clean compile exec:java
```

## Coding Guidelines

### Java Version
- Write code compatible with Java 11+ runtime
- Compile with `-release 11` flag
- Use Java 11 features in implementation (var, java.net.http, etc.)

### Style & Standards
- Follow Oracle Java Style Guide
- Use meaningful variable names
- Document public APIs with JavaDoc
- Keep methods small and focused
- Prefer functional approaches (streams, lambdas)

### Error Handling
- Return `Result<T>` for expected failures
- Use exceptions only for unexpected conditions
- Catch and wrap checked exceptions in Result

### Testing
- Aim for >80% coverage
- Unit test all public APIs
- Integration tests for HTTP/Auth layers
- Test edge cases and error paths

## Module Responsibilities

### core
- Result<T> pattern implementation
- V3SdkOptions configuration builder
- V3Environment enum
- V3ApiClient interface

### http
- HttpClient abstraction
- HttpClientFactory interface
- DefaultHttpClientFactory (Java 11 HttpClient)
- RequestHeaders, ResponseHeaders builders

### auth
- AuthenticationService interface
- OAuth2AuthenticationService implementation
- TokenResponse model
- Token caching and refresh logic

### api-orders
- OrdersOperations typed operation builders
- Order and OrderResponse domain models
- Command models and builders for order payloads

### api-public
- Public entity-first API (Device, Driver, Fleet, Team)
- CreateOrderOptions and public-facing convenience methods
- Delegation layer over internal api-orders/api-management modules

### examples
- Demonstrates direct client usage
- Shows Result pattern usage
- Demonstrates fluent builders
- Example error handling

## Adding New Features

### Adding a New API Module

1. Create new folder: `api-{name}/`
2. Create `pom.xml` with dependencies on core, http, auth
3. Define operation builders in `src/main/java/br/com/v3/sdk/api/{name}/`
4. Define typed models and request/response objects
5. Create domain models in `models/` subfolder
6. Add provider wiring only if the module introduces new transport requirements
7. Add module to parent `pom.xml`

### Adding Domain Models

```java
public class Entity {
    private String id;
    
    private Entity(Builder builder) {
        this.id = builder.id;
    }
    
    public static class Builder {
        private String id;
        
        public Builder id(String id) {
            this.id = id;
            return this;
        }
        
        public Entity build() {
            return new Entity(this);
        }
    }
}
```

## Dependency Management

Current dependencies (minimal):
- **Jackson** 2.15.2 - JSON serialization
- **JUnit** 4.13.2 - Testing (test scope)

No other external dependencies. Additional dependencies should be avoided or must be justified.

## Maven Profiles

Future profiles may include:
- `integration-tests` - Run integration tests
- `release` - Generate release artifacts
- `coverage` - Generate code coverage reports

## Debugging

### In IDE
- Import project as Maven project
- Set breakpoints in IDE
- Run tests in debug mode

### Manual test
```bash
mvn clean compile -pl core
mvn exec:java -Dexec.mainClass="br.com.v3.sdk.examples.App"
```

## Git Workflow

1. Create feature branch: `git checkout -b feature/description`
2. Make changes, commit frequently: `git commit -m "feat: description"`
3. Push to remote: `git push origin feature/description`
4. Create pull request
5. Merge after review

## Version Management

Current version: `1.0.0` (in parent pom.xml)

For releases:
```bash
mvn versions:set -DnewVersion=1.0.1
mvn clean deploy
```

## Troubleshooting

### Maven not found
```bash
# Check if Maven is installed
mvn --version

# Linux/Mac
brew install maven  # macOS
apt-get install maven  # Debian/Ubuntu

# Or download from https://maven.apache.org/
```

### Compilation errors with Java version
```bash
# Set correct Java version
export JAVA_HOME=/path/to/java11
mvn --version  # Should show Java 11+
```

### Clean build if dependencies seem wrong
```bash
rm -rf ~/.m2/repository/com/v3/sdk/
mvn clean install
```

## Performance Testing

TODO: Add profiling and performance benchmarks

## Continuous Integration

TODO: Add CI/CD pipeline configuration (GitHub Actions, etc.)

## Documentation

- Keep JavaDoc up-to-date with code changes
- Update architecture docs when major changes are made
- Add examples for new features
- Keep this DEVELOPMENT.md in sync with changes

## Last Updated
2026-06-17
