package com.v3.sdk.api.orders;

import com.v3.sdk.auth.AuthenticationService;
import com.v3.sdk.auth.OAuth2AuthenticationService;
import com.v3.sdk.core.V3Environment;
import com.v3.sdk.http.DefaultHttpClientFactory;
import com.v3.sdk.http.HttpClientFactory;

/**
 * Factory for creating OrdersClient instances
 */
public class OrdersClientFactory {
    private final String baseUrl;
    private final AuthenticationService authService;
    private final HttpClientFactory httpClientFactory;

    public OrdersClientFactory(String baseUrl, AuthenticationService authService) {
        this(baseUrl, authService, null);
    }

    public OrdersClientFactory(String baseUrl, AuthenticationService authService,
                              HttpClientFactory httpClientFactory) {
        this.baseUrl = baseUrl;
        this.authService = authService;
        this.httpClientFactory = httpClientFactory;
    }

    public OrdersClient createClient() {
        if (httpClientFactory != null) {
            return new DefaultOrdersClient(baseUrl, authService, httpClientFactory);
        }
        return new DefaultOrdersClient(baseUrl, authService);
    }

    /**
     * Create an OrdersClient with simplified configuration
     * 
     * @param clientId OAuth2 client ID
     * @param clientSecret OAuth2 client secret
     * @param environment V3 environment (PRODUCTION, STAGING, DEVELOPMENT)
     * @return Configured OrdersClient ready to use
     */
    public static OrdersClient create(String clientId, String clientSecret, V3Environment environment) {
        return create(clientId, clientSecret, environment, 30);
    }

    /**
     * Create an OrdersClient with simplified configuration and custom timeout
     * 
     * @param clientId OAuth2 client ID
     * @param clientSecret OAuth2 client secret
     * @param environment V3 environment (PRODUCTION, STAGING, DEVELOPMENT)
     * @param requestTimeoutSeconds HTTP request timeout in seconds (default: 30)
     * @return Configured OrdersClient ready to use
     */
    public static OrdersClient create(String clientId, String clientSecret, 
                                      V3Environment environment, int requestTimeoutSeconds) {
        String baseUrl = environment.getBaseUrl();
        String tokenEndpoint = baseUrl + "/oauth2/token";
        HttpClientFactory httpClientFactory = new DefaultHttpClientFactory(requestTimeoutSeconds);
        AuthenticationService authService = new OAuth2AuthenticationService(
            clientId, clientSecret, tokenEndpoint, httpClientFactory);
        
        return new OrdersClientFactory(baseUrl, authService, httpClientFactory).createClient();
    }
}
