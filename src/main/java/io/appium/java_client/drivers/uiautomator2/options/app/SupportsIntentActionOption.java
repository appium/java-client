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

package io.appium.java_client.drivers.uiautomator2.options.app;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Provides getters and setters for the {@code intentAction} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsIntentActionOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code intentAction} capability.
     */
    String INTENT_ACTION_OPTION = "intentAction";

    /**
     * Set an optional intent action to be applied when
     * starting the given appActivity by Activity Manager.
     * {@code android.intent.action.MAIN} by default.
     *
     * @param intentAction Intent action class name.
     * @return self instance for chaining.
     */
    default T setIntentAction(String intentAction) {
        return amend(INTENT_ACTION_OPTION, intentAction);
    }

    /**
     * Get intent action to be applied when
     * starting the given appActivity by Activity Manager.
     *
     * @return Intent action class name.
     */
    default Optional<String> getIntentAction() {
        return Optional.ofNullable((String) getCapability(INTENT_ACTION_OPTION));
    }
}
