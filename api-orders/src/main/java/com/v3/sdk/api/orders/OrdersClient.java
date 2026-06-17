package com.v3.sdk.api.orders;

import com.v3.sdk.api.ClientApi;
import com.v3.sdk.api.orders.models.Order;
import com.v3.sdk.api.orders.models.OrderResponse;

/**
 * Orders API client
 * 
 * Implements ClientApi with:
 * - T (entity) = Order
 * - R (response) = OrderResponse
 * 
 * Usage:
 * <pre>
 * ordersClient.create(order)
 * ordersClient.get(orderId)
 * ordersClient.update(orderId, order)
 * ordersClient.delete(orderId)
 * </pre>
 */
public interface OrdersClient extends ClientApi<Order, OrderResponse> {
    // Inherits create, get, update, delete from ClientApi
}
