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

package io.appium.java_client.drivers.uiautomator2.pagefactory;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.CacheLookup;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the lookups that a page object sends for the annotations of the driver.
 */
// the uiAutomator() locator is what the UiAutomator2 server understands
@SuppressWarnings({"unused", "deprecation"})
class UiAutomator2PageObjectTest {
    private static final String ELEMENT = "{\"element-6066-11e4-a52e-4f735466cecf\":\"el1\"}";

    private final StubAppiumServer server = new StubAppiumServer("Android")
            .respond("POST /session/s1/element", "{\"value\":" + ELEMENT + "}")
            .respond("POST /session/s1/elements", "{\"value\":[" + ELEMENT + "]}")
            .respond("POST /session/s1/element/el1/element", "{\"value\":" + ELEMENT + "}")
            .respond("POST /session/s1/element/el1/elements", "{\"value\":[" + ELEMENT + "]}")
            .respond("GET /session/s1/element/el1/text", "{\"value\":\"text\"}");

    private UiAutomator2Driver driver;

    @BeforeEach
    void startSession() {
        driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private <T> T page(T page) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(1)), page);
        return page;
    }

    private static final String UI_SELECTOR = "new UiSelector().resourceId(\"android:id/text1\")";

    static class UiAutomatorPage {
        @UiAutomator2FindBy(uiAutomator = UI_SELECTOR)
        WebElement element;

        @UiAutomator2FindBy(uiAutomator = UI_SELECTOR)
        List<WebElement> elements;
    }

    @Test
    void looksAnElementUpByTheUiAutomatorSelector() {
        assertEquals("text", page(new UiAutomatorPage()).element.getText());

        assertEquals(List.of(Map.of("using", "-android uiautomator", "value", UI_SELECTOR)),
                lookupBodies("POST /session/s1/element"));
    }

    @Test
    void looksElementsUpByTheUiAutomatorSelector() {
        assertEquals(1, page(new UiAutomatorPage()).elements.size());

        assertEquals("POST /session/s1/elements", server.lastRequest());
        assertEquals(Map.of("using", "-android uiautomator", "value", UI_SELECTOR), server.lastBody());
    }

    static class ChainPage {
        @UiAutomator2FindBy(uiAutomator = "new UiSelector().resourceId(\"android:id/list\")")
        @UiAutomator2FindBy(className = "android.widget.TextView")
        WebElement element;
    }

    @Test
    void looksTheNextLocatorUpInsideThePreviousElement() {
        page(new ChainPage()).element.getText();

        var first = lookupBodies("POST /session/s1/element");
        var second = lookupBodies("POST /session/s1/element/el1/element");
        assertEquals(1, first.size());
        assertEquals("-android uiautomator", first.get(0).get("using"));
        assertEquals(1, second.size());
        assertEquals("android.widget.TextView", second.get(0).get("value"));
    }

    static class CachedPage {
        @CacheLookup
        @UiAutomator2FindBy(className = "android.widget.TextView")
        WebElement cached;

        @UiAutomator2FindBy(className = "android.widget.TextView")
        WebElement notCached;
    }

    @Test
    void looksACachedElementUpOnce() {
        var page = page(new CachedPage());

        page.cached.getText();
        page.cached.getText();
        assertEquals(1, lookups());

        page.notCached.getText();
        page.notCached.getText();
        assertEquals(3, lookups());
    }

    private long lookups() {
        return lookupBodies("POST /session/s1/element").size();
    }

    private List<Map<String, Object>> lookupBodies(String request) {
        var requests = server.requests();
        var bodies = server.bodies();
        return IntStream.range(0, requests.size())
                .filter(i -> request.equals(requests.get(i)))
                .mapToObj(bodies::get)
                .collect(Collectors.toList());
    }
}
