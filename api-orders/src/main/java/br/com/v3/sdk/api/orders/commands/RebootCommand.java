package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Reboot command - restarts the device
 */
public class RebootCommand implements Command {
    @JsonProperty("type")
    private final String type = "REBOOT";
    
    private Integer delay; // Optional delay in seconds

    public RebootCommand() {
    }

    private RebootCommand(Builder builder) {
        this.delay = builder.delay;
    }

    public String getType() {
        return type;
    }

    public Integer getDelay() {
        return delay;
    }

    public static class Builder {
        private Integer delay;

        public Builder delay(Integer delaySeconds) {
            this.delay = delaySeconds;
            return this;
        }

        public RebootCommand build() {
            return new RebootCommand(this);
        }
    }

    @Override
    public String toString() {
        return "RebootCommand{" +
                "type='" + type + '\'' +
                ", delay=" + delay +
                '}';
    }
}
