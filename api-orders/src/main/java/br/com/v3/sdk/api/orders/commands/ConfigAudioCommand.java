package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Config audio command - configures device audio settings
 */
public class ConfigAudioCommand implements Command {
    @JsonProperty("type")
    private final String type = "CONFIG_AUDIO";

    private Boolean enabled;
    private Integer globalVolume;

    public ConfigAudioCommand() {
    }

    private ConfigAudioCommand(Builder builder) {
        this.enabled = builder.enabled;
        this.globalVolume = builder.globalVolume;
    }

    @Override
    public String getType() {
        return type;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public Integer getGlobalVolume() {
        return globalVolume;
    }

    public static class Builder {
        private Boolean enabled;
        private Integer globalVolume;

        public Builder enabled(Boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder globalVolume(Integer globalVolume) {
            this.globalVolume = globalVolume;
            return this;
        }

        public ConfigAudioCommand build() {
            return new ConfigAudioCommand(this);
        }
    }

    @Override
    public String toString() {
        return "ConfigAudioCommand{" +
                "type='" + type + '\'' +
                ", enabled=" + enabled +
                ", globalVolume=" + globalVolume +
                '}';
    }
}
