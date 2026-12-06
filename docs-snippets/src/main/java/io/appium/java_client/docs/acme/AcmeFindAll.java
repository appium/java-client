package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// --8<-- [start:findAll]
@NativeLocator
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface AcmeFindAll {
    AcmeBy[] value();

    int priority() default 0;
}
// --8<-- [end:findAll]
