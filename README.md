# Device Park Public SDK — Java

Official Java client library for the **Device Park Management API**.  
A lightweight, dependency-minimal SDK written in pure Java 8+ that lets you manage your device inventory programmatically.

---

## 📋 Table of Contents

- [Requirements](#requirements)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Authentication](#authentication)
- [Client Configuration](#client-configuration)
- [API Reference](#api-reference)
  - [Devices](#devices)
  - [Reservations](#reservations)
- [Model Reference](#model-reference)
- [Error Handling](#error-handling)
- [License](#license)

---

## Requirements

| Dependency | Version |
|------------|---------|
| Java       | 8+      |
| Maven      | 3.6+    |

---

## Installation

Add the following dependency to your `pom.xml`:

```xml
<dependency>
  <groupId>io.testinium.devicepark</groupId>
    <artifactId>device-park-public-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## Quick Start

```java
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.devices.Device;
import io.testinium.devicepark.model.devices.ListDevicesRequest;

// 1. Build the client
DeviceParkApiClient client = DeviceParkApiClient.builder()
        .url("https://dev-devicepark.testinium.io")
        .credentials(Credentials.of("your-client-id", "your-client-secret"))
        .build();

        // 2. List devices (using default pagination)
        PageDto<Device> result = client.devices().list(ListDevicesRequest.builder().build());

System.out.

        println("Total devices : "+result.totalElements());
        System.out.

        println("Total pages   : "+result.totalPages());
        System.out.

        println("Devices       : "+result.data());

// 3. Close the client (release resources)
        client.

        close();
```

> **Tip:** `DeviceParkApiClient` implements `java.io.Closeable`, so you can use it with `try-with-resources`.

```java
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.model.common.PageDto;
import io.testinium.devicepark.model.devices.Device;

try(DeviceParkApiClient client = DeviceParkApiClient.builder()
        .url("https://dev-devicepark.testinium.io")
        .credentials(Credentials.of("your-client-id", "your-client-secret"))
        .build()) {

    PageDto<Device> result = client.devices().list();
    result.data().forEach(System.out::println);
}
```

---

## Authentication

The SDK supports multiple ways to provide credentials. The priority order is as follows:

### 1. Direct Credentials (Recommended)

```java
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.authentication.credentials.Credentials;

DeviceParkApiClient client = DeviceParkApiClient.builder()
        .url("https://dev-devicepark.testinium.io")
        .credentials(Credentials.of("your-client-id", "your-client-secret"))
        .build();
```

### 2. Environment Variables

Define the following environment variables before starting your application:

```bash
export DEVICEPARK_CLIENT_ID=your-client-id
export DEVICEPARK_CLIENT_SECRET=your-client-secret
```


---

## Client Configuration

All configuration options available on `DeviceParkApiClient.builder()`:

| Method                      | Description                     | Default |
|-----------------------------|---------------------------------|---------|
| `.url(String)`              | API base URL                    | —       |
| `.credentials(Credentials)` | OAuth2 Credentials object       | —       |
| `.timeout(int)`             | HTTP request timeout in seconds | `60`    |

```java
import io.testinium.devicepark.authentication.credentials.Credentials;

DeviceParkApiClient client = DeviceParkApiClient.builder()
        .url("https://dev-devicepark.testinium.io")
        .credentials(Credentials.of("your-client-id", "your-client-secret"))
        .timeout(30)
        .build();
```

---

## API Reference

### Devices

#### `client.devices().list()`

Fetches the device list using all default values.

```java
PageDto<Device> result = client.devices().list();
```

#### `client.devices().list(ListDevicesRequest)`

Fetches the device list with custom pagination and sorting parameters.

```java
import io.testinium.devicepark.model.common.SortDirection;
import io.testinium.devicepark.model.devices.ListDevicesRequest;

PageDto<Device> result = client.devices().list(
        ListDevicesRequest.builder()
                .page(0)                        // Page number (0-based)
                .size(50)                        // Number of devices per page
                .sortBy("ID")                    // Sort field
                .direction(SortDirection.DESC)   // Sort direction: ASC or DESC
                .build()
);
```

**Default Values:**

| Parameter   | Default |
|-------------|---------|
| `page`      | `0`     |
| `size`      | `20`    |
| `sortBy`    | `"ID"`  |
| `direction` | `DESC`  |

#### Battery and Storage Information

Every `Device` carries the last reported battery and storage values (since 1.1.8).
Each value is `null` when the device has not reported it.

```java
client.devices().list().data().forEach(device ->
        System.out.println(device.serial()
                + " battery=" + device.batteryLevel()     // 0-100
                + " total=" + device.totalSpace()         // e.g. "112.3GB"
                + " free=" + device.freeSpace()
                + " used=" + device.usedSpace())
);
```

#### Fetching All Devices with Pagination

```java
int page = 0;
PageDto<Device> current;

do {
    current = client.devices().list(
            ListDevicesRequest.builder()
                    .page(page)
                    .size(100)
                    .build()
    );

    current.data().forEach(device ->
            System.out.println(device.id() + " - " + device.marketName())
    );

    page++;
} while (!current.isLast());
```

#### `client.devices().apps(String serial)` and `apps(String serial, ListDeviceAppsRequest)`

Lists the applications installed on a device assigned to you (since 1.1.8).

```java
PageDto<DeviceApp> apps = client.devices().apps("R58M123ABC");

PageDto<DeviceApp> userApps = client.devices().apps(
        "R58M123ABC",
        ListDeviceAppsRequest.builder()
                .page(0)
                .size(50)
                .addFilter(DeviceAppFilter.IS_DEFAULT, false, SearchOperation.EQUAL)
                .build());

userApps.data().forEach(app -> System.out.println(app.bundleIdentifier()));
```

Available filters: `BUNDLE_IDENTIFIER`, `IS_DEFAULT`, `FILE_KEY`.

`DeviceApp` fields: `id`, `bundleIdentifier`, `fullyInstalled`, `installedAt`, `updatedAt`, `isDefault`.

### Reservations

A reservation holds a device for your client during a future time window. While the window is
active, the device can only be allocated with the reservation's code.

> Reservations belong to the API client, not to an end user. If one client serves several users,
> keep the owner of each `reservationCode` in your own application.

#### `client.reservations().create(DeviceReservationRequest)`

```java
import io.testinium.devicepark.model.reservations.DeviceReservationRequest;
import io.testinium.devicepark.model.reservations.Reservation;

Instant startsAt = Instant.parse("2026-12-03T10:00:00Z");

Reservation reservation = client.reservations().create(
        DeviceReservationRequest.builder()
                .deviceSerial("R58M123ABC")
                .devicePoolId("your-pool-id")              // optional
                .startsAt(startsAt)
                .endsAt(startsAt.plus(1, ChronoUnit.HOURS))
                .build()
);

String reservationCode = reservation.reservationCode();
```

The server rejects the request when:

- `startsAt` is in the past, is not before `endsAt`, or `endsAt` is more than 10 days ahead
- the duration exceeds the pool's max allocation duration (2 hours when no pool is given)
- reservations are not enabled for your client on the device
- the time range overlaps another scheduled reservation of the device
- the device is busy and `startsAt` is earlier than the end of its current allocation

#### `client.reservations().list(ReservationSearchRequest)`

Returns only your client's reservations. Filters: `SERIAL`, `RESERVATION_CODE`, `STATUS`, `USAGE`,
`STARTS_AT`, `ENDS_AT`. The server sorts by `ID` only.

`STARTS_AT` and `ENDS_AT` take an `Instant`, sent in ISO-8601 UTC (`2026-12-03T10:00:00Z`), and are
used with `GREATER_THAN` or `LESS_THAN`. Reservations that overlap `[from, to)` are
`STARTS_AT LESS_THAN to` and `ENDS_AT GREATER_THAN from`.

```java
import io.testinium.devicepark.model.common.SearchOperation;
import io.testinium.devicepark.model.reservations.ReservationFilter;
import io.testinium.devicepark.model.reservations.ReservationSearchRequest;
import io.testinium.devicepark.model.reservations.ReservationStatus;

// Scheduled reservations of a device that have not ended yet
PageDto<Reservation> scheduled = client.reservations().list(
        ReservationSearchRequest.builder()
                .addFilter(ReservationFilter.SERIAL, "R58M123ABC", SearchOperation.EQUAL)
                .addFilter(ReservationFilter.STATUS, ReservationStatus.SCHEDULED, SearchOperation.EQUAL)
                .addFilter(ReservationFilter.ENDS_AT, Instant.now(), SearchOperation.GREATER_THAN)
                .build()
);
```

#### `client.reservations().listBySerial(String deviceSerial)` and `listByCode(String reservationCode)`

Shortcuts that return the first page (default size `20`, newest first) filtered by device serial or
reservation code. Use `list(ReservationSearchRequest)` to page through results or add other filters.

```java
PageDto<Reservation> byDevice = client.reservations().listBySerial("R58M123ABC");
PageDto<Reservation> byCode = client.reservations().listByCode(reservationCode);
```

#### `client.reservations().cancel(String reservationCode)`

Cancels a `SCHEDULED` reservation. The device is no longer blocked for that range.

```java
client.reservations().cancel(reservationCode);
```

#### Allocating a reserved device

Send the reservation code with the allocation request once the window has started:

```java
Allocation allocation = client.allocations().create(
        DeviceAllocationRequest.builder()
                .serial("R58M123ABC")
                .devicePoolId("your-pool-id")
                .reservationCode(reservationCode)
                .build()
);
```

Allocations on a device end at least 5 minutes before its next reservation starts, and no new
allocation is accepted when the next reservation starts within 5 minutes.

---

### Applications

#### `client.applications().install(String deviceSerial, String fileKey)`

Installs an uploaded APK or IPA on one of your **private** devices without starting a session (since 1.1.8).
The server chooses the method (`MDM`, `ZSIGN` or `ADB`). The call blocks until the installation finishes and
can take several minutes. Call it once per device.

```java
try{
ApplicationInstallResult result = client.applications().install("device-serial", "file-key");
    System.out.

println("Installed with "+result.installMethod());
        }catch(
ApplicationInstallException e){
        System.err.

println(e.error() +": "+e.

getMessage());
        }
```

| `ApplicationInstallError`      | Meaning                                             |
|--------------------------------|-----------------------------------------------------|
| `DEVICE_NOT_FOUND`             | Device does not exist or is not assigned to you     |
| `PUBLIC_DEVICE_NOT_SUPPORTED`  | Only private devices are supported                  |
| `DEVICE_OFFLINE`               | Device is offline                                   |
| `DEVICE_BUSY`                  | Device is in use, reserved or already installing    |
| `PLATFORM_MISMATCH`            | For example an APK on an iOS device                 |
| `APPLICATION_NOT_FOUND`        | No application of yours has this `fileKey`          |
| `DEVICE_NOT_PROVISIONED`       | iOS device without MDM assignment or certificate    |
| `APPLICATION_METADATA_MISSING` | IPA lacks the bundle id, version or title MDM needs |
| `SIGNING_FAILED`               | The IPA could not be signed                         |
| `INSTALLATION_FAILED`          | The device rejected the installation                |
| `TIMEOUT`                      | No outcome in time                                  |
| `UNKNOWN`                      | Any other response; see `statusCode()`              |

---

## Model Reference

### `Device`

The device object returned from the API.

| Field               | Type     | Description                 |
|---------------------|----------|-----------------------------|
| `id()`              | `Long`   | Device ID                   |
| `serial()`          | `String` | Serial number               |
| `marketName()`      | `String` | Commercial device name      |
| `model()`           | `String` | Model name                  |
| `manufacturer()`    | `String` | Manufacturer                |
| `platform()`        | `String` | Platform (Android / iOS)    |
| `platformVersion()` | `String` | Platform version            |
| `version()`         | `String` | Software version            |
| `state()`           | `String` | Current state of the device |

### `PageDto<T>`

Generic wrapper for paginated API responses.

| Method             | Type      | Description                        |
|--------------------|-----------|------------------------------------|
| `data()`           | `List<T>` | Records on the current page        |
| `page()`           | `int`     | Current page number                |
| `size()`           | `int`     | Number of records per page         |
| `totalPages()`     | `int`     | Total number of pages              |
| `totalElements()`  | `long`    | Total number of records            |
| `isLast()`         | `boolean` | Is this the last page?             |
| `isEmpty()`        | `boolean` | Is the current page empty?         |

---

## Error Handling

The SDK reports error conditions using the following exception types:

| Exception                     | Description                                                        |
|-------------------------------|--------------------------------------------------------------------|
| `IllegalArgumentException`    | Thrown when client is built without providing required credentials |
| `ApplicationInstallException` | Thrown when `applications().install` is refused or fails           |

```java
import io.testinium.devicepark.DeviceParkApiClient;
import io.testinium.devicepark.authentication.credentials.Credentials;

try(DeviceParkApiClient client = DeviceParkApiClient.builder()
        .url("https://dev-devicepark.testinium.io")
        .credentials(Credentials.of("your-client-id", "your-client-secret"))
        .build()) {

    PageDto<Device> result = client.devices().list();
    result.

data().

forEach(System.out::println);

}catch(
IllegalArgumentException e){
        System.err.

println("Configuration error: "+e.getMessage());
} catch (Exception e) {
    System.err.println("Unexpected error: " + e.getMessage());
}
```

---

## License

This project is licensed under the [MIT License](LICENSE).
