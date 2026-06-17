package com.v3.sdk.auth;

import com.v3.sdk.core.Result;

/**
 * Authentication service for OAuth2 client credentials flow
 */
public interface AuthenticationService {
    /**
     * Retrieves valid access token, refreshing if necessary
     */
    Result<String> getAccessToken();

    /**
     * Forces a token refresh
     */
    Result<String> refreshToken();
}
