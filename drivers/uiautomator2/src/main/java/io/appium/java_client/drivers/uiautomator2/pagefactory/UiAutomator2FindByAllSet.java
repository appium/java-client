package io.appium.java_client.drivers.uiautomator2.pagefactory;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Defines set of chained/possible locators. Each one locator
 * should be defined with {@link UiAutomator2FindAll}
 */
@Target(value = {TYPE, FIELD})
@NativeLocator
@Retention(value = RUNTIME)
public @interface UiAutomator2FindByAllSet {
    /**
     * An array which builds a sequence of the chained searching for elements or a set of possible locators.
     *
     * @return an array of {@link UiAutomator2FindAll} which builds a sequence of
     *     the chained searching for elements or a set of possible locators
     */
    UiAutomator2FindAll[] value();
}
