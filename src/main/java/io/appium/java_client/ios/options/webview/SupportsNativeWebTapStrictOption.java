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

package io.appium.java_client.ios.options.webview;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

import static io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers.toSafeBoolean;

/**
 * Provides getters and setters for the {@code nativeWebTapStrict} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsNativeWebTapStrictOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code nativeWebTapStrict} capability.
     */
    String NATIVE_WEB_TAP_STRICT_OPTION = "nativeWebTapStrict";

    /**
     * Skip the additional logic that tries to match web view elements to native ones.
     *
     * @return self instance for chaining.
     */
    default T nativeWebTapStrict() {
        return amend(NATIVE_WEB_TAP_STRICT_OPTION, true);
    }

    /**
     * Whether to skip the additional logic that tries to match web view elements
     * to native ones. That logic may fail and slow down each tap. Only applicable
     * if nativeWebTap is enabled. false by default.
     *
     * @param value Whether to skip matching web view elements to native ones.
     * @return self instance for chaining.
     */
    default T setNativeWebTapStrict(boolean value) {
        return amend(NATIVE_WEB_TAP_STRICT_OPTION, value);
    }

    /**
     * Get whether matching web view elements to native ones is skipped.
     *
     * @return True or false.
     */
    default Optional<Boolean> doesNativeWebTapStrict() {
        return Optional.ofNullable(toSafeBoolean(getCapability(NATIVE_WEB_TAP_STRICT_OPTION)));
    }
}
