package io.testinium.devicepark.reservations;

import com.fasterxml.jackson.core.type.TypeReference;
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.core.json.JsonMapper;
import io.testinium.devicepark.model.allocation.DeviceAllocationRequest;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.common.Sorting;
import io.testinium.devicepark.model.reservations.DeviceReservationRequest;
import io.testinium.devicepark.model.reservations.Reservation;
import io.testinium.devicepark.model.reservations.ReservationFilter;
import io.testinium.devicepark.model.reservations.ReservationFilterRequest;
import io.testinium.devicepark.model.reservations.ReservationSearchRequest;
import io.testinium.devicepark.model.reservations.ReservationStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * API service for device reservations.
 *
 * <p>A reservation holds a device for the authenticated client during a future time window.
 * Typical flow: {@link #create(DeviceReservationRequest) create} a reservation and keep its
 * {@link Reservation#reservationCode() reservationCode} → when the window starts, allocate the
 * device with {@link DeviceAllocationRequest#setReservationCode(String) reservationCode} set →
 * start a session as usual. A reservation that is no longer needed can be
 * {@link #cancel(String) cancelled} while it is still {@code SCHEDULED}.</p>
 *
 * <p>Reservations belong to the API client, not to an end user. While a reservation is active,
 * the device can only be allocated with its code; other allocations on the device end at least
 * 5 minutes before the next reservation starts.</p>
 *
 * <p>Obtain instances of this service via {@link DeviceParkApiClient#reservations()}.</p>
 *
 * <h2>Endpoint Base Path</h2>
 * <p>{@code /allocation/api/v1/public/reservations}</p>
 *
 * @since 1.1.6
 */
public final class ReservationApi {

    private static final String RESERVATION_PATH = "/allocation/api/v1/public/reservations";
    private static final int SCHEDULED_PAGE_SIZE = 100;

    private final DeviceParkHttpClient deviceParkHttpClient;

    /**
     * Creates a new {@code ReservationApi}.
     *
     * <p>Usually not called directly; use {@link DeviceParkApiClient#reservations()}.</p>
     *
     * @param deviceParkHttpClient the shared HTTP client
     */
    public ReservationApi(DeviceParkHttpClient deviceParkHttpClient) {
        this.deviceParkHttpClient = deviceParkHttpClient;
    }

    /**
     * Creates a reservation for a device.
     *
     * <p>See {@link DeviceReservationRequest} for the rules the server applies. A rejected
     * request surfaces as a {@link RuntimeException} whose message carries the HTTP status and
     * the server's error body, including its {@code RESERVATION_ERR*} code.</p>
     *
     * @param request device, optional pool and time window (required)
     * @return the created reservation, including its {@code reservationCode}
     * @throws IllegalArgumentException if {@code request}, its device serial or its time window is missing
     */
    public Reservation create(DeviceReservationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request cannot be null");
        }
        if (isBlank(request.getDeviceSerial())) {
            throw new IllegalArgumentException("deviceSerial cannot be null or empty");
        }
        if (request.getStartsAt() == null || request.getEndsAt() == null) {
            throw new IllegalArgumentException("startsAt and endsAt are required");
        }
        String body = JsonMapper.toJson(request);
        String response = deviceParkHttpClient.post(RESERVATION_PATH, body, null);
        return JsonMapper.fromJson(response.getBytes(), new TypeReference<Reservation>() {
        });
    }

    /**
     * Lists the authenticated client's reservations in a paginated manner.
     *
     * @param request pagination and filter parameters; if {@code null}, default values
     *                ({@code page=0, size=20, sortBy=ID, direction=DESC}) are used
     * @return a single page of {@link Reservation} list
     */
    public PageDto<Reservation> list(ReservationSearchRequest request) {
        ReservationSearchRequest req = request != null ? request : ReservationSearchRequest.builder().build();
        Sorting s = req.getSorting();
        List<ReservationFilterRequest> filters = req.getFilters();

        Map<String, Object> qs = new LinkedHashMap<>();
        qs.put("sorting.page", s.getPage());
        qs.put("sorting.size", s.getSize());
        qs.put("sorting.sortBy", s.getSortBy());
        qs.put("sorting.direction", s.getDirection() != null ? s.getDirection().name() : null);

        if (filters != null) {
            int filterIndex = 0;
            for (ReservationFilterRequest filter : filters) {
                if (filter == null) {
                    continue;
                }
                qs.put("filters[" + filterIndex + "].key", filter.getKey());
                qs.put("filters[" + filterIndex + "].value", filter.getValue());
                qs.put("filters[" + filterIndex + "].operation", filter.getOperation());
                filterIndex++;
            }
        }

        String response = deviceParkHttpClient.get(RESERVATION_PATH, qs);
        return JsonMapper.fromJson(response.getBytes(), new TypeReference<PageDto<Reservation>>() {
        });
    }

    /**
     * Finds one of the authenticated client's reservations by its code.
     *
     * <p>Reservations of other clients are not visible, so a code that belongs to another
     * client yields an empty result.</p>
     *
     * @param reservationCode code returned when the reservation was created
     * @return the reservation, or empty if the client has no reservation with this code
     * @throws IllegalArgumentException if {@code reservationCode} is null or blank
     */
    public Optional<Reservation> get(String reservationCode) {
        if (isBlank(reservationCode)) {
            throw new IllegalArgumentException("reservationCode cannot be null or empty");
        }
        List<Reservation> data = list(ReservationSearchRequest.builder()
                .size(1)
                .addFilter(ReservationFilter.RESERVATION_CODE, reservationCode, SearchOperation.EQUAL)
                .build()).data();
        return data == null || data.isEmpty() ? Optional.empty() : Optional.of(data.get(0));
    }

    /**
     * Returns every {@code SCHEDULED} reservation of a device, both the one whose window is
     * currently open and the upcoming ones, reading all result pages.
     *
     * <p>Only the authenticated client's own reservations are returned. Reservations other
     * clients hold on the same device are not visible, although DevicePark still enforces
     * them on allocation.</p>
     *
     * @param deviceSerial serial of the device
     * @return the device's scheduled reservations, in the server's order (newest created first)
     * @throws IllegalArgumentException if {@code deviceSerial} is null or blank
     */
    public List<Reservation> listScheduled(String deviceSerial) {
        if (isBlank(deviceSerial)) {
            throw new IllegalArgumentException("deviceSerial cannot be null or empty");
        }
        PageDto<Reservation> firstPage = scheduledPage(deviceSerial, 0);
        List<Reservation> reservations = new ArrayList<>(firstPage.data());
        IntStream.range(1, firstPage.totalPages())
                .mapToObj(page -> scheduledPage(deviceSerial, page).data())
                .forEach(reservations::addAll);
        return reservations;
    }

    private PageDto<Reservation> scheduledPage(String deviceSerial, int page) {
        return list(ReservationSearchRequest.builder()
                .page(page)
                .size(SCHEDULED_PAGE_SIZE)
                .addFilter(ReservationFilter.SERIAL, deviceSerial, SearchOperation.EQUAL)
                .addFilter(ReservationFilter.STATUS, ReservationStatus.SCHEDULED, SearchOperation.EQUAL)
                .build());
    }

    /**
     * Cancels a {@code SCHEDULED} reservation owned by the authenticated client.
     * The cancelled reservation no longer blocks the device.
     *
     * @param reservationCode code of the reservation to cancel
     * @throws IllegalArgumentException if {@code reservationCode} is null or blank
     */
    public void cancel(String reservationCode) {
        if (isBlank(reservationCode)) {
            throw new IllegalArgumentException("reservationCode cannot be null or empty");
        }
        deviceParkHttpClient.delete(RESERVATION_PATH + "/" + reservationCode, null);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
