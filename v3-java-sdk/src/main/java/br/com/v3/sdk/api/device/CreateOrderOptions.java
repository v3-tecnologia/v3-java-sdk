package br.com.v3.sdk.api.device;

/**
 * Optional settings for creating orders through the Device API.
 *
 * Default behavior: do not send correlation_id.
 */
public final class CreateOrderOptions {
    private final String correlationId;
    private final boolean autoGenerateCorrelationId;

    private CreateOrderOptions(Builder builder) {
        this.correlationId = builder.correlationId;
        this.autoGenerateCorrelationId = builder.autoGenerateCorrelationId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public boolean isAutoGenerateCorrelationId() {
        return autoGenerateCorrelationId;
    }

    public static final class Builder {
        private String correlationId;
        private boolean autoGenerateCorrelationId;

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder autoGenerateCorrelationId(boolean autoGenerateCorrelationId) {
            this.autoGenerateCorrelationId = autoGenerateCorrelationId;
            return this;
        }

        public CreateOrderOptions build() {
            if (correlationId != null && !correlationId.trim().isEmpty() && autoGenerateCorrelationId) {
                throw new IllegalStateException("Use either correlationId or autoGenerateCorrelationId, not both");
            }
            return new CreateOrderOptions(this);
        }
    }
}
