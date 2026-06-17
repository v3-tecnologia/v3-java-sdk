package com.v3.sdk.examples;

import com.v3.sdk.api.orders.OrdersClient;
import com.v3.sdk.api.orders.OrdersClientFactory;
import com.v3.sdk.api.orders.models.Order;
import com.v3.sdk.api.orders.commands.RebootCommand;
import com.v3.sdk.api.orders.commands.ConfigAudioCommand;
import com.v3.sdk.api.orders.commands.AddWifiCommand;
import com.v3.sdk.core.Result;
import com.v3.sdk.core.V3Environment;

/**
 * Example console application demonstrating typed SDK client usage
 */
public class OrdersConsoleApp {

    public static void main(String[] args) {
        System.out.println("=== V3 Orders Console - Direct Client ===\n");

        // Configuration from environment variables
        String clientId = System.getenv("V3_CLIENT_ID");
        String clientSecret = System.getenv("V3_CLIENT_SECRET");

        if (clientId == null || clientSecret == null) {
            System.err.println("Error: V3_CLIENT_ID and V3_CLIENT_SECRET environment variables required");
            System.exit(1);
        }

        // Simple client creation - all auth details handled internally
        OrdersClient ordersClient = OrdersClientFactory.create(
            clientId,
            clientSecret,
            V3Environment.PRODUCTION);

        // Example 1: Create order with typed RebootCommand
        System.out.println("1. Creating a reboot order (typed command)...");
        var rebootCmd = new RebootCommand.Builder()
                .delay(10)
                .build();
        
        var rebootOrder = new Order.Builder()
                .deviceId("device-001")
                .command(rebootCmd)
                .build();

        ordersClient.create(rebootOrder)
                .match(
                        response -> {
                            System.out.println("   ✓ Order created: " + response.getId() + " (status: " + response.getStatus() + ")\n");
                            return response;
                        },
                        error -> {
                            System.err.println("   ✗ Failed to create order: " + error + "\n");
                            return null;
                        },
                        errors -> {
                            System.err.println("   ✗ Validation failed: " + String.join(", ", errors) + "\n");
                            return null;
                        }
                );

        // Example 2: Create order with typed ConfigAudioCommand
        System.out.println("2. Creating an audio config order (typed command)...");
        var audioCmd = new ConfigAudioCommand.Builder()
                .enabled(true)
                .globalVolume(75)
                .build();
        
        var audioOrder = new Order.Builder()
                .deviceId("device-002")
                .command(audioCmd)
                .build();

        ordersClient.create(audioOrder)
                .match(
                        response -> {
                            System.out.println("   ✓ Audio order created: " + response.getId() + "\n");
                            return response;
                        },
                        error -> {
                            System.out.println("   ℹ Could not create (demo): " + error + "\n");
                            return null;
                        },
                        errors -> null
                );

        // Example 3: Create order with typed AddWifiCommand
        System.out.println("3. Creating a WiFi config order (typed command)...");
        var wifiCmd = new AddWifiCommand.Builder()
                .ssid("MyNetwork")
                .password("SecurePassword123")
                .build();
        
        var wifiOrder = new Order.Builder()
                .deviceId("device-003")
                .command(wifiCmd)
                .build();

        ordersClient.create(wifiOrder)
                .match(
                        response -> {
                            System.out.println("   ✓ WiFi order created: " + response.getId() + "\n");
                            return response;
                        },
                        error -> {
                            System.out.println("   ℹ Could not create (demo): " + error + "\n");
                            return null;
                        },
                        errors -> null
                );

        // Example 4: Get order using generic API
        System.out.println("4. Retrieving order using generic API...");
        ordersClient.get("order-placeholder-id")
                .match(
                        order -> {
                            System.out.println("   ✓ Order retrieved: " + order.getId() + "\n");
                            return order;
                        },
                        error -> {
                            System.out.println("   ℹ Order not found (expected in demo): " + error + "\n");
                            return null;
                        },
                        errors -> null
                );

        // Example 5: Result pattern chaining
        System.out.println("5. Result pattern chaining with type safety...");
        var typedCmd = new RebootCommand.Builder().delay(5).build();
        Result.success(new Order.Builder().deviceId("test").command(typedCmd).build())
                .map(order -> "Order for device: " + order.getDeviceId() + 
                             " with command: " + order.getCommand().getType())
                .match(
                        message -> {
                            System.out.println("   ✓ " + message + "\n");
                            return null;
                        },
                        error -> {
                            System.err.println("   ✗ " + error + "\n");
                            return null;
                        },
                        errors -> null
                );

        System.out.println("=== Example completed ===");
        System.out.println("\nKey improvements:");
        System.out.println("✓ Typed commands (RebootCommand, ConfigAudioCommand, AddWifiCommand)");
        System.out.println("✓ Type-safe builder pattern for each command");
        System.out.println("✓ Generic API methods: create(), get(), update(), delete()");
        System.out.println("✓ Unified API across all SDK clients (Orders, Management, Media)");
    }
}
