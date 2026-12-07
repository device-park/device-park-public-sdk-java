package io.testinium.devicepark.reservations;

import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.core.json.JsonMapper;
import io.testinium.devicepark.model.allocation.DeviceAllocationRequest;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.reservations.DeviceReservationRequest;
import io.testinium.devicepark.model.reservations.Reservation;
import io.testinium.devicepark.model.reservations.ReservationFilter;
import io.testinium.devicepark.model.reservations.ReservationSearchRequest;
import io.testinium.devicepark.model.reservations.ReservationStatus;
import io.testinium.devicepark.model.reservations.ReservationUsage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationApiTest {

    private static final String PATH = "/allocation/api/v1/public/reservations";

    private static final String RESERVATION_JSON = "{"
            + "\"reservationCode\":\"3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f\","
            + "\"deviceSerial\":\"R58M123ABC\","
            + "\"clientId\":\"live-testing\","
            + "\"devicePoolId\":\"pool-1\","
            + "\"startsAt\":\"2026-12-03T10:00:00Z\","
            + "\"endsAt\":\"2026-12-03T11:00:00Z\","
            + "\"status\":\"SCHEDULED\","
            + "\"usage\":\"NOT_USED\","
            + "\"deviceReserved\":false,"
            + "\"createdAt\":\"2026-12-01T09:00:00.123456Z\","
            + "\"updatedAt\":\"2026-12-01T09:00:00.123456Z\""
            + "}";

    @Test
    void createPostsRequestAndParsesReservation() {
        RecordingHttpClient http = new RecordingHttpClient(RESERVATION_JSON);
        ReservationApi api = new ReservationApi(http);

        Reservation reservation = api.create(DeviceReservationRequest.builder()
                .deviceSerial("R58M123ABC")
                .devicePoolId("pool-1")
                .startsAt(Instant.parse("2026-12-03T10:00:00Z"))
                .endsAt(Instant.parse("2026-12-03T11:00:00Z"))
                .build());

        assertEquals("POST", http.method);
        assertEquals(PATH, http.path);
        assertEquals("{\"deviceSerial\":\"R58M123ABC\",\"devicePoolId\":\"pool-1\","
                        + "\"startsAt\":\"2026-12-03T10:00:00Z\",\"endsAt\":\"2026-12-03T11:00:00Z\"}",
                http.body);

        assertEquals("3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f", reservation.reservationCode());
        assertEquals("R58M123ABC", reservation.deviceSerial());
        assertEquals("pool-1", reservation.devicePoolId());
        assertEquals(Instant.parse("2026-12-03T10:00:00Z"), reservation.startsAt());
        assertEquals(Instant.parse("2026-12-03T11:00:00Z"), reservation.endsAt());
        assertEquals(ReservationStatus.SCHEDULED, reservation.status());
        assertEquals(ReservationUsage.NOT_USED, reservation.usage());
        assertFalse(reservation.deviceReserved());
    }

    @Test
    void createLeavesOutPoolWhenNotSet() {
        RecordingHttpClient http = new RecordingHttpClient(RESERVATION_JSON);

        new ReservationApi(http).create(DeviceReservationRequest.builder()
                .deviceSerial("R58M123ABC")
                .startsAt(Instant.parse("2026-12-03T10:00:00Z"))
                .endsAt(Instant.parse("2026-12-03T11:00:00Z"))
                .build());

        assertFalse(http.body.contains("devicePoolId"));
    }

    @Test
    void createRejectsIncompleteRequestWithoutCallingServer() {
        RecordingHttpClient http = new RecordingHttpClient(RESERVATION_JSON);
        ReservationApi api = new ReservationApi(http);
        Instant start = Instant.parse("2026-12-03T10:00:00Z");

        assertThrows(IllegalArgumentException.class, () -> api.create(null));
        assertThrows(IllegalArgumentException.class, () -> api.create(DeviceReservationRequest.builder()
                .deviceSerial(" ").startsAt(start).endsAt(start.plusSeconds(3600)).build()));
        assertThrows(IllegalArgumentException.class, () -> api.create(DeviceReservationRequest.builder()
                .deviceSerial("R58M123ABC").startsAt(start).build()));
        assertNull(http.method);
    }

    @Test
    void listSendsSortingAndFiltersAsQueryParameters() {
        RecordingHttpClient http = new RecordingHttpClient(page(RESERVATION_JSON));

        PageDto<Reservation> page = new ReservationApi(http).list(ReservationSearchRequest.builder()
                .page(0).size(50)
                .addFilter(ReservationFilter.SERIAL, "R58M123ABC", SearchOperation.EQUAL)
                .addFilter(ReservationFilter.STATUS, ReservationStatus.SCHEDULED, SearchOperation.EQUAL)
                .build());

        assertEquals("GET", http.method);
        assertEquals("https://dp.example" + PATH
                        + "?sorting.page=0&sorting.size=50&sorting.sortBy=ID&sorting.direction=DESC"
                        + "&filters%5B0%5D.key=SERIAL&filters%5B0%5D.value=R58M123ABC&filters%5B0%5D.operation=EQUAL"
                        + "&filters%5B1%5D.key=STATUS&filters%5B1%5D.value=SCHEDULED&filters%5B1%5D.operation=EQUAL",
                http.requestUri());
        assertEquals(1, page.data().size());
        assertEquals("R58M123ABC", page.data().get(0).deviceSerial());
    }

    @Test
    void listUsesDefaultSortingWhenRequestIsNull() {
        RecordingHttpClient http = new RecordingHttpClient(page());

        PageDto<Reservation> page = new ReservationApi(http).list(null);

        assertEquals("https://dp.example" + PATH
                        + "?sorting.page=0&sorting.size=20&sorting.sortBy=ID&sorting.direction=DESC",
                http.requestUri());
        assertTrue(page.isEmpty());
    }

    @Test
    void listSendsTimeFiltersAsIso8601() {
        RecordingHttpClient http = new RecordingHttpClient(page());

        new ReservationApi(http).list(ReservationSearchRequest.builder()
                .addFilter(ReservationFilter.STARTS_AT, Instant.parse("2026-12-03T11:00:00Z"), SearchOperation.LESS_THAN)
                .addFilter(ReservationFilter.ENDS_AT, Instant.parse("2026-12-03T10:00:00Z"), SearchOperation.GREATER_THAN)
                .build());

        assertEquals("https://dp.example" + PATH
                        + "?sorting.page=0&sorting.size=20&sorting.sortBy=ID&sorting.direction=DESC"
                        + "&filters%5B0%5D.key=STARTS_AT&filters%5B0%5D.value=2026-12-03T11%3A00%3A00Z&filters%5B0%5D.operation=LESS_THAN"
                        + "&filters%5B1%5D.key=ENDS_AT&filters%5B1%5D.value=2026-12-03T10%3A00%3A00Z&filters%5B1%5D.operation=GREATER_THAN",
                http.requestUri());
    }

    @Test
    void unknownStatusAndUsageDoNotBreakDeserialization() {
        String json = RESERVATION_JSON
                .replace("\"SCHEDULED\"", "\"EXPIRED\"")
                .replace("\"NOT_USED\"", "\"PARTIALLY_USED\"");
        RecordingHttpClient http = new RecordingHttpClient(page(json));

        Reservation reservation = new ReservationApi(http).list(null).data().get(0);

        assertEquals(ReservationStatus.UNKNOWN, reservation.status());
        assertEquals(ReservationUsage.UNKNOWN, reservation.usage());
    }

    @Test
    void listBySerialFiltersOnSerialWithDefaultPaging() {
        RecordingHttpClient http = new RecordingHttpClient(page(RESERVATION_JSON));

        PageDto<Reservation> page = new ReservationApi(http).listBySerial("R58M123ABC");

        assertEquals("https://dp.example" + PATH
                        + "?sorting.page=0&sorting.size=20&sorting.sortBy=ID&sorting.direction=DESC"
                        + "&filters%5B0%5D.key=SERIAL&filters%5B0%5D.value=R58M123ABC&filters%5B0%5D.operation=EQUAL",
                http.requestUri());
        assertEquals(1, page.data().size());
    }

    @Test
    void listBySerialRejectsBlankSerial() {
        RecordingHttpClient http = new RecordingHttpClient(page());
        ReservationApi api = new ReservationApi(http);

        assertThrows(IllegalArgumentException.class, () -> api.listBySerial(null));
        assertThrows(IllegalArgumentException.class, () -> api.listBySerial(" "));
        assertNull(http.method);
    }

    @Test
    void listByCodeFiltersOnReservationCode() {
        RecordingHttpClient http = new RecordingHttpClient(page(RESERVATION_JSON));

        PageDto<Reservation> page = new ReservationApi(http).listByCode("3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f");

        assertEquals("https://dp.example" + PATH
                        + "?sorting.page=0&sorting.size=20&sorting.sortBy=ID&sorting.direction=DESC"
                        + "&filters%5B0%5D.key=RESERVATION_CODE"
                        + "&filters%5B0%5D.value=3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f"
                        + "&filters%5B0%5D.operation=EQUAL",
                http.requestUri());
        assertEquals("3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f", page.data().get(0).reservationCode());
    }

    @Test
    void listByCodeRejectsBlankCode() {
        RecordingHttpClient http = new RecordingHttpClient(page());
        ReservationApi api = new ReservationApi(http);

        assertThrows(IllegalArgumentException.class, () -> api.listByCode(null));
        assertThrows(IllegalArgumentException.class, () -> api.listByCode(" "));
        assertNull(http.method);
    }

    @Test
    void cancelSendsDeleteWithReservationCode() {
        RecordingHttpClient http = new RecordingHttpClient("");

        new ReservationApi(http).cancel("3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f");

        assertEquals("DELETE", http.method);
        assertEquals(PATH + "/3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f", http.path);
    }

    @Test
    void cancelRejectsBlankCode() {
        RecordingHttpClient http = new RecordingHttpClient("");
        ReservationApi api = new ReservationApi(http);

        assertThrows(IllegalArgumentException.class, () -> api.cancel(null));
        assertThrows(IllegalArgumentException.class, () -> api.cancel("  "));
        assertNull(http.method);
    }

    @Test
    void allocationRequestCarriesReservationCodeOnlyWhenSet() {
        String withCode = JsonMapper.toJson(DeviceAllocationRequest.builder()
                .serial("R58M123ABC")
                .reservationCode("3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f")
                .build());
        String withoutCode = JsonMapper.toJson(DeviceAllocationRequest.builder()
                .serial("R58M123ABC")
                .build());

        assertTrue(withCode.contains("\"reservationCode\":\"3f2b6c1e-9a4d-4c55-8f0e-1d2c3b4a5e6f\""));
        assertFalse(withoutCode.contains("reservationCode"));
    }

    private static String page(String... reservations) {
        return "{\"size\":20,\"page\":0,\"totalPages\":" + (reservations.length > 0 ? 1 : 0)
                + ",\"totalElements\":" + reservations.length + ",\"data\":[" + String.join(",", reservations) + "]}";
    }

    /**
     * Records the last request instead of sending it, and answers with a canned body.
     */
    private static final class RecordingHttpClient extends DeviceParkHttpClient {

        private final String responseBody;
        private String method;
        private String path;
        private Map<String, ?> queryParams;
        private String body;

        RecordingHttpClient(String responseBody) {
            super("https://dp.example", 5, Credentials.of("client-id", "client-secret"));
            this.responseBody = responseBody;
        }

        String requestUri() {
            return buildUri("https://dp.example", path, queryParams).toString();
        }

        @Override
        public String get(String path, Map<String, ?> queryParams) {
            this.method = "GET";
            this.path = path;
            this.queryParams = queryParams;
            return responseBody;
        }

        @Override
        public String post(String path, String body, Map<String, String> headers) {
            this.method = "POST";
            this.path = path;
            this.body = body;
            return responseBody;
        }

        @Override
        public String delete(String path, Map<String, String> headers) {
            this.method = "DELETE";
            this.path = path;
            return responseBody;
        }
    }
}
