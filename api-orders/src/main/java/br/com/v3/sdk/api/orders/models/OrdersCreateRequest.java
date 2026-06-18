package br.com.v3.sdk.api.orders.models;

import br.com.v3.sdk.api.orders.commands.Command;
import br.com.v3.sdk.api.orders.models.Order;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request body envelope expected by Orders API.
 */
public class OrdersCreateRequest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @JsonProperty("orders")
    private final List<OrderInstruction> orders;

    private OrdersCreateRequest(List<OrderInstruction> orders) {
        this.orders = orders;
    }

    public static OrdersCreateRequest single(Order order) {
        return single(order, null, false);
    }

    public static OrdersCreateRequest single(Order order, String correlationId, boolean autoGenerateCorrelationId) {
        if (order == null) {
            throw new IllegalArgumentException("order is required");
        }
        return new OrdersCreateRequest(Collections.singletonList(
                OrderInstruction.from(order, correlationId, autoGenerateCorrelationId)
        ));
    }

    public static OrdersCreateRequest batch(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            throw new IllegalArgumentException("orders is required and must contain at least one order");
        }
        List<OrderInstruction> items = new ArrayList<>();
        for (Order order : orders) {
            items.add(OrderInstruction.from(order, null, false));
        }
        return new OrdersCreateRequest(items);
    }

    public static OrdersCreateRequest batch(
            List<Order> orders,
            List<String> correlationIds,
            List<Boolean> autoGenerateCorrelationIds
    ) {
        if (orders == null || orders.isEmpty()) {
            throw new IllegalArgumentException("orders is required and must contain at least one order");
        }
        if (correlationIds == null || correlationIds.size() != orders.size()) {
            throw new IllegalArgumentException("correlationIds size must match orders size");
        }
        if (autoGenerateCorrelationIds == null || autoGenerateCorrelationIds.size() != orders.size()) {
            throw new IllegalArgumentException("autoGenerateCorrelationIds size must match orders size");
        }

        List<OrderInstruction> items = new ArrayList<>();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            String correlationId = correlationIds.get(i);
            boolean autoGenerateCorrelationId = Boolean.TRUE.equals(autoGenerateCorrelationIds.get(i));
            items.add(OrderInstruction.from(order, correlationId, autoGenerateCorrelationId));
        }
        return new OrdersCreateRequest(items);
    }

    public List<OrderInstruction> getOrders() {
        return orders;
    }

    public static class OrderInstruction {
        @JsonProperty("correlation_id")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private final String correlationId;

        @JsonProperty("type")
        private final String type;

        @JsonProperty("parameters")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private final List<Map<String, Object>> parameters;

        private OrderInstruction(String correlationId, String type, List<Map<String, Object>> parameters) {
            this.correlationId = correlationId;
            this.type = type;
            this.parameters = parameters;
        }

        static OrderInstruction from(Order order, String explicitCorrelationId, boolean autoGenerateCorrelationId) {
            Command command = order.getCommand();
            if (command == null) {
                throw new IllegalArgumentException("order.command is required");
            }

            String type = command.getType();
            if (type == null || type.trim().isEmpty()) {
                throw new IllegalArgumentException("command.type is required");
            }

            Map<String, Object> raw = OBJECT_MAPPER.convertValue(
                    command,
                    new TypeReference<Map<String, Object>>() {
                    }
            );

            raw.remove("type");
            raw.values().removeIf(v -> v == null);

            List<Map<String, Object>> parameters = null;
            if (!raw.isEmpty()) {
                Map<String, Object> parameter = new LinkedHashMap<>(raw);
                parameters = new ArrayList<>();
                parameters.add(parameter);
            }

            String correlationId = null;
            if (explicitCorrelationId != null && !explicitCorrelationId.trim().isEmpty()) {
                correlationId = explicitCorrelationId;
            } else if (autoGenerateCorrelationId) {
                correlationId = UUID.randomUUID().toString();
            }

            return new OrderInstruction(correlationId, type, parameters);
        }

        public String getCorrelationId() {
            return correlationId;
        }

        public String getType() {
            return type;
        }

        public List<Map<String, Object>> getParameters() {
            return parameters;
        }
    }
}
