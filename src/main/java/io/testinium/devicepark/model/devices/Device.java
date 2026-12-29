package io.testinium.devicepark.model.devices;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Device model returned from the Device Park Management API (external customer view).
 *
 * <p>Maps one-to-one to the server-side {@code ExternalDeviceResponse}.</p>
 */
public final class Device {

    private final Long id;
    private final String serial;
    private final String marketName;
    private final String model;
    private final String manufacturer;
    private final String platform;
    private final String platformVersion;
    private final String version;
    private final String state;
    private final Boolean isSimulator;
    private final Boolean isPublic;
    private final Integer batteryLevel;
    private final String totalSpace;
    private final String freeSpace;
    private final String usedSpace;

    /**
     * Creates a device without battery and storage information.
     */
    public Device(Long id, String serial, String marketName, String model, String manufacturer,
                  String platform, String platformVersion, String version, String state,
                  Boolean isSimulator, Boolean isPublic) {
        this(id, serial, marketName, model, manufacturer, platform, platformVersion, version, state,
                isSimulator, isPublic, null, null, null, null);
    }

    @JsonCreator
    public Device(
            @JsonProperty("id") Long id,
            @JsonProperty("serial") String serial,
            @JsonProperty("marketName") String marketName,
            @JsonProperty("model") String model,
            @JsonProperty("manufacturer") String manufacturer,
            @JsonProperty("platform") String platform,
            @JsonProperty("platformVersion") String platformVersion,
            @JsonProperty("version") String version,
            @JsonProperty("state") String state,
            @JsonProperty("isSimulator") Boolean isSimulator,
            @JsonProperty("isPublic") Boolean isPublic,
            @JsonProperty("batteryLevel") Integer batteryLevel,
            @JsonProperty("totalSpace") String totalSpace,
            @JsonProperty("freeSpace") String freeSpace,
            @JsonProperty("usedSpace") String usedSpace) {
        this.id = id;
        this.serial = serial;
        this.marketName = marketName;
        this.model = model;
        this.manufacturer = manufacturer;
        this.platform = platform;
        this.platformVersion = platformVersion;
        this.version = version;
        this.state = state;
        this.isSimulator = isSimulator;
        this.isPublic = isPublic;
        this.batteryLevel = batteryLevel;
        this.totalSpace = totalSpace;
        this.freeSpace = freeSpace;
        this.usedSpace = usedSpace;
    }

    public Long id() { return id; }
    public String serial() { return serial; }
    public String marketName() { return marketName; }
    public String model() { return model; }
    public String manufacturer() { return manufacturer; }
    public String platform() { return platform; }
    public String platformVersion() { return platformVersion; }
    public String version() { return version; }
    public String state() { return state; }

    public Boolean isSimulator() {
        return isSimulator;
    }

    public Boolean isPublic() {
        return isPublic;
    }

    /**
     * @return battery level between 0 and 100, or {@code null} if the device has not reported it
     * @since 1.1.9
     */
    public Integer batteryLevel() {
        return batteryLevel;
    }

    /**
     * @return total storage with its unit (e.g. {@code "112.3GB"}), or {@code null} if not reported
     * @since 1.1.9
     */
    public String totalSpace() {
        return totalSpace;
    }

    /**
     * @return free storage with its unit (e.g. {@code "94.9GB"}), or {@code null} if not reported
     * @since 1.1.9
     */
    public String freeSpace() {
        return freeSpace;
    }

    /**
     * @return used storage with its unit (e.g. {@code "17.4GB"}), or {@code null} if not reported
     * @since 1.1.9
     */
    public String usedSpace() {
        return usedSpace;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Device)) return false;
        Device that = (Device) o;
        return Objects.equals(id, that.id) && Objects.equals(serial, that.serial);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, serial);
    }

    @Override
    public String toString() {
        return "Device(id=" + id + ", serial=" + serial
                + ", model=" + model + ", platform=" + platform + " " + platformVersion
                + ", state=" + state + ", isSimulator=" + isSimulator + ", isPublic=" + isPublic
                + ", batteryLevel=" + batteryLevel + ", totalSpace=" + totalSpace
                + ", freeSpace=" + freeSpace + ", usedSpace=" + usedSpace + ")";
    }
}

