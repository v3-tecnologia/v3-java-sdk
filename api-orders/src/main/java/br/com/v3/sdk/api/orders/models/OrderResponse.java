package br.com.v3.sdk.api.orders.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response from creating or updating an order
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderResponse {
    private String id;
    private String status;
    private String message;

    @JsonProperty("orders")
    private List<OrderEntry> orders;

    // Default constructor for Jackson
    public OrderResponse() {
    }

    public OrderResponse(String id, String status) {
        this.id = id;
        this.status = status;
    }

    public String getId() {
        if (id != null && !id.trim().isEmpty()) {
            return id;
        }

        OrderEntry primary = getPrimaryOrder();
        return primary == null ? null : primary.getId();
    }

    public List<OrderEntry> getOrders() {
        return orders;
    }

    public String getStatus() {
        if (status != null && !status.trim().isEmpty()) {
            return status;
        }

        OrderEntry primary = getPrimaryOrder();
        return primary == null ? null : primary.getStatus();
    }

    public String getMessage() {
        if (message != null && !message.trim().isEmpty()) {
            return message;
        }

        OrderEntry primary = getPrimaryOrder();
        return primary == null ? null : primary.getMessage();
    }

    private OrderEntry getPrimaryOrder() {
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        return orders.get(0);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrderEntry {
        private String id;
        private String status;
        private String message;

        @JsonProperty("correlation_id")
        private String correlationId;

        private String href;

        public String getId() {
            return id;
        }

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public String getCorrelationId() {
            return correlationId;
        }

        public String getHref() {
            return href;
        }
    }

    @Override
    public String toString() {
        return "OrderResponse{" +
                "id='" + id + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
