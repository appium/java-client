package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// --8<-- [start:findBys]
@NativeLocator
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface AcmeFindBys {
    AcmeBy[] value();

    int priority() default 0;
}
// --8<-- [end:findBys]
