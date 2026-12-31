package io.testinium.devicepark.management.devices;

import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.devices.DeviceApp;
import io.testinium.devicepark.model.devices.DeviceAppFilter;
import io.testinium.devicepark.model.devices.ListDeviceAppsRequest;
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

    @Test
    void appsSendsPaginationAndFiltersAndParsesPage() {
        RecordingHttpClient http = new RecordingHttpClient("{\"size\":20,\"page\":0,\"totalPages\":1,"
                + "\"totalElements\":1,\"data\":[{\"id\":102,\"bundleIdentifier\":\"com.example.testapp\","
                + "\"fullyInstalled\":true,\"isDefault\":false,\"unknownField\":1}]}");

        PageDto<DeviceApp> page = new DevicesApi(http, null).apps(SERIAL, ListDeviceAppsRequest.builder()
                .addFilter(DeviceAppFilter.IS_DEFAULT, false, SearchOperation.EQUAL)
                .build());

        assertEquals("GET", http.method);
        assertEquals("/management/api/v1/public/devices/" + SERIAL + "/apps", http.path);
        assertEquals(0, http.query.get("sorting.page"));
        assertEquals(20, http.query.get("sorting.size"));
        assertEquals("ID", http.query.get("sorting.sortBy"));
        assertEquals("DESC", http.query.get("sorting.direction"));
        assertEquals(DeviceAppFilter.IS_DEFAULT, http.query.get("filters[0].key"));
        assertEquals(false, http.query.get("filters[0].value"));
        assertEquals(SearchOperation.EQUAL, http.query.get("filters[0].operation"));
        assertEquals("com.example.testapp", page.data().get(0).bundleIdentifier());
        assertEquals(Boolean.FALSE, page.data().get(0).isDefault());
        assertEquals(Boolean.TRUE, page.data().get(0).fullyInstalled());
    }

    @Test
    void appsRejectsBlankSerial() {
        RecordingHttpClient http = new RecordingHttpClient("{}");
        DevicesApi api = new DevicesApi(http, null);

        assertThrows(IllegalArgumentException.class, () -> api.apps(null));
        assertThrows(IllegalArgumentException.class, () -> api.apps(" "));
        assertNull(http.method);
    }

    private static final class RecordingHttpClient extends DeviceParkHttpClient {

        private final String responseBody;
        private String method;
        private String path;
        private String body;
        private Map<String, ?> query;

        RecordingHttpClient(String responseBody) {
            super("https://dp.example", 5, Credentials.of("client-id", "client-secret"));
            this.responseBody = responseBody;
        }

        @Override
        public String get(String path, Map<String, ?> queryParams) {
            this.method = "GET";
            this.path = path;
            this.query = queryParams;
            return responseBody;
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
