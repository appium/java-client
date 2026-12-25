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
import io.appium.java_client.contexts.HasBrowserCheck;
import io.appium.java_client.pagefactory.HasNativeLocators;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindAll;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBy;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBys;
import io.appium.java_client.remote.Response;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static java.util.Objects.requireNonNull;

/**
 * What the page factory searches to use the {@code Detox*} annotations. The driver itself reports the
 * {@code DETOX} context as web content, so this context reports native content instead.
 */
final class DetoxPageContext implements SearchContext, WrapsDriver, HasBrowserCheck, HasNativeLocators {
    private static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(DetoxFindBy.class, DetoxFindBys.class, DetoxFindAll.class)
            .strategy("predicate", DetoxBy::predicate)
            .build();
    // the page factory holds the context weakly, so it has to live as long as the driver
    private static final Map<AppiumDriver, DetoxPageContext> CONTEXTS = new WeakHashMap<>();

    private final WeakReference<AppiumDriver> driver;

    private DetoxPageContext(AppiumDriver driver) {
        this.driver = new WeakReference<>(driver);
    }

    static synchronized DetoxPageContext of(AppiumDriver driver) {
        return CONTEXTS.computeIfAbsent(driver, DetoxPageContext::new);
    }

    @Override
    public AppiumDriver getWrappedDriver() {
        return requireNonNull(driver.get(), "The driver of the page object was garbage collected");
    }

    @Override
    public List<WebElement> findElements(By by) {
        return getWrappedDriver().findElements(by);
    }

    @Override
    public WebElement findElement(By by) {
        return getWrappedDriver().findElement(by);
    }

    @Override
    public boolean isBrowser() {
        return false;
    }

    @Override
    public NativeLocators nativeLocators() {
        return LOCATORS;
    }

    @Override
    public Capabilities getCapabilities() {
        return getWrappedDriver().getCapabilities();
    }

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return getWrappedDriver().execute(driverCommand, parameters);
    }

    @Override
    public Response execute(String driverCommand) {
        return getWrappedDriver().execute(driverCommand);
    }
}
