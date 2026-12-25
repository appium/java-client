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

package io.appium.java_client.plugins.detoxxcuitest;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.Response;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The client of the Appium Detox XCUITest plugin. It wraps the driver of an XCUITest simulator session that was
 * started with {@link DetoxOptions}, and adds the {@link ExecutesDetoxCommands} methods to it, without changing the
 * driver class:
 *
 * <pre>
 * var detox = new DetoxXcuitestPlugin&lt;&gt;(driver);
 * driver.context(DetoxContext.DETOX.getName());
 * var list = driver.findElement(DetoxBy.predicate("type == 'UITableView'"));
 * detox.scrollTo(list, DetoxEdge.BOTTOM);
 * </pre>
 *
 * <p>The plugin has no routes of its own, so nothing is registered in the driver. It must be installed and
 * enabled on the server ({@code --use-plugins=detox-xcuitest}).</p>
 *
 * @param <D> the driver type
 */
public class DetoxXcuitestPlugin<D extends AppiumDriver> implements ExecutesDetoxCommands {
    private final D driver;

    /**
     * Creates the plugin client.
     *
     * @param driver the driver of the session
     */
    public DetoxXcuitestPlugin(D driver) {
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

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return driver.execute(driverCommand, parameters);
    }

    @Override
    public Response execute(String driverCommand) {
        return driver.execute(driverCommand);
    }
}
