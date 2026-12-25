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

package io.appium.java_client.plugins.detoxxcuitest;

import org.openqa.selenium.MutableCapabilities;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The {@code appium:detox} capability. It adds the {@link DetoxContext#DETOX} context to an XCUITest session on a
 * simulator. Without it the plugin does nothing.
 *
 * <pre>
 * var options = new XCUITestOptions().setUdid(udid).setApp("/path/to/MyApp.app");
 * DetoxOptions.builder().connectTimeout(Duration.ofMinutes(1)).build().applyTo(options);
 * </pre>
 *
 * <p>Only the options that are set are sent; the server defaults apply to the others.</p>
 */
public final class DetoxOptions {
    /** The name of the capability. */
    public static final String CAPABILITY = "appium:detox";

    private final Map<String, Object> values;

    private DetoxOptions(Map<String, Object> values) {
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    /**
     * Returns the options that only turn Detox on, with the defaults of the plugin for everything else.
     *
     * @return the options whose capability value is {@code true}
     */
    public static DetoxOptions enabled() {
        return new DetoxOptions(Map.of());
    }

    /**
     * Creates a builder.
     *
     * @return a new builder without any option
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the value of the {@code appium:detox} capability.
     *
     * @return {@code true} if no option is set, otherwise the map of the options
     */
    public Object toCapabilityValue() {
        return values.isEmpty() ? Boolean.TRUE : values;
    }

    /**
     * Sets the {@code appium:detox} capability.
     *
     * @param capabilities the capabilities or the options of the XCUITest driver to change
     * @param <T> the type of the capabilities
     * @return the given object
     */
    public <T extends MutableCapabilities> T applyTo(T capabilities) {
        requireNonNull(capabilities, "Capabilities").setCapability(CAPABILITY, toCapabilityValue());
        return capabilities;
    }

    /**
     * The builder of {@link DetoxOptions}.
     */
    public static final class Builder {
        private final Map<String, Object> values = new LinkedHashMap<>();
        private final Map<String, Object> syncSettings = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * How long to wait for the app to connect when switching to {@link DetoxContext#DETOX}.
         *
         * @param timeout at least one millisecond, the default is 30 seconds
         * @return this builder
         */
        public Builder connectTimeout(Duration timeout) {
            long millis = DetoxArgs.millis(timeout, "The connect timeout");
            if (millis < 1) {
                throw new IllegalArgumentException("The connect timeout must be at least one millisecond");
            }
            values.put("connectTimeout", millis);
            return this;
        }

        /**
         * The port of the local server that the app connects to.
         *
         * @param port from 0 to 65535; 0, the default, picks a free one
         * @return this builder
         */
        public Builder port(int port) {
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("The port must be between 0 and 65535: " + port);
            }
            values.put("port", port);
            return this;
        }

        /**
         * The longest timer of the app that Detox waits for.
         *
         * @param wait not negative
         * @return this builder
         */
        public Builder maxTimerWait(Duration wait) {
            syncSettings.put("maxTimerWait", DetoxArgs.millis(wait, "The timer wait"));
            return this;
        }

        /**
         * The URLs whose network requests Detox does not wait for.
         *
         * @param patterns regular expressions of the URLs
         * @return this builder
         */
        public Builder blacklistUrls(List<String> patterns) {
            syncSettings.put("blacklistURLs", List.copyOf(patterns));
            return this;
        }

        /**
         * Turns the synchronization of Detox with the app off or on.
         *
         * @param disabled whether commands run without waiting for the app to be idle
         * @return this builder
         */
        public Builder synchronizationDisabled(boolean disabled) {
            syncSettings.put("disabled", disabled);
            return this;
        }

        /**
         * Builds the options.
         *
         * @return the options
         */
        public DetoxOptions build() {
            var result = new LinkedHashMap<>(values);
            if (!syncSettings.isEmpty()) {
                result.put("syncSettings", Collections.unmodifiableMap(new LinkedHashMap<>(syncSettings)));
            }
            return new DetoxOptions(result);
        }
    }
}
