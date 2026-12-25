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

package io.appium.java_client.drivers.linux.appmanagement;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * Manages the applications of the session, see
 * <a href="https://appium.github.io/appium-linux-driver/latest/reference/execute-methods/#applications">the
 * execute methods</a>.
 */
public interface InteractsWithApps extends ExecutesMethod {
    /**
     * Starts the application and makes it the application under test. A running one is activated instead.
     *
     * @param app the application
     * @return the window handles of the application
     */
    default List<String> launchApp(AppTarget app) {
        return launchApp(app, List.of(), Map.of());
    }

    /**
     * Starts the application with arguments and environment variables, which do not apply to a running one.
     *
     * @param app the application
     * @param arguments command line arguments
     * @param environment extra environment variables
     * @return the window handles of the application
     */
    default List<String> launchApp(AppTarget app, List<String> arguments, Map<String, String> environment) {
        var args = new HashMap<String, Object>(app.toArguments());
        if (!arguments.isEmpty()) {
            args.put("arguments", arguments);
        }
        if (!environment.isEmpty()) {
            args.put("environment", environment);
        }
        return windowsOf(CommandExecutionHelper.executeScript(this, "linux: launchApp", args));
    }

    /**
     * Brings the application under test to the front.
     *
     * @return the window handles of the application
     */
    default List<String> activateApp() {
        return windowsOf(CommandExecutionHelper.executeScript(this, "linux: activateApp"));
    }

    /**
     * Brings the application to the front and makes it the application under test. A path target is started
     * if it is not running; a process target must be running.
     *
     * @param app the application
     * @return the window handles of the application
     */
    default List<String> activateApp(AppTarget app) {
        return windowsOf(CommandExecutionHelper.executeScript(this, "linux: activateApp", app.toArguments()));
    }

    /**
     * Terminates the application under test.
     *
     * @return the result
     */
    default TerminationResult terminateApp() {
        return new TerminationResult(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: terminateApp")));
    }

    /**
     * Terminates the application.
     *
     * @param app the application
     * @return the result
     */
    default TerminationResult terminateApp(AppTarget app) {
        return new TerminationResult(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: terminateApp", app.toArguments())));
    }

    /**
     * Gets the state of the application under test.
     *
     * @return the state and the windows
     */
    default ApplicationStatus queryAppState() {
        return new ApplicationStatus(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: queryAppState")));
    }

    /**
     * Gets the state of the application.
     *
     * @param app the application
     * @return the state and the windows
     */
    default ApplicationStatus queryAppState(AppTarget app) {
        return new ApplicationStatus(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: queryAppState", app.toArguments())));
    }

    /**
     * Lists the applications on the accessibility bus, which helps to see why attaching fails.
     *
     * @return the applications
     */
    default List<AccessibleApplication> listApplications() {
        List<Map<String, Object>> apps = requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: listApplications"));
        return apps.stream().map(AccessibleApplication::new).collect(Collectors.toUnmodifiableList());
    }

    private static List<String> windowsOf(Object result) {
        //noinspection unchecked
        return List.copyOf((List<String>) ((Map<String, Object>) requireNonNull(result)).get("windows"));
    }
}
