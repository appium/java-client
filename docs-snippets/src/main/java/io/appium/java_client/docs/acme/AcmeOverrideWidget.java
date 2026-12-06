package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.NativeWidgetOverride;
import io.appium.java_client.pagefactory.Widget;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// --8<-- [start:overrideWidget]
@NativeWidgetOverride
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AcmeOverrideWidget {
    Class<? extends Widget> value();
}
// --8<-- [end:overrideWidget]
