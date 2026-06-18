package br.com.v3.sdk.api.device;

import br.com.v3.sdk.core.V3Client;

/**
 * Public Fleet entity placeholder.
 */
public final class Fleet {
    private final V3Client client;
    private final String fleetId;

    private Fleet(V3Client client, String fleetId) {
        if (client == null) {
            throw new IllegalArgumentException("client is required");
        }
        if (fleetId == null || fleetId.trim().isEmpty()) {
            throw new IllegalArgumentException("fleetId is required");
        }
        this.client = client;
        this.fleetId = fleetId;
    }

    public static Fleet of(V3Client client, String fleetId) {
        return new Fleet(client, fleetId);
    }

    public String id() {
        return fleetId;
    }
}
