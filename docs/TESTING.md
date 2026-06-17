# Testing Guide

## Test Strategy

The SDK follows a multi-layer testing approach:

- **Unit Tests**: Test individual components in isolation
- **Integration Tests**: Test component interactions
- **Example Tests**: Verify example applications work end-to-end

## Running Tests

### Run all tests
```bash
mvn test
```

### Run specific module tests
```bash
mvn test -pl core
mvn test -pl api-orders
```

### Run specific test class
```bash
mvn test -Dtest=ResultTest
```

### Generate coverage report
```bash
mvn test jacoco:report
# Coverage report: target/site/jacoco/index.html
```

## Test Categories

### Core Module

#### Result<T> Tests
- Success case
- Failure case
- Validation failure case
- Pattern matching
- map() operation
- flatMap() operation
- getOrElse() operation
- isSuccess() / isFailure()

Example test structure:
```java
@Test
public void testSuccess() {
    Result<String> result = Result.success("value");
    assertTrue(result.isSuccess());
    assertEquals("value", ((Result.Success<String>) result).getValue());
}

@Test
public void testFlatMap() {
    Result<Integer> result = Result.success(5)
        .flatMap(num -> Result.success(num * 2));
    
    result.match(
        value -> assertEquals(10, value.intValue()),
        error -> fail("Should succeed"),
        errors -> fail("Should succeed")
    );
}
```

#### Configuration Tests
- V3SdkOptions builder
- V3Environment enum
- Invalid configurations

### HTTP Module

#### HttpResponse Tests
- Status code classification (2xx, 4xx, 5xx)
- Header access
- Empty response handling

#### RequestHeaders Tests
- Header building
- Authorization header formatting
- Content-Type helpers
- Chaining

#### DefaultHttpClientFactory Tests
- Client creation
- GET/POST/PUT/DELETE operations
- Timeout handling
- Error responses

Example:
```java
@Test
public void testGetRequest() throws IOException {
    HttpClient client = new DefaultHttpClientFactory().createClient();
    RequestHeaders headers = RequestHeaders.json();
    
    HttpResponse response = client.get("https://api.example.com/test", headers);
    
    assertTrue(response.isSuccess());
    assertNotNull(response.getBody());
}
```

### Auth Module

#### OAuth2AuthenticationService Tests
- Token retrieval
- Token caching
- Token refresh on expiration
- Error handling
- Invalid credentials

Example:
```java
@Test
public void testTokenCaching() {
    AuthenticationService service = new OAuth2AuthenticationService(
        "id", "secret", "http://localhost:8080/token");
    
    Result<String> token1 = service.getAccessToken();
    Result<String> token2 = service.getAccessToken();
    
    // Verify second call uses cache (not making new request)
    assertTrue(token1.isSuccess());
    assertTrue(token2.isSuccess());
}
```

### API Modules

#### Orders Client Tests
- Create order
- Get order
- Update order
- Cancel order
- Error handling
- Authentication failure

Example:
```java
@Test
public void testCreateOrder() {
    // Mock auth service
    AuthenticationService mockAuth = mock(AuthenticationService.class);
    when(mockAuth.getAccessToken())
        .thenReturn(Result.success("test-token"));
    
    OrdersClient client = new DefaultOrdersClient(
        "http://localhost:8080", mockAuth);
    
    Order order = new Order.Builder()
        .deviceId("dev-001")
        .command("reboot")
        .build();
    
    Result<OrderResponse> result = client.createOrder(order);
    assertTrue(result.isSuccess());
}
```

## Mocking Strategy

### Using Mockito

```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.2.0</version>
    <scope>test</scope>
</dependency>
```

### Mock Authentication Service

```java
AuthenticationService mockAuth = mock(AuthenticationService.class);
when(mockAuth.getAccessToken())
    .thenReturn(Result.success("mock-token"));

OrdersClient client = new DefaultOrdersClient(baseUrl, mockAuth);
```

### Mock HTTP Client

```java
HttpClient mockHttp = mock(HttpClient.class);
HttpResponse mockResponse = new HttpResponse(
    200, 
    "{\"id\":\"123\",\"status\":\"created\"}", 
    ResponseHeaders.empty()
);
when(mockHttp.post(anyString(), any(), anyString()))
    .thenReturn(mockResponse);

HttpClientFactory factory = mock(HttpClientFactory.class);
when(factory.createClient()).thenReturn(mockHttp);

AuthenticationService auth = new OAuth2AuthenticationService(
    "id", "secret", "http://token", factory);
OrdersClient client = new DefaultOrdersClient(baseUrl, auth, factory);
```

## Integration Testing

### Testing with Real HTTP Server

For integration tests that need actual HTTP communication, use a test server:

```java
public class OrdersClientIntegrationTest {
    private static final int PORT = 8888;
    private OrdersClient client;
    
    @BeforeClass
    public static void startServer() {
        // Start test server
    }
    
    @Before
    public void setup() {
        AuthenticationService auth = new OAuth2AuthenticationService(
            "test-id", "test-secret", 
            "http://localhost:" + PORT + "/oauth2/token");
        client = new OrdersClientFactory(
            "http://localhost:" + PORT, auth).createClient();
    }
    
    @Test
    public void testEndToEnd() {
        // Test against real server
        Order order = new Order.Builder()
            .deviceId("integration-test")
            .command("test")
            .build();
        
        Result<OrderResponse> result = client.createOrder(order);
        assertTrue(result.isSuccess());
    }
}
```

## Test Data Builders

For consistent test data:

```java
public class TestDataBuilder {
    public static Order.Builder orderBuilder() {
        return new Order.Builder()
            .id("test-order-" + UUID.randomUUID())
            .deviceId("test-device")
            .command("test-command")
            .status("pending");
    }
    
    public static Order createTestOrder() {
        return orderBuilder().build();
    }
}

// Usage
@Test
public void test() {
    Order order = TestDataBuilder.createTestOrder();
    // ...
}
```

## Common Test Patterns

### Testing Result Success
```java
Result<T> result = operation();
assertTrue(result.isSuccess());
T value = ((Result.Success<T>) result).getValue();
assertEquals(expected, value);
```

### Testing Result Failure
```java
Result<T> result = operation();
assertTrue(result.isFailure());
```

### Testing Pattern Matching
```java
operation().match(
    value -> {
        assertEquals(expected, value);
        return null;
    },
    error -> fail("Should succeed"),
    errors -> fail("Should succeed")
);
```

### Testing Chained Operations
```java
operation1()
    .flatMap(v1 -> operation2(v1))
    .flatMap(v2 -> operation3(v2))
    .match(
        final -> assertEquals(expected, final),
        error -> fail("Chain failed"),
        errors -> fail("Chain failed")
    );
```

## Continuous Integration

### GitHub Actions Example

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '11'
      - run: mvn test
      - run: mvn jacoco:report
      - uses: codecov/codecov-action@v2
```

## Test Coverage Goals

- **Core**: > 90% coverage
- **HTTP**: > 85% coverage
- **Auth**: > 85% coverage
- **API Modules**: > 80% coverage
- **Overall**: > 85% coverage

## Troubleshooting Tests

### Test hangs
- Check timeout configurations
- Verify mock setup
- Check for blocking calls

### Port conflicts
- Use random ports in tests
- Check for leftover processes: `lsof -i :8888`

### Flaky tests
- Avoid timing dependencies
- Use proper synchronization
- Mock external services

### Mock issues
- Verify when() setup before calling
- Check argument matchers
- Use verify() to confirm calls

## Performance Testing

TODO: Add performance benchmarks with JMH

## Security Testing

- Never log credentials in tests
- Use fake credentials only
- Verify auth failures properly
- Test token expiration scenarios

## Last Updated
2026-06-17
