package io.testinium.devicepark.model.allocation;

/**
 * Criteria sent in a new device allocation (allocation) request.
 *
 * <p>Provide {@code serial} to pin one device, or at least one of {@code manufacturer},
 * {@code model}, {@code platform}, and {@code platformVersion}. Blank profile fields are
 * ignored. The server locks the first available device that matches the provided fields.</p>
 *
 * <h2>Example</h2>
 * <pre>
 * DeviceAllocationRequest req = DeviceAllocationRequest.builder()
 *         .platform("Android")
 *         .platformVersion("13")
 *         .priority(2)
 *         .build();
 * </pre>
 *
 * <h2>Priority</h2>
 * <p>Must be between {@code 1} (highest) and {@code 5} (lowest);
 * defaults to {@code 3}.</p>
 *
 * <h2>Reserved devices</h2>
 * <p>While a device is inside an active reservation window, only the client that owns the
 * reservation can allocate it, and only by sending the matching {@code reservationCode}
 * together with the device {@code serial}. Without a reservation code, allocation is rejected
 * for a device that is reserved for the current time, or whose next reservation starts within
 * 5 minutes.</p>
 *
 * @since 1.0.0
 */
public class DeviceAllocationRequest {

    private String serial;
    private String manufacturer;
    private String model;
    private String platform;
    private String platformVersion;
    private String devicePoolId;
    private String reservationCode;
    private Integer priority = 3;
    private RemoveAppSelection removeApps = RemoveAppSelection.NO_REMOVE;

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getPlatformVersion() {
        return platformVersion;
    }

    public void setPlatformVersion(String platformVersion) {
        this.platformVersion = platformVersion;
    }

    public String getDevicePoolId() {
        return devicePoolId;
    }

    public void setDevicePoolId(String devicePoolId) {
        this.devicePoolId = devicePoolId;
    }

    /**
     * @return the reservation code sent with this allocation, or {@code null} for a regular allocation
     * @since 1.1.6
     */
    public String getReservationCode() {
        return reservationCode;
    }

    /**
     * Sets the code of the reservation this allocation consumes.
     *
     * @param reservationCode code returned by
     *                        {@link io.testinium.devicepark.reservations.ReservationApi#create reservation create};
     *                        {@code null} for a regular allocation
     * @since 1.1.6
     */
    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        if (priority == null) {
            this.priority = 3;
            return;
        }
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("priority must be between 1 and 5");
        }
        this.priority = priority;
    }

    public RemoveAppSelection getRemoveApps() {
        return removeApps;
    }

    public void setRemoveApps(RemoveAppSelection removeApps) {
        if (removeApps == null) {
            this.removeApps = RemoveAppSelection.NO_REMOVE;
            return;
        }
        this.removeApps = removeApps;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final DeviceAllocationRequest req = new DeviceAllocationRequest();

        public Builder serial(String serial) {
            req.setSerial(serial);
            return this;
        }

        public Builder manufacturer(String manufacturer) {
            req.setManufacturer(manufacturer);
            return this;
        }

        public Builder model(String model) {
            req.setModel(model);
            return this;
        }

        public Builder platform(String platform) {
            req.setPlatform(platform);
            return this;
        }

        public Builder platformVersion(String platformVersion) {
            req.setPlatformVersion(platformVersion);
            return this;
        }

        public Builder devicePoolId(String devicePoolId) {
            req.setDevicePoolId(devicePoolId);
            return this;
        }

        /**
         * @param reservationCode code of the reservation this allocation consumes
         * @return this builder
         * @see DeviceAllocationRequest#setReservationCode(String)
         * @since 1.1.6
         */
        public Builder reservationCode(String reservationCode) {
            req.setReservationCode(reservationCode);
            return this;
        }

        public Builder priority(Integer priority) {
            req.setPriority(priority);
            return this;
        }

        public Builder removeApps(RemoveAppSelection removeApps) {
            req.setRemoveApps(removeApps);
            return this;
        }

        public DeviceAllocationRequest build() {
            return req;
        }
    }
}
