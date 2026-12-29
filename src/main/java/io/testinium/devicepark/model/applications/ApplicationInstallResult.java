package io.testinium.devicepark.model.applications;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A successful installation of an application on a device without a session.
 */
public final class ApplicationInstallResult {

    private final String serial;
    private final String fileKey;
    private final String bundleId;
    private final String platform;
    private final String installMethod;

    @JsonCreator
    public ApplicationInstallResult(
            @JsonProperty("serial") String serial,
            @JsonProperty("fileKey") String fileKey,
            @JsonProperty("bundleId") String bundleId,
            @JsonProperty("platform") String platform,
            @JsonProperty("installMethod") String installMethod) {
        this.serial = serial;
        this.fileKey = fileKey;
        this.bundleId = bundleId;
        this.platform = platform;
        this.installMethod = installMethod;
    }

    public String serial() {
        return serial;
    }

    public String fileKey() {
        return fileKey;
    }

    /**
     * Bundle identifier of an iOS application; {@code null} for Android.
     */
    public String bundleId() {
        return bundleId;
    }

    public String platform() {
        return platform;
    }

    /**
     * How the server installed the application: {@code MDM}, {@code ZSIGN} or {@code ADB}.
     */
    public String installMethod() {
        return installMethod;
    }

    @Override
    public String toString() {
        return "ApplicationInstallResult{serial='" + serial + "', fileKey='" + fileKey
                + "', platform='" + platform + "', installMethod='" + installMethod + "'}";
    }
}
