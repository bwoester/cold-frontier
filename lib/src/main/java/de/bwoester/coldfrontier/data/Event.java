package de.bwoester.coldfrontier.data;

/**
 * Wraps a value-store payload. Domain payloads carry their own effective game time when needed.
 *
 * @param <T> payload type
 * @param payload stored value or {@code null} for a deletion notification
 */
public record Event<T>(T payload) {
}
