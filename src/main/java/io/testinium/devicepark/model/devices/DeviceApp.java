package io.testinium.devicepark.model.devices;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Application installed on a device.
 *
 * <p>Maps to the server-side {@code DeviceAppsResponse}. All fields are nullable.</p>
 *
 * @since 1.1.8
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class DeviceApp {

    private final Long id;
    private final String bundleIdentifier;
    private final Boolean fullyInstalled;
    private final String installedAt;
    private final String updatedAt;
    private final Boolean isDefault;

    @JsonCreator
    public DeviceApp(
            @JsonProperty("id") Long id,
            @JsonProperty("bundleIdentifier") String bundleIdentifier,
            @JsonProperty("fullyInstalled") Boolean fullyInstalled,
            @JsonProperty("installedAt") String installedAt,
            @JsonProperty("updatedAt") String updatedAt,
            @JsonProperty("isDefault") Boolean isDefault) {
        this.id = id;
        this.bundleIdentifier = bundleIdentifier;
        this.fullyInstalled = fullyInstalled;
        this.installedAt = installedAt;
        this.updatedAt = updatedAt;
        this.isDefault = isDefault;
    }

    public Long id() { return id; }
    public String bundleIdentifier() { return bundleIdentifier; }
    public Boolean fullyInstalled() { return fullyInstalled; }
    public String installedAt() { return installedAt; }
    public String updatedAt() { return updatedAt; }
    public Boolean isDefault() { return isDefault; }

    @Override
    public String toString() {
        return "DeviceApp(id=" + id + ", bundleIdentifier=" + bundleIdentifier
                + ", fullyInstalled=" + fullyInstalled + ", isDefault=" + isDefault + ")";
    }
}
