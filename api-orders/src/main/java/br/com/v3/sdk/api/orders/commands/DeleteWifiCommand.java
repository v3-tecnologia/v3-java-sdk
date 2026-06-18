package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Delete WiFi command - removes a WiFi network from the device
 */
public class DeleteWifiCommand implements Command {
    @JsonProperty("type")
    private final String type = "DELETE_WIFI";

    private String ssid;

    public DeleteWifiCommand() {
    }

    private DeleteWifiCommand(Builder builder) {
        this.ssid = builder.ssid;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getSsid() {
        return ssid;
    }

    public static class Builder {
        private String ssid;

        public Builder ssid(String ssid) {
            this.ssid = ssid;
            return this;
        }

        public DeleteWifiCommand build() {
            return new DeleteWifiCommand(this);
        }
    }
}
