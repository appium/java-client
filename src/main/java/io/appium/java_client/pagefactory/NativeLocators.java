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

package io.appium.java_client.pagefactory;

import io.appium.java_client.annotations.ExtensionApi;
import io.appium.java_client.internal.pagefactory.bys.builder.AppiumByBuilder;
import org.openqa.selenium.By;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * What a driver contributes to the page factory for its native content: the locator annotations,
 * the locator strategies they use, and the annotations that choose the widget class and
 * the {@link LocatorGroupStrategy}. A driver returns it from {@link HasNativeLocators}.
 */
@ExtensionApi
public final class NativeLocators {
    /** No native content support: only the HTML (default) content is located. */
    public static final NativeLocators NONE = builder().build();

    private final Class<? extends Annotation> single;
    private final Class<? extends Annotation> chained;
    private final Class<? extends Annotation> all;
    private final Map<String, Function<String, By>> strategies;
    private final Class<? extends Annotation> groupStrategyAnnotation;
    private final Function<Annotation, LocatorGroupStrategy> groupStrategyReader;
    private final Class<? extends Annotation> widgetOverrideAnnotation;
    private final Function<Annotation, Class<? extends Widget>> widgetOverrideReader;

    private NativeLocators(Builder builder) {
        this.single = builder.single;
        this.chained = builder.chained;
        this.all = builder.all;
        this.strategies = Collections.unmodifiableMap(new LinkedHashMap<>(builder.strategies));
        this.groupStrategyAnnotation = builder.groupStrategyAnnotation;
        this.groupStrategyReader = builder.groupStrategyReader;
        this.widgetOverrideAnnotation = builder.widgetOverrideAnnotation;
        this.widgetOverrideReader = builder.widgetOverrideReader;
    }

    /**
     * Creates a builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The annotation of a single locator.
     *
     * @return the annotation class, or empty if the driver has no locator annotations
     */
    public Optional<Class<? extends Annotation>> singleLocator() {
        return Optional.ofNullable(single);
    }

    /**
     * The annotation of a chain of locators.
     *
     * @return the annotation class, or empty if the driver has no locator annotations
     */
    public Optional<Class<? extends Annotation>> chainedLocator() {
        return Optional.ofNullable(chained);
    }

    /**
     * The annotation of a set of alternative locators.
     *
     * @return the annotation class, or empty if the driver has no locator annotations
     */
    public Optional<Class<? extends Annotation>> allLocator() {
        return Optional.ofNullable(all);
    }

    /**
     * Finds the locator factory of an annotation member that is specific to the driver.
     *
     * @param member the name of the annotation member
     * @return the factory, or empty if the member is not registered
     */
    public Optional<Function<String, By>> strategy(String member) {
        return Optional.ofNullable(strategies.get(member));
    }

    /**
     * The names of the annotation members that are specific to the driver.
     *
     * @return the member names
     */
    public Iterable<String> strategyNames() {
        return strategies.keySet();
    }

    /**
     * The annotation that chooses the {@link LocatorGroupStrategy}.
     *
     * @return the annotation class, or empty if the driver has none
     */
    public Optional<Class<? extends Annotation>> groupStrategyAnnotation() {
        return Optional.ofNullable(groupStrategyAnnotation);
    }

    /**
     * Reads the {@link LocatorGroupStrategy} from the annotation.
     *
     * @param annotation an instance of {@link #groupStrategyAnnotation()}
     * @return the strategy
     */
    public LocatorGroupStrategy groupStrategy(Annotation annotation) {
        return groupStrategyReader.apply(annotation);
    }

    /**
     * The annotation that chooses the widget class for the native content.
     *
     * @return the annotation class, or empty if the driver has none
     */
    public Optional<Class<? extends Annotation>> widgetOverrideAnnotation() {
        return Optional.ofNullable(widgetOverrideAnnotation);
    }

    /**
     * Reads the widget class from the annotation.
     *
     * @param annotation an instance of {@link #widgetOverrideAnnotation()}
     * @return the widget class, or {@link Widget} if the annotation does not set it
     */
    public Class<? extends Widget> widgetOverride(Annotation annotation) {
        return widgetOverrideReader.apply(annotation);
    }

    /**
     * Builds {@link NativeLocators}.
     */
    public static final class Builder {
        private Class<? extends Annotation> single;
        private Class<? extends Annotation> chained;
        private Class<? extends Annotation> all;
        private final Map<String, Function<String, By>> strategies = new LinkedHashMap<>();
        private Class<? extends Annotation> groupStrategyAnnotation;
        private Function<Annotation, LocatorGroupStrategy> groupStrategyReader;
        private Class<? extends Annotation> widgetOverrideAnnotation;
        private Function<Annotation, Class<? extends Widget>> widgetOverrideReader;

        private Builder() {
        }

        /**
         * Sets the locator annotations. Each of the chained and the alternative annotations
         * holds an array of the single ones in {@code value()}.
         *
         * @param single the annotation of a single locator
         * @param chained the annotation of a chain of locators
         * @param all the annotation of a set of alternative locators
         * @return self
         */
        public Builder locators(
                Class<? extends Annotation> single,
                Class<? extends Annotation> chained,
                Class<? extends Annotation> all
        ) {
            this.single = requireNonNull(single);
            this.chained = requireNonNull(chained);
            this.all = requireNonNull(all);
            return this;
        }

        /**
         * Registers a locator strategy: an annotation member that is not common to all drivers.
         *
         * @param member the name of the annotation member, which holds the locator value
         * @param factory builds the locator from the value
         * @return self
         */
        public Builder strategy(String member, Function<String, By> factory) {
            if (AppiumByBuilder.commonStrategyNames().contains(requireNonNull(member))) {
                throw new IllegalArgumentException(
                        String.format("'%s' is a common locator strategy, a driver cannot redefine it", member));
            }
            strategies.put(member, requireNonNull(factory));
            return this;
        }

        /**
         * Sets the annotation that chooses the {@link LocatorGroupStrategy}.
         *
         * @param annotation the annotation class
         * @param reader reads the strategy from the annotation
         * @param <A> the annotation type
         * @return self
         */
        public <A extends Annotation> Builder groupStrategy(
                Class<A> annotation,
                Function<A, LocatorGroupStrategy> reader
        ) {
            this.groupStrategyAnnotation = requireNonNull(annotation);
            this.groupStrategyReader = a -> reader.apply(annotation.cast(a));
            return this;
        }

        /**
         * Sets the annotation that chooses the widget class for the native content.
         *
         * @param annotation the annotation class
         * @param reader reads the widget class from the annotation; {@link Widget} means it is not set
         * @param <A> the annotation type
         * @return self
         */
        public <A extends Annotation> Builder widgetOverride(
                Class<A> annotation,
                Function<A, Class<? extends Widget>> reader
        ) {
            this.widgetOverrideAnnotation = requireNonNull(annotation);
            this.widgetOverrideReader = a -> reader.apply(annotation.cast(a));
            return this;
        }

        /**
         * Builds the registration.
         *
         * @return the registration
         */
        public NativeLocators build() {
            return new NativeLocators(this);
        }
    }
}
