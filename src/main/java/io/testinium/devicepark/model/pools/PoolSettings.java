package io.testinium.devicepark.model.pools;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Settings of a device pool owned by the authenticated client.
 *
 * <p>Later pool settings are added as fields on this object. The current field
 * is whether reservation is enabled for the pool.</p>
 *
 * @since 1.1.7
 */
public final class PoolSettings {

    private final Boolean reservationEnabled;

    /**
     * Creates pool settings.
     *
     * @param reservationEnabled whether devices in the pool can be reserved;
     *                           {@code null} when the response omitted the field
     */
    @JsonCreator
    public PoolSettings(@JsonProperty("reservationEnabled") Boolean reservationEnabled) {
        this.reservationEnabled = reservationEnabled;
    }

    /**
     * Whether reservation is enabled for the pool.
     *
     * @return {@code true} when enabled, {@code false} when disabled, or {@code null}
     * when the response omitted the field
     */
    @JsonProperty("reservationEnabled")
    public Boolean reservationEnabled() {
        return reservationEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PoolSettings)) return false;
        PoolSettings that = (PoolSettings) o;
        return Objects.equals(reservationEnabled, that.reservationEnabled);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationEnabled);
    }

    @Override
    public String toString() {
        return "PoolSettings(reservationEnabled=" + reservationEnabled + ")";
    }
}
