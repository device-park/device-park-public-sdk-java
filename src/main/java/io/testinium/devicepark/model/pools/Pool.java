package io.testinium.devicepark.model.pools;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Pool model returned from the API.
 */
public final class Pool {

    private final String id;
    private final String name;
    private final Boolean isDefault;
    private final Boolean reservationEnabled;

    /**
     * Creates a pool value without reservation status.
     *
     * @param id        pool id
     * @param name      pool name
     * @param isDefault whether the pool is the client default
     */
    public Pool(String id, String name, Boolean isDefault) {
        this(id, name, isDefault, null);
    }

    /**
     * Creates a pool value.
     *
     * @param id                 pool id
     * @param name               pool name
     * @param isDefault          whether the pool is the client default
     * @param reservationEnabled whether reservation is enabled; {@code null} when omitted
     */
    @JsonCreator
    public Pool(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("isDefault") Boolean isDefault,
            @JsonProperty("reservationEnabled") Boolean reservationEnabled) {
        this.id = id;
        this.name = name;
        this.isDefault = isDefault;
        this.reservationEnabled = reservationEnabled;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Boolean isDefault() {
        return isDefault;
    }

    /**
     * Whether reservation is enabled for this pool.
     *
     * @return {@code true} when enabled, {@code false} when disabled, or {@code null}
     * when the response omitted the field
     * @since 1.1.7
     */
    public Boolean reservationEnabled() {
        return reservationEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pool)) return false;
        Pool pool = (Pool) o;
        return Objects.equals(id, pool.id)
                && Objects.equals(name, pool.name)
                && Objects.equals(isDefault, pool.isDefault)
                && Objects.equals(reservationEnabled, pool.reservationEnabled);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, isDefault, reservationEnabled);
    }

    @Override
    public String toString() {
        return "Pool(id=" + id + ", name=" + name + ", isDefault=" + isDefault
                + ", reservationEnabled=" + reservationEnabled + ")";
    }
}
