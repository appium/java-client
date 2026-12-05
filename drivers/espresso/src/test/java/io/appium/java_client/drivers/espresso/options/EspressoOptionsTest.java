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

package io.appium.java_client.drivers.espresso.options;

import io.appium.java_client.drivers.espresso.options.localization.AppLocale;
import io.appium.java_client.drivers.espresso.options.server.EspressoBuildConfig;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
public class EspressoOptionsTest {
    @Test
    public void canBuildEspressoOptions() {
        EspressoOptions options = new EspressoOptions();
        assertEquals(Platform.ANDROID, options.getPlatformName());
        assertEquals(EspressoOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .forceEspressoRebuild()
                .setAppLocale(new AppLocale()
                        .withCountry("CN")
                        .withLanguage("zh")
                        .withVariant("hans"))
                .setEspressoBuildConfig(new EspressoBuildConfig()
                        .withAdditionalAppDependencies(List.of(
                                "com.dep1:1.2.3",
                                "com.dep2:1.2.3"
                        ))
            );
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals("CN", options.getAppLocale().orElse(null).getCountry().orElse(null));
        assertEquals(2, options.getEspressoBuildConfig().orElse(null)
                .left().getAdditionalAppDependencies().orElse(null).size());
        assertTrue(options.doesForceEspressoRebuild().orElse(false));
    }
}
