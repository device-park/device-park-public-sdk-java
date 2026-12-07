package io.testinium.devicepark.model.reservations;

import java.time.Instant;

/**
 * Request body for creating a device reservation.
 *
 * <p>The server applies these rules and rejects the request when one fails:</p>
 * <ul>
 *   <li>{@code startsAt} must be before {@code endsAt} and must not be in the past.</li>
 *   <li>{@code endsAt} must be within the next 10 days.</li>
 *   <li>The duration may not exceed the pool's max allocation duration, or 2 hours when
 *       {@code devicePoolId} is omitted.</li>
 *   <li>Reservations must be enabled for the client on the device, and the range must not
 *       overlap another scheduled reservation of the same device.</li>
 *   <li>When {@code devicePoolId} is set, the pool must belong to the client and contain the device.</li>
 *   <li>A device that is busy now can still be reserved, but {@code startsAt} may not be earlier than
 *       the end of its current allocation.</li>
 * </ul>
 *
 * <h2>Example</h2>
 * <pre>
 * Instant startsAt = Instant.parse("2026-12-03T10:00:00Z");
 * DeviceReservationRequest req = DeviceReservationRequest.builder()
 *         .deviceSerial("R58M123ABC")
 *         .devicePoolId("pool-id")
 *         .startsAt(startsAt)
 *         .endsAt(startsAt.plus(1, ChronoUnit.HOURS))
 *         .build();
 * </pre>
 *
 * @since 1.1.6
 */
public class DeviceReservationRequest {

    private String deviceSerial;
    private String devicePoolId;
    private Instant startsAt;
    private Instant endsAt;

    public String getDeviceSerial() {
        return deviceSerial;
    }

    public void setDeviceSerial(String deviceSerial) {
        this.deviceSerial = deviceSerial;
    }

    public String getDevicePoolId() {
        return devicePoolId;
    }

    public void setDevicePoolId(String devicePoolId) {
        this.devicePoolId = devicePoolId;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = endsAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final DeviceReservationRequest req = new DeviceReservationRequest();

        /**
         * @param deviceSerial serial of the device to reserve (required)
         * @return this builder
         */
        public Builder deviceSerial(String deviceSerial) {
            req.setDeviceSerial(deviceSerial);
            return this;
        }

        /**
         * @param devicePoolId pool the reservation is made under; caps the duration by the pool's
         *                     max allocation duration. Optional.
         * @return this builder
         */
        public Builder devicePoolId(String devicePoolId) {
            req.setDevicePoolId(devicePoolId);
            return this;
        }

        /**
         * @param startsAt start of the reservation window (required)
         * @return this builder
         */
        public Builder startsAt(Instant startsAt) {
            req.setStartsAt(startsAt);
            return this;
        }

        /**
         * @param endsAt end of the reservation window, exclusive (required)
         * @return this builder
         */
        public Builder endsAt(Instant endsAt) {
            req.setEndsAt(endsAt);
            return this;
        }

        public DeviceReservationRequest build() {
            return req;
        }
    }
}
