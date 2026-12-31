package io.testinium.devicepark.model.devices;

import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.common.SortDirection;
import io.testinium.devicepark.model.common.Sorting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parameter object for {@code GET /management/api/v1/public/devices/{serial}/apps} request.
 *
 * <p>Maps one-to-one to the server-side {@code DeviceAppsPaginationRequest}.
 * The Spring controller binds this via {@code @ModelAttribute}, so it is kept
 * as a POJO with setters.</p>
 *
 * <pre>
 * var req = ListDeviceAppsRequest.builder()
 *         .page(0).size(50)
 *         .sortBy("ID").direction(SortDirection.DESC)
 *         .build();
 * </pre>
 */
public class ListDeviceAppsRequest {

    private List<DeviceAppFilterRequest> filters = new ArrayList<>();
    private Sorting sorting = new Sorting();

    public List<DeviceAppFilterRequest> getFilters() {
        return Collections.unmodifiableList(filters);
    }

    public void setFilters(List<DeviceAppFilterRequest> filters) {
        this.filters = filters != null ? new ArrayList<>(filters) : new ArrayList<>();
    }

    public Sorting getSorting() { return sorting; }

    public void setSorting(Sorting sorting) {
        this.sorting = sorting != null ? sorting : new Sorting();
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private final ListDeviceAppsRequest req = new ListDeviceAppsRequest();

        public Builder page(int page) {
            req.sorting.setPage(page);
            return this;
        }

        public Builder size(int size) {
            req.sorting.setSize(size);
            return this;
        }

        public Builder sortBy(String sortBy) {
            req.sorting.setSortBy(sortBy);
            return this;
        }

        public Builder direction(SortDirection direction) {
            req.sorting.setDirection(direction);
            return this;
        }

        public Builder addFilter(DeviceAppFilter key, Object value, SearchOperation operation) {
            req.filters.add(DeviceAppFilterRequest.of(key, value, operation));
            return this;
        }

        public Builder filters(List<DeviceAppFilterRequest> filters) {
            req.setFilters(filters);
            return this;
        }

        public ListDeviceAppsRequest build() { return req; }
    }
}
