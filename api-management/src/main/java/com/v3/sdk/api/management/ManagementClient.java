package com.v3.sdk.api.management;

import com.v3.sdk.api.ClientApi;

/**
 * Management API client for device and account management
 * 
 * Implements generic ClientApi interface for unified API across SDK
 * 
 * Usage:
 * <pre>
 * managementClient.create(device)
 * managementClient.get(deviceId)
 * managementClient.update(deviceId, device)
 * managementClient.delete(deviceId)
 * </pre>
 * 
 * TODO: Define management domain model and response types
 */
public interface ManagementClient extends ClientApi<Object, Object> {
    // To be implemented with typed management models
}
