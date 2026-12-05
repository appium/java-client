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

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;

import java.util.Map;

/**
 * The commands (routes) of the Appium execute-driver plugin.
 */
public final class ExecuteDriverCommands {
    /** The command that executes a driver script on the server side. */
    public static final String EXECUTE_DRIVER_SCRIPT = "executeDriverScript";

    /**
     * The commands of the plugin, to be added to a driver with {@code addCommands}.
     */
    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            EXECUTE_DRIVER_SCRIPT, AppiumCommand.postC("/session/:sessionId/appium/execute_driver"));

    private ExecuteDriverCommands() {
    }
}
