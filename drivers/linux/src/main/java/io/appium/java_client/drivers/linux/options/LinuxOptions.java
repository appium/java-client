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

package io.appium.java_client.drivers.linux.options;

import io.appium.java_client.remote.options.BaseOptions;
import org.openqa.selenium.Capabilities;

import java.util.Map;

/**
 * Capabilities of the Linux driver.
 * See <a href="https://appium.github.io/appium-linux-driver/latest/reference/capabilities/">the capabilities
 * reference</a> for more details.
 */
public class LinuxOptions extends BaseOptions<LinuxOptions> implements
        SupportsAppPathOption<LinuxOptions>,
        SupportsProcessIdOption<LinuxOptions>,
        SupportsArgumentsOption<LinuxOptions>,
        SupportsEnvironmentOption<LinuxOptions>,
        SupportsLaunchTimeoutOption<LinuxOptions>,
        SupportsClickSettleDelayOption<LinuxOptions>,
        SupportsSearchAllWindowsOption<LinuxOptions>,
        SupportsSkipAppKillOption<LinuxOptions>,
        SupportsWebviewEnabledOption<LinuxOptions>,
        SupportsWebviewDevtoolsPortOption<LinuxOptions>,
        SupportsChromedriverExecutableOption<LinuxOptions>,
        SupportsChromedriverExecutableDirOption<LinuxOptions>,
        SupportsChromedriverForwardBiDiOption<LinuxOptions> {
    /** The automation name of the driver. */
    public static final String AUTOMATION_NAME = "Linux";
    private static final String PLATFORM_NAME = "Linux";

    /** Creates options with the default capabilities set. */
    public LinuxOptions() {
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities.
     *
     * @param source The capabilities to copy.
     */
    public LinuxOptions(Capabilities source) {
        super(source);
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities map.
     *
     * @param source The capabilities to copy.
     */
    public LinuxOptions(Map<String, ?> source) {
        super(source);
        setCommonOptions();
    }

    private void setCommonOptions() {
        setPlatformName(PLATFORM_NAME);
        setAutomationName(AUTOMATION_NAME);
    }
}
