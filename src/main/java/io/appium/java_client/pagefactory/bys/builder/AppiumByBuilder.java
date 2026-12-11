/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.pagefactory.bys.builder;

import io.appium.java_client.support.pagefactory.AbstractAnnotations;
import io.appium.java_client.support.pagefactory.ByAll;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static io.appium.java_client.remote.AutomationName.IOS_XCUI_TEST;
import static io.appium.java_client.remote.MobilePlatform.ANDROID;
import static io.appium.java_client.remote.MobilePlatform.IOS;
import static io.appium.java_client.remote.MobilePlatform.TVOS;
import static io.appium.java_client.remote.MobilePlatform.WINDOWS;

/**
 * It is the basic handler of Appium-specific page object annotations.
 * About the Page Object design pattern please read these documents:
 * - <a href="https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/">Selenium Page Object models</a>
 * - <a href="https://github.com/SeleniumHQ/selenium/wiki/PageFactory">Selenium Page Factory</a>
 */
public abstract class AppiumByBuilder extends AbstractAnnotations {
    /** The empty argument types of annotation methods. */
    protected static final Class<?>[] DEFAULT_ANNOTATION_METHOD_ARGUMENTS = new Class<?>[]{};

    private static final List<String> METHODS_TO_BE_EXCLUDED_WHEN_ANNOTATION_IS_READ = new ArrayList<String>() {
        private static final long serialVersionUID = 1L;

        {
            Stream.of(Object.class, Annotation.class, Proxy.class)
                    .map(Class::getDeclaredMethods)
                    .map(AppiumByBuilder::getMethodNames)
                    .flatMap(List::stream)
                    .forEach(this::add);
        }
    };
    /** Holder of the annotated element to build the locator for. */
    protected final AnnotatedElementContainer annotatedElementContainer;
    /** The name of the current platform. */
    protected final String platform;
    /** The name of the current automation. */
    protected final String automation;

    /**
     * Creates a new builder.
     *
     * @param platform the name of the current platform
     * @param automation the name of the current automation
     */
    protected AppiumByBuilder(String platform, String automation) {
        this.annotatedElementContainer = new AnnotatedElementContainer();
        this.platform = String.valueOf(platform);
        this.automation = String.valueOf(automation);
    }

    private static List<String> getMethodNames(Method[] methods) {
        return Stream.of(methods).map(Method::getName).collect(Collectors.toList());
    }

    private static Method[] prepareAnnotationMethods(Class<? extends Annotation> annotation) {
        List<String> targetAnnotationMethodNamesList = getMethodNames(annotation.getDeclaredMethods());
        targetAnnotationMethodNamesList.removeAll(METHODS_TO_BE_EXCLUDED_WHEN_ANNOTATION_IS_READ);
        return targetAnnotationMethodNamesList.stream()
                .map(methodName -> {
                    try {
                        return annotation.getMethod(methodName, DEFAULT_ANNOTATION_METHOD_ARGUMENTS);
                    } catch (NoSuchMethodException | SecurityException e) {
                        throw new RuntimeException(e);
                    }
                }).toArray(Method[]::new);
    }

    private static String getFilledValue(Annotation mobileBy) {
        return Stream.of(prepareAnnotationMethods(mobileBy.getClass()))
                .filter(method -> String.class == method.getReturnType())
                .filter(method -> {
                    try {
                        Object strategyParameter = method.invoke(mobileBy);
                        // A member counts as filled when it differs from its declared default
                        Object declaredDefault = mobileBy.annotationType()
                                .getMethod(method.getName(), DEFAULT_ANNOTATION_METHOD_ARGUMENTS)
                                .getDefaultValue();
                        return strategyParameter != null && !strategyParameter.equals(declaredDefault);
                    } catch (IllegalAccessException | IllegalArgumentException
                             | InvocationTargetException | NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                })
                .findFirst()
                .map(Method::getName)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("@%s: one of %s should be filled",
                                mobileBy.annotationType().getSimpleName(), Strategies.strategiesNames())
                ));
    }

    private static By getMobileBy(Annotation annotation, String valueName) {
        return Stream.of(Strategies.values())
                .filter(strategy -> strategy.returnValueName().equals(valueName))
                .findFirst()
                .map(strategy -> strategy.getBy(annotation))
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("@%s: There is an unknown strategy %s",
                                annotation.annotationType().getSimpleName(), valueName)
                ));
    }

    private static <T extends By> T getComplexMobileBy(Annotation[] annotations, Class<T> requiredByClass) {
        By[] byArray = Stream.of(annotations)
                .map(annotation -> getMobileBy(annotation, getFilledValue(annotation)))
                .toArray(By[]::new);
        try {
            Constructor<T> c = requiredByClass.getConstructor(By[].class);
            Object[] values = new Object[]{byArray};
            return c.newInstance(values);
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException
                 | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds a locator from the given annotations.
     *
     * @param annotations the locator annotations
     * @param howToUseLocators defines how to combine the annotations
     * @return the locator or null if there are no annotations
     */
    @Nullable
    protected static By createBy(Annotation[] annotations, HowToUseSelectors howToUseLocators) {
        if (annotations == null || annotations.length == 0) {
            return null;
        }

        switch (howToUseLocators) {
            case USE_ONE: {
                return getMobileBy(annotations[0], getFilledValue(annotations[0]));
            }
            case BUILD_CHAINED: {
                return getComplexMobileBy(annotations, ByChained.class);
            }
            case USE_ANY: {
                return getComplexMobileBy(annotations, ByAll.class);
            }
            default: {
                return null;
            }
        }
    }

    /**
     * This method should be used for the setting up of
     * AnnotatedElement instances before the building of
     * By-locator strategies.
     *
     * @param annotated is an instance of class which type extends
     *                  {@link java.lang.reflect.AnnotatedElement}
     */
    public void setAnnotated(AnnotatedElement annotated) {
        this.annotatedElementContainer.setAnnotated(annotated);
    }

    /**
     * Checks whether the current platform is Android.
     *
     * @return true if the platform is Android
     */
    protected boolean isAndroid() {
        return ANDROID.equalsIgnoreCase(platform);
    }

    /**
     * Checks whether the current platform is iOS.
     *
     * @return true if the platform is iOS
     */
    protected boolean isIOS() {
        return IOS.equalsIgnoreCase(platform);
    }

    /**
     * Checks whether the current platform is tvOS.
     *
     * @return true if the platform is tvOS
     */
    protected boolean isTvOS() {
        return TVOS.equalsIgnoreCase(platform);
    }

    /**
     * Checks whether the current platform is iOS and the automation is XCUITest.
     *
     * @return true if the platform is iOS and the automation is XCUITest
     */
    protected boolean isIOSXcuit() {
        return isIOS() && IOS_XCUI_TEST.equalsIgnoreCase(automation);
    }

    /**
     * Checks whether the current platform is Windows.
     *
     * @return true if the platform is Windows
     */
    protected boolean isWindows() {
        return WINDOWS.equalsIgnoreCase(platform);
    }

    /**
     * Defines how to transform given object (field, class, etc)
     * into {@link org.openqa.selenium.By} class used by webdriver to locate elements.
     */
    public abstract By buildBy();

    /**
     * Defines whether or not given element
     * should be returned from cache on further calls.
     */
    public abstract boolean isLookupCached();

    /**
     * Builds the locator for the default (HTML or web) content.
     *
     * @return the locator or null if it is not defined
     */
    protected abstract By buildDefaultBy();

    /**
     * Builds the locator for the native mobile content.
     *
     * @return the locator or null if it is not defined
     */
    protected abstract By buildMobileNativeBy();

    /** Verifies that the annotations of the annotated element are valid. */
    protected abstract void assertValidAnnotations();
}
