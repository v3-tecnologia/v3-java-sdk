package br.com.v3.sdk.api.device;

import br.com.v3.sdk.api.management.ManagementOperations;
import br.com.v3.sdk.api.management.models.ManagementDevice;
import br.com.v3.sdk.api.management.models.ManagementDevicesPage;
import br.com.v3.sdk.core.Result;
import br.com.v3.sdk.core.V3Client;

/**
 * Public collection-level entrypoint for Device entities.
 */
public final class Devices {
    private final V3Client client;

    private Devices(V3Client client) {
        if (client == null) {
            throw new IllegalArgumentException("client is required");
        }
        this.client = client;
    }

    public static Devices of(V3Client client) {
        return new Devices(client);
    }

    public Device byId(String deviceId) {
        return Device.of(client, deviceId);
    }

    public Result<ManagementDevice> create(ManagementDevice payload) {
        return client.apply(ManagementOperations.create(payload).build());
    }

    public Result<ManagementDevicesPage> list() {
        return client.apply(ManagementOperations.list().build());
    }

    public Result<ManagementDevicesPage> list(int page, int perPage) {
        return client.apply(ManagementOperations.list().page(page).perPage(perPage).build());
    }
}
