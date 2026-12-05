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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.drivers.uiautomator2.screenrecording.BaseStartScreenRecordingOptions;
import io.appium.java_client.drivers.uiautomator2.screenrecording.BaseStopScreenRecordingOptions;

import java.util.Map;

/**
 * The commands (routes) of the UiAutomator2 driver that the base driver does not define.
 */
public final class UiAutomator2Commands {
    /** The command that starts the screen recording. */
    public static final String START_RECORDING_SCREEN = "startRecordingScreen";
    /** The command that stops the screen recording. */
    public static final String STOP_RECORDING_SCREEN = "stopRecordingScreen";
    // TODO(Appium 5): /location is deprecated in the drivers; use mobile: setGeolocation / setSimulatedLocation
    /** The command that gets the device location. */
    public static final String GET_LOCATION = "getLocation";
    /** The command that sets the device location. */
    public static final String SET_LOCATION = "setLocation";
    // TODO(Appium 5): the orientation and rotation routes are deprecated in the base driver.
    // Use /session/:sessionId/appium/device/orientation|rotation once Appium 3.0-3.6 is no longer supported.
    /** The command that gets the screen orientation. */
    public static final String GET_SCREEN_ORIENTATION = "getScreenOrientation";
    /** The command that sets the screen orientation. */
    public static final String SET_SCREEN_ORIENTATION = "setScreenOrientation";
    /** The command that gets the screen rotation. */
    public static final String GET_SCREEN_ROTATION = "getScreenRotation";
    /** The command that sets the screen rotation. */
    public static final String SET_SCREEN_ROTATION = "setScreenRotation";
    /** The command that executes a Chrome DevTools Protocol command. */
    public static final String EXECUTE_GOOGLE_CDP_COMMAND = "executeCdp";

    /**
     * The commands of the driver, added to its sessions with {@code addCommands}.
     */
    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            START_RECORDING_SCREEN, AppiumCommand.postC("/session/:sessionId/appium/start_recording_screen"),
            STOP_RECORDING_SCREEN, AppiumCommand.postC("/session/:sessionId/appium/stop_recording_screen"),
            GET_LOCATION, AppiumCommand.getC("/session/:sessionId/location"),
            SET_LOCATION, AppiumCommand.postC("/session/:sessionId/location"),
            EXECUTE_GOOGLE_CDP_COMMAND, AppiumCommand.postC("/session/:sessionId/goog/cdp/execute"),
            GET_SCREEN_ORIENTATION, AppiumCommand.getC("/session/:sessionId/orientation"),
            SET_SCREEN_ORIENTATION, AppiumCommand.postC("/session/:sessionId/orientation"),
            GET_SCREEN_ROTATION, AppiumCommand.getC("/session/:sessionId/rotation"),
            SET_SCREEN_ROTATION, AppiumCommand.postC("/session/:sessionId/rotation"));

    private UiAutomator2Commands() {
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
