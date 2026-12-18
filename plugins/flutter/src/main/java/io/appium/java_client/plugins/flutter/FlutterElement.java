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

package io.appium.java_client.plugins.flutter;

import io.appium.java_client.remote.AppiumRemoteWebDriver;
import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Coordinates;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * The element of a {@link FlutterFinder} in the {@link FlutterContext#FLUTTER} context. The plugin serves only
 * {@code click}, {@code getText}, {@code sendKeys} (one string) and {@code clear} on it. The other commands of the
 * element would reach the host driver, which does not know the finder id, so they throw
 * {@link UnsupportedOperationException}; use the methods of {@link ExecutesFlutterScripts} instead, for example
 * {@code getCenter} for the geometry. The screenshot of the Flutter view is the one of the session.
 * Create it with {@link FlutterPlugin#element(FlutterFinder)}.
 */
public final class FlutterElement extends AppiumWebElement {
    private final FlutterFinder finder;

    FlutterElement(AppiumRemoteWebDriver driver, FlutterFinder finder) {
        this.finder = requireNonNull(finder, "Finder");
        setParent(driver);
        setId(finder.getId());
    }

    /**
     * Returns the finder the element was created from.
     *
     * @return the finder
     */
    public FlutterFinder getFinder() {
        return finder;
    }

    @Override
    public void submit() {
        throw unsupported();
    }

    @Override
    public String getTagName() {
        throw unsupported();
    }

    @Override
    public String getDomProperty(String name) {
        throw unsupported();
    }

    @Override
    public String getDomAttribute(String name) {
        throw unsupported();
    }

    @Override
    public String getAttribute(String name) {
        throw unsupported();
    }

    @Override
    public String getAriaRole() {
        throw unsupported();
    }

    @Override
    public String getAccessibleName() {
        throw unsupported();
    }

    @Override
    public boolean isSelected() {
        throw unsupported();
    }

    @Override
    public boolean isEnabled() {
        throw unsupported();
    }

    @Override
    public boolean isDisplayed() {
        throw unsupported();
    }

    @Override
    public String getCssValue(String propertyName) {
        throw unsupported();
    }

    @Override
    public List<WebElement> findElements(By locator) {
        throw unsupported();
    }

    @Override
    public SearchContext getShadowRoot() {
        throw unsupported();
    }

    @Override
    public WebElement findElement(By locator) {
        throw unsupported();
    }

    @Override
    public Point getLocation() {
        throw unsupported();
    }

    @Override
    public Dimension getSize() {
        throw unsupported();
    }

    @Override
    public Rectangle getRect() {
        throw unsupported();
    }

    @Override
    public Coordinates getCoordinates() {
        throw unsupported();
    }

    @Override
    public <X> X getScreenshotAs(OutputType<X> outputType) {
        throw unsupported();
    }

    @Override
    public String toString() {
        return "[FlutterElement] " + finder;
    }

    private static UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException(
                "The Flutter plugin serves only click, getText, sendKeys and clear on an element: "
                        + "use the methods of ExecutesFlutterScripts for the rest");
    }
}
