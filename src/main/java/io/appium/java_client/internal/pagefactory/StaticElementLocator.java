package io.appium.java_client.internal.pagefactory;

import io.appium.java_client.support.pagefactory.ElementLocator;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * The locator of an element that is already resolved.
 */
public final class StaticElementLocator implements ElementLocator {
    private final WebElement element;

    /**
     * Creates the locator of the element.
     *
     * @param element the element
     */
    public StaticElementLocator(WebElement element) {
        this.element = element;
    }

    @Override
    public WebElement findElement() {
        return element;
    }

    @Override
    public List<WebElement> findElements() {
        return List.of(element);
    }

    @Override
    public String toString() {
        return element.toString();
    }
}
