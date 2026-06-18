package br.com.v3.sdk.http;

import java.io.IOException;

/**
 * HTTP client abstraction for making HTTP requests
 */
public interface HttpClient {
    /**
     * Sends an HTTP GET request
     */
    HttpResponse get(String url, RequestHeaders headers) throws IOException;

    /**
     * Sends an HTTP POST request
     */
    HttpResponse post(String url, RequestHeaders headers, String body) throws IOException;

    /**
     * Sends an HTTP PUT request
     */
    HttpResponse put(String url, RequestHeaders headers, String body) throws IOException;

    /**
     * Sends an HTTP DELETE request
     */
    HttpResponse delete(String url, RequestHeaders headers) throws IOException;

    /**
     * Closes the client and releases resources
     */
    void close() throws IOException;
}
