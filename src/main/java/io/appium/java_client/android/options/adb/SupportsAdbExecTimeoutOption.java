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

package io.appium.java_client.android.options.adb;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.time.Duration;
import java.util.Optional;

import static io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers.toDuration;

/**
 * Provides getters and setters for the {@code adbExecTimeout} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsAdbExecTimeoutOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code adbExecTimeout} capability.
     */
    String ADB_EXEC_TIMEOUT_OPTION = "adbExecTimeout";

    /**
     * Maximum time to wait until single ADB command is executed.
     * 20000 ms by default.
     *
     * @param timeout ADB commands timeout.
     * @return self instance for chaining.
     */
    default T setAdbExecTimeout(Duration timeout) {
        return amend(ADB_EXEC_TIMEOUT_OPTION, timeout.toMillis());
    }

    /**
     * Get maximum time to wait until single ADB command is executed.
     *
     * @return Timeout value.
     */
    default Optional<Duration> getAdbExecTimeout() {
        return Optional.ofNullable(toDuration(getCapability(ADB_EXEC_TIMEOUT_OPTION)));
    }
}
