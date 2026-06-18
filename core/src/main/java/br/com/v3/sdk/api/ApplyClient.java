package br.com.v3.sdk.api;

import br.com.v3.sdk.core.Result;

/**
 * Single-entry client contract inspired by apply-style APIs.
 */
public interface ApplyClient {
    <R> Result<R> apply(Operation<R> operation);
}
