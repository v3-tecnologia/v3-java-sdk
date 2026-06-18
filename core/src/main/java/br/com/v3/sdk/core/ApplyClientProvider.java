package br.com.v3.sdk.core;

import br.com.v3.sdk.api.ApplyClient;

/**
 * SPI for creating ApplyClient instances from shared SDK config.
 */
public interface ApplyClientProvider {
    ApplyClient create(V3ClientFactory.Config config);
}
