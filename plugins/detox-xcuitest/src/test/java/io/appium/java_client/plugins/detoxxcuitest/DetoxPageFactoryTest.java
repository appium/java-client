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

package io.appium.java_client.plugins.detoxxcuitest;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.contexts.SupportsContextSwitching;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindAll;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBy;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBys;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.net.URL;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class DetoxPageFactoryTest {
    private static final String FIND = "POST /session/s1/element";
    private static final String ELEMENT = "{\"element-6066-11e4-a52e-4f735466cecf\":\"e1\"}";

    private final StubAppiumServer server = new StubAppiumServer("iOS");
    private AppiumDriver driver;

    // like XCUITestDriver, which counts any context but NATIVE_APP as web content
    static class ContextAwareDriver extends AppiumDriver implements SupportsContextSwitching {
        ContextAwareDriver(URL url) {
            super(url, new ImmutableCapabilities("platformName", "iOS"));
        }
    }

    public static class Row extends Widget {
        @DetoxFindBy(id = "detoxTitle")
        @FindBy(id = "title")
        WebElement title;

        protected Row(WebElement element) {
            super(element);
        }

        public void tapTitle() {
            title.click();
        }
    }

    static class Screen {
        @DetoxFindBy(predicate = "type == 'UIButton'")
        WebElement button;
        @DetoxFindBy(accessibility = "rows")
        List<WebElement> rows;
        @DetoxFindBys({@DetoxFindBy(id = "list"), @DetoxFindBy(name = "Save")})
        WebElement chained;
        @DetoxFindAll({@DetoxFindBy(className = "UISwitch"), @DetoxFindBy(xpath = "//UISlider")})
        WebElement any;
        @DetoxFindBy(id = "row")
        Row row;
        WebElement unannotated;
    }

    @BeforeEach
    void connect() {
        driver = new ContextAwareDriver(server.url());
        server.respond("GET /session/s1/context", "{\"value\":\"DETOX\"}");
        server.respond(FIND, "{\"value\":" + ELEMENT + "}");
        server.respond(FIND + "s", "{\"value\":[" + ELEMENT + "]}");
        server.respond("POST /session/s1/element/e1/element", "{\"value\":" + ELEMENT + "}");
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private Screen screen() {
        var screen = new Screen();
        PageFactory.initElements(
                new AppiumFieldDecorator(new DetoxXcuitestPlugin<>(driver).pageContext()), screen);
        return screen;
    }

    private Map<String, Object> lastSearch() {
        var requests = server.requests();
        for (int i = requests.size() - 1; i >= 0; i--) {
            if (requests.get(i).matches(".*/elements?")) {
                return server.bodies().get(i);
            }
        }
        throw new AssertionError("No search");
    }

    private static Map<String, Object> locator(String using, String value) {
        return Map.of("using", using, "value", value);
    }

    @Test
    void locatesWithTheDetoxAnnotations() {
        var screen = screen();

        screen.button.click();
        assertEquals(locator("-detox predicate", "type == 'UIButton'"), lastSearch());
        screen.rows.size();
        assertEquals(locator("accessibility id", "rows"), lastSearch());
        screen.chained.click();
        assertEquals(Map.of("using", "name", "value", "Save", "id", "e1"), lastSearch());
        screen.any.click();
        // the first one matches, so the alternative is not asked
        assertEquals(locator("class name", "UISwitch"), lastSearch());
        screen.unannotated.click();
        assertEquals(locator("id", "unannotated"), lastSearch());
    }

    @Test
    void readsTheDetoxAnnotationsInsideAWidget() {
        screen().row.tapTitle();

        assertEquals(Map.of("using", "id", "value", "detoxTitle", "id", "e1"), lastSearch());
    }

    @Test
    void keepsTheContextForThePageObject() {
        var screen = screen();
        // the page factory holds the context weakly
        System.gc();

        screen.button.click();

        assertEquals(locator("-detox predicate", "type == 'UIButton'"), lastSearch());
        assertSame(new DetoxXcuitestPlugin<>(driver).pageContext(),
                new DetoxXcuitestPlugin<>(driver).pageContext());
    }
}
