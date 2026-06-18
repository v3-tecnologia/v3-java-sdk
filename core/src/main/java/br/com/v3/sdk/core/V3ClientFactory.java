package br.com.v3.sdk.core;

import br.com.v3.sdk.api.ApplyClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.function.Function;

/**
 * Global SDK client factory.
 *
 * Core stays decoupled from domain modules by using a pluggable ApplyClient provider.
 */
public final class V3ClientFactory {
    private static final Logger logger = LoggerFactory.getLogger(V3ClientFactory.class);
    private static Function<Config, ApplyClient> provider;

    private V3ClientFactory() {
    }

    public static void registerProvider(Function<Config, ApplyClient> applyClientProvider) {
        provider = Objects.requireNonNull(
                applyClientProvider,
                "applyClientProvider cannot be null");
    }

    public static V3Client create(String tenant, String secret, V3Environment environment) {
        return create(tenant, secret, environment, 30);
    }

    public static V3Client create(String tenant, String secret, V3Environment environment, int requestTimeoutSeconds) {
        logger.debug("Creating V3Client for tenant: {}, environment: {}, timeout: {}s", tenant, environment, requestTimeoutSeconds);
        Function<Config, ApplyClient> resolvedProvider = resolveProvider();
        ApplyClient applyClient = resolvedProvider.apply(new Config(tenant, secret, environment, requestTimeoutSeconds));
        logger.debug("V3Client created successfully");
        return new V3Client(applyClient);
    }

    private static Function<Config, ApplyClient> resolveProvider() {
        if (provider != null) {
            return provider;
        }

        synchronized (V3ClientFactory.class) {
            if (provider != null) {
                return provider;
            }

            logger.debug("Resolving ApplyClientProvider via ServiceLoader");
            ServiceLoader<ApplyClientProvider> loader = ServiceLoader.load(ApplyClientProvider.class);
            for (ApplyClientProvider discoveredProvider : loader) {
                logger.info("Found ApplyClientProvider: {}", discoveredProvider.getClass().getName());
                provider = config -> discoveredProvider.create(config);
                return provider;
            }
        }

        logger.error("No ApplyClientProvider found. Ensure module v3-sdk-auth is on the classpath.");
        throw new IllegalStateException(
                "No ApplyClientProvider found. Ensure module v3-sdk-auth is on the classpath.");
    }

    /**
     * Immutable factory input config.
     */
    public static final class Config {
        private final String tenant;
        private final String secret;
        private final V3Environment environment;
        private final int requestTimeoutSeconds;

        public Config(String tenant, String secret, V3Environment environment, int requestTimeoutSeconds) {
            this.tenant = tenant;
            this.secret = secret;
            this.environment = environment;
            this.requestTimeoutSeconds = requestTimeoutSeconds;
        }

        public String tenant() {
            return tenant;
        }

        public String secret() {
            return secret;
        }

        public V3Environment environment() {
            return environment;
        }

        public int requestTimeoutSeconds() {
            return requestTimeoutSeconds;
        }
    }
}
