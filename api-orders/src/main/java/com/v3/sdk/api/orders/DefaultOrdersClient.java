package com.v3.sdk.api.orders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.v3.sdk.auth.AuthenticationService;
import com.v3.sdk.core.Result;
import com.v3.sdk.api.orders.models.Order;
import com.v3.sdk.api.orders.models.OrderResponse;
import com.v3.sdk.http.DefaultHttpClientFactory;
import com.v3.sdk.http.HttpClient;
import com.v3.sdk.http.HttpClientFactory;
import com.v3.sdk.http.RequestHeaders;

/**
 * Default implementation of OrdersClient with typed commands
 */
public class DefaultOrdersClient implements OrdersClient {
    private final String baseUrl;
    private final AuthenticationService authService;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public DefaultOrdersClient(String baseUrl, AuthenticationService authService) {
        this(baseUrl, authService, new DefaultHttpClientFactory());
    }

    public DefaultOrdersClient(String baseUrl, AuthenticationService authService,
                              HttpClientFactory httpClientFactory) {
        this.baseUrl = baseUrl;
        this.authService = authService;
        this.httpClient = httpClientFactory.createClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Result<OrderResponse> create(Order order) {
        return authService.getAccessToken()
                .flatMap(token -> executePost("/orders", order, token, OrderResponse.class));
    }

    @Override
    public Result<Order> get(String orderId) {
        return authService.getAccessToken()
                .flatMap(token -> executeGet("/orders/" + orderId, token, Order.class));
    }

    @Override
    public Result<OrderResponse> update(String orderId, Order order) {
        return authService.getAccessToken()
                .flatMap(token -> executePut("/orders/" + orderId, order, token, OrderResponse.class));
    }

    @Override
    public Result<OrderResponse> delete(String orderId) {
        return authService.getAccessToken()
                .flatMap(token -> executeDelete("/orders/" + orderId, token, OrderResponse.class));
    }

    private <T> Result<T> executeGet(String path, String token, Class<T> responseType) {
        try {
            var headers = RequestHeaders.json().authorization(token);
            var response = httpClient.get(baseUrl + path, headers);

            if (!response.isSuccess()) {
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            var result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executePost(String path, Object body, String token, Class<T> responseType) {
        try {
            var bodyJson = objectMapper.writeValueAsString(body);
            var headers = RequestHeaders.json().authorization(token);
            var response = httpClient.post(baseUrl + path, headers, bodyJson);

            if (!response.isSuccess()) {
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            var result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executePut(String path, Object body, String token, Class<T> responseType) {
        try {
            var bodyJson = objectMapper.writeValueAsString(body);
            var headers = RequestHeaders.json().authorization(token);
            var response = httpClient.put(baseUrl + path, headers, bodyJson);

            if (!response.isSuccess()) {
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            var result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("Request failed: " + e.getMessage());
        }
    }

    private <T> Result<T> executeDelete(String path, String token, Class<T> responseType) {
        try {
            var headers = RequestHeaders.json().authorization(token);
            var response = httpClient.delete(baseUrl + path, headers);

            if (!response.isSuccess()) {
                return Result.failure("HTTP " + response.getStatusCode() + ": " + response.getBody());
            }

            var result = objectMapper.readValue(response.getBody(), responseType);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("Request failed: " + e.getMessage());
        }
    }
}
