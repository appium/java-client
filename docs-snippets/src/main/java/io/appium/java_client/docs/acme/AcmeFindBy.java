package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// --8<-- [start:findBy]
@NativeLocator
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface AcmeFindBy {
    // One member per locator strategy: set exactly one of them
    String label() default "";

    String accessibility() default "";

    String id() default "";

    String xpath() default "";

    int priority() default 0;
}
// --8<-- [end:findBy]
