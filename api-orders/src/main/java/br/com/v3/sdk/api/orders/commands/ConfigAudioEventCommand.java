package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Config audio event command - configures audio event behavior
 */
public class ConfigAudioEventCommand implements Command {
    @JsonProperty("type")
    private final String type = "CONFIG_AUDIO_EVENT";

    private String action;
    private String eventName;
    private Boolean eventEnabled;
    private Boolean soundEnabled;
    private Boolean voiceEnabled;
    private String packageName;
    private String folderName;
    private Integer volume;
    private Boolean isPriority;
    private String tenant;
    private String assetId;
    private String assetType;
    private String checksum;

    public ConfigAudioEventCommand() {
    }

    private ConfigAudioEventCommand(Builder builder) {
        this.action = builder.action;
        this.eventName = builder.eventName;
        this.eventEnabled = builder.eventEnabled;
        this.soundEnabled = builder.soundEnabled;
        this.voiceEnabled = builder.voiceEnabled;
        this.packageName = builder.packageName;
        this.folderName = builder.folderName;
        this.volume = builder.volume;
        this.isPriority = builder.isPriority;
        this.tenant = builder.tenant;
        this.assetId = builder.assetId;
        this.assetType = builder.assetType;
        this.checksum = builder.checksum;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getAction() {
        return action;
    }

    public String getEventName() {
        return eventName;
    }

    public Boolean getEventEnabled() {
        return eventEnabled;
    }

    public Boolean getSoundEnabled() {
        return soundEnabled;
    }

    public Boolean getVoiceEnabled() {
        return voiceEnabled;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getFolderName() {
        return folderName;
    }

    public Integer getVolume() {
        return volume;
    }

    public Boolean getIsPriority() {
        return isPriority;
    }

    public String getTenant() {
        return tenant;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getAssetType() {
        return assetType;
    }

    public String getChecksum() {
        return checksum;
    }

    public static class Builder {
        private String action;
        private String eventName;
        private Boolean eventEnabled;
        private Boolean soundEnabled;
        private Boolean voiceEnabled;
        private String packageName;
        private String folderName;
        private Integer volume;
        private Boolean isPriority;
        private String tenant;
        private String assetId;
        private String assetType;
        private String checksum;

        public Builder action(String action) {
            this.action = action;
            return this;
        }

        public Builder eventName(String eventName) {
            this.eventName = eventName;
            return this;
        }

        public Builder eventEnabled(Boolean eventEnabled) {
            this.eventEnabled = eventEnabled;
            return this;
        }

        public Builder soundEnabled(Boolean soundEnabled) {
            this.soundEnabled = soundEnabled;
            return this;
        }

        public Builder voiceEnabled(Boolean voiceEnabled) {
            this.voiceEnabled = voiceEnabled;
            return this;
        }

        public Builder packageName(String packageName) {
            this.packageName = packageName;
            return this;
        }

        public Builder folderName(String folderName) {
            this.folderName = folderName;
            return this;
        }

        public Builder volume(Integer volume) {
            this.volume = volume;
            return this;
        }

        public Builder isPriority(Boolean isPriority) {
            this.isPriority = isPriority;
            return this;
        }

        public Builder tenant(String tenant) {
            this.tenant = tenant;
            return this;
        }

        public Builder assetId(String assetId) {
            this.assetId = assetId;
            return this;
        }

        public Builder assetType(String assetType) {
            this.assetType = assetType;
            return this;
        }

        public Builder checksum(String checksum) {
            this.checksum = checksum;
            return this;
        }

        public ConfigAudioEventCommand build() {
            return new ConfigAudioEventCommand(this);
        }
    }
}
