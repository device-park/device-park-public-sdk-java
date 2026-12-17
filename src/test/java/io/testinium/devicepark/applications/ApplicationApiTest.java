package io.testinium.devicepark.applications;

import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationApiTest {

    @Test
    void downloadRequestsOctetStreamForTheFileKey() throws Exception {
        RecordingHttpClient http = new RecordingHttpClient(new byte[]{1, 2, 3});
        ApplicationApi api = new ApplicationApi(http);

        try (InputStream in = api.download("file-key")) {
            assertArrayEquals(new byte[]{1, 2, 3}, readAll(in));
        }

        assertEquals("GET", http.method);
        assertEquals("/storage/api/v1/public/applications/file-key", http.path);
        assertEquals("application/octet-stream", http.headers.get("Accept"));
    }

    @Test
    void downloadRejectsBlankFileKeyWithoutCallingServer() {
        RecordingHttpClient http = new RecordingHttpClient(new byte[0]);
        ApplicationApi api = new ApplicationApi(http);

        assertThrows(IllegalArgumentException.class, () -> api.download(null));
        assertThrows(IllegalArgumentException.class, () -> api.download(" "));
        assertNull(http.method);
    }

    private static byte[] readAll(InputStream in) throws Exception {
        byte[] buffer = new byte[16];
        int read = in.read(buffer);
        if (read < 0) {
            return new byte[0];
        }
        byte[] result = new byte[read];
        System.arraycopy(buffer, 0, result, 0, read);
        return result;
    }

    private static final class RecordingHttpClient extends DeviceParkHttpClient {

        private final byte[] responseBody;
        private String method;
        private String path;
        private Map<String, String> headers;

        RecordingHttpClient(byte[] responseBody) {
            super("https://dp.example", 5, Credentials.of("client-id", "client-secret"));
            this.responseBody = responseBody;
        }

        @Override
        public InputStream openStream(String path, Map<String, String> headers) {
            this.method = "GET";
            this.path = path;
            this.headers = headers;
            return new ByteArrayInputStream(responseBody);
        }
    }
}
