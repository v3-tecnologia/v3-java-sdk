package br.com.v3.sdk.api.device;

import br.com.v3.sdk.core.V3Client;

/**
 * Public Driver entity placeholder.
 */
public final class Driver {
    private final V3Client client;
    private final String driverId;

    private Driver(V3Client client, String driverId) {
        if (client == null) {
            throw new IllegalArgumentException("client is required");
        }
        if (driverId == null || driverId.trim().isEmpty()) {
            throw new IllegalArgumentException("driverId is required");
        }
        this.client = client;
        this.driverId = driverId;
    }

    public static Driver of(V3Client client, String driverId) {
        return new Driver(client, driverId);
    }

    public String id() {
        return driverId;
    }
}
