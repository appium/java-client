package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.LocatorGroupStrategy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// --8<-- [start:howToUse]
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface AcmeHowToUseLocators {
    LocatorGroupStrategy value() default LocatorGroupStrategy.CHAIN;
}
// --8<-- [end:howToUse]
