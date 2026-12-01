package io.testinium.devicepark.model.reservations;

/**
 * Filter fields that can be used in reservation listing requests.
 *
 * <p>Results are always limited to the authenticated client's own reservations,
 * so there is no client filter.</p>
 *
 * @since 1.1.6
 */
public enum ReservationFilter {
    SERIAL("deviceSerial", String.class),
    RESERVATION_CODE("reservationCode", String.class),
    STATUS("status", String.class),
    USAGE("usage", String.class);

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
