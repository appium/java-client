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

package io.appium.java_client.drivers.mac2;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.drivers.mac2.screenrecording.BaseStartScreenRecordingOptions;
import io.appium.java_client.drivers.mac2.screenrecording.BaseStopScreenRecordingOptions;

import java.util.Map;

/**
 * The commands (routes) of the Mac2 driver that the base driver does not define.
 */
public final class Mac2Commands {
    /** The command that starts the screen recording. */
    public static final String START_RECORDING_SCREEN = "startRecordingScreen";
    /** The command that stops the screen recording. */
    public static final String STOP_RECORDING_SCREEN = "stopRecordingScreen";

    /**
     * The commands of the driver, added to its sessions with {@code addCommands}.
     */
    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            START_RECORDING_SCREEN, AppiumCommand.postC("/session/:sessionId/appium/start_recording_screen"),
            STOP_RECORDING_SCREEN, AppiumCommand.postC("/session/:sessionId/appium/stop_recording_screen"));

    private Mac2Commands() {
    }

    /**
     * Creates the command that starts the screen recording.
     *
     * @param opts the recording options
     * @return key-value pairs
     */
    @SuppressWarnings("rawtypes")
    public static Map.Entry<String, Map<String, ?>> startRecordingScreenCommand(
            BaseStartScreenRecordingOptions opts) {
        return Map.entry(START_RECORDING_SCREEN, Map.of("options", opts.build()));
    }

    /**
     * Creates the command that stops the screen recording.
     *
     * @param opts the recording options
     * @return key-value pairs
     */
    @SuppressWarnings("rawtypes")
    public static Map.Entry<String, Map<String, ?>> stopRecordingScreenCommand(
            BaseStopScreenRecordingOptions opts) {
        return Map.entry(STOP_RECORDING_SCREEN, Map.of("options", opts.build()));
    }
}
