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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.settings.Setting;

/**
 * The Appium settings supported by the XCUITest driver, which can be set and toggled during a test session.
 * <br>
 * <a href="https://appium.io/docs/en/advanced-concepts/settings/">
 *   https://appium.io/docs/en/advanced-concepts/settings/</a>
 */
public enum XCUITestSetting implements Setting {
    /** The quality of the screenshots in the MJPEG stream. */
    MJPEG_SERVER_SCREENSHOT_QUALITY("mjpegServerScreenshotQuality"),
    /** The frame rate of the MJPEG stream. */
    MJPEG_SERVER_FRAMERATE("mjpegServerFramerate"),
    /** The quality of the screenshots taken by the driver. */
    SCREENSHOT_QUALITY("screenshotQuality"),
    /** Whether web taps are converted into x/y taps. */
    NATIVE_WEB_TAP("nativeWebTap"),
    /** The scaling factor of the MJPEG stream screenshots. */
    MJPEG_SCALING_FACTOR("mjpegScalingFactor"),
    /** Whether to enable the keyboard autocorrection. */
    KEYBOARD_AUTOCORRECTION("keyboardAutocorrection"),
    /** Whether to enable the keyboard prediction. */
    KEYBOARD_PREDICTION("keyboardPrediction"),
    /** Whether to bind the elements by their index. */
    BOUND_ELEMENTS_BY_INDEX("boundElementsByIndex"),
    /** Whether to return compact responses from the element lookups. */
    SHOULD_USE_COMPACT_RESPONSES("shouldUseCompactResponses"),
    /** The element attributes included in the element lookup responses. */
    ELEMENT_RESPONSE_ATTRIBUTES("elementResponseAttributes");

    private final String name;

    XCUITestSetting(String name) {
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
