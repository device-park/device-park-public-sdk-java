package io.testinium.devicepark.model.devices;

/**
 * Filter fields that can be used in device application listing requests.
 *
 * <p>The constant name is sent to the server as the filter key.</p>
 *
 * @since 1.1.8
 */
public enum DeviceAppFilter {
    /** Bundle identifier or package name ({@code String}). */
    BUNDLE_IDENTIFIER,
    /** Whether the application is a default/system application ({@code Boolean}). */
    IS_DEFAULT,
    /** File key of the stored application ({@code String}). */
    FILE_KEY
}
