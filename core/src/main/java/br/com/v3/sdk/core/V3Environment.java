package br.com.v3.sdk.core;

/**
 * V3 environment configuration with tenant-aware URL building
 */
public enum V3Environment {
    PRODUCTION(".v3control.com"),
    SANDBOX(".v3sandbox.com"),
    DEVELOPMENT("localhost:8080");

    private final String domain;

    V3Environment(String domain) {
        this.domain = domain;
    }

    /**
     * Build the base URL for this environment with the given tenant
     *
     * @param tenant The tenant name (e.g., "acme")
     * @return Base URL (e.g., "<a href="http://acme.v3sandbox.com">...</a>" for SANDBOX)
     */
    public String buildBaseUrl(String tenant) {
        if (tenant == null || tenant.trim().isEmpty()) {
            throw new IllegalArgumentException("Tenant name cannot be null or empty");
        }
        
        String scheme;
        if (this == DEVELOPMENT) {
            scheme = "http";
        } else {
            scheme = "https";
        }
        String host = tenant + domain;
        return scheme + "://" + host;
    }

    public static V3Environment fromString(String env) {
        try {
            return V3Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PRODUCTION;
        }
    }
}
