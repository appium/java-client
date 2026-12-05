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
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code automationName} capability: the automation backend (driver) name.
  *
  * @param <T> the concrete options type, returned for chaining
 */
@ExtensionApi
public interface SupportsAutomationNameOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code automationName} capability.
     */
    String AUTOMATION_NAME_OPTION = "automationName";

    /**
     * Set the automation driver to use.
     *
     * @param automationName One of supported automation names.
     * @return self instance for chaining.
     */
    default T setAutomationName(String automationName) {
        return amend(AUTOMATION_NAME_OPTION, automationName);
    }

    /**
     * Get the automation driver to use.
     *
     * @return String representing the name of the automation engine
     */
    default Optional<String> getAutomationName() {
        return Optional.ofNullable((String) getCapability(AUTOMATION_NAME_OPTION));
    }
}
