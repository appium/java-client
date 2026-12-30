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

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Locates a native element by the same accessibility ID on Android, iOS and tvOS.
 * A locator for the current platform on the same field or widget class takes precedence.
 * This annotation does not affect web content.
 */
@Retention(RUNTIME)
@Target({FIELD, TYPE})
public @interface AccessibilityId {
    /**
     * Specifies the native accessibility ID.
     *
     * @return the accessibility ID shared by the native apps
     */
    String value();
}
