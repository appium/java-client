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

package io.appium.java_client.drivers.uiautomator2.appmanagement;

import java.util.Map;

/**
 * Base class for the options of the application management commands.
 *
 * @param <T> the actual options type, used for chaining
 */
public abstract class BaseOptions<T extends BaseOptions<T>> {
    /**
     * Creates a new instance.
     */
    public BaseOptions() {
    }

    /**
     * Creates a map based on the provided options.
     *
     * @return options mapping.
     */
    public abstract Map<String, Object> build();
}
