package br.com.v3.sdk.core;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.concurrent.CompletableFuture;

/**
 * Represents the result of an operation that can succeed or fail.
 * This pattern ensures type-safe error handling without exceptions for expected failures.
 *
 * @param <T> The type of the success value
 */
public abstract class Result<T> {

    /**
     * Static factory methods for convenient construction.
     */
    public static <T> Result<T> success(T value) {
        return new Success<>(value);
    }

    public static <T> Result<T> failure(String message) {
        return new Failure<>(message);
    }

    public static <T> Result<T> validationFailure(String... errors) {
        return new ValidationFailure<>(errors);
    }

    /**
     * Executes different actions based on the result state (pattern matching).
     */
    public <R> R match(
            Function<T, R> onSuccess,
            Function<String, R> onFailure,
            Function<String[], R> onValidationFailure) {
        if (this instanceof Success) {
            return onSuccess.apply(((Success<T>) this).getValue());
        } else if (this instanceof Failure) {
            return onFailure.apply(((Failure<T>) this).getMessage());
        } else if (this instanceof ValidationFailure) {
            return onValidationFailure.apply(((ValidationFailure<T>) this).getErrors());
        }
        throw new IllegalStateException("Unknown result type: " + this.getClass());
    }

    /**
     * Executes an action based on the result state for side effects.
     */
    public void match(
            Consumer<T> onSuccess,
            Consumer<String> onFailure,
            Consumer<String[]> onValidationFailure) {
        if (this instanceof Success) {
            onSuccess.accept(((Success<T>) this).getValue());
        } else if (this instanceof Failure) {
            onFailure.accept(((Failure<T>) this).getMessage());
        } else if (this instanceof ValidationFailure) {
            onValidationFailure.accept(((ValidationFailure<T>) this).getErrors());
        }
    }

    /**
     * Transforms the success value using a selector function (monadic bind).
     */
    public <R> Result<R> flatMap(java.util.function.Function<T, Result<R>> mapper) {
        if (this instanceof Success) {
            return mapper.apply(((Success<T>) this).getValue());
        } else if (this instanceof Failure) {
            return new Failure<>(((Failure<T>) this).getMessage());
        } else if (this instanceof ValidationFailure) {
            return new ValidationFailure<>(((ValidationFailure<T>) this).getErrors());
        }
        throw new IllegalStateException("Unknown result type: " + this.getClass());
    }

    /**
     * Transforms the success value using a selector function (monadic map).
     */
    public <R> Result<R> map(java.util.function.Function<T, R> mapper) {
        if (this instanceof Success) {
            return new Success<>(mapper.apply(((Success<T>) this).getValue()));
        } else if (this instanceof Failure) {
            return new Failure<>(((Failure<T>) this).getMessage());
        } else if (this instanceof ValidationFailure) {
            return new ValidationFailure<>(((ValidationFailure<T>) this).getErrors());
        }
        throw new IllegalStateException("Unknown result type: " + this.getClass());
    }

    /**
     * Recovers from failure with a default value.
     */
    public T getOrElse(T defaultValue) {
        if (this instanceof Success) {
            return ((Success<T>) this).getValue();
        }
        return defaultValue;
    }

    /**
     * Recovers from failure with a computed value.
     */
    public T getOrElseGet(java.util.function.Supplier<T> supplier) {
        if (this instanceof Success) {
            return ((Success<T>) this).getValue();
        }
        return supplier.get();
    }

    public boolean isSuccess() {
        return this instanceof Success;
    }

    public boolean isFailure() {
        return this instanceof Failure || this instanceof ValidationFailure;
    }

    /**
     * Bridges this result to CompletableFuture for interop with reactive stacks
     * such as Reactor (Mono.fromFuture) and RxJava (Single.fromFuture).
     */
    public CompletableFuture<T> toCompletableFuture() {
        if (this instanceof Success) {
            return CompletableFuture.completedFuture(((Success<T>) this).getValue());
        }

        CompletableFuture<T> future = new CompletableFuture<>();
        if (this instanceof Failure) {
            future.completeExceptionally(new ResultFailureException(((Failure<T>) this).getMessage()));
            return future;
        }

        if (this instanceof ValidationFailure) {
            future.completeExceptionally(new ResultValidationException(((ValidationFailure<T>) this).getErrors()));
            return future;
        }

        future.completeExceptionally(new IllegalStateException("Unknown result type: " + this.getClass()));
        return future;
    }

    public static class ResultFailureException extends RuntimeException {
        public ResultFailureException(String message) {
            super(message);
        }
    }

    public static class ResultValidationException extends RuntimeException {
        private final String[] errors;

        public ResultValidationException(String[] errors) {
            super("Validation failed");
            this.errors = errors != null ? errors.clone() : new String[0];
        }

        public String[] getErrors() {
            return errors.clone();
        }
    }

    public static final class Success<T> extends Result<T> {
        private final T value;

        public Success(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }

        @Override
        public String toString() {
            return "Success{" + "value=" + value + '}';
        }
    }

    public static final class Failure<T> extends Result<T> {
        private final String message;

        public Failure(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return "Failure{" + "message='" + message + '\'' + '}';
        }
    }

    public static final class ValidationFailure<T> extends Result<T> {
        private final String[] errors;

        public ValidationFailure(String[] errors) {
            this.errors = errors;
        }

        public ValidationFailure(String error) {
            this.errors = new String[]{error};
        }

        public String[] getErrors() {
            return errors;
        }

        @Override
        public String toString() {
            return "ValidationFailure{" + "errors=" + java.util.Arrays.toString(errors) + '}';
        }
    }
}
