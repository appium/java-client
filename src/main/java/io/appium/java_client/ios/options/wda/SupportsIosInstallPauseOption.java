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

package io.appium.java_client.ios.options.wda;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.time.Duration;
import java.util.Optional;

/**
 * Provides getters and setters for the {@code iosInstallPause} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsIosInstallPauseOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code iosInstallPause} capability.
     */
    String IOS_INSTALL_PAUSE_OPTION = "iosInstallPause";

    /**
     * Time to pause between installing the application and starting WebDriverAgent on the
     * device, useful for larger applications. Defaults to 0 ms.
     *
     * @param pause Pause duration.
     * @return self instance for chaining.
     */
    default T setIosInstallPause(Duration pause) {
        return amend(IOS_INSTALL_PAUSE_OPTION, pause.toMillis());
    }

    /**
     * Get the pause duration between application installation and starting WebDriverAgent.
     *
     * @return Pause duration.
     */
    default Optional<Duration> getIosInstallPause() {
        return Optional.ofNullable(
                CapabilityHelpers.toDuration(getCapability(IOS_INSTALL_PAUSE_OPTION))
        );
    }
}
