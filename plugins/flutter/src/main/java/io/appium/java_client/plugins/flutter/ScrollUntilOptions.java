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

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The options of {@link ExecutesFlutterScripts#scrollUntilVisible(FlutterFinder, ScrollUntilOptions)} and
 * {@link ExecutesFlutterScripts#scrollUntilTapable(FlutterFinder, ScrollUntilOptions)}: the item to look for and
 * the gesture that scrolls towards it. One of the two scroll distances must be nonzero.
 *
 * <pre>
 * var options = ScrollUntilOptions.builder(FlutterFinder.byText("Item 15"))
 *         .dyScroll(-200)
 *         .waitTimeout(Duration.ofSeconds(20))
 *         .build();
 * </pre>
 */
public final class ScrollUntilOptions {
    private final Map<String, Object> values;

    private ScrollUntilOptions(Map<String, Object> values) {
        this.values = Collections.unmodifiableMap(values);
    }

    /**
     * Creates a builder.
     *
     * @param item the finder of the widget to scroll to
     * @return a new builder
     */
    public static Builder builder(FlutterFinder item) {
        return new Builder(requireNonNull(item, "Item"));
    }

    /**
     * Returns the options as the plugin takes them.
     *
     * @return the unmodifiable map
     */
    public Map<String, Object> toMap() {
        return values;
    }

    /**
     * The builder of {@link ScrollUntilOptions}.
     */
    public static final class Builder {
        private final FlutterFinder item;
        private final Map<String, Object> values = new LinkedHashMap<>();

        private Builder(FlutterFinder item) {
            this.item = item;
        }

        /**
         * Sets where the item ends up in the scrollable, once found.
         *
         * @param alignment the alignment, 0 (the default) puts the item at the start
         * @return this builder
         */
        public Builder alignment(double alignment) {
            values.put("alignment", finite(alignment, "The alignment"));
            return this;
        }

        /**
         * Sets the horizontal distance of one scroll gesture.
         *
         * @param dx the distance in logical pixels
         * @return this builder
         */
        public Builder dxScroll(double dx) {
            values.put("dxScroll", finite(dx, "dxScroll"));
            return this;
        }

        /**
         * Sets the vertical distance of one scroll gesture.
         *
         * @param dy the distance in logical pixels, negative scrolls down
         * @return this builder
         */
        public Builder dyScroll(double dy) {
            values.put("dyScroll", finite(dy, "dyScroll"));
            return this;
        }

        /**
         * Sets the duration of one scroll gesture.
         *
         * @param duration the duration, the default is 100 ms
         * @return this builder
         */
        public Builder duration(Duration duration) {
            if (requireNonNull(duration, "Duration").isNegative()) {
                throw new IllegalArgumentException("The duration must not be negative");
            }
            values.put("durationMilliseconds", duration.toMillis());
            return this;
        }

        /**
         * Sets how often the pointer position is updated during a gesture.
         *
         * @param frequency in Hz, above 0, the default is 60
         * @return this builder
         */
        public Builder frequency(int frequency) {
            if (frequency <= 0) {
                throw new IllegalArgumentException("The frequency must be above 0");
            }
            values.put("frequency", frequency);
            return this;
        }

        /**
         * Sets how long to look for the item before the command fails with a timeout.
         *
         * @param timeout the time to wait, the default is 60 seconds
         * @return this builder
         */
        public Builder waitTimeout(Duration timeout) {
            if (requireNonNull(timeout, "Timeout").isNegative()) {
                throw new IllegalArgumentException("The timeout must not be negative");
            }
            values.put("waitTimeoutMilliseconds", timeout.toMillis());
            return this;
        }

        /**
         * Builds the options.
         *
         * @return the options
         * @throws IllegalStateException if both distances are zero or not set
         */
        public ScrollUntilOptions build() {
            if (isZero("dxScroll") && isZero("dyScroll")) {
                throw new IllegalStateException("One of dxScroll and dyScroll must be nonzero");
            }
            Map<String, Object> all = new LinkedHashMap<>();
            all.put("item", item.getId());
            all.putAll(values);
            return new ScrollUntilOptions(all);
        }

        private boolean isZero(String key) {
            Object value = values.get(key);
            return value == null || ((Number) value).doubleValue() == 0;
        }

        private static double finite(double value, String what) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(what + " must be a finite number");
            }
            return value;
        }
    }
}
