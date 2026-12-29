package io.testinium.devicepark.applications;

/**
 * Why an application could not be installed.
 */
public enum ApplicationInstallError {

    DEVICE_NOT_FOUND("APP_INSTALL_ERR001"),
    PUBLIC_DEVICE_NOT_SUPPORTED("APP_INSTALL_ERR002"),
    DEVICE_OFFLINE("APP_INSTALL_ERR003"),
    DEVICE_BUSY("APP_INSTALL_ERR004"),
    PLATFORM_MISMATCH("APP_INSTALL_ERR005"),
    APPLICATION_NOT_FOUND("APP_INSTALL_ERR006"),
    DEVICE_NOT_PROVISIONED("APP_INSTALL_ERR007"),
    APPLICATION_METADATA_MISSING("APP_INSTALL_ERR008"),
    SIGNING_FAILED("APP_INSTALL_ERR009"),
    INSTALLATION_FAILED("APP_INSTALL_ERR010"),
    TIMEOUT("APP_INSTALL_ERR011"),
    /**
     * The server answered with something that is not part of the install contract.
     */
    UNKNOWN(null);

    private final String code;

    ApplicationInstallError(String code) {
        this.code = code;
    }

    /**
     * The server's error code; {@code null} for {@link #UNKNOWN}.
     */
    public String code() {
        return code;
    }

    static ApplicationInstallError fromCode(String code) {
        for (ApplicationInstallError error : values()) {
            if (error.code != null && error.code.equals(code)) {
                return error;
            }
        }
        return UNKNOWN;
    }
}
