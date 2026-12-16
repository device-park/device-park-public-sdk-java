package io.testinium.devicepark.management.pools;

import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.model.pools.Pool;
import io.testinium.devicepark.model.pools.PoolSettings;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoolsApiSettingsTest {

    private static final String SETTINGS_JSON = "{\"reservationEnabled\":true}";

    @Test
    void settingsReturnsTheSettingsObject() {
        RecordingHttpClient http = new RecordingHttpClient(SETTINGS_JSON);

        PoolSettings settings = new PoolsApi(http).settings("pool-1");

        assertEquals("GET", http.method);
        assertEquals("/management/api/v1/public/pools/pool-1/settings", http.path);
        assertTrue(settings.reservationEnabled());
    }

    @Test
    void setReservationEnabledPutsTheFlagAndReturnsSettings() {
        RecordingHttpClient http = new RecordingHttpClient("{\"reservationEnabled\":false}");

        PoolSettings settings = new PoolsApi(http).setReservationEnabled("pool-1", false);

        assertEquals("PUT", http.method);
        assertEquals("/management/api/v1/public/pools/pool-1/settings", http.path);
        assertEquals("{\"reservationEnabled\":false}", http.body);
        assertFalse(settings.reservationEnabled());
    }

    @Test
    void settingsRejectsBlankPoolIdWithoutCallingServer() {
        RecordingHttpClient http = new RecordingHttpClient(SETTINGS_JSON);
        PoolsApi api = new PoolsApi(http);

        assertThrows(IllegalArgumentException.class, () -> api.settings(null));
        assertThrows(IllegalArgumentException.class, () -> api.settings(" "));
        assertThrows(IllegalArgumentException.class, () -> api.setReservationEnabled(null, true));
        assertNull(http.method);
    }

    @Test
    void poolParsesReservationEnabledFromListPayload() {
        Pool pool = new Pool("pool-1", "Android", false, true);

        assertEquals("pool-1", pool.id());
        assertTrue(pool.reservationEnabled());
        assertNull(new Pool("pool-1", "Android", false).reservationEnabled());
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
        public String get(String path) {
            this.method = "GET";
            this.path = path;
            return responseBody;
        }

        @Override
        public String put(String path, String body, Map<String, String> headers) {
            this.method = "PUT";
            this.path = path;
            this.body = body;
            return responseBody;
        }
    }
}
