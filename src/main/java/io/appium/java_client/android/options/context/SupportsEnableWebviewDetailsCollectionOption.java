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

package io.appium.java_client.android.options.context;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

import static io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers.toSafeBoolean;

/**
 * Provides getters and setters for the {@code enableWebviewDetailsCollection} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsEnableWebviewDetailsCollectionOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code enableWebviewDetailsCollection} capability.
     */
    String ENABLE_WEBVIEW_DETAILS_COLLECTION_OPTION = "enableWebviewDetailsCollection";

    /**
     * Disables retrieving extended webview metadata via DevTools.
     * Extended webview details collection is {@code true} by default in the driver.
     *
     * @return self instance for chaining.
     */
    default T disableWebviewDetailsCollection() {
        return amend(ENABLE_WEBVIEW_DETAILS_COLLECTION_OPTION, false);
    }

    /**
     * Whether to retrieve extended webview information via DevTools to improve
     * detection of the matching ChromeDriver version. {@code true} by default.
     *
     * @param value False to disable extended webview details collection, true to enable it.
     * @return self instance for chaining.
     */
    default T setEnableWebviewDetailsCollection(boolean value) {
        return amend(ENABLE_WEBVIEW_DETAILS_COLLECTION_OPTION, value);
    }

    /**
     * Get whether extended webview details collection is enabled.
     *
     * @return True or false.
     */
    default Optional<Boolean> doesEnableWebviewDetailsCollection() {
        return Optional.ofNullable(
                toSafeBoolean(getCapability(ENABLE_WEBVIEW_DETAILS_COLLECTION_OPTION))
        );
    }
}
