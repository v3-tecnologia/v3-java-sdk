package br.com.v3.sdk.api.management.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Generic delete response for Management API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementDeleteResponse {
    @JsonProperty("message")
    private String message;

    public ManagementDeleteResponse() {
    }

    public String getMessage() {
        return message;
    }
}
