package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Dataplan config command - configures data plan restrictions
 */
public class DataplanConfigCommand implements Command {
    @JsonProperty("type")
    private final String type = "DATAPLAN_CONFIG";

    @JsonProperty("block_reason")
    private String blockReason;

    @JsonProperty("cycle_day")
    private Integer cycleDay;

    @JsonProperty("is_blocked")
    private Boolean isBlocked;

    @JsonProperty("total_mb")
    private Integer totalMb;

    public DataplanConfigCommand() {
    }

    private DataplanConfigCommand(Builder builder) {
        this.blockReason = builder.blockReason;
        this.cycleDay = builder.cycleDay;
        this.isBlocked = builder.isBlocked;
        this.totalMb = builder.totalMb;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getBlockReason() {
        return blockReason;
    }

    public Integer getCycleDay() {
        return cycleDay;
    }

    public Boolean getIsBlocked() {
        return isBlocked;
    }

    public Integer getTotalMb() {
        return totalMb;
    }

    public static class Builder {
        private String blockReason;
        private Integer cycleDay;
        private Boolean isBlocked;
        private Integer totalMb;

        public Builder blockReason(String blockReason) {
            this.blockReason = blockReason;
            return this;
        }

        public Builder cycleDay(Integer cycleDay) {
            this.cycleDay = cycleDay;
            return this;
        }

        public Builder isBlocked(Boolean isBlocked) {
            this.isBlocked = isBlocked;
            return this;
        }

        public Builder totalMb(Integer totalMb) {
            this.totalMb = totalMb;
            return this;
        }

        public DataplanConfigCommand build() {
            return new DataplanConfigCommand(this);
        }
    }
}
