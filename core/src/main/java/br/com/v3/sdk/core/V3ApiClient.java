package br.com.v3.sdk.core;

/**
 * Base REST API client interface
 */
public interface V3ApiClient {
    /**
     * Executes an HTTP GET request
     */
    <T> Result<T> get(String path, Class<T> responseType);

    /**
     * Executes an HTTP POST request
     */
    <T> Result<T> post(String path, Object body, Class<T> responseType);

    /**
     * Executes an HTTP PUT request
     */
    <T> Result<T> put(String path, Object body, Class<T> responseType);

    /**
     * Executes an HTTP DELETE request
     */
    <T> Result<T> delete(String path, Class<T> responseType);
}
