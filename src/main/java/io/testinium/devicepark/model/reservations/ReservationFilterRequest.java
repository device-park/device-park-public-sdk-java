package io.testinium.devicepark.model.reservations;

import io.testinium.devicepark.model.common.SearchOperation;

/**
 * Single filter record for reservation listing.
 *
 * <p>Typically not constructed directly; added via {@link ReservationSearchRequest.Builder#addFilter}.</p>
 *
 * @since 1.1.6
 */
public class ReservationFilterRequest {

    private ReservationFilter key;
    private Object value;
    private SearchOperation operation;

    public ReservationFilter getKey() {
        return key;
    }

    public void setKey(ReservationFilter key) {
        this.key = key;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public SearchOperation getOperation() {
        return operation;
    }

    public void setOperation(SearchOperation operation) {
        this.operation = operation;
    }

    public static ReservationFilterRequest of(ReservationFilter key, Object value, SearchOperation operation) {
        ReservationFilterRequest request = new ReservationFilterRequest();
        request.setKey(key);
        request.setValue(value);
        request.setOperation(operation);
        return request;
    }
}
