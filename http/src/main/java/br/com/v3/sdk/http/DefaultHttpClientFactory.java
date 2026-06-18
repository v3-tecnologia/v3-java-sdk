package br.com.v3.sdk.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpClient.Version;
import java.net.http.HttpClient.Redirect;
import java.time.Duration;

/**
 * Default HTTP client factory using Java's built-in HttpClient
 */
public class DefaultHttpClientFactory implements HttpClientFactory {
    private final int timeoutSeconds;

    public DefaultHttpClientFactory() {
        this(30);
    }

    public DefaultHttpClientFactory(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    @Override
    public HttpClient createClient() {
        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                .version(Version.HTTP_2)
                .followRedirects(Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();

        return new JavaHttpClient(httpClient, timeoutSeconds);
    }

    /**
     * Internal implementation using Java 11+ HttpClient
     */
    private static class JavaHttpClient implements HttpClient {
        private final java.net.http.HttpClient httpClient;
        private final int timeoutSeconds;

        JavaHttpClient(java.net.http.HttpClient httpClient, int timeoutSeconds) {
            this.httpClient = httpClient;
            this.timeoutSeconds = timeoutSeconds;
        }

        @Override
        public HttpResponse get(String url, RequestHeaders headers) throws IOException {
            var request = buildRequest(url, headers, null, "GET");
            return executeRequest(request);
        }

        @Override
        public HttpResponse post(String url, RequestHeaders headers, String body) throws IOException {
            var request = buildRequest(url, headers, body, "POST");
            return executeRequest(request);
        }

        @Override
        public HttpResponse put(String url, RequestHeaders headers, String body) throws IOException {
            var request = buildRequest(url, headers, body, "PUT");
            return executeRequest(request);
        }

        @Override
        public HttpResponse delete(String url, RequestHeaders headers) throws IOException {
            var request = buildRequest(url, headers, null, "DELETE");
            return executeRequest(request);
        }

        private HttpRequest buildRequest(String url, RequestHeaders headers, String body, String method) {
            var builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds));

            // Add headers
            for (var entry : headers.getAll().entrySet()) {
                builder.header(entry.getKey(), entry.getValue());
            }

            // Set request body/method
            if (body != null) {
                builder.method(method, HttpRequest.BodyPublishers.ofString(body));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            return builder.build();
        }

        private HttpResponse executeRequest(HttpRequest request) throws IOException {
            try {
                var response = httpClient.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
                var responseHeaders = new ResponseHeaders(response.headers().map());
                return new HttpResponse(response.statusCode(), response.body(), responseHeaders);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("HTTP request interrupted", e);
            }
        }

        @Override
        public void close() throws IOException {
            // Java HttpClient doesn't need explicit closing
        }
    }
}
