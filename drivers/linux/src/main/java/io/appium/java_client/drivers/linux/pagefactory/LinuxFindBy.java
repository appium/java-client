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

package io.appium.java_client.drivers.linux.pagefactory;

import io.appium.java_client.pagefactory.NativeLocator;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/** Marks a field or a type to be located by Linux-specific locators. */
@NativeLocator
@Retention(RUNTIME) @Target({FIELD, TYPE})
@Repeatable(LinuxFindBySet.class)
public @interface LinuxFindBy {

    /**
     * The predicate string locator, see the <a href="https://appium.github.io/appium-linux-driver/latest/reference/predicate-and-class-chain/">
     * documentation</a>.
     *
     * @return a predicate string
     */
    String linuxPredicate() default "";

    /**
     * The class chain locator, see the <a href="https://appium.github.io/appium-linux-driver/latest/reference/predicate-and-class-chain/">
     * documentation</a>.
     *
     * @return a class chain
     */
    String linuxClassChain() default "";

    /**
     * The accessibility id of the element, or its accessible name if it has no id.
     *
     * @return an accessibility id
     */
    String accessibility() default "";

    /**
     * It is an id of the target element.
     *
     * @return an id of the target element
     */
    String id() default "";

    /**
     * It is the role name of the target element.
     *
     * @return a role name
     */
    String className() default "";

    /**
     * It is a xpath to the target element.
     *
     * @return a xpath to the target element
     */
    String xpath() default "";

    /**
     * Priority of the searching. Higher number means lower priority.
     *
     * @return priority of the searching
     */
    int priority() default 0;
}
