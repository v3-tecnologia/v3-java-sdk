package com.v3.sdk.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * OAuth2 token response from the authentication service
 */
public class TokenResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("expires_in")
    private long expiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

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
        return expiresIn;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public boolean isExpired() {
        // Consider token expired if less than 10 seconds remaining
        long createdTime = System.currentTimeMillis();
        long expirationTime = createdTime + (expiresIn * 1000);
        return (expirationTime - System.currentTimeMillis()) < 10000;
    }

    @Override
    public String toString() {
        return "TokenResponse{" +
                "tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                '}';
    }
}
