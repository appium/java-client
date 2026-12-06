package io.appium.java_client.docs.acme;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

// --8<-- [start:by]
// An element of a chain or of a set of alternatives: the strategy members of AcmeFindBy
@Retention(RetentionPolicy.RUNTIME)
public @interface AcmeBy {
    String label() default "";

    String accessibility() default "";

    String id() default "";

    String xpath() default "";
}
// --8<-- [end:by]
