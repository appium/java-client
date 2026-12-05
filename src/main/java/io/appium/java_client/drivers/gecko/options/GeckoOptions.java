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

package io.appium.java_client.drivers.gecko.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.SupportsAcceptInsecureCertsOption;
import io.appium.java_client.remote.options.SupportsBrowserNameOption;
import io.appium.java_client.remote.options.SupportsBrowserVersionOption;
import io.appium.java_client.remote.options.SupportsPageLoadStrategyOption;
import io.appium.java_client.remote.options.SupportsProxyOption;
import io.appium.java_client.remote.options.SupportsSetWindowRectOption;
import io.appium.java_client.remote.options.SupportsUnhandledPromptBehaviorOption;
import org.openqa.selenium.Capabilities;

import java.util.Map;

/**
 * Provides options specific to the Geckodriver.
 *
 * <p>For more details, refer to the
 * <a href="https://appium.github.io/appium-geckodriver/latest/reference/capabilities/">capabilities documentation</a></p>
 */
public class GeckoOptions extends BaseOptions<GeckoOptions> implements
        SupportsBrowserNameOption<GeckoOptions>,
        SupportsBrowserVersionOption<GeckoOptions>,
        SupportsMarionettePortOption<GeckoOptions>,
        SupportsSystemPortOption<GeckoOptions>,
        SupportsVerbosityOption<GeckoOptions>,
        SupportsAndroidStorageOption<GeckoOptions>,
        SupportsMozFirefoxOptionsOption<GeckoOptions>,
        SupportsAcceptInsecureCertsOption<GeckoOptions>,
        SupportsPageLoadStrategyOption<GeckoOptions>,
        SupportsSetWindowRectOption<GeckoOptions>,
        SupportsProxyOption<GeckoOptions>,
        SupportsUnhandledPromptBehaviorOption<GeckoOptions> {
    /** The automation name of the driver. */
    public static final String AUTOMATION_NAME = "Gecko";

    /** Creates options with the default capabilities set. */
    public GeckoOptions() {
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities.
     *
     * @param source The capabilities to copy.
     */
    public GeckoOptions(Capabilities source) {
        super(source);
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities map.
     *
     * @param source The capabilities to copy.
     */
    public GeckoOptions(Map<String, ?> source) {
        super(source);
        setCommonOptions();
    }

    private void setCommonOptions() {
        setAutomationName(AUTOMATION_NAME);
    }
}
