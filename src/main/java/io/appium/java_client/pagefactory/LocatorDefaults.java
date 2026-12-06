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

/**
 * Defaults for the members of the locator annotations.
 */
@ExtensionApi
public final class LocatorDefaults {
    /**
     * The default of a member where an empty string is a valid value: a member is filled
     * when it differs from its declared default, so this marks "not set".
     */
    public static final String NOT_SET = "\u0000";

    private LocatorDefaults() {
    }
}
