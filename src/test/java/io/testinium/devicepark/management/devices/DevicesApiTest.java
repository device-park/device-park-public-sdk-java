package io.testinium.devicepark.management.devices;

import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DevicesApiTest {

    private static final String SERIAL = "R58M123ABC";
    private static final String STREAM_URL =
            "wss://device-park-device-screen-stream.testinium.com/ws/v2/devices/" + SERIAL
                    + "/stream?ticket=6c1d0c2e-1b2a-4d3e-9f80-112233445566";

    @Test
    void streamTicketUrlPostsAndReturnsUrlWithoutAccessToken() {
        RecordingHttpClient http = new RecordingHttpClient("{\"url\":\"" + STREAM_URL + "\"}");

        String url = new DevicesApi(http, null).streamTicketUrl(SERIAL);

        assertEquals("POST", http.method);
        assertEquals("/management/api/v2/public/devices/" + SERIAL + "/stream-ticket", http.path);
        assertNull(http.body);
        assertEquals(STREAM_URL, url);
        assertFalse(url.contains("token="));
    }

    @Test
    void streamTicketUrlRejectsBlankSerial() {
        RecordingHttpClient http = new RecordingHttpClient("{\"url\":\"" + STREAM_URL + "\"}");
        DevicesApi api = new DevicesApi(http, null);

        assertThrows(IllegalArgumentException.class, () -> api.streamTicketUrl(null));
        assertThrows(IllegalArgumentException.class, () -> api.streamTicketUrl(" "));
        assertNull(http.method);
    }

    @Test
    void streamTicketUrlRejectsEmptyUrl() {
        RecordingHttpClient http = new RecordingHttpClient("{\"url\":\"  \"}");

        assertThrows(IllegalStateException.class, () -> new DevicesApi(http, null).streamTicketUrl(SERIAL));
    }

    private static final class RecordingHttpClient extends DeviceParkHttpClient {

        private final String responseBody;
        private String method;
        private String path;
        private String body;

        RecordingHttpClient(String responseBody) {
            super("https://dp.example", 5, Credentials.of("client-id", "client-secret"));
            this.responseBody = responseBody;
        }

        @Override
        public String post(String path, String body, Map<String, String> headers) {
            this.method = "POST";
            this.path = path;
            this.body = body;
            return responseBody;
        }
    }
}
