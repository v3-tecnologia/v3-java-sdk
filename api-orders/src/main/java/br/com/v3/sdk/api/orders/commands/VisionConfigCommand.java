package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Vision config command - configures vision detection features
 */
public class VisionConfigCommand implements Command {
    @JsonProperty("type")
    private final String type = "VISION_CONFIG";

    @JsonProperty("active_face_detect")
    private Boolean activeFaceDetect;

    public VisionConfigCommand() {
    }

    private VisionConfigCommand(Builder builder) {
        this.activeFaceDetect = builder.activeFaceDetect;
    }

    @Override
    public String getType() {
        return type;
    }

    public Boolean getActiveFaceDetect() {
        return activeFaceDetect;
    }

    public static class Builder {
        private Boolean activeFaceDetect;

        public Builder activeFaceDetect(Boolean activeFaceDetect) {
            this.activeFaceDetect = activeFaceDetect;
            return this;
        }

        public VisionConfigCommand build() {
            return new VisionConfigCommand(this);
        }
    }
}
