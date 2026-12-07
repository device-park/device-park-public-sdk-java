package io.testinium.devicepark.model.reservations;

import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.common.SortDirection;
import io.testinium.devicepark.model.common.Sorting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Request model carrying pagination, sorting, and filter parameters
 * for {@code GET /allocation/api/v1/public/reservations} request.
 *
 * <p>The server currently sorts reservations by {@code ID} only; leave {@code sortBy}
 * at its default.</p>
 *
 * <h2>Example</h2>
 * <pre>
 * ReservationSearchRequest req = ReservationSearchRequest.builder()
 *         .page(0).size(50)
 *         .addFilter(ReservationFilter.SERIAL, "R58M123ABC", SearchOperation.EQUAL)
 *         .addFilter(ReservationFilter.STATUS, ReservationStatus.SCHEDULED, SearchOperation.EQUAL)
 *         .addFilter(ReservationFilter.ENDS_AT, Instant.now(), SearchOperation.GREATER_THAN)
 *         .build();
 * </pre>
 *
 * @since 1.1.6
 */
public class ReservationSearchRequest {

    private List<ReservationFilterRequest> filters = new ArrayList<>();
    private Sorting sorting = new Sorting();

    public List<ReservationFilterRequest> getFilters() {
        return Collections.unmodifiableList(filters);
    }

    public void setFilters(List<ReservationFilterRequest> filters) {
        this.filters = filters != null ? new ArrayList<>(filters) : new ArrayList<>();
    }

    public Sorting getSorting() {
        return sorting;
    }

    public void setSorting(Sorting sorting) {
        this.sorting = sorting != null ? sorting : new Sorting();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final ReservationSearchRequest req = new ReservationSearchRequest();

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

        public Builder addFilter(ReservationFilter key, Object value, SearchOperation operation) {
            req.filters.add(ReservationFilterRequest.of(key, value, operation));
            return this;
        }

        public Builder filters(List<ReservationFilterRequest> filters) {
            req.setFilters(filters);
            return this;
        }

        public ReservationSearchRequest build() {
            return req;
        }
    }
}
