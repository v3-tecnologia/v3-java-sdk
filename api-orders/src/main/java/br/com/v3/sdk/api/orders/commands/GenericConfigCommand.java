package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Generic config command - generic device configuration
 */
public class GenericConfigCommand implements Command {
    @JsonProperty("type")
    private final String type = "CONFIG";

    private String module;
    private String key;
    private String value;
    @JsonProperty("type")
    private String paramType;

    public GenericConfigCommand() {
    }

    private GenericConfigCommand(Builder builder) {
        this.module = builder.module;
        this.key = builder.key;
        this.value = builder.value;
        this.paramType = builder.paramType;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getModule() {
        return module;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public String getParamType() {
        return paramType;
    }

    public static class Builder {
        private String module;
        private String key;
        private String value;
        private String paramType;

        public Builder module(String module) {
            this.module = module;
            return this;
        }

        public Builder key(String key) {
            this.key = key;
            return this;
        }

        public Builder value(String value) {
            this.value = value;
            return this;
        }

        public Builder paramType(String paramType) {
            this.paramType = paramType;
            return this;
        }

        public GenericConfigCommand build() {
            return new GenericConfigCommand(this);
        }
    }
}
