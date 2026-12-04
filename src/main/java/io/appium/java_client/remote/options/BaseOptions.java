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

import io.appium.java_client.remote.CapabilityType;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.internal.Require;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Collections.unmodifiableMap;

/**
 * This class represents capabilities that are available in the base driver,
 * e.g. are acceptable by any Appium driver
 *
 * @param <T> The child class for a proper chaining.
 */
@SuppressWarnings({"unused", "UnusedReturnValue"})
public class BaseOptions<T extends BaseOptions<T>> extends MutableCapabilities implements
        CanSetCapability<T>,
        SupportsAutomationNameOption<T>,
        SupportsEventTimingsOption<T>,
        SupportsPrintPageSourceOnFindFailureOption<T>,
        SupportsNoResetOption<T>,
        SupportsFullResetOption<T>,
        SupportsNewCommandTimeoutOption<T>,
        SupportsBrowserNameOption<T>,
        SupportsPlatformVersionOption<T>,
        SupportsWebSocketUrlOption<T> {

    /**
     * Creates new instance with no preset capabilities.
     */
    public BaseOptions() {
    }

    /**
     * Creates new instance with provided capabilities.
     *
     * @param source Capabilities map to merge into new instance
     */
    public BaseOptions(Map<String, ?> source) {
        super(source);
    }

    /**
     * Creates new instance with provided capabilities.
     *
     * @param source is Capabilities instance to merge into new instance
     */
    public BaseOptions(Capabilities source) {
        super(source);
    }

    /**
     * Set the kind of mobile device or emulator to use.
     *
     * @param platform the kind of mobile device or emulator to use.
     * @return self instance for chaining.
     * @see CapabilityType#PLATFORM_NAME
     */
    public T setPlatformName(String platform) {
        return amend(CapabilityType.PLATFORM_NAME, platform);
    }

    @Override
    @Nullable
    public Platform getPlatformName() {
        return Optional.ofNullable(getCapability(CapabilityType.PLATFORM_NAME))
                .map(cap -> {
                    if (cap instanceof Platform) {
                        return (Platform) cap;
                    }

                    try {
                        return Platform.fromString(String.valueOf(cap));
                    } catch (WebDriverException e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    @Override
    public Map<String, Object> asMap() {
        return unmodifiableMap(super.asMap().entrySet().stream()
                .collect(Collectors.toMap(entry -> toW3cName(entry.getKey()), Map.Entry::getValue)
                ));
    }

    @Override
    public T merge(Capabilities extraCapabilities) {
        T result = this.clone();
        extraCapabilities.asMap().forEach((key, value) -> {
            if (value != null) {
                result.setCapability(key, value);
            }
        });
        return result;
    }

    /**
     * Makes a deep clone of the current Options instance.
     *
     * @return A deep instance clone.
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    public T clone() {
        try {
            Constructor<?> constructor = getClass().getConstructor(Capabilities.class);
            //noinspection unchecked
            return (T) constructor.newInstance(this);
        } catch (InvocationTargetException | NoSuchMethodException
                | InstantiationException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void setCapability(String key, @Nullable Object value) {
        Require.nonNull("Capability name", key);
        super.setCapability(toW3cName(key), value);
    }

    @Override
    @Nullable
    public Object getCapability(String capabilityName) {
        Object value = super.getCapability(capabilityName);
        return value == null
            ? super.getCapability(CapabilityHelpers.APPIUM_PREFIX + capabilityName)
            : value;
    }

    /**
     * Adds the 'appium:' prefix to the given capability name if necessary.
     *
     * @param capName the original capability name.
     * @return The preformatted W3C-compatible capability name.
     */
    public static String toW3cName(String capName) {
        return W3CCapabilityKeys.INSTANCE.test(capName) ? capName : CapabilityHelpers.APPIUM_PREFIX + capName;
    }

    /**
     * Helpers for reading and converting capability values, also used by the driver option mixins.
     */
    public static final class CapabilityHelpers {
        /** The vendor prefix of Appium-specific capability names. */
        public static final String APPIUM_PREFIX = "appium:";

        private CapabilityHelpers() {
        }

        /**
         * Helper that is used for capability values retrieval.
         * Supports both prefixed W3C and "classic" capability names.
         *
         * @param <T>          The corresponding capability type.
         * @param caps         driver caps object
         * @param name         capability name
         * @param expectedType the expected capability type
         * @return The retrieved capability value or null if the cap either not present has an unexpected type
         */
        @Nullable
        public static <T> T getCapability(Capabilities caps, String name, Class<T> expectedType) {
            List<String> possibleNames = new ArrayList<>();
            possibleNames.add(name);
            if (!name.startsWith(APPIUM_PREFIX)) {
                possibleNames.add(APPIUM_PREFIX + name);
            }
            for (String capName : possibleNames) {
                if (caps.getCapability(capName) == null) {
                    continue;
                }

                if (expectedType == String.class) {
                    return expectedType.cast(String.valueOf(caps.getCapability(capName)));
                }
                if (expectedType.isAssignableFrom(caps.getCapability(capName).getClass())) {
                    return expectedType.cast(caps.getCapability(capName));
                }
            }
            return null;
        }

        /**
         * Converts generic capability value to boolean without
         * throwing exceptions.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         */
        @Nullable
        public static Boolean toSafeBoolean(Object value) {
            return value == null ? null : Boolean.parseBoolean(String.valueOf(value));
        }

        /**
         * Converts generic capability value to integer.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         * @throws NumberFormatException If the given value cannot be parsed to a valid integer.
         */
        @Nullable
        public static Integer toInteger(Object value) {
            if (value == null) {
                return null;
            } else if (value instanceof Number) {
                return ((Number) value).intValue();
            } else {
                return Integer.parseInt(String.valueOf(value));
            }
        }

        /**
         * Converts generic capability value to long.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         * @throws NumberFormatException If the given value cannot be parsed to a valid long.
         */
        @Nullable
        public static Long toLong(Object value) {
            if (value == null) {
                return null;
            } else if (value instanceof Number) {
                return ((Number) value).longValue();
            } else {
                return Long.parseLong(String.valueOf(value));
            }
        }

        /**
         * Converts generic capability value to double.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         * @throws NumberFormatException If the given value cannot be parsed to a valid long.
         */
        @Nullable
        public static Double toDouble(Object value) {
            if (value == null) {
                return null;
            } else if (value instanceof Number) {
                return ((Number) value).doubleValue();
            } else {
                return Double.parseDouble(String.valueOf(value));
            }
        }

        /**
         * Converts generic capability value to duration. The value is assumed to be
         * measured in milliseconds.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         * @throws NumberFormatException If the given value cannot be parsed to a valid number.
         */
        @Nullable
        public static Duration toDuration(Object value) {
            return toDuration(value, Duration::ofMillis);
        }

        /**
         * Converts generic capability value to duration.
         *
         * @param value     The capability value.
         * @param converter Converts the numeric value to a Duration instance.
         * @return null is the passed value is null otherwise the converted value.
         * @throws NumberFormatException If the given value cannot be parsed to a valid number.
         */
        @Nullable
        public static Duration toDuration(Object value,
                                          Function<Long, Duration> converter) {
            Long v = toLong(value);
            return v == null ? null : converter.apply(v);
        }

        /**
         * Converts generic capability value to a url.
         *
         * @param value The capability value.
         * @return null is the passed value is null otherwise the converted value.
         * @throws IllegalArgumentException If the given value cannot be parsed to a valid url.
         */
        @Nullable
        public static URL toUrl(Object value) {
            if (value == null) {
                return null;
            }
            try {
                return (value instanceof URL)
                        ? (URL) value :
                        new URL(String.valueOf(value));
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException(e);
            }
        }
    }
}
