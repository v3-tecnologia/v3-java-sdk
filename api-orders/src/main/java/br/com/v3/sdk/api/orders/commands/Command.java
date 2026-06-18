package br.com.v3.sdk.api.orders.commands;

/**
 * Base interface for all command types
 */
public interface Command {
    /**
     * Returns the command type identifier
     */
    String getType();
}
