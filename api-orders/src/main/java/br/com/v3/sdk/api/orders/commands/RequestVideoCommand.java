package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request video command - requests device to capture and send video
 */
public class RequestVideoCommand implements Command {
    @JsonProperty("type")
    private final String type = "REQUEST_VIDEO";
    
    private String cam;
    private String start;
    private String end;

    public RequestVideoCommand() {
    }

    private RequestVideoCommand(Builder builder) {
        this.cam = builder.cam;
        this.start = builder.start;
        this.end = builder.end;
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

    public String getEnd() {
        return end;
    }

    public static class Builder {
        private String cam;
        private String start;
        private String end;

        public Builder cam(String cam) {
            this.cam = cam;
            return this;
        }

        public Builder start(String start) {
            this.start = start;
            return this;
        }

        public Builder end(String end) {
            this.end = end;
            return this;
        }

        public RequestVideoCommand build() {
            return new RequestVideoCommand(this);
        }
    }

    @Override
    public String toString() {
        return "RequestVideoCommand{" +
                "type='" + type + '\'' +
                ", cam='" + cam + '\'' +
                ", start='" + start + '\'' +
                ", end='" + end + '\'' +
                '}';
    }
}
