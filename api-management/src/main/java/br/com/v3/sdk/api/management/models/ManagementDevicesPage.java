package br.com.v3.sdk.api.management.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Paginated list response for Management devices endpoint.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementDevicesPage {
    @JsonProperty("devices")
    private List<ManagementDevice> devices;

    @JsonProperty("page")
    private Integer page;

    @JsonProperty("per_page")
    private Integer perPage;

    @JsonProperty("total")
    private Integer total;

    public ManagementDevicesPage() {
    }

    public List<ManagementDevice> getDevices() {
        return devices;
    }

    public Integer getPage() {
        return page;
    }

    public Integer getPerPage() {
        return perPage;
    }

    public Integer getTotal() {
        return total;
    }
}
