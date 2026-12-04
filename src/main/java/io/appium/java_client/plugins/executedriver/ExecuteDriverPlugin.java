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

package io.appium.java_client.plugins.executedriver;

import io.appium.java_client.CanAddCommands;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.remote.Response;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The client of the Appium execute-driver plugin. It wraps a driver and adds the
 * {@link ExecutesDriverScript} methods to it, without changing the driver class:
 *
 * <pre>
 * var scripts = new ExecuteDriverPlugin&lt;&gt;(driver);
 * ScriptValue value = scripts.executeDriverScript("return await driver.status();");
 * </pre>
 *
 * <p>The plugin must be enabled on the server and the {@code execute_driver_script} insecure feature allowed,
 * see {@link ExecutesDriverScript}. Several plugins can wrap the same driver independently.
 *
 * @param <D> the driver type
 */
public class ExecuteDriverPlugin<D extends ExecutesMethod & CanAddCommands> implements ExecutesDriverScript {
    private final D driver;

    /**
     * Creates the plugin client and registers its commands in the driver.
     *
     * @param driver the driver of the session
     * @throws IllegalArgumentException if the driver already knows a command of the plugin with another route
     */
    public ExecuteDriverPlugin(D driver) {
        this.driver = requireNonNull(driver, "Driver");
        driver.addCommands(ExecuteDriverCommands.COMMANDS, CommandClashPolicy.FAIL);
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
