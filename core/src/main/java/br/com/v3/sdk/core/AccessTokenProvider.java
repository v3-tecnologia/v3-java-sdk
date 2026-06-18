package br.com.v3.sdk.core;

/**
 * Abstraction for components that can provide OAuth access tokens.
 */
public interface AccessTokenProvider {
    Result<String> getAccessToken();
}
