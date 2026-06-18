package br.com.v3.sdk.http;

import br.com.v3.sdk.api.ApplyClient;
import br.com.v3.sdk.api.Operation;
import br.com.v3.sdk.core.AccessTokenProvider;
import br.com.v3.sdk.core.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Generic HTTP transport for apply-style operations.
 */
public final class HttpApplyClient implements ApplyClient {
    private static final Logger logger = LoggerFactory.getLogger(HttpApplyClient.class);
    private final String baseUrl;
    private final AccessTokenProvider authService;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public HttpApplyClient(String baseUrl, AccessTokenProvider authService) {
        this(baseUrl, authService, new DefaultHttpClientFactory());
    }

    public HttpApplyClient(String baseUrl, AccessTokenProvider authService, HttpClientFactory httpClientFactory) {
        this.baseUrl = baseUrl;
        this.authService = authService;
        this.httpClient = httpClientFactory.createClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public <R> Result<R> apply(Operation<R> operation) {
        if (operation == null) {
            logger.warn("apply() called with null operation");
            return Result.failure("operation cannot be null");
        }

        String method = operation.method();
        if (method == null || method.trim().isEmpty()) {
            logger.warn("apply() called with empty method");
            return Result.failure("operation method is required");
        }

        String path = operation.path();
        if (path == null || path.trim().isEmpty()) {
            logger.warn("apply() called with empty path");
            return Result.failure("operation path is required");
        }

        Class<R> responseType = operation.responseType();
        if (responseType == null) {
            logger.warn("apply() called with null responseType");
            return Result.failure("operation responseType is required");
        }

        logger.debug("Initiating {} request to path: {}", method, path);
        return authService.getAccessToken().flatMap(token -> {
            String upperMethod = method.toUpperCase();
            if ("GET".equals(upperMethod)) {
                return executeGet(path, token, responseType);
            }
            if ("POST".equals(upperMethod)) {
                return executePost(path, operation.body(), token, responseType);
            }
            if ("PUT".equals(upperMethod)) {
                return executePut(path, operation.body(), token, responseType);
            }
            if ("DELETE".equals(upperMethod)) {
                return executeDelete(path, token, responseType);
            }
            logger.warn("Unsupported HTTP method: {}", method);
            return Result.failure("Unsupported method: " + method);
        });
    }

    private <T> Result<T> executeGet(String path, String token, Class<T> responseType) {
        try {
            RequestHeaders headers = RequestHeaders.json().authorization(token);
            logger.debug("Executing GET request to: {}{}", baseUrl, path);
            HttpResponse response = httpClient.get(baseUrl + path, headers);

            if (!response.isSuccess()) {
                logger.warn("GET request failed with status {}: {}", response.getStatusCode(), response.getBody());
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            logger.debug("GET request successful, parsing response");
            T result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("GET request error", e);
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executePost(String path, Object body, String token, Class<T> responseType) {
        try {
            String bodyJson = objectMapper.writeValueAsString(body);
            RequestHeaders headers = RequestHeaders.json().authorization(token);
            logger.debug("Executing POST request to: {}{}", baseUrl, path);
            logger.debug("POST request body: {}", bodyJson);
            HttpResponse response = httpClient.post(baseUrl + path, headers, bodyJson);

            if (!response.isSuccess()) {
                logger.warn("POST request failed with status {}: {}", response.getStatusCode(), response.getBody());
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            logger.debug("POST request successful, parsing response");
            T result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("POST request error", e);
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executePut(String path, Object body, String token, Class<T> responseType) {
        try {
            String bodyJson = objectMapper.writeValueAsString(body);
            RequestHeaders headers = RequestHeaders.json().authorization(token);
            logger.debug("Executing PUT request to: {}{}", baseUrl, path);
            HttpResponse response = httpClient.put(baseUrl + path, headers, bodyJson);

            if (!response.isSuccess()) {
                logger.warn("PUT request failed with status {}: {}", response.getStatusCode(), response.getBody());
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            logger.debug("PUT request successful, parsing response");
            T result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("PUT request error", e);
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executeDelete(String path, String token, Class<T> responseType) {
        try {
            RequestHeaders headers = RequestHeaders.json().authorization(token);
            logger.debug("Executing DELETE request to: {}{}", baseUrl, path);
            HttpResponse response = httpClient.delete(baseUrl + path, headers);

            if (!response.isSuccess()) {
                logger.warn("DELETE request failed with status {}: {}", response.getStatusCode(), response.getBody());
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            logger.debug("DELETE request successful, parsing response");
            T result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("DELETE request error", e);
            return Result.failure("Request failed: " + e.getMessage());
        }
    }
}
