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

package io.appium.java_client.drivers.wincore.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code postrun} capability: the script executed after the session is finished.
  *
  * @param <T> the concrete options type, returned for chaining
  * @param <S> the concrete options type, returned for chaining
 */
public interface SupportsPostrunOption<T extends BaseOptions<T>, S extends SystemScript<?>>
        extends Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code postrun} capability.
     */
    String POSTRUN_OPTION = "postrun";

    /**
     * Sets the script to execute after the session.
     *
     * @param script The script data.
     * @return self instance for chaining.
     */
    T setPostrun(S script);

    /**
     * Get the script to execute after the session.
     *
     * @return The script data.
     */
    Optional<S> getPostrun();
}
