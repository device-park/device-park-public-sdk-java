package io.testinium.devicepark.model.reservations;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Lifecycle status of a device reservation.
 *
 * <p>Whether the reservation was consumed by an allocation is reported separately by
 * {@link ReservationUsage}.</p>
 *
 * @since 1.1.6
 */
public enum ReservationStatus {
    /**
     * The reservation window has not ended yet and holds the device for its client.
     * Only reservations in this status can be cancelled.
     */
    SCHEDULED,
    /**
     * The reservation window has ended.
     */
    COMPLETED,
    /**
     * The reservation was cancelled. It no longer blocks the device.
     */
    CANCELLED,
    /**
     * Returned when the server reports a status this SDK version does not know.
     * Never sent by the server and should not be used as a filter value.
     */
    UNKNOWN;

    /**
     * Resolves a server value without failing on statuses added after this SDK version.
     *
     * @param value status name as sent by the server
     * @return the matching status, {@code null} for a {@code null} value, otherwise {@link #UNKNOWN}
     */
    @JsonCreator
    public static ReservationStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ReservationStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return UNKNOWN;
    }
}
