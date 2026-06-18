package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Device state command - queries device state information
 */
public class DeviceStateCommand implements Command {
    @JsonProperty("type")
    private final String type = "DEVICE_STATE";

    public DeviceStateCommand() {
    }

    @Override
    public String getType() {
        return type;
    }
}
