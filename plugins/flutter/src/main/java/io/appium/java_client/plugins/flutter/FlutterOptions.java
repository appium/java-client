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

package io.appium.java_client.plugins.flutter;

import org.openqa.selenium.MutableCapabilities;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The {@code appium:flutter} capability of the Appium Flutter plugin. It turns the plugin on for a normal
 * UiAutomator2 or XCUITest session. Without it the plugin does nothing.
 *
 * <pre>
 * var options = new UiAutomator2Options().setApp("/path/to/app-debug.apk");
 * FlutterOptions.builder().vmServicePort(8283).build().applyTo(options);
 * </pre>
 *
 * <p>Only the options that are set are sent; the server defaults apply to the others. The builder checks
 * the values as the plugin does, so a mistake fails before the session request.
 */
public final class FlutterOptions {
    /** The name of the capability. */
    public static final String CAPABILITY = "appium:flutter";

    private static final List<String> VM_SERVICE_SCHEMES = List.of("ws", "wss", "http", "https");

    private final Map<String, Object> values;

    private FlutterOptions(Map<String, Object> values) {
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    /**
     * Returns the options that only turn the plugin on, with the defaults of the plugin for everything else.
     *
     * @return the options whose capability value is {@code true}
     */
    public static FlutterOptions enabled() {
        return new FlutterOptions(Map.of());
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
     * Returns the value of the {@code appium:flutter} capability.
     *
     * @return {@code true} if no option is set, otherwise the map of the options
     */
    public Object toCapabilityValue() {
        return values.isEmpty() ? Boolean.TRUE : values;
    }

    /**
     * Sets the {@code appium:flutter} capability.
     *
     * @param capabilities the capabilities or the options of the platform driver to change
     * @param <T> the type of the capabilities
     * @return the given object
     */
    public <T extends MutableCapabilities> T applyTo(T capabilities) {
        requireNonNull(capabilities, "Capabilities").setCapability(CAPABILITY, toCapabilityValue());
        return capabilities;
    }

    /**
     * The builder of {@link FlutterOptions}.
     */
    public static final class Builder {
        private final Map<String, Object> values = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * Pins the Dart VM service port of the app at launch. The default is a free port per session.
         * Cannot be combined with {@link #vmServiceUrl(String)}.
         *
         * @param port from 1 to 65535
         * @return this builder
         */
        public Builder vmServicePort(int port) {
            values.put("vmServicePort", checkPort(port, "vmServicePort"));
            return this;
        }

        /**
         * Attaches to a running VM service instead of pinning a port; the app is not touched.
         * Cannot be combined with {@link #vmServicePort(int)}.
         *
         * @param url a {@code ws:}, {@code wss:}, {@code http:} or {@code https:} URL
         * @return this builder
         */
        public Builder vmServiceUrl(String url) {
            requireNonNull(url, "The VM service URL");
            String scheme;
            try {
                scheme = new URI(url).getScheme();
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("The VM service URL is not valid: " + url, e);
            }
            if (scheme == null || !VM_SERVICE_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "The VM service URL must start with one of " + VM_SERVICE_SCHEMES + ": " + url);
            }
            values.put("vmServiceUrl", url);
            return this;
        }

        /**
         * Sets the one deadline for the discovery, the connection and the choice of the isolate.
         *
         * @param timeout at least one millisecond, the default is 60 seconds
         * @return this builder
         */
        public Builder connectTimeout(Duration timeout) {
            long millis = requireNonNull(timeout, "The timeout").toMillis();
            if (millis < 1) {
                throw new IllegalArgumentException("The connect timeout must be at least one millisecond");
            }
            values.put("connectTimeout", millis);
            return this;
        }

        /**
         * Sets the isolate to use. By default it is the one that has the Flutter driver extension.
         *
         * @param isolateId the isolate id
         * @return this builder
         */
        public Builder isolateId(String isolateId) {
            values.put("isolateId", nonEmpty(isolateId, "The isolate id"));
            return this;
        }

        /**
         * Sets the package or bundle id of the app. By default it is the one of the host driver.
         *
         * @param appId the package or bundle id
         * @return this builder
         */
        public Builder appId(String appId) {
            values.put("appId", nonEmpty(appId, "The app id"));
            return this;
        }

        /**
         * Sets the context the session starts in. With {@link FlutterContext#NATIVE_APP} the plugin connects when
         * the {@link FlutterContext#FLUTTER} context is entered for the first time.
         *
         * @param context the initial context, {@link FlutterContext#FLUTTER} by default
         * @return this builder
         */
        public Builder initialContext(FlutterContext context) {
            values.put("initialContext", requireNonNull(context, "The context").getName());
            return this;
        }

        /**
         * Sets the port of the adb server. Android only; the default is the one of the host driver.
         *
         * @param port from 1 to 65535
         * @return this builder
         */
        public Builder adbPort(int port) {
            values.put("adbPort", checkPort(port, "adbPort"));
            return this;
        }

        /**
         * Sets the host of the adb server. Android only; the default is the one of the host driver.
         * With a host other than localhost set {@link #vmServiceUrl(String)} too.
         *
         * @param host the host name or address
         * @return this builder
         */
        public Builder remoteAdbHost(String host) {
            values.put("remoteAdbHost", nonEmpty(host, "The adb host"));
            return this;
        }

        /**
         * Builds the options.
         *
         * @return the options
         * @throws IllegalStateException if both the VM service port and URL are set
         */
        public FlutterOptions build() {
            if (values.containsKey("vmServicePort") && values.containsKey("vmServiceUrl")) {
                throw new IllegalStateException("vmServiceUrl and vmServicePort cannot be combined");
            }
            return new FlutterOptions(values);
        }

        private static int checkPort(int port, String name) {
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(name + " must be between 1 and 65535");
            }
            return port;
        }

        private static String nonEmpty(String value, String what) {
            if (requireNonNull(value, what).isEmpty()) {
                throw new IllegalArgumentException(what + " must not be empty");
            }
            return value;
        }
    }
}
