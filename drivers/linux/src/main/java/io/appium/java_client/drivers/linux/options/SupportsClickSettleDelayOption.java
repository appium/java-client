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

package io.appium.java_client.drivers.linux.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.time.Duration;
import java.util.Optional;

/**
 * Support for the {@code clickSettleDelay} capability: the pause after a click.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsClickSettleDelayOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code clickSettleDelay} capability.
     */
    String CLICK_SETTLE_DELAY_OPTION = "clickSettleDelay";

    /**
     * How long to wait after a click, as the UI can lag behind. Prefer explicit waits. Zero by default.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setClickSettleDelay(Duration value) {
        return amend(CLICK_SETTLE_DELAY_OPTION, value.toMillis());
    }

    /**
     * Gets the {@code clickSettleDelay} capability.
     *
     * @return The capability value.
     */
    default Optional<Duration> getClickSettleDelay() {
        return new CapabilityReader(this).getDuration(CLICK_SETTLE_DELAY_OPTION);
    }
}
