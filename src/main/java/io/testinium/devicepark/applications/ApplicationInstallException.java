package io.testinium.devicepark.applications;

/**
 * Thrown when the server refuses or fails an application installation.
 */
public class ApplicationInstallException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ApplicationInstallError error;
    private final int statusCode;
    private final String code;

    public ApplicationInstallException(ApplicationInstallError error, int statusCode, String code, String message,
                                       Throwable cause) {
        super(message, cause);
        this.error = error;
        this.statusCode = statusCode;
        this.code = code;
    }

    public ApplicationInstallError error() {
        return error;
    }

    /**
     * HTTP status of the response.
     */
    public int statusCode() {
        return statusCode;
    }

    /**
     * Error code sent by the server, or {@code null} if the response carried none.
     */
    public String code() {
        return code;
    }
}
