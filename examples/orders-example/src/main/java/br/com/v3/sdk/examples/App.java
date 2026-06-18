package br.com.v3.sdk.examples;

import br.com.v3.sdk.api.device.CreateOrderOptions;
import br.com.v3.sdk.api.orders.commands.DeviceStateCommand;
import br.com.v3.sdk.api.orders.commands.RebootCommand;
import br.com.v3.sdk.api.orders.commands.AddWifiCommand;
import br.com.v3.sdk.api.orders.commands.DeleteWifiCommand;
import br.com.v3.sdk.api.orders.commands.RequestImageCommand;
import br.com.v3.sdk.api.orders.commands.RequestVideoCommand;
import br.com.v3.sdk.api.device.Device;
import br.com.v3.sdk.api.orders.models.Order;
import br.com.v3.sdk.core.V3Client;
import br.com.v3.sdk.core.V3ClientFactory;
import br.com.v3.sdk.core.V3Environment;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Example application demonstrating SDK client usage with multiple command types
 */
public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        logger.info("V3 Orders App - Direct Client");

        Arguments parsedArgs = parseArguments(args);
        String tenant = parsedArgs.tenant;
        String secret = parsedArgs.secret;

        if (tenant == null || secret == null) {
            logger.error("V3_TENANT and V3_SECRET required. Usage examples:");
            logger.error("  Named flags: java App --tenant=golfleet --secret=abc123");
            logger.error("  Space separated: java App --tenant golfleet --secret abc123");
            logger.error("  Environment variables: export V3_TENANT=golfleet V3_SECRET=abc123");
            System.exit(1);
        }

        logger.debug("Using tenant: {}", tenant);

        V3Client client = V3ClientFactory.create(
                tenant,
                secret,
                V3Environment.SANDBOX);

        Device deviceA = Device.of(client, "01KS0YVJ1MMVKZE30V93Y9E74Y");
        Device deviceB = Device.of(client, "01KS80NY8HCNRVWAA14CW7CT37");

        logger.info("1. Creating a reboot order...");

        var getState = new Order.Builder().command(new DeviceStateCommand()).build();

        deviceA.orders().apply(getState)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> {
                            logger.error("Validation failed: {}", String.join(", ", errors));
                            return null;
                        }
                );

        var rebootOrder = new Order.Builder()
                .command(new RebootCommand.Builder().build())
                .build();

        deviceA.orders().apply(rebootOrder)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> {
                            logger.error("Validation failed: {}", String.join(", ", errors));
                            return null;
                        }
                );

        logger.info("2. Creating a delete WiFi order...");
        var deleteWifiOrder = new Order.Builder()
            .command(new DeleteWifiCommand.Builder()
                .ssid("MyNetwork")
                        .build())
                .build();

        deviceA.orders().apply(deleteWifiOrder)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> null
                );

        logger.info("3. Creating a WiFi config order...");
        var wifiOrder = new Order.Builder()
                .command(new AddWifiCommand.Builder()
                        .ssid("MyNetwork")
                        .password("SecurePassword123")
                        .build())
                .build();

        deviceA.orders().apply(wifiOrder)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> null
                );

                logger.info("3.1 Creating batch orders on deviceA...");
                var batchReboot = new Order.Builder()
                    .command(new RebootCommand.Builder().build())
                    .build();
                var batchAddWifi = new Order.Builder()
                    .command(new AddWifiCommand.Builder()
                        .ssid("BatchNetwork")
                        .password("BatchPassword123")
                        .build())
                    .build();

                var batchOptions = List.of(
                    CreateOrderOptions.builder()
                        .correlationId("batch-reboot-001")
                        .build(),
                    CreateOrderOptions.builder()
                        .autoGenerateCorrelationId(true)
                        .build()
                );

                deviceA.orders().apply(List.of(batchReboot, batchAddWifi), batchOptions)
                    .match(
                        response -> {
                            logger.info("Batch order sent: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create batch order: {}", error);
                            return null;
                        },
                        errors -> {
                            logger.error("Batch validation failed: {}", String.join(", ", errors));
                            return null;
                        }
                    );

        logger.info("4. Creating an image request order...");
        var imageOrder = new Order.Builder()
                .command(new RequestImageCommand.Builder()
                        .cam("0")
                        .start("2026-06-17T14:00:00Z")
                        .build())
                .build();

        deviceB.orders().apply(imageOrder)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> null
                );

        logger.info("5. Creating a video request order...");
        var videoOrder = new Order.Builder()
                .command(new RequestVideoCommand.Builder()
                        .cam("0")
                        .start("2026-06-17T14:00:00Z")
                .end("2026-06-17T14:02:00Z")
                        .build())
                .build();

        deviceB.orders().apply(videoOrder)
                .match(
                        response -> {
                            logger.info("Order created: {} (status: {})", response.getId(), response.getStatus());
                            return response;
                        },
                        error -> {
                            logger.info("Could not create order: {}", error);
                            return null;
                        },
                        errors -> null
                );

        logger.info("Example completed");
    }

    /**
     * Parse command-line arguments in various formats:
     * --tenant=value --secret=value
     * --tenant value --secret value
     * Or fallback to environment variables
     */
    private static Arguments parseArguments(String[] args) {
        String tenant = null;
        String secret = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            if (arg.startsWith("--tenant=")) {
                tenant = arg.substring("--tenant=".length());
            } else if (arg.equals("--tenant") && i + 1 < args.length) {
                tenant = args[++i];
            } else if (arg.startsWith("--secret=")) {
                secret = arg.substring("--secret=".length());
            } else if (arg.equals("--secret") && i + 1 < args.length) {
                secret = args[++i];
            }
        }

        if (tenant == null) {
            tenant = System.getenv("V3_TENANT");
        }
        if (secret == null) {
            secret = System.getenv("V3_SECRET");
        }

        return new Arguments(tenant, secret);
    }

    /**
     * Simple data class for parsed arguments
     */
    private static class Arguments {
        final String tenant;
        final String secret;

        Arguments(String tenant, String secret) {
            this.tenant = tenant;
            this.secret = secret;
        }
    }
}
