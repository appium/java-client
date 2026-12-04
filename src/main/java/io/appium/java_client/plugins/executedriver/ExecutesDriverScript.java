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

import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.remote.Response;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.WebDriverException;

import java.util.HashMap;
import java.util.Map;

import static io.appium.java_client.plugins.executedriver.ExecuteDriverCommands.EXECUTE_DRIVER_SCRIPT;
import static java.util.Objects.requireNonNull;

/**
 * The interface for the drivers that can execute driver scripts on the server side. It needs the
 * <a href="https://github.com/appium/appium/tree/master/packages/execute-driver-plugin">execute-driver plugin</a>
 * enabled on the server and the insecure feature allowed, e.g.
 * {@code appium --use-plugins=execute-driver --allow-insecure=<driver>:execute_driver_script}.
 */
public interface ExecutesDriverScript extends ExecutesMethod {

    /**
     * Run a set of scripts in scope of the current session.
     * This allows multiple web driver commands to be executed within one request
     * and may significantly speed up the automation script performance in
     * distributed client-server environments with high latency.
     * Read the documentation of the execute-driver plugin for more details.
     *
     * @param script the web driver script to execute (it should
     *               be a valid webdriverio code snippet by default
     *               unless another option is provided)
     * @param options additional scripting options
     * @return The script result
     * @throws org.openqa.selenium.WebDriverException if there was a failure while executing the script
     */
    default ScriptValue executeDriverScript(String script, @Nullable ScriptOptions options) {
        Map<String, Object> data = new HashMap<>();
        data.put("script", requireNonNull(script));
        if (options != null) {
            data.putAll(options.build());
        }
        Response response = execute(EXECUTE_DRIVER_SCRIPT, data);
        Object value = response.getValue();
        if (!(value instanceof Map)) {
            throw new WebDriverException(String.format(
                    "Unexpected response of the execute driver script command: %s. Is the execute-driver plugin "
                            + "enabled and the 'execute_driver_script' insecure feature allowed on the server?",
                    value));
        }
        //noinspection unchecked
        Map<String, Object> result = (Map<String, Object>) value;
        Object logs = result.get("logs");
        //noinspection unchecked
        return new ScriptValue(result.get("result"), logs instanceof Map ? (Map<String, Object>) logs : Map.of());
    }

    /**
     * Run a set of scripts in scope of the current session with default options.
     *
     * @param script the web driver script to execute (it should
     *               be a valid webdriverio code snippet)
     * @return The script result
     */
    default ScriptValue executeDriverScript(String script) {
        return executeDriverScript(script, null);
    }
}
