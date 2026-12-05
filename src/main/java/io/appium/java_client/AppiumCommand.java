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
import io.appium.java_client.http.HttpMethod;

import java.util.HashMap;
import java.util.Map;

/**
 * The repository of the Appium commands that are not defined by the W3C protocol.
 * Platform-specific features are available as `mobile:` extensions of the drivers.
 */
@SuppressWarnings({"checkstyle:HideUtilityClassConstructor", "checkstyle:ConstantName"})
@ExtensionApi
public class AppiumCommand {
    /**
     * Creates a new instance.
     */
    public AppiumCommand() {
    }

    /**
     * The command that gets the session details.
     *
     * @deprecated The route is deprecated in the base driver of Appium 3 and removed in Appium 4.
     */
    @Deprecated(forRemoval = true)
    protected static final String GET_SESSION;
    /** The command that logs a custom event on the server. */
    protected static final String LOG_EVENT;
    /** The command that gets the server events. */
    protected static final String GET_EVENTS;

    /** The command that gets the Appium settings. */
    protected static final String GET_SETTINGS;
    /** The command that changes the Appium settings. */
    protected static final String SET_SETTINGS;

    /** The command that gets the available context handles. */
    public static final String GET_CONTEXT_HANDLES = "getContextHandles";
    /** The command that gets the current context handle. */
    public static final String GET_CURRENT_CONTEXT_HANDLE = "getCurrentContextHandle";
    /** The command that switches to the given context. */
    public static final String SWITCH_TO_CONTEXT = "switchToContext";

    /** The repository of the Appium command definitions by the command name. */
    public static final Map<String, AppiumCommandInfo> commandRepository;

    static {
        GET_SESSION = "getSession";
        LOG_EVENT = "logCustomEvent";
        GET_EVENTS = "getLogEvents";

        GET_SETTINGS = "getSettings";
        SET_SETTINGS = "setSettings";

        commandRepository = new HashMap<>();
        // TODO(Appium 5): remove getSession together with its constant, Appium 4 has no such route
        commandRepository.put(GET_SESSION, getC("/session/:sessionId/"));
        commandRepository.put(GET_SETTINGS, getC("/session/:sessionId/appium/settings"));
        commandRepository.put(SET_SETTINGS, postC("/session/:sessionId/appium/settings"));
        commandRepository.put(GET_EVENTS,
                postC("/session/:sessionId/appium/events"));
        commandRepository.put(LOG_EVENT,
                postC("/session/:sessionId/appium/log_event"));

        commandRepository.put(GET_CONTEXT_HANDLES, getC("/session/:sessionId/contexts"));
        commandRepository.put(GET_CURRENT_CONTEXT_HANDLE, getC("/session/:sessionId/context"));
        commandRepository.put(SWITCH_TO_CONTEXT, postC("/session/:sessionId/context"));
    }

    /**
     * This methods forms GET commands.
     *
     * @param url is the command URL
     * @return an instance of {@link AppiumCommandInfo}
     */
    public static AppiumCommandInfo getC(String url) {
        return new AppiumCommandInfo(url, HttpMethod.GET);
    }

    /**
     * This methods forms POST commands.
     *
     * @param url is the command URL
     * @return an instance of {@link AppiumCommandInfo}
     */
    public static AppiumCommandInfo postC(String url) {
        return new AppiumCommandInfo(url, HttpMethod.POST);
    }

    /**
     * This methods forms DELETE commands.
     *
     * @param url is the command URL
     * @return an instance of {@link AppiumCommandInfo}
     */
    public static AppiumCommandInfo deleteC(String url) {
        return new AppiumCommandInfo(url, HttpMethod.DELETE);
    }

    /**
     * Creates the command that gets the Appium settings.
     *
     * @return key-value pairs
     */
    public static Map.Entry<String, Map<String, ?>> getSettingsCommand() {
        return Map.entry(GET_SETTINGS, Map.of());
    }

    /**
     * Creates the command that changes a single Appium setting.
     *
     * @param setting the setting name
     * @param value the setting value
     * @return key-value pairs
     */
    public static Map.Entry<String, Map<String, ?>> setSettingsCommand(String setting, Object value) {
        return setSettingsCommand(Map.of(setting, value));
    }

    /**
     * Creates the command that changes several Appium settings.
     *
     * @param settings the setting names mapped to their values
     * @return key-value pairs
     */
    public static Map.Entry<String, Map<String, ?>> setSettingsCommand(Map<String, Object> settings) {
        return Map.entry(SET_SETTINGS, Map.of("settings", settings));
    }

}
