package io.testinium.devicepark.model.reservations;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;

/**
 * A device reservation as returned by the reservation endpoints.
 *
 * <p>A reservation belongs to the API client that created it, not to an end user. Applications
 * that serve several users through one client must keep the owner of each
 * {@link #reservationCode()} themselves.</p>
 *
 * @since 1.1.6
 */
public final class Reservation {

    private final String reservationCode;
    private final String deviceSerial;
    private final String clientId;
    private final String devicePoolId;
    private final Instant startsAt;
    private final Instant endsAt;
    private final ReservationStatus status;
    private final ReservationUsage usage;
    private final Boolean deviceReserved;
    private final Instant createdAt;
    private final Instant updatedAt;

    @JsonCreator
    public Reservation(
            @JsonProperty("reservationCode") String reservationCode,
            @JsonProperty("deviceSerial") String deviceSerial,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("devicePoolId") String devicePoolId,
            @JsonProperty("startsAt") Instant startsAt,
            @JsonProperty("endsAt") Instant endsAt,
            @JsonProperty("status") ReservationStatus status,
            @JsonProperty("usage") ReservationUsage usage,
            @JsonProperty("deviceReserved") Boolean deviceReserved,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("updatedAt") Instant updatedAt) {
        this.reservationCode = reservationCode;
        this.deviceSerial = deviceSerial;
        this.clientId = clientId;
        this.devicePoolId = devicePoolId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = status;
        this.usage = usage;
        this.deviceReserved = deviceReserved;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * @return unique code of the reservation; send it as
     * {@link io.testinium.devicepark.model.allocation.DeviceAllocationRequest#setReservationCode(String) reservationCode}
     * to allocate the device during the reservation window, and use it to cancel the reservation
     */
    public String reservationCode() {
        return reservationCode;
    }

    public String deviceSerial() {
        return deviceSerial;
    }

    /**
     * @return the API client that owns the reservation
     */
    public String clientId() {
        return clientId;
    }

    /**
     * @return the pool the reservation was made under, or {@code null} if none was given
     */
    public String devicePoolId() {
        return devicePoolId;
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    public ReservationStatus status() {
        return status;
    }

    public ReservationUsage usage() {
        return usage;
    }

    /**
     * @return {@code true} while the reservation window holds the device in the {@code Reserved} state
     */
    public Boolean deviceReserved() {
        return deviceReserved;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return Objects.equals(reservationCode, that.reservationCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationCode);
    }

    @Override
    public String toString() {
        return "Reservation(reservationCode=" + reservationCode + ", deviceSerial=" + deviceSerial
                + ", devicePoolId=" + devicePoolId + ", startsAt=" + startsAt + ", endsAt=" + endsAt
                + ", status=" + status + ", usage=" + usage + ")";
    }
}
