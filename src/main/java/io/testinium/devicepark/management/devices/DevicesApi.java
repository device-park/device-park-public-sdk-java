package io.testinium.devicepark.management.devices;

import com.fasterxml.jackson.core.type.TypeReference;
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.core.json.JsonMapper;
import io.testinium.devicepark.management.pools.PoolsApi;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.common.Sorting;
import io.testinium.devicepark.model.devices.Device;
import io.testinium.devicepark.model.devices.DeviceApp;
import io.testinium.devicepark.model.devices.DeviceAppFilterRequest;
import io.testinium.devicepark.model.devices.DeviceFilter;
import io.testinium.devicepark.model.devices.DeviceFilterRequest;
import io.testinium.devicepark.model.devices.ListDeviceAppsRequest;
import io.testinium.devicepark.model.devices.ListDevicesRequest;
import io.testinium.devicepark.model.pools.Pool;
import io.testinium.devicepark.model.sessions.StreamUrl;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API service for device management (devices) operations.
 *
 * <p>Used to list devices visible to the authorized client, fetch details
 * by serial number, list the applications installed on a device, and request a one-time screen stream ticket for a private device.</p>
 *
 * <p>Obtain instances of this service via {@link
 * DeviceParkApiClient#devices()}.</p>
 *
 * <h2>Endpoint Base Path</h2>
 * <ul>
 *   <li>Devices: {@code /management/api/v2/public/devices}</li>
 *   <li>Installed applications: {@code /management/api/v1/public/devices/{serial}/apps}</li>
 *   <li>Screen stream ticket: {@code /management/api/v2/public/devices/{serial}/stream-ticket}</li>
 * </ul>
 *
 * @since 1.0.0
 */
public final class DevicesApi {

    private static final String DEVICES_PATH = "/management/api/v2/public/devices";

    private final DeviceParkHttpClient deviceParkHttpClient;
    private final PoolsApi poolsApi;

    /**
     * Creates a new {@code DevicesApi}.
     *
     * @param deviceParkHttpClient the shared HTTP client
     * @param poolsApi             pools API used to resolve the default pool
     */
    public DevicesApi(DeviceParkHttpClient deviceParkHttpClient, PoolsApi poolsApi) {
        this.deviceParkHttpClient = deviceParkHttpClient;
        this.poolsApi = poolsApi;
    }

    /**
     * Lists devices in a paginated manner.
     *
     * @param request pagination/sorting parameters; if {@code null},
     *                default values are used
     * @return a single page of {@link Device} list
     */
    public PageDto<Device> list(ListDevicesRequest request) {
        ListDevicesRequest req = request != null ? request : ListDevicesRequest.builder().build();
        Sorting s = req.getSorting();
        List<DeviceFilterRequest> filters = req.getFilters();

        Map<String, Object> qs = new LinkedHashMap<>();
        qs.put("sorting.page", s.getPage());
        qs.put("sorting.size", s.getSize());
        qs.put("sorting.sortBy", s.getSortBy());
        qs.put("sorting.direction", s.getDirection() != null ? s.getDirection().name() : null);

        if (filters != null) {
            int filterIndex = 0;
            for (DeviceFilterRequest filter : filters) {
                if (filter == null) {
                    continue;
                }
                qs.put("filters[" + filterIndex + "].key", filter.getKey());
                qs.put("filters[" + filterIndex + "].value", filter.getValue());
                qs.put("filters[" + filterIndex + "].operation", filter.getOperation());
                filterIndex++;
            }
        }

        String response = deviceParkHttpClient.get(DEVICES_PATH, qs);
        return JsonMapper.fromJson(response.getBytes(), new TypeReference<PageDto<Device>>() {
        });
    }

    /**
     * Lists devices that belong to the client's default pool.
     *
     * <p>Resolves the default pool via {@link PoolsApi#getDefaultPool()} and
     * applies a {@link DeviceFilter#POOL_ID} filter. Any existing {@code POOL_ID}
     * filter in {@code request} is ignored so the default pool always wins.</p>
     *
     * @param request pagination/sorting/extra filters; if {@code null},
     *                default values are used
     * @return a single page of {@link Device} list from the default pool
     */
    public PageDto<Device> listByDefaultPool(ListDevicesRequest request) {
        ListDevicesRequest req = request != null ? request : ListDevicesRequest.builder().build();
        Sorting s = req.getSorting();
        Pool pool = poolsApi.getDefaultPool();

        ListDevicesRequest.Builder builder = ListDevicesRequest.builder()
                .page(s.getPage())
                .size(s.getSize())
                .sortBy(s.getSortBy())
                .direction(s.getDirection())
                .addFilter(DeviceFilter.POOL_ID, pool.id(), SearchOperation.EQUAL);

        List<DeviceFilterRequest> filters = req.getFilters();
        if (filters != null) {
            for (DeviceFilterRequest filter : filters) {
                if (filter == null || DeviceFilter.POOL_ID.equals(filter.getKey())) {
                    continue;
                }
                builder.addFilter(filter.getKey(), filter.getValue(), filter.getOperation());
            }
        }

        return list(builder.build());
    }

    /**
     * Fetches details of a single device by serial number.
     *
     * @param serial the device's unique serial number
     * @return device details
     */
    public Device get(String serial) {
        String response = deviceParkHttpClient.get("/management/api/v1/public/devices/" + serial, null);
        return JsonMapper.fromJson(response.getBytes(), new TypeReference<Device>() {
        });
    }

    /**
     * Lists the applications installed on a device, using default pagination.
     *
     * @param serial the device's unique serial number
     * @return a single page of {@link DeviceApp}
     * @since 1.1.8
     */
    public PageDto<DeviceApp> apps(String serial) {
        return apps(serial, null);
    }

    /**
     * Lists the applications installed on a device in a paginated manner.
     *
     * <p>The device must be assigned to the caller, otherwise the server
     * responds with {@code 404}.</p>
     *
     * @param serial  the device's unique serial number
     * @param request pagination/sorting/filters; if {@code null},
     *                default values are used
     * @return a single page of {@link DeviceApp}
     * @since 1.1.8
     */
    public PageDto<DeviceApp> apps(String serial, ListDeviceAppsRequest request) {
        if (serial == null || serial.trim().isEmpty()) {
            throw new IllegalArgumentException("serial cannot be null or empty");
        }
        ListDeviceAppsRequest req = request != null ? request : ListDeviceAppsRequest.builder().build();
        Sorting s = req.getSorting();

        Map<String, Object> qs = new LinkedHashMap<>();
        qs.put("sorting.page", s.getPage());
        qs.put("sorting.size", s.getSize());
        qs.put("sorting.sortBy", s.getSortBy());
        qs.put("sorting.direction", s.getDirection() != null ? s.getDirection().name() : null);

        int filterIndex = 0;
        for (DeviceAppFilterRequest filter : req.getFilters()) {
            if (filter == null) {
                continue;
            }
            qs.put("filters[" + filterIndex + "].key", filter.getKey());
            qs.put("filters[" + filterIndex + "].value", filter.getValue());
            qs.put("filters[" + filterIndex + "].operation", filter.getOperation());
            filterIndex++;
        }

        String path = "/management/api/v1/public/devices/" + encodePathSegment(serial) + "/apps";
        String response = deviceParkHttpClient.get(path, qs);
        return JsonMapper.fromJson(response.getBytes(), new TypeReference<PageDto<DeviceApp>>() {
        });
    }

    private static String encodePathSegment(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Returns a one-time WebSocket URL for watching the screen of a private device.
     *
     * <p>The URL contains a single-use ticket and does not include an access token.
     * Each call creates a new ticket. Do not reuse a returned URL, including after a
     * failed connection attempt. The returned URL must not be logged.</p>
     *
     * <p>The device must be assigned to the caller and must not be marked public.</p>
     *
     * @param serial device to watch
     * @return complete {@code wss} URL including the ticket query parameter
     * @since 1.1.7
     */
    public String streamTicketUrl(String serial) {
        if (serial == null || serial.trim().isEmpty()) {
            throw new IllegalArgumentException("serial cannot be null or empty");
        }
        String response = deviceParkHttpClient.post(DEVICES_PATH + "/" + serial + "/stream-ticket", null, null);
        StreamUrl streamUrl = JsonMapper.fromJson(response, StreamUrl.class);
        if (streamUrl.url() == null || streamUrl.url().trim().isEmpty()) {
            throw new IllegalStateException("stream ticket URL is empty");
        }
        return streamUrl.url();
    }
}
