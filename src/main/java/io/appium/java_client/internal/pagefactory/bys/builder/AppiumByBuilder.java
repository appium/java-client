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

package io.appium.java_client.internal.pagefactory.bys.builder;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.NativeLocators;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * It is the basic handler of Appium-specific page object annotations.
 * About the Page Object design pattern please read these documents:
 * - <a href="https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/">Selenium Page Object models</a>
 * - <a href="https://github.com/SeleniumHQ/selenium/wiki/PageFactory">Selenium Page Factory</a>
 */
public abstract class AppiumByBuilder extends AbstractAnnotations {
    /** The empty argument types of annotation methods. */
    public static final Class<?>[] DEFAULT_ANNOTATION_METHOD_ARGUMENTS = new Class<?>[]{};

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
    public final AnnotatedElementContainer annotatedElementContainer;
    /** The page-factory registration of the current driver. */
    public final NativeLocators nativeLocators;

    /**
     * Creates a new builder.
     *
     * @param nativeLocators the page-factory registration of the current driver
     */
    public AppiumByBuilder(NativeLocators nativeLocators) {
        this.annotatedElementContainer = new AnnotatedElementContainer();
        this.nativeLocators = Objects.requireNonNull(nativeLocators);
    }

    private static final Map<String, Function<String, By>> COMMON_STRATEGIES = new LinkedHashMap<>();

    static {
        COMMON_STRATEGIES.put("accessibility", AppiumBy::accessibilityId);
        COMMON_STRATEGIES.put("className", AppiumBy::className);
        COMMON_STRATEGIES.put("id", AppiumBy::id);
        COMMON_STRATEGIES.put("tagName", By::tagName);
        COMMON_STRATEGIES.put("name", AppiumBy::name);
        COMMON_STRATEGIES.put("xpath", By::xpath);
        COMMON_STRATEGIES.put("linkText", By::linkText);
        COMMON_STRATEGIES.put("partialLinkText", By::partialLinkText);
    }

    /**
     * The names of the locator strategies every driver has, so a registration cannot redefine them.
     *
     * @return the strategy names
     */
    public static Set<String> commonStrategyNames() {
        return Collections.unmodifiableSet(COMMON_STRATEGIES.keySet());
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

    private String getFilledValue(Annotation strategyAnnotation) {
        return Stream.of(prepareAnnotationMethods(strategyAnnotation.getClass()))
                .filter(method -> String.class == method.getReturnType())
                .filter(method -> {
                    try {
                        Object strategyParameter = method.invoke(strategyAnnotation);
                        // A member counts as filled when it differs from its declared default
                        Object declaredDefault = strategyAnnotation.annotationType()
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
                                strategyAnnotation.annotationType().getSimpleName(), strategyNames())
                ));
    }

    private List<String> strategyNames() {
        List<String> result = new ArrayList<>(COMMON_STRATEGIES.keySet());
        nativeLocators.strategyNames().forEach(result::add);
        return result;
    }

    private By getAnnotatedBy(Annotation annotation, String valueName) {
        Function<String, By> factory = nativeLocators.strategy(valueName).orElse(COMMON_STRATEGIES.get(valueName));
        if (factory == null) {
            throw new IllegalArgumentException(
                    String.format("@%s: There is an unknown strategy %s",
                            annotation.annotationType().getSimpleName(), valueName));
        }
        try {
            return factory.apply(annotation.getClass().getMethod(valueName, DEFAULT_ANNOTATION_METHOD_ARGUMENTS)
                    .invoke(annotation).toString());
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    private <T extends By> T getComplexBy(Annotation[] annotations, Class<T> requiredByClass) {
        By[] byArray = Stream.of(annotations)
                .map(annotation -> getAnnotatedBy(annotation, getFilledValue(annotation)))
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
    public By createBy(Annotation[] annotations, HowToUseSelectors howToUseLocators) {
        if (annotations == null || annotations.length == 0) {
            return null;
        }

        switch (howToUseLocators) {
            case USE_ONE: {
                return getAnnotatedBy(annotations[0], getFilledValue(annotations[0]));
            }
            case BUILD_CHAINED: {
                return getComplexBy(annotations, ByChained.class);
            }
            case USE_ANY: {
                return getComplexBy(annotations, ByAll.class);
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
    public abstract By buildDefaultBy();

    /**
     * Builds the locator for the native content.
     *
     * @return the locator or null if it is not defined
     */
    public abstract By buildNativeBy();

    /** Verifies that the annotations of the annotated element are valid. */
    public abstract void assertValidAnnotations();
}
