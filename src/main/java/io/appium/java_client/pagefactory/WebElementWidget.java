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

import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Objects;

import static io.appium.java_client.internal.ElementHelpers.sameElement;
import static io.appium.java_client.internal.ElementHelpers.unwrapElement;
import static io.appium.java_client.pagefactory.utils.WebDriverUnpackUtility.unpackWebDriverFromSearchContext;

/**
 * A widget that can be used as a {@link WebElement}.
 *
 * <p>Element operations delegate to {@link #getWrappedElement()} and may be overridden by subclasses.
 * Use {@link AppiumFieldDecorator} to initialize its root and nested elements.
 * Existing {@link Widget} subclasses keep their existing API.
 *
 * <p>{@link #equals(Object)} and {@link #hashCode()} compare the root element, as element proxies do.
 * They are final, so all proxies of a widget and the widgets created manually give the same answer.
 * On a field that is not cached they look the root up and create the widget again, like any other call.
 * Adding such a widget to a {@code HashSet} costs that lookup and throws
 * {@link org.openqa.selenium.NoSuchElementException} if the root is absent.
 */
public abstract class WebElementWidget extends Widget implements WebElement {
    /**
     * Creates a widget with WebElement operations on its root.
     *
     * @param element the root element
     */
    protected WebElementWidget(WebElement element) {
        super(element);
    }

    @Override public final boolean equals(@Nullable Object other) {
        return this == other || other instanceof WebElement && sameElement(getWrappedElement(), other);
    }

    @Override public final int hashCode() {
        return Objects.hashCode(unwrapElement(getWrappedElement()));
    }

    @Override public WebElement findElement(By by) {
        return getWrappedElement().findElement(by);
    }

    @Override public List<WebElement> findElements(By by) {
        return getWrappedElement().findElements(by);
    }

    @Override public WebDriver getWrappedDriver() {
        return unpackWebDriverFromSearchContext(getWrappedElement());
    }

    @Override public void click() {
        getWrappedElement().click();
    }

    @Override public void submit() {
        getWrappedElement().submit();
    }

    @Override public void sendKeys(CharSequence... keysToSend) {
        getWrappedElement().sendKeys(keysToSend);
    }

    @Override public void clear() {
        getWrappedElement().clear();
    }

    @Override public String getTagName() {
        return getWrappedElement().getTagName();
    }

    @Override public @Nullable String getDomProperty(String name) {
        return getWrappedElement().getDomProperty(name);
    }

    @Override public @Nullable String getDomAttribute(String name) {
        return getWrappedElement().getDomAttribute(name);
    }

    @Override public @Nullable String getAttribute(String name) {
        return getWrappedElement().getAttribute(name);
    }

    @Override public @Nullable String getAriaRole() {
        return getWrappedElement().getAriaRole();
    }

    @Override public @Nullable String getAccessibleName() {
        return getWrappedElement().getAccessibleName();
    }

    @Override public boolean isSelected() {
        return getWrappedElement().isSelected();
    }

    @Override public boolean isEnabled() {
        return getWrappedElement().isEnabled();
    }

    @Override public String getText() {
        return getWrappedElement().getText();
    }

    @Override public SearchContext getShadowRoot() {
        return getWrappedElement().getShadowRoot();
    }

    @Override public boolean isDisplayed() {
        return getWrappedElement().isDisplayed();
    }

    @Override public Point getLocation() {
        return getWrappedElement().getLocation();
    }

    @Override public Dimension getSize() {
        return getWrappedElement().getSize();
    }

    @Override public Rectangle getRect() {
        return getWrappedElement().getRect();
    }

    @Override public String getCssValue(String propertyName) {
        return getWrappedElement().getCssValue(propertyName);
    }

    @Override public <X> X getScreenshotAs(OutputType<X> target) {
        return getWrappedElement().getScreenshotAs(target);
    }
}
