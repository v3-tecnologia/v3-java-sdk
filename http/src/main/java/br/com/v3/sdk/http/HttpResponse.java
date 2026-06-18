package br.com.v3.sdk.http;

/**
 * Represents an HTTP response
 */
public class HttpResponse {
    private final int statusCode;
    private final String body;
    private final ResponseHeaders headers;

    public HttpResponse(int statusCode, String body, ResponseHeaders headers) {
        this.statusCode = statusCode;
        this.body = body;
        this.headers = headers;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }

    public ResponseHeaders getHeaders() {
        return headers;
    }

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500;
    }

    public boolean isServerError() {
        return statusCode >= 500;
    }

    @Override
    public String toString() {
        return "HttpResponse{" +
                "statusCode=" + statusCode +
                ", bodyLength=" + (body != null ? body.length() : 0) +
                '}';
    }
}
