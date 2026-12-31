package io.testinium.devicepark.model.devices;

import io.testinium.devicepark.model.common.SearchOperation;

/**
 * Single filter record for device application listing.
 *
 * <p>Typically not constructed directly; added via {@link ListDeviceAppsRequest.Builder#addFilter}.</p>
 *
 * @since 1.1.8
 */
public class DeviceAppFilterRequest {

    private DeviceAppFilter key;
    private Object value;
    private SearchOperation operation;

    public DeviceAppFilter getKey() {
        return key;
    }

    public void setKey(DeviceAppFilter key) {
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

    public static DeviceAppFilterRequest of(DeviceAppFilter key, Object value, SearchOperation operation) {
        DeviceAppFilterRequest request = new DeviceAppFilterRequest();
        request.setKey(key);
        request.setValue(value);
        request.setOperation(operation);
        return request;
    }
}

