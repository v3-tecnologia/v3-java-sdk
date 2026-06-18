package br.com.v3.sdk.api.orders;

import br.com.v3.sdk.api.BaseOperationBuilder;
import br.com.v3.sdk.api.orders.models.Order;
import br.com.v3.sdk.api.orders.models.OrderResponse;
import br.com.v3.sdk.api.orders.models.OrdersCreateRequest;

/**
 * Fluent builders for orders operations used with apply(...).
 */
public final class OrdersOperations {
    private OrdersOperations() {
    }

    public static CreateBuilder create(String deviceId, OrdersCreateRequest request) {
        return new CreateBuilder(deviceId).request(request);
    }

    public static GetBuilder get(String deviceId, String orderId) {
        return new GetBuilder(deviceId).orderId(orderId);
    }

    public static UpdateBuilder update(String deviceId, String orderId, Order order) {
        return new UpdateBuilder(deviceId).orderId(orderId).order(order);
    }

    public static DeleteBuilder delete(String deviceId, String orderId) {
        return new DeleteBuilder(deviceId).orderId(orderId);
    }

    public static final class CreateBuilder extends BaseOperationBuilder<OrderResponse, CreateBuilder> {
        private final String deviceId;

        private CreateBuilder(String deviceId) {
            this.deviceId = deviceId;
            method("POST");
            path("/v1/devices/" + this.deviceId + "/orders");
            responseType(OrderResponse.class);
        }

        @Override
        protected CreateBuilder self() {
            return this;
        }

        public CreateBuilder request(OrdersCreateRequest request) {
            body(request);
            return this;
        }
    }

    public static final class GetBuilder extends BaseOperationBuilder<Order, GetBuilder> {
        private final String deviceId;

        private GetBuilder(String deviceId) {
            this.deviceId = deviceId;
            method("GET");
            responseType(Order.class);
        }

        @Override
        protected GetBuilder self() {
            return this;
        }

        public GetBuilder orderId(String orderId) {
            path("/v1/devices/" + deviceId + "/orders/" + orderId);
            return this;
        }
    }

    public static final class UpdateBuilder extends BaseOperationBuilder<OrderResponse, UpdateBuilder> {
        private final String deviceId;

        private UpdateBuilder(String deviceId) {
            this.deviceId = deviceId;
            method("PUT");
            responseType(OrderResponse.class);
        }

        @Override
        protected UpdateBuilder self() {
            return this;
        }

        public UpdateBuilder orderId(String orderId) {
            path("/v1/devices/" + deviceId + "/orders/" + orderId);
            return this;
        }

        public UpdateBuilder order(Order order) {
            body(order);
            return this;
        }
    }

    public static final class DeleteBuilder extends BaseOperationBuilder<OrderResponse, DeleteBuilder> {
        private final String deviceId;

        private DeleteBuilder(String deviceId) {
            this.deviceId = deviceId;
            method("DELETE");
            responseType(OrderResponse.class);
        }

        @Override
        protected DeleteBuilder self() {
            return this;
        }

        public DeleteBuilder orderId(String orderId) {
            path("/v1/devices/" + deviceId + "/orders/" + orderId);
            return this;
        }
    }
}
