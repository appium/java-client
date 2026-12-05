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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.settings.Setting;

/**
 * The Appium settings supported by the Android drivers, which can be set and toggled during a test session.
 * <br>
 * <a href="https://appium.io/docs/en/advanced-concepts/settings/">
 *   https://appium.io/docs/en/advanced-concepts/settings/</a>
 */
public enum AndroidSetting implements Setting {
    /** Whether to ignore the views that are not important for accessibility. */
    IGNORE_UNIMPORTANT_VIEWS("ignoreUnimportantViews"),
    /** The time to wait for the app to become idle before an action. */
    WAIT_FOR_IDLE_TIMEOUT("waitForIdleTimeout"),
    /** The time to wait for a selector to match an element. */
    WAIT_FOR_SELECTOR_TIMEOUT("waitForSelectorTimeout"),
    /** The time to wait for the scroll action acknowledgment. */
    WAIT_SCROLL_ACKNOWLEDGMENT_TIMEOUT("scrollAcknowledgmentTimeout"),
    /** The time to wait for the action acknowledgment. */
    WAIT_ACTION_ACKNOWLEDGMENT_TIMEOUT("actionAcknowledgmentTimeout"),
    /** Whether invisible elements are included in the page source and lookups. */
    ALLOW_INVISIBLE_ELEMENTS("allowInvisibleElements"),
    /** Whether to enable the notification (toast) listener. */
    ENABLE_NOTIFICATION_LISTENER("enableNotificationListener"),
    /** Whether to normalize the tag names of the page source elements. */
    NORMALIZE_TAG_NAMES("normalizeTagNames"),
    /** The delay between key injections while typing. */
    KEY_INJECTION_DELAY("keyInjectionDelay"),
    /** Whether to shut down the server when the device power is disconnected. */
    SHUTDOWN_ON_POWER_DISCONNECT("shutdownOnPowerDisconnect"),
    /** Whether to track the scroll events. */
    TRACK_SCROLL_EVENTS("trackScrollEvents"),
    /** Whether to return compact responses from the element lookups. */
    SHOULD_USE_COMPACT_RESPONSES("shouldUseCompactResponses"),
    /** The element attributes included in the element lookup responses. */
    ELEMENT_RESPONSE_ATTRIBUTES("elementResponseAttributes");

    private final String name;

    AndroidSetting(String name) {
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
