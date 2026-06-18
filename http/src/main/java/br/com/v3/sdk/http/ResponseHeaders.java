package br.com.v3.sdk.http;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable headers container for HTTP responses
 */
public class ResponseHeaders {
    private final Map<String, List<String>> headers;

    public ResponseHeaders(Map<String, List<String>> headers) {
        this.headers = new HashMap<>(headers);
    }

    public String getFirst(String name) {
        List<String> values = headers.get(name);
        return (values != null && !values.isEmpty()) ? values.get(0) : null;
    }

    public List<String> getAll(String name) {
        return headers.get(name);
    }

    public static ResponseHeaders empty() {
        return new ResponseHeaders(new HashMap<>());
    }
}
