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

package io.appium.java_client.internal.pagefactory;

import io.appium.java_client.internal.pagefactory.bys.ContentMappedBy;
import io.appium.java_client.internal.pagefactory.bys.ContentType;
import io.appium.java_client.internal.pagefactory.bys.builder.AppiumByBuilder;
import io.appium.java_client.internal.pagefactory.bys.builder.ByChained;
import io.appium.java_client.internal.pagefactory.bys.builder.HowToUseSelectors;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.ByIdOrName;
import io.appium.java_client.support.CacheLookup;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.support.pagefactory.ByAll;
import io.appium.java_client.support.pagefactory.internal.PageFactoryFinderSupport;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.appium.java_client.pagefactory.AppiumFieldDecorator.extractWidgetClass;
import static java.lang.Integer.signum;
import static java.util.Arrays.asList;
import static java.util.Objects.requireNonNull;

/** Builds locators of elements from Appium-specific page object annotations. */
public class DefaultElementByBuilder extends AppiumByBuilder {

    private static final String PRIORITY = "priority";
    private static final String VALUE = "value";
    private static final Class<?>[] ANNOTATION_ARGUMENTS = new Class[]{};
    private static final Object[] ANNOTATION_PARAMETERS = new Object[]{};
    private final LocatorGroupStrategy defaultLocatorGroupStrategy;
    @Nullable
    private Class<?> currentPageClass;
    @Nullable
    private Class<? extends Widget> currentWidgetClass;

    /**
     * Creates a new builder.
     *
     * @param nativeLocators the page-factory registration of the current driver
     */
    public DefaultElementByBuilder(NativeLocators nativeLocators) {
        this(nativeLocators, LocatorGroupStrategy.CHAIN);
    }

    /**
     * Creates a new builder with a custom default {@link LocatorGroupStrategy}.
     *
     * @param nativeLocators the page-factory registration of the current driver
     * @param defaultLocatorGroupStrategy the default strategy used when the driver's group strategy
     *                                    annotation is not present
     */
    public DefaultElementByBuilder(
            NativeLocators nativeLocators,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        super(nativeLocators);
        this.defaultLocatorGroupStrategy = requireNonNull(
                defaultLocatorGroupStrategy,
                "Default locator group strategy must not be null"
        );
    }

    private static By buildGroupedBy(LocatorGroupStrategy locatorGroupStrategy, By[] bys) {
        if (bys.length == 0) {
            return null;
        }
        if (LocatorGroupStrategy.ALL_POSSIBLE.equals(locatorGroupStrategy)) {
            return new ByAll(bys);
        }
        return new ByChained(bys);
    }

    @Override
    public void assertValidAnnotations() {
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();
        if (annotatedElement instanceof Field) {
            PageFactoryFinderSupport.validateFinderAnnotations(annotatedElement);
        }
    }

    @Override
    public By buildDefaultBy() {
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();
        return annotatedElement != null
                ? PageFactoryFinderSupport.buildBy(annotatedElement, false)
                : null;
    }

    private By[] getBys(Class<? extends Annotation> singleLocator, Class<? extends Annotation> chainedLocator,
                        Class<? extends Annotation> allLocator) {
        AnnotationComparator comparator = new AnnotationComparator();
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();

        List<Annotation> annotations = new ArrayList<>(asList(annotatedElement.getAnnotationsByType(singleLocator)));
        annotations.addAll(asList(annotatedElement.getAnnotationsByType(chainedLocator)));
        annotations.addAll(asList(annotatedElement.getAnnotationsByType(allLocator)));

        annotations.sort(comparator);
        List<By> result = new ArrayList<>();

        for (Annotation a : annotations) {
            Class<?> annotationClass = a.annotationType();
            if (singleLocator.equals(annotationClass)) {
                result.add(createBy(new Annotation[]{a}, HowToUseSelectors.USE_ONE));
                continue;
            }

            Method value;
            Annotation[] subLocators;
            try {
                value = annotationClass.getMethod(VALUE, ANNOTATION_ARGUMENTS);
                subLocators = (Annotation[]) value.invoke(a, ANNOTATION_PARAMETERS);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                throw new ClassCastException(String.format("The annotation '%s' has no convenient '%s' method which "
                        + "returns array of annotations", annotationClass.getName(), VALUE));
            }

            Arrays.sort(subLocators, comparator);
            if (chainedLocator.equals(annotationClass)) {
                result.add(createBy(subLocators, HowToUseSelectors.BUILD_CHAINED));
                continue;
            }

            if (allLocator.equals(annotationClass)) {
                result.add(createBy(subLocators, HowToUseSelectors.USE_ANY));
            }
        }

        return result.toArray(new By[0]);
    }

    /**
     * Sets the page and widget classes that the annotations of the field are resolved against.
     *
     * @param pageClass the page class
     * @param widgetClass the widget class
     */
    public void setDecorationContext(@Nullable Class<?> pageClass, @Nullable Class<? extends Widget> widgetClass) {
        this.currentPageClass = pageClass;
        this.currentWidgetClass = widgetClass;
    }

    /**
     * Resolves the widget class that is declared for the field.
     *
     * @param field the field
     * @return the widget class
     */
    @Nullable
    public Class<? extends Widget> resolveWidgetClassForField(Field field) {
        if (currentWidgetClass != null) {
            return currentWidgetClass;
        }
        Class<?> pageClass = currentPageClass != null ? currentPageClass : PageFactory.getCurrentPageClass();
        return extractWidgetClass(field, pageClass);
    }

    private Optional<LocatorGroupStrategy> findGroupStrategy(@Nullable AnnotatedElement annotatedElement) {
        Optional<Class<? extends Annotation>> type = nativeLocators.groupStrategyAnnotation();
        if (annotatedElement == null || type.isEmpty()) {
            return Optional.empty();
        }
        return findGroupStrategyAnnotation(annotatedElement, type.get()).map(nativeLocators::groupStrategy);
    }

    private Optional<Annotation> findGroupStrategyAnnotation(
            AnnotatedElement annotatedElement, Class<? extends Annotation> type) {
        Annotation direct = annotatedElement.getAnnotation(type);
        if (direct != null) {
            return Optional.of(direct);
        }
        if (annotatedElement instanceof Field) {
            Field field = (Field) annotatedElement;
            Class<?> widgetClass = resolveWidgetClassForField(field);
            if (widgetClass != null) {
                Annotation widgetAnnotation = findClassAnnotation(widgetClass, type);
                if (widgetAnnotation != null) {
                    return Optional.of(widgetAnnotation);
                }
            }
            Class<?> pageClass = currentPageClass != null ? currentPageClass : PageFactory.getCurrentPageClass();
            if (pageClass != null && field.getDeclaringClass().isAssignableFrom(pageClass)) {
                Annotation pageAnnotation = findClassAnnotation(pageClass, type);
                if (pageAnnotation != null) {
                    return Optional.of(pageAnnotation);
                }
            }
            return Optional.ofNullable(findClassAnnotation(field.getDeclaringClass(), type));
        }
        if (annotatedElement instanceof Class<?>) {
            return Optional.ofNullable(findClassAnnotation((Class<?>) annotatedElement, type));
        }
        return Optional.empty();
    }

    @Nullable
    private static Annotation findClassAnnotation(@Nullable Class<?> clazz, Class<? extends Annotation> type) {
        for (Class<?> current = clazz; current != null; current = current.getEnclosingClass()) {
            Annotation annotation = current.getAnnotation(type);
            if (annotation != null) {
                return annotation;
            }
            Annotation interfaceAnnotation = findInterfaceAnnotation(current, type);
            if (interfaceAnnotation != null) {
                return interfaceAnnotation;
            }
        }
        return null;
    }

    @Nullable
    private static Annotation findInterfaceAnnotation(@Nullable Class<?> clazz, Class<? extends Annotation> type) {
        for (Class<?> current = clazz; current != null && !Object.class.equals(current);
                current = current.getSuperclass()) {
            for (Class<?> iface : current.getInterfaces()) {
                Annotation annotation = findOnInterfaceHierarchy(iface, type);
                if (annotation != null) {
                    return annotation;
                }
            }
        }
        return null;
    }

    @Nullable
    private static Annotation findOnInterfaceHierarchy(Class<?> iface, Class<? extends Annotation> type) {
        Annotation direct = iface.getAnnotation(type);
        if (direct != null) {
            return direct;
        }
        for (Class<?> parentIface : iface.getInterfaces()) {
            Annotation parentAnnotation = findOnInterfaceHierarchy(parentIface, type);
            if (parentAnnotation != null) {
                return parentAnnotation;
            }
        }
        return null;
    }

    @Override
    public By buildNativeBy() {
        Optional<Class<? extends Annotation>> single = nativeLocators.singleLocator();
        if (single.isEmpty()) {
            return null;
        }
        LocatorGroupStrategy strategy = findGroupStrategy(annotatedElementContainer.getAnnotated())
                .orElse(defaultLocatorGroupStrategy);
        return buildGroupedBy(strategy, getBys(single.get(), nativeLocators.chainedLocator().orElseThrow(),
                nativeLocators.allLocator().orElseThrow()));
    }

    @Override
    public boolean isLookupCached() {
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();
        return annotatedElement != null
                && PageFactoryFinderSupport.isCompatibleAnnotationPresent(annotatedElement, CacheLookup.class);
    }

    private By returnMappedBy(By byDefault, By nativeAppBy) {
        Map<ContentType, By> contentMap = new HashMap<>();
        contentMap.put(ContentType.HTML_OR_DEFAULT, byDefault);
        contentMap.put(ContentType.NATIVE_SPECIFIC, nativeAppBy);
        return new ContentMappedBy(contentMap);
    }

    /**
     * Builds the locator that picks the default or the native one by the current content.
     *
     * @param defaultBy the default locator
     * @param nativeBy the native locator
     * @return the locator
     */
    public By buildMappedBy(@Nullable By defaultBy, @Nullable By nativeBy) {
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();
        String idOrName = annotatedElement instanceof Field
                ? ((Field) annotatedElement).getName()
                : ((Class<?>) annotatedElement).getSimpleName();

        if (defaultBy == null && nativeBy == null) {
            return returnMappedBy(new ByIdOrName(idOrName), new By.ById(idOrName));
        }

        if (defaultBy == null) {
            return returnMappedBy(new ByIdOrName(idOrName), nativeBy);
        }

        if (nativeBy == null) {
            return returnMappedBy(defaultBy, defaultBy);
        }

        return returnMappedBy(defaultBy, nativeBy);
    }

    @Override
    public By buildBy() {
        assertValidAnnotations();
        return buildMappedBy(buildDefaultBy(), buildNativeBy());
    }

    private static class AnnotationComparator implements Comparator<Annotation> {

        private static Method getPriorityMethod(Class<? extends Annotation> clazz) {
            try {
                return clazz.getMethod(PRIORITY, ANNOTATION_ARGUMENTS);
            } catch (NoSuchMethodException e) {
                throw new ClassCastException(String.format("Class %s has no '%s' method", clazz.getName(), PRIORITY));
            }
        }

        private static int getPriorityValue(Method priorityMethod, Annotation annotation,
                                            Class<? extends Annotation> clazz) {
            try {
                return (int) priorityMethod.invoke(annotation, ANNOTATION_PARAMETERS);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new IllegalArgumentException(String
                        .format("It is impossible to get priority. Annotation class: %s", clazz.toString()), e);
            }
        }

        @Override
        public int compare(Annotation o1, Annotation o2) {
            Class<? extends Annotation> c1 = o1.annotationType();
            Class<? extends Annotation> c2 = o2.annotationType();

            Method priority1 = getPriorityMethod(c1);
            Method priority2 = getPriorityMethod(c2);

            int p1 = getPriorityValue(priority1, o1, c1);
            int p2 = getPriorityValue(priority2, o2, c2);

            return signum(p1 - p2);
        }
    }
}