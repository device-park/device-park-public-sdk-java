package io.testinium.devicepark.model.reservations;

import java.time.Instant;

/**
 * Filter fields that can be used in reservation listing requests.
 *
 * <p>Results are always limited to the authenticated client's own reservations,
 * so there is no client filter.</p>
 *
 * <p>{@link #STARTS_AT} and {@link #ENDS_AT} take an {@link Instant}, which is sent in ISO-8601 UTC
 * ({@code 2026-12-03T10:00:00Z}). Use them with {@code GREATER_THAN} or {@code LESS_THAN}. For example,
 * reservations that overlap {@code [from, to)} are {@code STARTS_AT LESS_THAN to} and
 * {@code ENDS_AT GREATER_THAN from}.</p>
 *
 * @since 1.1.6
 */
public enum ReservationFilter {
    SERIAL("deviceSerial", String.class),
    RESERVATION_CODE("reservationCode", String.class),
    STATUS("status", String.class),
    USAGE("usage", String.class),
    /**
     * Start of the reservation window.
     */
    STARTS_AT("startsAt", Instant.class),
    /**
     * End of the reservation window, exclusive.
     */
    ENDS_AT("endsAt", Instant.class);

    private final String dbField;
    private final Class<?> aClass;

    ReservationFilter(String dbField, Class<?> aClass) {
        this.dbField = dbField;
        this.aClass = aClass;
    }

    public String getDbField() {
        return dbField;
    }

    public Class<?> getAClass() {
        return aClass;
    }
}
