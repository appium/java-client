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

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Reads typed capability values from a {@link Capabilities} instance. Both the plain and the
 * {@code appium:}-prefixed capability names are looked up, the plain one first. Plain maps
 * (option data objects) are read by the exact names.
 */
@ExtensionApi
public final class CapabilityReader {
    private final Function<String, Object> source;
    private final boolean prefixFallback;

    /**
     * Creates a reader for the given capabilities.
     *
     * @param capabilities the capabilities to read from.
     */
    public CapabilityReader(Capabilities capabilities) {
        this.source = Objects.requireNonNull(capabilities)::getCapability;
        this.prefixFallback = true;
    }

    /**
     * Creates a reader for the given values, e.g. the content of an option data object.
     * The names are looked up as they are, without the {@code appium:} fallback.
     *
     * @param values the values by their names.
     */
    public CapabilityReader(Map<String, ?> values) {
        this.source = Objects.requireNonNull(values)::get;
        this.prefixFallback = false;
    }

    /**
     * Retrieves a capability value of the given type. A String is requested by converting the value
     * to its string representation, any other type must match the actual value type.
     *
     * @param name         capability name.
     * @param expectedType the expected value type.
     * @param <T>          the value type.
     * @return the value, or empty if the capability is not present or has an unexpected type.
     */
    public <T> Optional<T> get(String name, Class<T> expectedType) {
        for (String capName : names(name)) {
            Object value = source.apply(capName);
            if (value == null) {
                continue;
            }
            if (expectedType == String.class) {
                return Optional.of(expectedType.cast(String.valueOf(value)));
            }
            if (expectedType.isInstance(value)) {
                return Optional.of(expectedType.cast(value));
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves a boolean capability. Any value that is not "true" (ignoring case) is false.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     */
    public Optional<Boolean> getBoolean(String name) {
        return raw(name).map(x -> Boolean.parseBoolean(String.valueOf(x)));
    }

    /**
     * Retrieves an integer capability.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     * @throws NumberFormatException if the value cannot be parsed to a number.
     */
    public Optional<Integer> getInteger(String name) {
        return raw(name).map(x -> x instanceof Number ? ((Number) x).intValue() : Integer.parseInt(String.valueOf(x)));
    }

    /**
     * Retrieves a long capability.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     * @throws NumberFormatException if the value cannot be parsed to a number.
     */
    public Optional<Long> getLong(String name) {
        return raw(name).map(x -> x instanceof Number ? ((Number) x).longValue() : Long.parseLong(String.valueOf(x)));
    }

    /**
     * Retrieves a double capability.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     * @throws NumberFormatException if the value cannot be parsed to a number.
     */
    public Optional<Double> getDouble(String name) {
        return raw(name).map(
                x -> x instanceof Number ? ((Number) x).doubleValue() : Double.parseDouble(String.valueOf(x)));
    }

    /**
     * Retrieves a capability that holds a duration in milliseconds.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     * @throws NumberFormatException if the value cannot be parsed to a number.
     */
    public Optional<Duration> getDuration(String name) {
        return getDuration(name, Duration::ofMillis);
    }

    /**
     * Retrieves a capability that holds a duration.
     *
     * @param name      capability name.
     * @param converter converts the numeric value to a Duration instance.
     * @return the value, or empty if the capability is not present.
     * @throws NumberFormatException if the value cannot be parsed to a number.
     */
    public Optional<Duration> getDuration(String name, Function<Long, Duration> converter) {
        return getLong(name).map(converter);
    }

    /**
     * Retrieves a capability that holds a URL.
     *
     * @param name capability name.
     * @return the value, or empty if the capability is not present.
     * @throws IllegalArgumentException if the value cannot be parsed to a valid URL.
     */
    public Optional<URL> getUrl(String name) {
        return raw(name).map(x -> {
            if (x instanceof URL) {
                return (URL) x;
            }
            try {
                return new URL(String.valueOf(x));
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException(e);
            }
        });
    }

    private Optional<Object> raw(String name) {
        for (String capName : names(name)) {
            Object value = source.apply(capName);
            if (value != null) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }

    private String[] names(String name) {
        return !prefixFallback || name.startsWith(BaseOptions.APPIUM_PREFIX)
                ? new String[]{name} : new String[]{name, BaseOptions.APPIUM_PREFIX + name};
    }
}
