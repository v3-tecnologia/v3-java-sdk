package br.com.v3.sdk.core;

import br.com.v3.sdk.api.ApplyClient;
import br.com.v3.sdk.api.Operation;

/**
 * Unified SDK client entrypoint.
 */
public class V3Client {
    private final ApplyClient applyClient;

    public V3Client(ApplyClient applyClient) {
        this.applyClient = applyClient;
    }

    /**
     * Applies a typed operation.
     */
    public <R> Result<R> apply(Operation<R> operation) {
        return applyClient.apply(operation);
    }
}
