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

package io.appium.java_client.drivers.wincore;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;

import java.util.Map;

/**
 * The commands (routes) of the Wincore driver that the base driver does not implement.
 */
public final class WincoreCommands {
    /** The command that pulls a file from the device. */
    public static final String PULL_FILE = "pullFile";
    /** The command that pushes a file to the device. */
    public static final String PUSH_FILE = "pushFile";

    /**
     * The commands of the driver, added to its sessions with {@code addCommands}.
     */
    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            PULL_FILE, AppiumCommand.postC("/session/:sessionId/appium/device/pull_file"),
            PUSH_FILE, AppiumCommand.postC("/session/:sessionId/appium/device/push_file"));

    private WincoreCommands() {
    }
}
