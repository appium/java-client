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

package io.appium.java_client.plugins.detoxxcuitest.pagefactory;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Locates a field or a widget type in the {@code DETOX} context. Set one of the members. It applies to page objects
 * that are initialized with {@code DetoxXcuitestPlugin.pageContext()}.
 */
@NativeLocator
@Retention(RUNTIME) @Target({FIELD, TYPE})
@Repeatable(DetoxFindBySet.class)
public @interface DetoxFindBy {

    /**
     * A subset of the NSPredicate syntax, as in {@code DetoxBy.predicate}.
     *
     * @return the predicate
     */
    String predicate() default "";

    /**
     * The {@code testID} or {@code accessibilityIdentifier}.
     *
     * @return the accessibility id
     */
    String accessibility() default "";

    /**
     * The same as {@link #accessibility()}.
     *
     * @return the id
     */
    String id() default "";

    /**
     * The accessibility label.
     *
     * @return the label
     */
    String name() default "";

    /**
     * The native class, such as {@code UIButton}.
     *
     * @return the class name
     */
    String className() default "";

    /**
     * An XPath in the Detox view hierarchy.
     *
     * @return the expression
     */
    String xpath() default "";

    /**
     * Priority of the searching. Higher number means lower priority.
     *
     * @return priority of the searching
     */
    int priority() default 0;
}
