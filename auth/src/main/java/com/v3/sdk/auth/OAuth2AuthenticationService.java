package com.v3.sdk.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.v3.sdk.core.Result;
import com.v3.sdk.http.DefaultHttpClientFactory;
import com.v3.sdk.http.HttpClient;
import com.v3.sdk.http.HttpClientFactory;
import com.v3.sdk.http.RequestHeaders;

/**
 * OAuth2 client credentials authentication service
 */
public class OAuth2AuthenticationService implements AuthenticationService {
    private final String clientId;
    private final String clientSecret;
    private final String tokenEndpoint;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private volatile TokenResponse cachedToken;
    private volatile long tokenFetchTime;

    public OAuth2AuthenticationService(String clientId, String clientSecret, String tokenEndpoint) {
        this(clientId, clientSecret, tokenEndpoint, new DefaultHttpClientFactory());
    }

    public OAuth2AuthenticationService(String clientId, String clientSecret, String tokenEndpoint,
                                       HttpClientFactory httpClientFactory) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.tokenEndpoint = tokenEndpoint;
        this.httpClient = httpClientFactory.createClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Result<String> getAccessToken() {
        // Return cached token if still valid
        if (isCachedTokenValid()) {
            return Result.success(cachedToken.getAccessToken());
        }
        return refreshToken();
    }

    @Override
    public Result<String> refreshToken() {
        try {
            String requestBody = buildTokenRequest();
            var headers = RequestHeaders.json();

            var response = httpClient.post(tokenEndpoint, headers, requestBody);

            if (!response.isSuccess()) {
                return Result.failure("Authentication failed: HTTP " + response.getStatusCode());
            }

            var token = objectMapper.readValue(response.getBody(), TokenResponse.class);
            this.cachedToken = token;
            this.tokenFetchTime = System.currentTimeMillis();

            return Result.success(token.getAccessToken());
        } catch (Exception e) {
            return Result.failure("Token refresh failed: " + e.getMessage());
        }
    }

    private boolean isCachedTokenValid() {
        return cachedToken != null && !cachedToken.isExpired();
    }

    private String buildTokenRequest() throws Exception {
        var node = objectMapper.createObjectNode();
        node.put("grant_type", "client_credentials");
        node.put("client_id", clientId);
        node.put("client_secret", clientSecret);
        return objectMapper.writeValueAsString(node);
    }
}
