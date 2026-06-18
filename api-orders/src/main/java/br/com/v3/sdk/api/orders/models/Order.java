package br.com.v3.sdk.api.orders.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import br.com.v3.sdk.api.orders.commands.Command;
import java.time.Instant;

/**
 * Domain model for an Order - typed with Command interface
 */
public class Order {
    private String id;
    private String status;
    private String deviceId;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    // Typed command instead of string
    private Command command;

    // Default constructor for Jackson
    public Order() {
    }

    private Order(Builder builder) {
        this.id = builder.id;
        this.status = builder.status;
        this.deviceId = builder.deviceId;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.command = builder.command;
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Command getCommand() {
        return command;
    }

    /**
     * Fluent builder for Order
     */
    public static class Builder {
        private String id;
        private String status;
        private String deviceId;
        private Instant createdAt;
        private Instant updatedAt;
        private Command command;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder deviceId(String deviceId) {
            this.deviceId = deviceId;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder command(Command command) {
            this.command = command;
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", status='" + status + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", command=" + (command != null ? command.getType() : "null") +
                '}';
    }
}
