package io.testinium.devicepark.management.devices;

import io.testinium.devicepark.core.json.JsonMapper;
import io.testinium.devicepark.model.devices.Device;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DeviceJsonTest {

    @Test
    void readsBatteryAndStorageFields() {
        Device device = JsonMapper.fromJson("{\"serial\":\"R58M123ABC\",\"batteryLevel\":85,"
                + "\"totalSpace\":\"112.3GB\",\"freeSpace\":\"94.9GB\",\"usedSpace\":\"17.4GB\"}", Device.class);

        assertEquals(85, device.batteryLevel());
        assertEquals("112.3GB", device.totalSpace());
        assertEquals("94.9GB", device.freeSpace());
        assertEquals("17.4GB", device.usedSpace());
    }

    @Test
    void leavesBatteryAndStorageNullWhenServerDoesNotSendThem() {
        Device device = JsonMapper.fromJson("{\"serial\":\"R58M123ABC\"}", Device.class);

        assertNull(device.batteryLevel());
        assertNull(device.totalSpace());
        assertNull(device.freeSpace());
        assertNull(device.usedSpace());
    }
}
