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

package io.appium.java_client.drivers.gecko;

import io.appium.java_client.drivers.gecko.options.GeckoOptions;
import io.appium.java_client.drivers.gecko.options.Verbosity;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Proxy;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("ConstantConditions")
class GeckoOptionsTest {
    @Test
    void canBuildGeckoOptions() {
        GeckoOptions options = new GeckoOptions();
        options.setPlatformName(Platform.MAC.toString());
        assertEquals(Platform.MAC, options.getPlatformName());
        assertEquals(GeckoOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .setVerbosity(Verbosity.TRACE)
                .setMozFirefoxOptions(Map.of(
                        "profile", "yolo"
                ));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(Verbosity.TRACE, options.getVerbosity().orElse(null));
        assertEquals("yolo", options.getMozFirefoxOptions().orElse(null)
                .get("profile"));
    }

    @Test
    void canRoundTripSocksProxy() {
        Proxy socksProxy = new Proxy().setSocksProxy("127.0.0.1:1080").setSocksVersion(5);
        assertEquals(Optional.of(socksProxy), new GeckoOptions().setProxy(socksProxy).getProxy());
    }
}
