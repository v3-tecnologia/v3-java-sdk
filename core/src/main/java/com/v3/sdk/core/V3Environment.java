package com.v3.sdk.core;

/**
 * V3 environment configuration
 */
public enum V3Environment {
    PRODUCTION("https://api.v3.io"),
    STAGING("https://staging-api.v3.io"),
    DEVELOPMENT("http://localhost:8080");

    private final String baseUrl;

    V3Environment(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public static V3Environment fromString(String env) {
        try {
            return V3Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PRODUCTION;
        }
    }
}
