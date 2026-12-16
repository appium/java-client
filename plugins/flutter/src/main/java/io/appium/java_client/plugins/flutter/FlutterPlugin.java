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

package io.appium.java_client.plugins.flutter;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.Response;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The client of the Appium Flutter plugin. It wraps the driver of a UiAutomator2 or XCUITest session that was
 * started with {@link FlutterOptions}, and adds the {@link ExecutesFlutterScripts} methods and the Flutter
 * elements to it, without changing the driver class:
 *
 * <pre>
 * var flutter = new FlutterPlugin&lt;&gt;(driver);
 * flutter.waitFor(FlutterFinder.byValueKey("increment"), Duration.ofSeconds(10));
 * flutter.element(FlutterFinder.byValueKey("increment")).click();
 * </pre>
 *
 * <p>The plugin has no routes of its own, so nothing is registered in the driver. It must be installed and
 * enabled on the server ({@code --use-plugins=flutter}).</p>
 *
 * @param <D> the driver type
 */
public class FlutterPlugin<D extends AppiumDriver> implements ExecutesFlutterScripts {
    private final D driver;

    /**
     * Creates the plugin client.
     *
     * @param driver the driver of the session
     */
    public FlutterPlugin(D driver) {
        this.driver = requireNonNull(driver, "Driver");
    }

    /**
     * Returns the wrapped driver.
     *
     * @return the driver, as the exact type it was given
     */
    public D driver() {
        return driver;
    }

    /**
     * Returns the element of the finder. There is no find call: the id of the finder is the id of the element, so
     * this does not contact the server. The commands of the element work in the {@link FlutterContext#FLUTTER}
     * context.
     *
     * @param finder the widget
     * @return the element
     */
    public FlutterElement element(FlutterFinder finder) {
        return new FlutterElement(driver, finder);
    }

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return driver.execute(driverCommand, parameters);
    }

    @Override
    public Response execute(String driverCommand) {
        return driver.execute(driverCommand);
    }
}
