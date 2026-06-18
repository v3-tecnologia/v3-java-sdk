package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Add WiFi command - configures a WiFi network on the device
 */
public class AddWifiCommand implements Command {
    @JsonProperty("type")
    private final String type = "ADD_WIFI";

    private String ssid;
    private String password;

    public AddWifiCommand() {
    }

    private AddWifiCommand(Builder builder) {
        this.ssid = builder.ssid;
        this.password = builder.password;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getSsid() {
        return ssid;
    }

    public String getPassword() {
        return password;
    }

    public static class Builder {
        private String ssid;
        private String password;

        public Builder ssid(String ssid) {
            this.ssid = ssid;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public AddWifiCommand build() {
            return new AddWifiCommand(this);
        }
    }

    @Override
    public String toString() {
        return "AddWifiCommand{" +
                "type='" + type + '\'' +
                ", ssid='" + ssid + '\'' +
                ", password='***'" +
                '}';
    }
}
