package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request image command - requests device to capture and send an image
 */
public class RequestImageCommand implements Command {
    @JsonProperty("type")
    private final String type = "REQUEST_IMAGE";
    
    private String cam;
    private String start;

    public RequestImageCommand() {
    }

    private RequestImageCommand(Builder builder) {
        this.cam = builder.cam;
        this.start = builder.start;
    }

    public String getType() {
        return type;
    }

    public String getCam() {
        return cam;
    }

    public String getStart() {
        return start;
    }

    public static class Builder {
        private String cam;
        private String start;

        public Builder cam(String cam) {
            this.cam = cam;
            return this;
        }

        public Builder start(String start) {
            this.start = start;
            return this;
        }

        public RequestImageCommand build() {
            return new RequestImageCommand(this);
        }
    }

    @Override
    public String toString() {
        return "RequestImageCommand{" +
                "type='" + type + '\'' +
                ", cam='" + cam + '\'' +
                ", start='" + start + '\'' +
                '}';
    }
}
