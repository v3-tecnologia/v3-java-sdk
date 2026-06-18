package br.com.v3.sdk.api;

/**
 * Represents a typed operation that can be applied by a client.
 *
 * @param <R> response type
 */
public interface Operation<R> {
    String method();

    String path();

    Object body();

    Class<R> responseType();
}
