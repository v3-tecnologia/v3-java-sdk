package br.com.v3.sdk.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

/**
 * OAuth2 token response from the authentication service
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("active")
    private boolean active;
    @JsonProperty("account_id")
    private String accountId;

    @JsonProperty("tenant_id")
    private String tenantId;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("expires_in")
    private Long expiresIn;

    @JsonProperty("scope")
    private String scope;

    @JsonProperty("username")
    private String username;

    @JsonProperty("session_state")
    private String sessionState;

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("jti")
    private String jti;

    @JsonProperty("exp")
    private Long exp;

    @JsonProperty("iat")
    private Long iat;

    @JsonProperty("realm_access")
    private RealmAccess realmAccess;

    @JsonProperty("resource_access")
    private Object resourceAccess;

    // Fallback reference for providers that return expires_in but not exp
    private final long receivedAtEpochSeconds = Instant.now().getEpochSecond();

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RealmAccess {
        @JsonProperty("roles")
        private List<String> roles;

        public List<String> getRoles() {
            return roles;
        }
    }



    // Default constructor for Jackson
    public TokenResponse() {
    }

    public TokenResponse(String accessToken, String tokenType, long expiresIn) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        if (expiresIn != null) {
            return expiresIn;
        }
        if (exp != null) {
            long now = Instant.now().getEpochSecond();
            return Math.max(0, exp - now);
        }
        return 0;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public boolean isExpired() {
        // Consider token expired if less than 10 seconds remaining.
        if (exp != null) {
            return (exp - Instant.now().getEpochSecond()) < 10;
        }
        if (expiresIn != null) {
            long expiration = receivedAtEpochSeconds + expiresIn;
            return (expiration - Instant.now().getEpochSecond()) < 10;
        }
        return true;
    }

    @Override
    public String toString() {
        return "TokenResponse{" +
                "tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                '}';
    }
}