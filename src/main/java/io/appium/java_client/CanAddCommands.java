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

package io.appium.java_client;

import io.appium.java_client.annotations.ExtensionApi;

import java.util.Map;

/**
 * Drivers that accept extra commands (routes) at runtime, the extension point for plugin clients. A plugin
 * registers its commands explicitly, usually in its constructor, so nothing depends on the classpath and every
 * driver instance only knows the commands that were added to it.
 */
@ExtensionApi
public interface CanAddCommands {

    /**
     * Adds the commands to this driver.
     *
     * @param commands the command names mapped to the HTTP method and the URL template of the command, e.g.
     *                 {@code AppiumCommand.postC("/session/:sessionId/appium/compare_images")}
     * @param policy what to do with a command that is already known with a different route
     */
    void addCommands(Map<String, AppiumCommandInfo> commands, CommandClashPolicy policy);

    /**
     * Adds the commands to this driver, keeping the known commands on a clash,
     * see {@link CommandClashPolicy#KEEP_EXISTING}.
     *
     * @param commands the command names mapped to the HTTP method and the URL template of the command
     */
    default void addCommands(Map<String, AppiumCommandInfo> commands) {
        addCommands(commands, CommandClashPolicy.KEEP_EXISTING);
    }
}
