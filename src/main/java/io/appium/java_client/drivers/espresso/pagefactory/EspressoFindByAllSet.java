package io.appium.java_client.drivers.espresso.pagefactory;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Defines set of chained/possible locators. Each one locator
 * should be defined with {@link EspressoFindAll}
 */
@Target(value = {TYPE, FIELD})
@NativeLocator
@Retention(value = RUNTIME)
public @interface EspressoFindByAllSet {
    /**
     * An array which builds a sequence of the chained searching for elements or a set of possible locators.
     *
     * @return an array of {@link EspressoFindAll} which builds a sequence of
     *     the chained searching for elements or a set of possible locators
     */
    EspressoFindAll[] value();
}
