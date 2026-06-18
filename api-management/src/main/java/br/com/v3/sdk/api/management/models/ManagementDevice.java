package br.com.v3.sdk.api.management.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Typed device model for Management API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementDevice {
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    public ManagementDevice() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }
}
