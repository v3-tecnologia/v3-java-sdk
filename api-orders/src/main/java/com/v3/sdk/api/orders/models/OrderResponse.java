package com.v3.sdk.api.orders.models;

/**
 * Response from creating or updating an order
 */
public class OrderResponse {
    private String id;
    private String status;
    private String message;

    // Default constructor for Jackson
    public OrderResponse() {
    }

    public OrderResponse(String id, String status) {
        this.id = id;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "OrderResponse{" +
                "id='" + id + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
