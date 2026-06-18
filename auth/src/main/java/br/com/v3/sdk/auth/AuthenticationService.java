package br.com.v3.sdk.auth;

import br.com.v3.sdk.core.AccessTokenProvider;
import br.com.v3.sdk.core.Result;

/**
 * Authentication service for OAuth2 client credentials flow
 */
public interface AuthenticationService extends AccessTokenProvider {
    /**
     * Retrieves valid access token, refreshing if necessary
     */
    Result<String> getAccessToken();

    /**
     * Forces a token refresh
     */
    Result<String> refreshToken();
}
