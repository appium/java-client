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

import io.appium.java_client.settings.Setting;

/**
 * The settings of the Appium images plugin, which tune the image element lookup.
 * <br>
 * <a href="https://appium.io/docs/en/advanced-concepts/settings/">
 *   https://appium.io/docs/en/advanced-concepts/settings/</a>
 */
public enum ImagesSetting implements Setting {
    /** The strategy used to tap the image elements. */
    IMAGE_ELEMENT_TAP_STRATEGY("imageElementTapStrategy"),
    /** The minimum similarity score of an image match. */
    IMAGE_MATCH_THRESHOLD("imageMatchThreshold"),
    /** The OpenCV template matching method, e.g. TM_CCOEFF_NORMED (the default). */
    IMAGE_MATCH_METHOD("imageMatchMethod"),
    /** Whether to fix the dimensions of the screenshot used for the image lookup. */
    FIX_IMAGE_FIND_SCREENSHOT_DIMENSIONS("fixImageFindScreenshotDims"),
    /** Whether to fix the size of the image template used for the image lookup. */
    FIX_IMAGE_TEMPLATE_SIZE("fixImageTemplateSize"),
    /** Whether to check the image elements for staleness. */
    CHECK_IMAGE_ELEMENT_STALENESS("checkForImageElementStaleness"),
    /** Whether to update the position of the image elements automatically. */
    UPDATE_IMAGE_ELEMENT_POSITION("autoUpdateImageElementPosition"),
    /** Whether to fix the scale of the image template. */
    FIX_IMAGE_TEMPLATE_SCALE("fixImageTemplateScale"),
    /** The default scale of the image template. */
    DEFAULT_IMAGE_TEMPLATE_SCALE("defaultImageTemplateScale"),
    /** Whether to return the matched image in the image lookup result. */
    GET_MATCHED_IMAGE_RESULT("getMatchedImageResult");

    private final String name;

    ImagesSetting(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
