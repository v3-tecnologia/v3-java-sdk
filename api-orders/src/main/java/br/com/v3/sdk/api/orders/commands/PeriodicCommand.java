package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Periodic command - configures periodic messaging intervals
 */
public class PeriodicCommand implements Command {
    @JsonProperty("type")
    private final String type = "PERIODIC";

    @JsonProperty("on_message_period_seconds")
    private Integer onMessagePeriodSeconds;

    @JsonProperty("on_message_first_seconds")
    private Integer onMessageFirstSeconds;

    @JsonProperty("off_message_periodic_seconds")
    private Integer offMessagePeriodicSeconds;

    public PeriodicCommand() {
    }

    private PeriodicCommand(Builder builder) {
        this.onMessagePeriodSeconds = builder.onMessagePeriodSeconds;
        this.onMessageFirstSeconds = builder.onMessageFirstSeconds;
        this.offMessagePeriodicSeconds = builder.offMessagePeriodicSeconds;
    }

    @Override
    public String getType() {
        return type;
    }

    public Integer getOnMessagePeriodSeconds() {
        return onMessagePeriodSeconds;
    }

    public Integer getOnMessageFirstSeconds() {
        return onMessageFirstSeconds;
    }

    public Integer getOffMessagePeriodicSeconds() {
        return offMessagePeriodicSeconds;
    }

    public static class Builder {
        private Integer onMessagePeriodSeconds;
        private Integer onMessageFirstSeconds;
        private Integer offMessagePeriodicSeconds;

        public Builder onMessagePeriodSeconds(Integer onMessagePeriodSeconds) {
            this.onMessagePeriodSeconds = onMessagePeriodSeconds;
            return this;
        }

        public Builder onMessageFirstSeconds(Integer onMessageFirstSeconds) {
            this.onMessageFirstSeconds = onMessageFirstSeconds;
            return this;
        }

        public Builder offMessagePeriodicSeconds(Integer offMessagePeriodicSeconds) {
            this.offMessagePeriodicSeconds = offMessagePeriodicSeconds;
            return this;
        }

        public PeriodicCommand build() {
            return new PeriodicCommand(this);
        }
    }
}
