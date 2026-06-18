package br.com.v3.sdk.auth;

import br.com.v3.sdk.core.Result;
import br.com.v3.sdk.http.DefaultHttpClientFactory;
import br.com.v3.sdk.http.HttpClient;
import br.com.v3.sdk.http.HttpClientFactory;
import br.com.v3.sdk.http.RequestHeaders;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * OAuth2 client credentials authentication service
 */
public class OAuth2AuthenticationService implements AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationService.class);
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
        logger.debug("OAuth2AuthenticationService initialized with endpoint: {}", tokenEndpoint);
    }

    @Override
    public Result<String> getAccessToken() {
        // Return cached token if still valid
        if (isCachedTokenValid()) {
            logger.debug("Returning cached access token");
            return Result.success(cachedToken.getAccessToken());
        }
        logger.debug("Cached token invalid or missing, refreshing...");
        return refreshToken();
    }

    @Override
    public Result<String> refreshToken() {
        try {
            logger.debug("Requesting new access token from: {}", tokenEndpoint);
            String requestBody = buildFormUrlEncodedBody();
            var headers = RequestHeaders.empty().contentType("application/x-www-form-urlencoded");

            var response = httpClient.post(tokenEndpoint, headers, requestBody);

            if (!response.isSuccess()) {
                logger.warn("Token refresh failed with HTTP {}: {}", response.getStatusCode(), response.getBody());
                return Result.failure("Authentication failed: HTTP " + response.getStatusCode());
            }

            var token = objectMapper.readValue(response.getBody(), TokenResponse.class);
            this.cachedToken = token;
            this.tokenFetchTime = System.currentTimeMillis();
            logger.info("Access token obtained successfully, expires in {} seconds", token.getExpiresIn());

            return Result.success(token.getAccessToken());
        } catch (Exception e) {
            logger.error("Token refresh error", e);
            return Result.failure("Token refresh failed: " + e.getMessage());
        }
    }

    private boolean isCachedTokenValid() {
        return cachedToken != null && !cachedToken.isExpired();
    }

    /**
     * Build form-urlencoded request body according to OAuth2 spec:
     * grant_type=client_credentials
     * scope=api:write openid
     * client_id=...
     * client_secret=...
     */
    private String buildFormUrlEncodedBody() {
        StringBuilder body = new StringBuilder();
        body.append("grant_type=").append(URLEncoder.encode("client_credentials", StandardCharsets.UTF_8));
        body.append("&client_id=").append(URLEncoder.encode(clientId, StandardCharsets.UTF_8));
        body.append("&client_secret=").append(URLEncoder.encode(clientSecret, StandardCharsets.UTF_8));
        body.append("&scope=").append(URLEncoder.encode("api:read api:write", StandardCharsets.UTF_8));
        return body.toString();
    }
}
