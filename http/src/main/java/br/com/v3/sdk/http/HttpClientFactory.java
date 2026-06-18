package br.com.v3.sdk.http;

/**
 * Factory for creating HTTP clients with custom configurations
 */
public interface HttpClientFactory {
    /**
     * Creates a new HTTP client instance
     */
    HttpClient createClient();
}
