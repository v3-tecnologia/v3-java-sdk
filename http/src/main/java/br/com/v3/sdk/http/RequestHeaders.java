package br.com.v3.sdk.http;

import java.util.HashMap;
import java.util.Map;

/**
 * Mutable headers container for HTTP requests
 */
public class RequestHeaders {
    private final Map<String, String> headers;

    public RequestHeaders() {
        this.headers = new HashMap<>();
    }

    public RequestHeaders(Map<String, String> headers) {
        this.headers = new HashMap<>(headers);
    }

    public RequestHeaders add(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public RequestHeaders authorization(String token) {
        return add("Authorization", "Bearer " + token);
    }

    public RequestHeaders contentType(String contentType) {
        return add("Content-Type", contentType);
    }

    public RequestHeaders accept(String accept) {
        return add("Accept", accept);
    }

    public String get(String name) {
        return headers.get(name);
    }

    public Map<String, String> getAll() {
        return new HashMap<>(headers);
    }

    public static RequestHeaders empty() {
        return new RequestHeaders();
    }

    public static RequestHeaders json() {
        return new RequestHeaders()
                .contentType("application/json")
                .accept("application/json");
    }
}
