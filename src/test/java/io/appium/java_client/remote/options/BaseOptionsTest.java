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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseOptionsTest {

    @ParameterizedTest
    @CsvSource({
        "test, appium:test",
        "appium:test, appium:test",
        "browserName, browserName",
        "digital.ai:accessKey, digital.ai:accessKey",
        "digital-ai:accessKey, digital-ai:accessKey",
        "digital-ai:my_custom-cap:xyz, digital-ai:my_custom-cap:xyz",
        "digital-ai:my_custom-cap?xyz, digital-ai:my_custom-cap?xyz",
    })
    void verifyW3CMapping(String capName, String expected) {
        var w3cName = BaseOptions.toW3cName(capName);
        assertEquals(expected, w3cName);
    }

    @Test
    void hasPlatformNameIgnoresUnsetValues() {
        assertFalse(BaseOptions.hasPlatformName(new ImmutableCapabilities()));
        assertFalse(BaseOptions.hasPlatformName(new ImmutableCapabilities("platformName", "")));
        assertFalse(BaseOptions.hasPlatformName(new ImmutableCapabilities("platformName", "  ")));
        assertFalse(BaseOptions.hasPlatformName(new ImmutableCapabilities("platformName", Platform.ANY)));
        assertTrue(BaseOptions.hasPlatformName(new ImmutableCapabilities("platformName", "tvOS")));
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedEventTimingsStillWork() {
        var options = new BaseOptions<>();
        assertFalse(options.doesEventTimings().isPresent());
        options.eventTimings();
        assertEquals(true, options.getCapability("appium:eventTimings"));
        assertEquals(true, options.doesEventTimings().orElseThrow());
    }
}
