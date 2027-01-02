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

package io.appium.java_client.pagefactory_tests;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.pagefactory.AccessibilityId;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.PageFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageFactoryRequestsTest {
    private static final Map<String, String> ELEMENT = Map.of("element-6066-11e4-a52e-4f735466cecf", "e1");

    private final List<String> requests = new CopyOnWriteArrayList<>();
    private final List<Map<?, ?>> lookups = new CopyOnWriteArrayList<>();
    private final Page page = new Page();
    private HttpServer server;
    private AndroidDriver driver;

    public static class Row extends Widget {
        protected Row(WebElement element) {
            super(element);
        }

        public String text() {
            return getWrappedElement().getText();
        }
    }

    public static class Page {
        @AccessibilityId("Save")
        private WebElement save;
        @AccessibilityId("Result")
        private List<WebElement> results;

        @FindBy(xpath = "//any")
        private WebElement element;
        @FindBy(xpath = "//any")
        private List<WebElement> elements;
        @FindBy(xpath = "//any")
        private Row row;
        @FindBy(xpath = "//any")
        private List<Row> rows;
    }

    @BeforeEach
    void openPage() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        driver = new AndroidDriver(
                new URL("http://127.0.0.1:" + server.getAddress().getPort()), new UiAutomator2Options());
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);
    }

    @AfterEach
    void closePage() {
        driver.quit();
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        var request = exchange.getRequestMethod() + " "
                + exchange.getRequestURI().getPath().replace("/session/s1", "");
        requests.add(request);
        if (request.equals("POST /element") || request.equals("POST /elements")) {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            lookups.add(new Gson().fromJson(body, Map.class));
        }
        Object value;
        switch (request) {
            case "POST /session":
                value = Map.of("sessionId", "s1", "capabilities", Map.of("platformName", "Android"));
                break;
            case "GET /context":
                value = "NATIVE_APP";
                break;
            case "POST /element":
                value = ELEMENT;
                break;
            case "POST /elements":
                value = List.of(ELEMENT);
                break;
            default:
                value = "text";
                break;
        }
        var bytes = new Gson().toJson(Map.of("value", value)).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void assertRequests(Runnable action, String... expected) {
        requests.clear();
        action.run();
        assertEquals(List.of(expected), requests);
    }

    @Test
    void sendsAccessibilityIdForElementsAndLists() {
        page.save.getText();
        assertEquals(1, page.results.size());
        assertEquals(List.of(
                Map.of("using", "accessibility id", "value", "Save"),
                Map.of("using", "accessibility id", "value", "Result")
        ), lookups);
    }

    @Test
    void doesNotAskForTheContextIfTheLocatorIsTheSameInAllContexts() {
        assertRequests(() -> page.element.getText(), "POST /element", "GET /element/e1/text");
        assertRequests(() -> page.elements.size(), "POST /elements");
        assertRequests(() -> page.row.text(), "POST /element", "GET /element/e1/text");
        assertRequests(() -> page.rows.get(0).text(), "POST /elements", "GET /element/e1/text");
    }
}
