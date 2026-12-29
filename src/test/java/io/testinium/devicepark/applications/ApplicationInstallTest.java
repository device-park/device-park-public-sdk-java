package io.testinium.devicepark.applications;

import com.sun.net.httpserver.HttpServer;
import io.testinium.devicepark.authentication.credentials.Credentials;
import io.testinium.devicepark.client.DeviceParkHttpClient;
import io.testinium.devicepark.model.applications.ApplicationInstallResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationInstallTest {

    private final AtomicReference<String> requestLine = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private HttpServer server;
    private DeviceParkHttpClient httpClient;
    private int status = 200;
    private String responseBody;
    private long delayMillis;
    private CountDownLatch arrivals = new CountDownLatch(0);
    private final ExecutorService serverThreads = Executors.newCachedThreadPool();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/uaa/oauth2/token", exchange ->
                respond(exchange, 200, "{\"access_token\":\"t\",\"token_type\":\"Bearer\",\"expires_in\":600}"));
        server.createContext("/management", exchange -> {
            requestLine.set(exchange.getRequestMethod() + " " + exchange.getRequestURI().getRawPath());
            requestBody.set(read(exchange.getRequestBody()));
            try {
                // Hold the response until every expected request is in flight at the same time.
                arrivals.countDown();
                arrivals.await(5, TimeUnit.SECONDS);
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            respond(exchange, status, responseBody);
        });
        server.setExecutor(serverThreads);
        server.start();
        httpClient = new DeviceParkHttpClient("http://127.0.0.1:" + server.getAddress().getPort(), 1,
                Credentials.of("client-id", "client-secret"));
    }

    @AfterEach
    void stop() throws IOException {
        httpClient.close();
        server.stop(0);
        serverThreads.shutdownNow();
    }

    @Test
    void installsAndReadsTheResult() {
        responseBody = "{\"serial\":\"s1\",\"fileKey\":\"k\",\"platform\":\"iOS\",\"installMethod\":\"MDM\",\"new\":1}";

        ApplicationInstallResult result = new ApplicationApi(httpClient).install("s1", "k");

        assertEquals("POST /management/api/v1/public/devices/s1/apps", requestLine.get());
        assertEquals("{\"fileKey\":\"k\"}", requestBody.get());
        assertEquals("MDM", result.installMethod());
        assertNull(result.bundleId());
    }

    @Test
    void waitsLongerThanTheClientTimeout() {
        delayMillis = 1_500;
        responseBody = "{\"serial\":\"s1\",\"installMethod\":\"ADB\"}";

        assertEquals("ADB", new ApplicationApi(httpClient).install("s1", "k").installMethod());
    }

    @Test
    void sendsParallelInstallsWithoutQueueingThem() throws Exception {
        arrivals = new CountDownLatch(10);
        responseBody = "{\"serial\":\"s1\",\"installMethod\":\"ADB\"}";
        ApplicationApi api = new ApplicationApi(httpClient);
        ExecutorService callers = Executors.newFixedThreadPool(10);
        try {
            List<Future<?>> installs = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                installs.add(callers.submit(() -> api.install("s1", "k")));
            }

            assertTrue(arrivals.await(4, TimeUnit.SECONDS), "requests still queued: " + arrivals.getCount());
            for (Future<?> install : installs) {
                install.get(10, TimeUnit.SECONDS);
            }
        } finally {
            callers.shutdownNow();
        }
    }

    @Test
    void reportsContractErrors() {
        status = 400;
        responseBody = "{\"errorCode\":\"APP_INSTALL_ERR005\",\"errorMessage\":\"Application is not compatible\"}";

        ApplicationInstallException e = assertThrows(ApplicationInstallException.class,
                () -> new ApplicationApi(httpClient).install("s1", "k"));

        assertEquals(ApplicationInstallError.PLATFORM_MISMATCH, e.error());
        assertEquals(400, e.statusCode());
        assertEquals("Application is not compatible", e.getMessage());
    }

    @Test
    void reportsResponsesWithoutAnErrorBodyAsUnknown() {
        status = 502;
        responseBody = "<html>Bad Gateway</html>";

        ApplicationInstallException e = assertThrows(ApplicationInstallException.class,
                () -> new ApplicationApi(httpClient).install("s1", "k"));

        assertEquals(ApplicationInstallError.UNKNOWN, e.error());
        assertEquals(502, e.statusCode());
    }

    @Test
    void rejectsBlankArgumentsWithoutCallingTheServer() {
        ApplicationApi api = new ApplicationApi(httpClient);

        assertThrows(IllegalArgumentException.class, () -> api.install(" ", "k"));
        assertThrows(IllegalArgumentException.class, () -> api.install("s1", null));
        assertNull(requestLine.get());
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[512];
        for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
            out.write(buffer, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
