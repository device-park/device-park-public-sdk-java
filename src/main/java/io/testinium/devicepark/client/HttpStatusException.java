package io.testinium.devicepark.client;

import java.io.IOException;

/**
 * The server answered with a non-successful HTTP status.
 */
public class HttpStatusException extends IOException {

    private static final long serialVersionUID = 1L;

    private final int statusCode;
    private final String responseBody;

    public HttpStatusException(int statusCode, String responseBody) {
        super("HTTP Request Failed with status: " + statusCode + " body: " + responseBody);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int statusCode() {
        return statusCode;
    }

    public String responseBody() {
        return responseBody;
    }
}
