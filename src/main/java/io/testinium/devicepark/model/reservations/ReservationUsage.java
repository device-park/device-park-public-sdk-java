package io.testinium.devicepark.model.reservations;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Whether a reservation was ever consumed by an allocation.
 *
 * <p>The value moves from {@link #NOT_USED} to {@link #USED} once and stays there.</p>
 *
 * @since 1.1.6
 */
public enum ReservationUsage {
    /**
     * No allocation has been started with this reservation's code.
     */
    NOT_USED,
    /**
     * An allocation has been started with this reservation's code.
     */
    USED,
    /**
     * Returned when the server reports a value this SDK version does not know.
     * Never sent by the server and should not be used as a filter value.
     */
    UNKNOWN;

    /**
     * Resolves a server value without failing on values added after this SDK version.
     *
     * @param value usage name as sent by the server
     * @return the matching usage, {@code null} for a {@code null} value, otherwise {@link #UNKNOWN}
     */
    @JsonCreator
    public static ReservationUsage fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ReservationUsage usage : values()) {
            if (usage.name().equalsIgnoreCase(value)) {
                return usage;
            }
        }
        return UNKNOWN;
    }
}
