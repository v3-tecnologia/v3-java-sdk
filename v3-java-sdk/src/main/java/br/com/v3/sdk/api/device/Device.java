package br.com.v3.sdk.api.device;

import br.com.v3.sdk.api.management.ManagementOperations;
import br.com.v3.sdk.api.management.models.ManagementDeleteResponse;
import br.com.v3.sdk.api.management.models.ManagementDevice;
import br.com.v3.sdk.api.orders.OrdersOperations;
import br.com.v3.sdk.api.orders.models.Order;
import br.com.v3.sdk.api.orders.models.OrderResponse;
import br.com.v3.sdk.api.orders.models.OrdersCreateRequest;
import br.com.v3.sdk.core.Result;
import br.com.v3.sdk.core.V3Client;

import java.util.ArrayList;
import java.util.List;

/**
 * Public Device entity with facades for Orders and Management endpoints.
 */
public final class Device {
    private final V3Client client;
    private final String deviceId;

    private Device(V3Client client, String deviceId) {
        if (client == null) {
            throw new IllegalArgumentException("client is required");
        }
        if (deviceId == null || deviceId.trim().isEmpty()) {
            throw new IllegalArgumentException("deviceId is required");
        }
        this.client = client;
        this.deviceId = deviceId;
    }

    public static Device of(V3Client client, String deviceId) {
        return new Device(client, deviceId);
    }

    public String id() {
        return deviceId;
    }

    public Orders orders() {
        return new Orders();
    }

    public Management management() {
        return new Management();
    }

    public final class Orders {
        private Orders() {
        }

        public Result<OrderResponse> apply(Order order) {
            return apply(order, null);
        }

        public Result<OrderResponse> apply(Order order, CreateOrderOptions options) {
            Order normalized = normalizeForDevice(order);
            OrdersCreateRequest request;
            if (options == null) {
                request = OrdersCreateRequest.single(normalized);
            } else {
                request = OrdersCreateRequest.single(
                        normalized,
                        options.getCorrelationId(),
                        options.isAutoGenerateCorrelationId()
                );
            }
            return client.apply(OrdersOperations.create(deviceId, request).build());
        }

        public Result<OrderResponse> apply(List<Order> orders) {
            if (orders == null || orders.isEmpty()) {
                throw new IllegalArgumentException("orders is required and must contain at least one order");
            }
            List<Order> normalized = normalizeListForDevice(orders);
            OrdersCreateRequest request = OrdersCreateRequest.batch(normalized);
            return client.apply(OrdersOperations.create(deviceId, request).build());
        }

        public Result<OrderResponse> apply(List<Order> orders, List<CreateOrderOptions> optionsList) {
            if (orders == null || orders.isEmpty()) {
                throw new IllegalArgumentException("orders is required and must contain at least one order");
            }
            if (optionsList == null || optionsList.size() != orders.size()) {
                throw new IllegalArgumentException("optionsList size must match orders size");
            }

            List<Order> normalized = normalizeListForDevice(orders);
            List<String> correlationIds = new ArrayList<>(optionsList.size());
            List<Boolean> autoGenerateCorrelationIds = new ArrayList<>(optionsList.size());
            for (CreateOrderOptions options : optionsList) {
                if (options == null) {
                    correlationIds.add(null);
                    autoGenerateCorrelationIds.add(false);
                } else {
                    correlationIds.add(options.getCorrelationId());
                    autoGenerateCorrelationIds.add(options.isAutoGenerateCorrelationId());
                }
            }

            OrdersCreateRequest request = OrdersCreateRequest.batch(
                    normalized,
                    correlationIds,
                    autoGenerateCorrelationIds
            );
            return client.apply(OrdersOperations.create(deviceId, request).build());
        }

        public Result<Order> get(String orderId) {
            return client.apply(OrdersOperations.get(deviceId, orderId).build());
        }

        public Result<OrderResponse> update(String orderId, Order order) {
            Order normalized = normalizeForDevice(order);
            return client.apply(OrdersOperations.update(deviceId, orderId, normalized).build());
        }

        public Result<OrderResponse> delete(String orderId) {
            return client.apply(OrdersOperations.delete(deviceId, orderId).build());
        }
    }

    public final class Management {
        private Management() {
        }

        public Result<ManagementDevice> get() {
            return client.apply(ManagementOperations.get(deviceId).build());
        }

        public Result<ManagementDevice> update(ManagementDevice payload) {
            return client.apply(ManagementOperations.update(deviceId, payload).build());
        }

        public Result<ManagementDeleteResponse> delete() {
            return client.apply(ManagementOperations.delete(deviceId).build());
        }
    }

    private List<Order> normalizeListForDevice(List<Order> orders) {
        List<Order> normalized = new ArrayList<>();
        for (Order order : orders) {
            normalized.add(normalizeForDevice(order));
        }
        return normalized;
    }

    private Order normalizeForDevice(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order is required");
        }

        String orderDeviceId = order.getDeviceId();
        if (orderDeviceId != null && !orderDeviceId.trim().isEmpty() && !deviceId.equals(orderDeviceId)) {
            throw new IllegalArgumentException("order.deviceId does not match this device");
        }

        return new Order.Builder()
                .id(order.getId())
                .status(order.getStatus())
                .deviceId(deviceId)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .command(order.getCommand())
                .build();
    }
}
