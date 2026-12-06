package io.appium.java_client.docs.acme;

import io.appium.java_client.support.AbstractFindByBuilder;
import io.appium.java_client.support.PageFactoryFinder;
import org.openqa.selenium.By;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

// --8<-- [start:findBy]
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
@PageFactoryFinder(AcmeFindBy.Builder.class)
public @interface AcmeFindBy {
    String label();

    class Builder extends AbstractFindByBuilder<AcmeFindBy> {
        @Override
        public By buildIt(AcmeFindBy annotation, Field field) {
            return AcmeLocators.label(annotation.label());
        }
    }
}
// --8<-- [end:findBy]
