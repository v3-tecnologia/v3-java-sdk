package br.com.v3.sdk.api.management;

import br.com.v3.sdk.api.BaseOperationBuilder;
import br.com.v3.sdk.api.management.models.ManagementDeleteResponse;
import br.com.v3.sdk.api.management.models.ManagementDevice;
import br.com.v3.sdk.api.management.models.ManagementDevicesPage;

/**
 * Fluent builders for management device operations.
 */
public final class ManagementOperations {
    private ManagementOperations() {
    }

    public static CreateBuilder create(ManagementDevice device) {
        return new CreateBuilder().device(device);
    }

    public static ListBuilder list() {
        return new ListBuilder();
    }

    public static GetBuilder get(String deviceId) {
        return new GetBuilder().deviceId(deviceId);
    }

    public static UpdateBuilder update(String deviceId, ManagementDevice device) {
        return new UpdateBuilder().deviceId(deviceId).device(device);
    }

    public static DeleteBuilder delete(String deviceId) {
        return new DeleteBuilder().deviceId(deviceId);
    }

    public static final class CreateBuilder extends BaseOperationBuilder<ManagementDevice, CreateBuilder> {
        private CreateBuilder() {
            method("POST");
            path("/v1/devices");
            responseType(ManagementDevice.class);
        }

        @Override
        protected CreateBuilder self() {
            return this;
        }

        public CreateBuilder device(ManagementDevice device) {
            body(device);
            return this;
        }
    }

    public static final class ListBuilder extends BaseOperationBuilder<ManagementDevicesPage, ListBuilder> {
        private Integer page;
        private Integer perPage;

        private ListBuilder() {
            method("GET");
            responseType(ManagementDevicesPage.class);
            updatePath();
        }

        @Override
        protected ListBuilder self() {
            return this;
        }

        public ListBuilder page(int page) {
            this.page = page;
            updatePath();
            return this;
        }

        public ListBuilder perPage(int perPage) {
            this.perPage = perPage;
            updatePath();
            return this;
        }

        private void updatePath() {
            StringBuilder p = new StringBuilder("/v1/devices");
            boolean hasQuery = false;
            if (page != null) {
                p.append(hasQuery ? '&' : '?').append("page=").append(page);
                hasQuery = true;
            }
            if (perPage != null) {
                p.append(hasQuery ? '&' : '?').append("per_page=").append(perPage);
            }
            path(p.toString());
        }
    }

    public static final class GetBuilder extends BaseOperationBuilder<ManagementDevice, GetBuilder> {
        private GetBuilder() {
            method("GET");
            responseType(ManagementDevice.class);
        }

        @Override
        protected GetBuilder self() {
            return this;
        }

        public GetBuilder deviceId(String deviceId) {
            path("/v1/devices/" + deviceId);
            return this;
        }
    }

    public static final class UpdateBuilder extends BaseOperationBuilder<ManagementDevice, UpdateBuilder> {
        private UpdateBuilder() {
            method("PUT");
            responseType(ManagementDevice.class);
        }

        @Override
        protected UpdateBuilder self() {
            return this;
        }

        public UpdateBuilder deviceId(String deviceId) {
            path("/v1/devices/" + deviceId);
            return this;
        }

        public UpdateBuilder device(ManagementDevice device) {
            body(device);
            return this;
        }
    }

    public static final class DeleteBuilder extends BaseOperationBuilder<ManagementDeleteResponse, DeleteBuilder> {
        private DeleteBuilder() {
            method("DELETE");
            responseType(ManagementDeleteResponse.class);
        }

        @Override
        protected DeleteBuilder self() {
            return this;
        }

        public DeleteBuilder deviceId(String deviceId) {
            path("/v1/devices/" + deviceId);
            return this;
        }
    }
}
