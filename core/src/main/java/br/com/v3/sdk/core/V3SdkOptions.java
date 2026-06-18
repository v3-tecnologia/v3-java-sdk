package br.com.v3.sdk.core;

/**
 * Configuration container for SDK options.
 * Holds authentication, environment, and network settings.
 */
public class V3SdkOptions {
    private final String clientId;
    private final String clientSecret;
    private final String environment;
    private final int timeoutSeconds;
    private final int maxRetries;

    private V3SdkOptions(Builder builder) {
        this.clientId = builder.clientId;
        this.clientSecret = builder.clientSecret;
        this.environment = builder.environment;
        this.timeoutSeconds = builder.timeoutSeconds;
        this.maxRetries = builder.maxRetries;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getEnvironment() {
        return environment;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Fluent builder for V3SdkOptions
     */
    public static class Builder {
        private String clientId;
        private String clientSecret;
        private String environment = "production";
        private int timeoutSeconds = 30;
        private int maxRetries = 3;

        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder clientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        public Builder environment(String environment) {
            this.environment = environment;
            return this;
        }

        public Builder timeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Result<V3SdkOptions> build() {
            if (clientId == null || clientId.isEmpty()) {
                return Result.validationFailure("clientId is required");
            }
            if (clientSecret == null || clientSecret.isEmpty()) {
                return Result.validationFailure("clientSecret is required");
            }
            return Result.success(new V3SdkOptions(this));
        }
    }
}
