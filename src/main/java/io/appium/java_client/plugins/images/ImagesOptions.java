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

package io.appium.java_client.plugins.images;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The settings of the Appium images plugin that tune the image element lookup. Only the settings that are set
 * on the builder are sent, the server defaults apply to the others.
 *
 * <pre>
 * ImagesOptions options = ImagesOptions.builder().matchThreshold(0.8).fixScreenshotDims(false).build();
 * var images = new ImagesPlugin&lt;&gt;(driver, options);
 * </pre>
 */
public final class ImagesOptions {
    /** The way an image element is tapped. */
    public enum TapStrategy {
        /** W3C actions, the server default. */
        W3C_ACTIONS("w3cActions"),
        /** The legacy touch actions. */
        TOUCH_ACTIONS("touchActions");

        private final String value;

        TapStrategy(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    private final Map<ImagesSetting, Object> settings;

    private ImagesOptions(Map<ImagesSetting, Object> settings) {
        this.settings = Collections.unmodifiableMap(new EnumMap<>(settings));
    }

    /**
     * Creates a builder.
     *
     * @return a new builder without any setting
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the settings that were set.
     *
     * @return the unmodifiable map of the settings and their values
     */
    public Map<ImagesSetting, Object> toSettings() {
        return settings;
    }

    /**
     * The builder of {@link ImagesOptions}.
     */
    public static final class Builder {
        private final Map<ImagesSetting, Object> settings = new EnumMap<>(ImagesSetting.class);

        private Builder() {
        }

        /**
         * Sets the minimum similarity score of an image match.
         *
         * @param threshold a value between 0 and 1, the server default is 0.4
         * @return this builder
         */
        public Builder matchThreshold(double threshold) {
            if (!(threshold >= 0 && threshold <= 1)) {
                throw new IllegalArgumentException("The threshold must be between 0 and 1");
            }
            settings.put(ImagesSetting.IMAGE_MATCH_THRESHOLD, threshold);
            return this;
        }

        /**
         * Sets the OpenCV template matching method.
         *
         * @param method the method name, e.g. TM_CCOEFF_NORMED (the server default)
         * @return this builder
         */
        public Builder matchMethod(String method) {
            if (method == null || method.isEmpty()) {
                throw new IllegalArgumentException("The match method must not be empty");
            }
            settings.put(ImagesSetting.IMAGE_MATCH_METHOD, method);
            return this;
        }

        /**
         * Sets whether to fix the dimensions of the screenshot used for the image lookup.
         *
         * @param enabled the server default is true
         * @return this builder
         */
        public Builder fixScreenshotDims(boolean enabled) {
            settings.put(ImagesSetting.FIX_IMAGE_FIND_SCREENSHOT_DIMENSIONS, enabled);
            return this;
        }

        /**
         * Sets whether to fix the size of the image template used for the image lookup.
         *
         * @param enabled the server default is false
         * @return this builder
         */
        public Builder fixTemplateSize(boolean enabled) {
            settings.put(ImagesSetting.FIX_IMAGE_TEMPLATE_SIZE, enabled);
            return this;
        }

        /**
         * Sets whether to fix the scale of the image template.
         *
         * @param enabled the server default is false
         * @return this builder
         */
        public Builder fixTemplateScale(boolean enabled) {
            settings.put(ImagesSetting.FIX_IMAGE_TEMPLATE_SCALE, enabled);
            return this;
        }

        /**
         * Sets the default scale of the image template.
         *
         * @param scale a positive value, the server default is 1.0
         * @return this builder
         */
        public Builder defaultTemplateScale(double scale) {
            if (!Double.isFinite(scale) || scale <= 0) {
                throw new IllegalArgumentException("The scale must be a finite positive number");
            }
            settings.put(ImagesSetting.DEFAULT_IMAGE_TEMPLATE_SCALE, scale);
            return this;
        }

        /**
         * Sets whether to check the image elements for staleness.
         *
         * @param enabled the server default is true
         * @return this builder
         */
        public Builder checkElementStaleness(boolean enabled) {
            settings.put(ImagesSetting.CHECK_IMAGE_ELEMENT_STALENESS, enabled);
            return this;
        }

        /**
         * Sets whether to update the position of the image elements automatically.
         *
         * @param enabled the server default is false
         * @return this builder
         */
        public Builder autoUpdateElementPosition(boolean enabled) {
            settings.put(ImagesSetting.UPDATE_IMAGE_ELEMENT_POSITION, enabled);
            return this;
        }

        /**
         * Sets the strategy used to tap the image elements.
         *
         * @param strategy the server default is {@link TapStrategy#W3C_ACTIONS}
         * @return this builder
         */
        public Builder elementTapStrategy(TapStrategy strategy) {
            settings.put(ImagesSetting.IMAGE_ELEMENT_TAP_STRATEGY, requireNonNull(strategy).toString());
            return this;
        }

        /**
         * Sets whether to return the matched image in the image lookup result.
         *
         * @param enabled the server default is false
         * @return this builder
         */
        public Builder matchedImageResult(boolean enabled) {
            settings.put(ImagesSetting.GET_MATCHED_IMAGE_RESULT, enabled);
            return this;
        }

        /**
         * Builds the options.
         *
         * @return the options with the settings that were set
         */
        public ImagesOptions build() {
            return new ImagesOptions(settings);
        }
    }
}
