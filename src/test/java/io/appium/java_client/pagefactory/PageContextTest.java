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

package io.appium.java_client.pagefactory;

import io.appium.java_client.contexts.HasBrowserCheck;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.remote.Response;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.teststubs.alpha.StubAlphaBy;
import io.appium.java_client.teststubs.alpha.StubAlphaFindAll;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaPageFactory;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import io.appium.java_client.teststubs.beta.StubBetaOverrideWidget;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A page object of a custom context that is native while its driver is in web content. */
class PageContextTest {
    private final List<String> lookups = new ArrayList<>();
    private final WebDriver driver = (WebDriver) Proxy.newProxyInstance(
            PageContextTest.class.getClassLoader(),
            new Class<?>[] {WebDriver.class, HasCapabilities.class, HasBrowserCheck.class, HasNativeLocators.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "findElement":
                        return found((By) args[0]);
                    case "findElements":
                        return List.of(found((By) args[0]));
                    case "getCapabilities":
                        return new MutableCapabilities();
                    case "nativeLocators":
                        return StubAlphaPageFactory.LOCATORS;
                    case "isBrowser":
                        return true;
                    default:
                        throw new UnsupportedOperationException(method.getName());
                }
            });

    private FoundElement found(By by) {
        lookups.add(by.toString());
        return new FoundElement(by.toString());
    }

    /** An element that has no children if it was found by "first". */
    private final class FoundElement extends AppiumWebElement {
        private final String foundBy;

        private FoundElement(String foundBy) {
            this.foundBy = foundBy;
            setId(foundBy);
        }

        @Override
        public WebDriver getWrappedDriver() {
            return driver;
        }

        @Override
        public WebElement findElement(By by) {
            if (foundBy.contains("first")) {
                throw new NoSuchElementException(by.toString());
            }
            return found(by);
        }

        @Override
        public String getText() {
            return "text";
        }
    }

    private final class NativeContext implements SearchContext, WrapsDriver, HasBrowserCheck, HasNativeLocators {
        @Override
        public WebElement findElement(By by) {
            return driver.findElement(by);
        }

        @Override
        public List<WebElement> findElements(By by) {
            return driver.findElements(by);
        }

        @Override
        public WebDriver getWrappedDriver() {
            return driver;
        }

        @Override
        public boolean isBrowser() {
            return false;
        }

        @Override
        public NativeLocators nativeLocators() {
            return StubAlphaPageFactory.LOCATORS;
        }

        @Override
        public Response execute(String command, Map<String, ?> parameters) {
            throw new UnsupportedOperationException(command);
        }

        @Override
        public Response execute(String command) {
            throw new UnsupportedOperationException(command);
        }

        @Override
        public MutableCapabilities getCapabilities() {
            return new MutableCapabilities();
        }
    }

    public static class Row extends Widget {
        @StubAlphaFindBy(accessibility = "title")
        @FindBy(css = ".title")
        private WebElement title;

        protected Row(WebElement element) {
            super(element);
        }

        public String title() {
            return title.getText();
        }
    }

    public static class Titled extends Widget {
        @StubAlphaFindBy(id = "native")
        @FindBy(id = "web")
        private By title;

        protected Titled(WebElement element) {
            super(element);
        }

        public By title() {
            return title;
        }
    }

    private static class ByScreen {
        @StubAlphaFindBy(id = "native")
        @FindBy(id = "web")
        By title;
        @StubAlphaFindBy(id = "row")
        Titled row;
    }

    @StubAlphaFindBy(id = "row")
    public static class AlphaRow extends Widget {
        protected AlphaRow(WebElement element) {
            super(element);
        }
    }

    private static class OverrideScreen {
        @StubBetaOverrideWidget(AlphaRow.class)
        AlphaRow otherOverride;
        @StubBetaFindBy(id = "beta")
        AlphaRow locatedByItsClass;
    }

    public static class Cross extends Widget {
        @StubBetaFindBy(id = "beta")
        private WebElement betaOnly;

        protected Cross(WebElement element) {
            super(element);
        }

        public void touch() {
            // every call binds the widget and decorates its fields again
        }
    }

    private static class CrossScreen {
        @StubAlphaFindBy(id = "row")
        List<Cross> rows;
    }

    private static class Screen {
        @StubAlphaFindBy(id = "row")
        Row row;
        @StubAlphaFindBy(id = "row")
        List<Row> rows;
    }

    private static class SplitScreen {
        @StubAlphaFindAll({@StubAlphaBy(id = "first"), @StubAlphaBy(id = "second")})
        Row row;
    }

    private static class ForeignScreen {
        @StubAlphaFindBy(id = "a")
        WebElement nativeOnly;
        @StubAlphaFindBy(id = "b")
        @FindBy(id = "b")
        WebElement withFindBy;
        WebElement unannotated;
    }

    private <T> T init(SearchContext context, T page) {
        PageFactory.initElements(new AppiumFieldDecorator(context), page);
        return page;
    }

    private String lastLookup() {
        return lookups.get(lookups.size() - 1);
    }

    @Test
    void widgetsKeepTheContextOfThePage() {
        var screen = init(new NativeContext(), new Screen());

        screen.row.title();
        assertTrue(lastLookup().contains("accessibilityId: title"), lastLookup());
        screen.rows.get(0).title();
        assertTrue(lastLookup().contains("accessibilityId: title"), lastLookup());
    }

    @Test
    void widgetsOfADriverPageFollowTheDriver() {
        init(driver, new Screen()).row.title();

        assertTrue(lastLookup().contains("cssSelector: .title"), lastLookup());
    }

    @Test
    void widgetSearchesTheOtherRootsOfThePage() {
        assertEquals("text", init(new NativeContext(), new SplitScreen()).row.title());
    }

    @Test
    void byFieldsKeepTheContextOfThePage() {
        var screen = init(new NativeContext(), new ByScreen());

        screen.title.findElement(driver);
        assertTrue(lastLookup().contains("By.id: native"), lastLookup());
        screen.row.title().findElement(driver);
        assertTrue(lastLookup().contains("By.id: native"), lastLookup());
        init(driver, new ByScreen()).title.findElement(driver);
        assertTrue(lastLookup().contains("By.id: web"), lastLookup());
    }

    @Test
    void warnsAboutAnnotationsOfAnotherContext() {
        var output = logOf(() -> initWithoutNativeLocators(new ForeignScreen()));

        assertTrue(output.contains("ForeignScreen.nativeOnly"), output);
        assertFalse(output.contains("ForeignScreen.withFindBy"), output);
        assertFalse(output.contains("ForeignScreen.unannotated"), output);
    }

    @Test
    void doesNotWarnAboutAWidgetLocatedByItsClass() {
        var output = logOf(() -> init(driver, new OverrideScreen()));

        assertFalse(output.contains("OverrideScreen"), output);
    }

    @Test
    void warnsOncePerField() {
        var output = logOf(() -> {
            var screen = init(driver, new CrossScreen());
            screen.rows.forEach(Cross::touch);
            screen.rows.forEach(Cross::touch);
            init(driver, new CrossScreen()).rows.forEach(Cross::touch);
        });

        assertEquals(1, output.split("Cross.betaOnly", -1).length - 1, output);
    }

    private void initWithoutNativeLocators(Object page) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, AppiumFieldDecorator.DEFAULT_WAITING_TIMEOUT,
                LocatorGroupStrategy.CHAIN, NativeLocators.NONE), page);
    }

    private static String logOf(Runnable action) {
        var log = new ByteArrayOutputStream();
        var stderr = System.err;
        System.setErr(new PrintStream(log, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setErr(stderr);
        }
        return log.toString(StandardCharsets.UTF_8);
    }
}
