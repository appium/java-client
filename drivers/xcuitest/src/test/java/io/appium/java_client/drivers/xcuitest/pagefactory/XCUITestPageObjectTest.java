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

package io.appium.java_client.drivers.xcuitest.pagefactory;

import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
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
@SuppressWarnings("unused")
class XCUITestPageObjectTest {
    private static final String ELEMENT = "{\"element-6066-11e4-a52e-4f735466cecf\":\"el1\"}";
    private static final String PREDICATE = "name == \"username\"";
    private static final String CLASS_CHAIN = "**/XCUIElementTypeImage[`name CONTAINS \"vodqa\"`]";

    private final StubAppiumServer server = new StubAppiumServer("iOS")
            .respond("POST /session/s1/element", "{\"value\":" + ELEMENT + "}")
            .respond("POST /session/s1/elements", "{\"value\":[" + ELEMENT + "]}")
            .respond("POST /session/s1/element/el1/element", "{\"value\":" + ELEMENT + "}")
            .respond("POST /session/s1/element/el1/elements", "{\"value\":[" + ELEMENT + "]}")
            .respond("GET /session/s1/element/el1/text", "{\"value\":\"text\"}");

    private XCUITestDriver driver;

    @BeforeEach
    void startSession() {
        driver = new XCUITestDriver(server.url(), new XCUITestOptions());
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private <T> T page(T page) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(1)), page);
        return page;
    }

    static class PredicatePage {
        @XCUITestFindBy(iOSNsPredicate = PREDICATE)
        WebElement element;

        @XCUITestFindBy(iOSNsPredicate = PREDICATE)
        List<WebElement> elements;

        @XCUITestFindBy(iOSClassChain = CLASS_CHAIN)
        WebElement chain;
    }

    @Test
    void looksAnElementUpByThePredicate() {
        assertEquals("text", page(new PredicatePage()).element.getText());

        assertEquals(List.of(Map.of("using", "-ios predicate string", "value", PREDICATE)),
                lookupBodies("POST /session/s1/element"));
    }

    @Test
    void looksElementsUpByThePredicate() {
        assertEquals(1, page(new PredicatePage()).elements.size());

        assertEquals("POST /session/s1/elements", server.lastRequest());
        assertEquals(Map.of("using", "-ios predicate string", "value", PREDICATE), server.lastBody());
    }

    @Test
    void looksAnElementUpByTheClassChain() {
        page(new PredicatePage()).chain.getText();

        assertEquals(List.of(Map.of("using", "-ios class chain", "value", CLASS_CHAIN)),
                lookupBodies("POST /session/s1/element"));
    }

    static class ChainPage {
        @XCUITestFindBy(iOSNsPredicate = PREDICATE)
        @XCUITestFindBy(className = "XCUIElementTypeStaticText")
        WebElement element;
    }

    @Test
    void looksTheNextLocatorUpInsideThePreviousElement() {
        page(new ChainPage()).element.getText();

        var first = lookupBodies("POST /session/s1/element");
        var second = lookupBodies("POST /session/s1/element/el1/element");
        assertEquals(1, first.size());
        assertEquals("-ios predicate string", first.get(0).get("using"));
        assertEquals(1, second.size());
        assertEquals("XCUIElementTypeStaticText", second.get(0).get("value"));
    }

    static class CachedPage {
        @CacheLookup
        @XCUITestFindBy(accessibility = "login")
        WebElement cached;

        @XCUITestFindBy(accessibility = "login")
        WebElement notCached;
    }

    @Test
    void looksACachedElementUpOnce() {
        var page = page(new CachedPage());

        page.cached.getText();
        page.cached.getText();
        assertEquals(1, lookupBodies("POST /session/s1/element").size());

        page.notCached.getText();
        page.notCached.getText();
        assertEquals(3, lookupBodies("POST /session/s1/element").size());
        assertEquals("accessibility id", lookupBodies("POST /session/s1/element").get(0).get("using"));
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
