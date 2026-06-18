package br.com.v3.sdk.api;

/**
 * Base fluent builder for typed operations.
 *
 * @param <R> response type
 * @param <B> concrete builder type
 */
public abstract class BaseOperationBuilder<R, B extends BaseOperationBuilder<R, B>> {
    protected String method;
    protected String path;
    protected Object body;
    protected Class<R> responseType;

    protected abstract B self();

    public B method(String method) {
        this.method = method;
        return self();
    }

    public B path(String path) {
        this.path = path;
        return self();
    }

    public B body(Object body) {
        this.body = body;
        return self();
    }

    public B responseType(Class<R> responseType) {
        this.responseType = responseType;
        return self();
    }

    public Operation<R> build() {
        if (method == null || method.isEmpty()) {
            throw new IllegalStateException("method is required");
        }
        if (path == null || path.isEmpty()) {
            throw new IllegalStateException("path is required");
        }
        if (responseType == null) {
            throw new IllegalStateException("responseType is required");
        }

        final String finalMethod = method;
        final String finalPath = path;
        final Object finalBody = body;
        final Class<R> finalResponseType = responseType;

        return new Operation<R>() {
            @Override
            public String method() {
                return finalMethod;
            }

            @Override
            public String path() {
                return finalPath;
            }

            @Override
            public Object body() {
                return finalBody;
            }

            @Override
            public Class<R> responseType() {
                return finalResponseType;
            }
        };
    }
}
