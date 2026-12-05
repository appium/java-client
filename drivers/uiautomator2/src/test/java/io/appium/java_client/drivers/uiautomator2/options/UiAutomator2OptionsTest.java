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

package io.appium.java_client.drivers.uiautomator2.options;

import io.appium.java_client.drivers.uiautomator2.options.signing.KeystoreConfig;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
public class UiAutomator2OptionsTest {
    @Test
    public void canBuildUiAutomator2Options() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options();
        assertEquals(Platform.ANDROID, options.getPlatformName());
        assertEquals(UiAutomator2Options.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .noReset()
                .setAdbExecTimeout(Duration.ofSeconds(3))
                .suppressKillServer()
                .setMjpegScreenshotUrl(new URL("http://yolo.com"))
                .setKeystoreConfig(new KeystoreConfig("path", "password", "keyAlias", "keyPassword"));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(Duration.ofSeconds(3), options.getAdbExecTimeout().orElse(null));
        assertEquals(new URL("http://yolo.com"), options.getMjpegScreenshotUrl().orElse(null));
        assertEquals("path", options.getKeystoreConfig().orElse(null).getPath());
        assertEquals("keyAlias", options.getKeystoreConfig().orElse(null).getKeyAlias());
        assertTrue(options.doesSuppressKillServer().orElse(false));
    }
}
