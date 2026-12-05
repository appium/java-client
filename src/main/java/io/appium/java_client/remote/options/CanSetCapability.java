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

package io.appium.java_client.remote.options;

import io.appium.java_client.annotations.ExtensionApi;

/**
 * Marks types that allow setting capabilities and provides a chainable way to do so.
 *
 * @param <T> The concrete options type, used for chaining.
 */
@ExtensionApi
public interface CanSetCapability<T extends BaseOptions<T>> {
    /**
     * Sets a capability.
     *
     * @param key Capability name.
     * @param value Capability value.
     */
    void setCapability(String key, Object value);

    /**
     * Set a custom option.
     *
     * @param optionName Option name.
     * @param value Option value.
     * @return self instance for chaining.
     */
    default T amend(String optionName, Object value) {
        setCapability(optionName, value);
        //noinspection unchecked
        return (T) this;
    }
}
