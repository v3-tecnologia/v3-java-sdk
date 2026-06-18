package br.com.v3.sdk.api;

import br.com.v3.sdk.core.Result;

/**
 * Generic client API contract shared across SDK modules.
 *
 * @param <T> entity type
 * @param <R> response type
 */
public interface ClientApi<T, R> {
    Result<R> create(T entity);

    Result<T> get(String id);

    Result<R> update(String id, T entity);

    Result<R> delete(String id);
}
