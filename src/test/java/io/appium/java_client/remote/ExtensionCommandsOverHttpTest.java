/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.remote;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.appium.java_client.drivers.uiautomator2.PowerACState;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the commands that the drivers send for the features that have `mobile:` or `windows:` extensions
 * or only the driver-level commands.
 */
class ExtensionCommandsOverHttpTest {
    private static final Gson GSON = new Gson();

    private HttpServer server;
    private final List<String> requests = new ArrayList<>();
    private final List<Map<String, Object>> bodies = new ArrayList<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        var key = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
        var body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        requests.add(key);
        bodies.add(body.isEmpty() ? Map.of() : GSON.<Map<String, Object>>fromJson(body, Map.class));
        String json;
        switch (key) {
            case "POST /session":
                json = "{\"value\":{\"sessionId\":\"s1\",\"capabilities\":{\"platformName\":\"Android\"}}}";
                break;
            case "POST /session/s1/appium/device/pull_file":
            case "POST /session/s1/appium/device/pull_folder":
                json = "{\"value\":\"" + Base64.getEncoder().encodeToString("data".getBytes(StandardCharsets.UTF_8))
                        + "\"}";
                break;
            case "POST /session/s1/appium/start_recording_screen":
                json = "{\"value\":\"\"}";
                break;
            case "GET /session/s1/location":
                json = "{\"value\":{\"latitude\":1,\"longitude\":2,\"altitude\":3}}";
                break;
            case "GET /session/s1/contexts":
                json = "{\"value\":[\"NATIVE_APP\",\"WEBVIEW_1\"]}";
                break;
            case "GET /session/s1/context":
                json = "{\"value\":\"WEBVIEW_1\"}";
                break;
            default:
                json = "{\"value\":null}";
                break;
        }
        var bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
        exchange.close();
    }

    private URL url() throws IOException {
        return new URL("http://127.0.0.1:" + server.getAddress().getPort());
    }

    private synchronized Map<String, Object> lastBody() {
        return bodies.get(bodies.size() - 1);
    }

    private synchronized String lastRequest() {
        return requests.get(requests.size() - 1);
    }

    @Test
    void emulatorPowerStateUsesTheDriverExtension() throws IOException {
        var driver = new UiAutomator2Driver(url(), new UiAutomator2Options());

        driver.setPowerAC(PowerACState.OFF);

        assertEquals("POST /session/s1/execute/sync", lastRequest());
        assertEquals("mobile: powerAc", lastBody().get("script"));
        assertEquals(List.of(Map.of("state", "off")), lastBody().get("args"));
    }

    @Test
    void driverRoutesAreRegisteredByTheDriverClass() throws IOException {
        var driver = new UiAutomator2Driver(url(), new UiAutomator2Options());

        driver.startRecordingScreen();
        assertEquals("POST /session/s1/appium/start_recording_screen", lastRequest());

        driver.getLocation();
        assertEquals("GET /session/s1/location", lastRequest());
    }
}
