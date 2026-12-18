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

package io.appium.java_client.plugins.flutter;

import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.remote.Response;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.WebDriverException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.appium.java_client.remote.DriverCommand.EXECUTE_SCRIPT;
import static java.util.Objects.requireNonNull;

/**
 * The {@code flutter:} scripts of the Appium Flutter plugin. They run in the {@link FlutterContext#FLUTTER} context
 * of a session that has {@link FlutterOptions} set. Timeouts are rounded down to milliseconds.
 *
 * <p>Methods that return a "reply" give the {@code isError} and {@code response} fields of the Flutter driver
 * extension, also when the extension reports a failure.</p>
 *
 * @see <a href="https://github.com/appium/appium-flutter-driver/blob/main/plugin/docs/commands.md">Commands of the
 *     plugin</a>
 */
public interface ExecutesFlutterScripts extends ExecutesMethod {

    /**
     * Runs the {@code flutter:} script. It is the way to call a script this interface has no method for.
     * A {@link FlutterFinder} argument is sent as its id.
     *
     * @param name the name of the script without the {@code flutter:} prefix
     * @param args the arguments of the script
     * @param <T> the type of the result
     * @return the result of the script
     * @throws WebDriverException if the script fails, or the plugin is not active in the session
     */
    @Nullable
    @SuppressWarnings("unchecked")
    default <T> T executeFlutterScript(String name, Object... args) {
        List<Object> converted = new ArrayList<>();
        for (Object arg : args) {
            requireNonNull(arg, "A script argument");
            converted.add(arg instanceof FlutterFinder ? ((FlutterFinder) arg).getId() : arg);
        }
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("script", "flutter:" + requireNonNull(name, "Name"));
        parameters.put("args", converted);
        Response response = execute(EXECUTE_SCRIPT, parameters);
        return response == null ? null : (T) response.getValue();
    }

    // Waiting and assertions

    /**
     * Waits until the widget is on the screen.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it does not show up in the default time of 5 seconds
     */
    default void waitFor(FlutterFinder finder) {
        executeFlutterScript("waitFor", finder);
    }

    /**
     * Waits until the widget is on the screen.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it does not show up in time
     */
    default void waitFor(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("waitFor", finder, millis(timeout));
    }

    /**
     * Waits until the widget is not on the screen.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it stays in the default time of 5 seconds
     */
    default void waitForAbsent(FlutterFinder finder) {
        executeFlutterScript("waitForAbsent", finder);
    }

    /**
     * Waits until the widget is not on the screen.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it stays in time
     */
    default void waitForAbsent(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("waitForAbsent", finder, millis(timeout));
    }

    /**
     * Waits until the widget can receive a tap.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it cannot in the default time of 5 seconds
     */
    default void waitForTappable(FlutterFinder finder) {
        executeFlutterScript("waitForTappable", finder);
    }

    /**
     * Waits until the widget can receive a tap.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it cannot in time
     */
    default void waitForTappable(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("waitForTappable", finder, millis(timeout));
    }

    /**
     * Checks a wait condition without failing: the answer is {@code false} when it did not hold in 5 seconds.
     *
     * @param condition the condition
     * @param finder the widget
     * @return whether the condition held
     */
    default boolean checkCondition(WaitCondition condition, FlutterFinder finder) {
        return Boolean.TRUE.equals(executeFlutterScript(
                "checkCondition", requireNonNull(condition, "Condition").getScript(), finder));
    }

    /**
     * Checks a wait condition without failing: the answer is {@code false} when it did not hold in time.
     *
     * @param condition the condition
     * @param finder the widget
     * @param timeout how long to wait
     * @return whether the condition held
     */
    default boolean checkCondition(WaitCondition condition, FlutterFinder finder, Duration timeout) {
        return Boolean.TRUE.equals(executeFlutterScript(
                "checkCondition", requireNonNull(condition, "Condition").getScript(), finder, millis(timeout)));
    }

    /**
     * Asserts that the widget is on the screen within 5 seconds.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it is not
     */
    default void assertVisible(FlutterFinder finder) {
        executeFlutterScript("assertVisible", finder);
    }

    /**
     * Asserts that the widget is on the screen in time.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it is not
     */
    default void assertVisible(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("assertVisible", finder, millis(timeout));
    }

    /**
     * Asserts that the widget is not on the screen within 5 seconds.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it is
     */
    default void assertNotVisible(FlutterFinder finder) {
        executeFlutterScript("assertNotVisible", finder);
    }

    /**
     * Asserts that the widget is not on the screen in time.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it is
     */
    default void assertNotVisible(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("assertNotVisible", finder, millis(timeout));
    }

    /**
     * Asserts that the widget can receive a tap within 5 seconds.
     *
     * @param finder the widget
     * @throws org.openqa.selenium.TimeoutException if it cannot
     */
    default void assertTappable(FlutterFinder finder) {
        executeFlutterScript("assertTappable", finder);
    }

    /**
     * Asserts that the widget can receive a tap in time.
     *
     * @param finder the widget
     * @param timeout how long to wait
     * @throws org.openqa.selenium.TimeoutException if it cannot
     */
    default void assertTappable(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("assertTappable", finder, millis(timeout));
    }

    /**
     * Waits for a condition of the Flutter driver.
     *
     * @param conditionName the name of the condition, e.g. {@code NoPendingFrameCondition}
     */
    default void waitForCondition(String conditionName) {
        executeFlutterScript("waitForCondition", conditionName);
    }

    /**
     * Waits until there are no transient callbacks, such as running animations.
     */
    default void waitUntilNoTransientCallbacks() {
        executeFlutterScript("waitUntilNoTransientCallbacks");
    }

    /**
     * Waits until there are no transient callbacks, such as running animations.
     *
     * @param timeout how long to wait
     */
    default void waitUntilNoTransientCallbacks(Duration timeout) {
        executeFlutterScript("waitUntilNoTransientCallbacks", millis(timeout));
    }

    /**
     * Waits until the first frame is rasterized.
     */
    default void waitForFirstFrame() {
        executeFlutterScript("waitForFirstFrame");
    }

    /**
     * Turns the synchronization of the driver with the frames of the app on or off.
     *
     * @param enabled whether the driver waits for the frames
     * @return the reply of the extension
     */
    default Map<String, Object> setFrameSync(boolean enabled) {
        return reply(executeFlutterScript("setFrameSync", enabled));
    }

    /**
     * Turns the synchronization of the driver with the frames of the app on or off.
     *
     * @param enabled whether the driver waits for the frames
     * @param timeout how long to wait for the extension
     * @return the reply of the extension
     */
    default Map<String, Object> setFrameSync(boolean enabled, Duration timeout) {
        return reply(executeFlutterScript("setFrameSync", enabled, millis(timeout)));
    }

    // Gestures and text

    /**
     * Taps the widget.
     *
     * @param finder the widget
     */
    default void clickElement(FlutterFinder finder) {
        executeFlutterScript("clickElement", finder);
    }

    /**
     * Taps the widget.
     *
     * @param finder the widget
     * @param timeout how long to wait for the widget, the default is 1 second
     */
    default void clickElement(FlutterFinder finder, Duration timeout) {
        executeFlutterScript("clickElement", finder, Map.of("timeout", millis(timeout)));
    }

    /**
     * Presses the widget for one second.
     *
     * @param finder the widget
     */
    default void longTap(FlutterFinder finder) {
        executeFlutterScript("longTap", finder);
    }

    /**
     * Presses the widget.
     *
     * @param finder the widget
     * @param duration how long to press
     */
    default void longTap(FlutterFinder finder, Duration duration) {
        executeFlutterScript("longTap", finder, Map.of("durationMilliseconds", millis(duration)));
    }

    /**
     * Presses the widget.
     *
     * @param finder the widget
     * @param duration how long to press
     * @param frequency how often the pointer position is updated, in Hz, above 0
     */
    default void longTap(FlutterFinder finder, Duration duration, int frequency) {
        if (frequency <= 0) {
            throw new IllegalArgumentException("The frequency must be above 0");
        }
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("durationMilliseconds", millis(duration));
        options.put("frequency", frequency);
        executeFlutterScript("longTap", finder, options);
    }

    /**
     * Types the text in the focused text field.
     *
     * @param text the text
     * @return the reply of the extension
     */
    default Map<String, Object> enterText(String text) {
        return reply(executeFlutterScript("enterText", requireNonNull(text, "Text")));
    }

    /**
     * Turns the text entry emulation on or off. It lets {@link #enterText(String)} work without the keyboard.
     *
     * @param enabled whether the emulation is on
     * @return the reply of the extension
     */
    default Map<String, Object> setTextEntryEmulation(boolean enabled) {
        return reply(executeFlutterScript("setTextEntryEmulation", enabled));
    }

    /**
     * Sends a text input action, such as pressing the Done key of the keyboard. It needs Flutter 3.19 or later.
     *
     * @param action the action
     */
    default void sendTextInputAction(TextInputAction action) {
        executeFlutterScript("sendTextInputAction", requireNonNull(action, "Action").getValue());
    }

    // Scrolling

    /**
     * Scrolls the scrollable widget by the distance, with 60 Hz.
     *
     * @param scrollable the widget to scroll
     * @param dx the horizontal distance in logical pixels
     * @param dy the vertical distance in logical pixels, negative scrolls down
     * @param duration the duration of the gesture
     * @return the reply of the extension
     * @throws IllegalArgumentException if both distances are zero
     */
    default Map<String, Object> scroll(FlutterFinder scrollable, double dx, double dy, Duration duration) {
        return scroll(scrollable, dx, dy, duration, 60);
    }

    /**
     * Scrolls the scrollable widget by the distance.
     *
     * @param scrollable the widget to scroll
     * @param dx the horizontal distance in logical pixels
     * @param dy the vertical distance in logical pixels, negative scrolls down
     * @param duration the duration of the gesture
     * @param frequency how often the pointer position is updated, in Hz, above 0
     * @return the reply of the extension
     * @throws IllegalArgumentException if both distances are zero or the frequency is not above 0
     */
    default Map<String, Object> scroll(
            FlutterFinder scrollable, double dx, double dy, Duration duration, int frequency) {
        FlutterArgs.finite(dx, "dx");
        FlutterArgs.finite(dy, "dy");
        if (dx == 0 && dy == 0) {
            throw new IllegalArgumentException("One of dx and dy must be nonzero");
        }
        if (frequency <= 0) {
            throw new IllegalArgumentException("The frequency must be above 0");
        }
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("dx", dx);
        options.put("dy", dy);
        options.put("durationMilliseconds", millis(duration));
        options.put("frequency", frequency);
        return reply(executeFlutterScript("scroll", scrollable, options));
    }

    /**
     * Scrolls the widget into view. The widget must be built already.
     *
     * @param finder the widget
     * @return the reply of the extension
     */
    default Map<String, Object> scrollIntoView(FlutterFinder finder) {
        return reply(executeFlutterScript("scrollIntoView", finder));
    }

    /**
     * Scrolls the widget into view. The widget must be built already.
     *
     * @param finder the widget
     * @param alignment where the widget ends up in the scrollable, 0 puts it at the start
     * @return the reply of the extension
     */
    default Map<String, Object> scrollIntoView(FlutterFinder finder, double alignment) {
        return reply(executeFlutterScript("scrollIntoView", finder,
                Map.of("alignment", FlutterArgs.finite(alignment, "The alignment"))));
    }

    /**
     * Scrolls the widget into view. The widget must be built already.
     *
     * @param finder the widget
     * @param alignment where the widget ends up in the scrollable, 0 puts it at the start
     * @param timeout how long to wait for the widget
     * @return the reply of the extension
     */
    default Map<String, Object> scrollIntoView(FlutterFinder finder, double alignment, Duration timeout) {
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("alignment", FlutterArgs.finite(alignment, "The alignment"));
        options.put("timeout", millis(timeout));
        return reply(executeFlutterScript("scrollIntoView", finder, options));
    }

    /**
     * Scrolls until the item is built, then scrolls it into view. It looks for the item and scrolls one step at a
     * time, and ends with a timeout error after {@code waitTimeout} (60 seconds by default).
     *
     * @param scrollable the widget to scroll
     * @param options the item and the gesture
     * @return the reply of the extension
     * @throws org.openqa.selenium.TimeoutException if the item does not show up in time
     */
    default Map<String, Object> scrollUntilVisible(FlutterFinder scrollable, ScrollUntilOptions options) {
        return reply(executeFlutterScript("scrollUntilVisible", scrollable,
                requireNonNull(options, "Options").toMap()));
    }

    /**
     * Scrolls until the item can receive a tap, then scrolls it into view. See
     * {@link #scrollUntilVisible(FlutterFinder, ScrollUntilOptions)}.
     *
     * @param scrollable the widget to scroll
     * @param options the item and the gesture
     * @return the reply of the extension
     * @throws org.openqa.selenium.TimeoutException if the item does not become tappable in time
     */
    default Map<String, Object> scrollUntilTapable(FlutterFinder scrollable, ScrollUntilOptions options) {
        return reply(executeFlutterScript("scrollUntilTapable", scrollable,
                requireNonNull(options, "Options").toMap()));
    }

    // Geometry and diagnostics

    /**
     * Returns the center of the widget.
     *
     * @param finder the widget
     * @return the point
     */
    default FlutterOffset getCenter(FlutterFinder finder) {
        return offset("getCenter", finder);
    }

    /**
     * Returns the top left corner of the widget.
     *
     * @param finder the widget
     * @return the point
     */
    default FlutterOffset getTopLeft(FlutterFinder finder) {
        return offset("getTopLeft", finder);
    }

    /**
     * Returns the top right corner of the widget.
     *
     * @param finder the widget
     * @return the point
     */
    default FlutterOffset getTopRight(FlutterFinder finder) {
        return offset("getTopRight", finder);
    }

    /**
     * Returns the bottom left corner of the widget.
     *
     * @param finder the widget
     * @return the point
     */
    default FlutterOffset getBottomLeft(FlutterFinder finder) {
        return offset("getBottomLeft", finder);
    }

    /**
     * Returns the bottom right corner of the widget.
     *
     * @param finder the widget
     * @return the point
     */
    default FlutterOffset getBottomRight(FlutterFinder finder) {
        return offset("getBottomRight", finder);
    }

    /**
     * Returns a point of the widget.
     *
     * @param finder the widget
     * @param type the point
     * @return the point
     */
    default FlutterOffset getOffset(FlutterFinder finder, OffsetType type) {
        return toOffset(executeFlutterScript(
                "getOffset", finder, Map.of("offsetType", requireNonNull(type, "Type").getValue())));
    }

    /**
     * Returns the layer tree of the app as text. The app must be a debug build.
     *
     * @return the tree, or {@code null} if the app does not give it
     */
    @Nullable
    default String getLayerTree() {
        return executeFlutterScript("getLayerTree");
    }

    /**
     * Returns the layer tree of the app as text. The app must be a debug build.
     *
     * @param timeout how long to wait for the extension
     * @return the tree, or {@code null} if the app does not give it
     */
    @Nullable
    default String getLayerTree(Duration timeout) {
        return executeFlutterScript("getLayerTree", millis(timeout));
    }

    /**
     * Returns the render tree of the app as text. The app must be a debug build.
     *
     * @return the tree, or {@code null} if the app does not give it
     */
    @Nullable
    default String getRenderTree() {
        return executeFlutterScript("getRenderTree");
    }

    /**
     * Returns the diagnostics tree of the widget. The app must be a debug build.
     *
     * @param finder the widget
     * @return the tree
     */
    default Map<String, Object> getWidgetDiagnostics(FlutterFinder finder) {
        return reply(executeFlutterScript("getWidgetDiagnostics", finder));
    }

    /**
     * Returns the diagnostics tree of the widget. The app must be a debug build.
     *
     * @param finder the widget
     * @param subtreeDepth how many levels of children to include, the default is 0
     * @param includeProperties whether to include the properties, the default is true
     * @return the tree
     */
    default Map<String, Object> getWidgetDiagnostics(
            FlutterFinder finder, int subtreeDepth, boolean includeProperties) {
        return reply(executeFlutterScript("getWidgetDiagnostics", finder, diagnosticsOptions(
                subtreeDepth, includeProperties)));
    }

    /**
     * Returns the diagnostics tree of the render object of the widget. The app must be a debug build.
     *
     * @param finder the widget
     * @return the tree
     */
    default Map<String, Object> getRenderObjectDiagnostics(FlutterFinder finder) {
        return reply(executeFlutterScript("getRenderObjectDiagnostics", finder));
    }

    /**
     * Returns the diagnostics tree of the render object of the widget. The app must be a debug build.
     *
     * @param finder the widget
     * @param subtreeDepth how many levels of children to include, the default is 0
     * @param includeProperties whether to include the properties, the default is true
     * @return the tree
     */
    default Map<String, Object> getRenderObjectDiagnostics(
            FlutterFinder finder, int subtreeDepth, boolean includeProperties) {
        return reply(executeFlutterScript("getRenderObjectDiagnostics", finder, diagnosticsOptions(
                subtreeDepth, includeProperties)));
    }

    /**
     * Turns the semantics of the app on or off.
     *
     * @param enabled whether the semantics are on
     * @return whether the state changed
     */
    default boolean setSemantics(boolean enabled) {
        return Boolean.TRUE.equals(executeFlutterScript("setSemantics", enabled));
    }

    /**
     * Turns the semantics of the app on or off.
     *
     * @param enabled whether the semantics are on
     * @param timeout how long to wait for the extension
     * @return whether the state changed
     */
    default boolean setSemantics(boolean enabled, Duration timeout) {
        return Boolean.TRUE.equals(executeFlutterScript("setSemantics", enabled, millis(timeout)));
    }

    /**
     * Returns the semantics id of the widget.
     *
     * @param finder the widget
     * @return the id
     */
    default int getSemanticsId(FlutterFinder finder) {
        Object id = executeFlutterScript("getSemanticsId", finder);
        if (!(id instanceof Number)) {
            throw new WebDriverException("Unexpected semantics id: " + id);
        }
        return ((Number) id).intValue();
    }

    // VM and session

    /**
     * Checks the health of the Flutter driver extension.
     *
     * @return the status, {@code ok} if the app is fine
     */
    @Nullable
    default String checkHealth() {
        return executeFlutterScript("checkHealth");
    }

    /**
     * Returns the URL of the Dart VM service in use.
     *
     * @return the URL, or {@code null} if the plugin has not connected
     */
    @Nullable
    default String getVmServiceUrl() {
        return executeFlutterScript("getVMServiceUrl");
    }

    /**
     * Returns the description of the Dart VM.
     *
     * @return the VM as the service reports it
     */
    default Map<String, Object> getVmInfo() {
        return reply(executeFlutterScript("getVMInfo"));
    }

    /**
     * Returns the description of the isolate in use.
     *
     * @return the isolate as the service reports it
     */
    default Map<String, Object> getIsolate() {
        return reply(executeFlutterScript("getIsolate"));
    }

    /**
     * Returns the description of an isolate.
     *
     * @param isolateId the isolate id
     * @return the isolate as the service reports it
     */
    default Map<String, Object> getIsolate(String isolateId) {
        return reply(executeFlutterScript("getIsolate", requireNonNull(isolateId, "Isolate id")));
    }

    /**
     * Makes the later commands go to the isolate.
     *
     * @param isolateId the isolate id
     * @return the isolate as the service reports it
     */
    default Map<String, Object> setIsolateId(String isolateId) {
        return reply(executeFlutterScript("setIsolateId", requireNonNull(isolateId, "Isolate id")));
    }

    /**
     * Clears the timeline of the VM.
     */
    default void clearTimeline() {
        executeFlutterScript("clearTimeline");
    }

    /**
     * Collects the garbage of the isolate in use.
     */
    default void forceGc() {
        executeFlutterScript("forceGC");
    }

    /**
     * Connects to the VM service again. The plugin also does it by itself after it lost the connection, for example
     * when the app was relaunched, so this is rarely needed.
     */
    default void reconnect() {
        executeFlutterScript("connectObservatoryWsUrl");
    }

    // Application extensions

    /**
     * Sends a message to the {@code requestData} handler of the app.
     *
     * @param message the message
     * @return the reply of the extension
     */
    default Map<String, Object> requestData(String message) {
        return reply(executeFlutterScript("requestData", message));
    }

    /**
     * Reads the text of a widget with the command extension of the app.
     *
     * @param findBy the value the extension finds the widget by
     * @return the reply of the extension
     */
    default Map<String, Object> getTextWithCommandExtension(String findBy) {
        requireNonNull(findBy, "findBy");
        return reply(executeFlutterScript("getTextWithCommandExtension", Map.of("findBy", findBy)));
    }

    /**
     * Drags and drops with the command extension of the app.
     *
     * @param parameters the parameters of the extension
     * @return the reply of the extension
     */
    default Map<String, Object> dragAndDropWithCommandExtension(Map<String, ?> parameters) {
        return reply(executeFlutterScript("dragAndDropWithCommandExtension", parameters));
    }

    /**
     * Calls a command of a custom command extension of the app. Unlike the other extension methods it returns the
     * response of the extension itself, without {@code isError}, and a failure of the command is an exception.
     *
     * @param command the name of the command
     * @param arguments the arguments of the command
     * @return the response of the extension, empty if it has none
     */
    default Map<String, Object> customCommandExtension(String command, Map<String, ?> arguments) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("command", requireNonNull(command, "Command"));
        parameters.put("args", requireNonNull(arguments, "Arguments"));
        return reply(executeFlutterScript("customCommandExtension", parameters));
    }

    private static long millis(Duration duration) {
        return FlutterArgs.millis(duration, "The duration");
    }

    private FlutterOffset offset(String script, FlutterFinder finder) {
        return toOffset(executeFlutterScript(script, finder));
    }

    private static FlutterOffset toOffset(@Nullable Object value) {
        if (value instanceof Map) {
            Object dx = ((Map<?, ?>) value).get("dx");
            Object dy = ((Map<?, ?>) value).get("dy");
            if (dx instanceof Number && dy instanceof Number) {
                return new FlutterOffset(((Number) dx).doubleValue(), ((Number) dy).doubleValue());
            }
        }
        throw new WebDriverException("Unexpected offset: " + value);
    }

    private static Map<String, Object> diagnosticsOptions(int subtreeDepth, boolean includeProperties) {
        if (subtreeDepth < 0) {
            throw new IllegalArgumentException("The subtree depth must not be negative");
        }
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("subtreeDepth", subtreeDepth);
        options.put("includeProperties", includeProperties);
        return options;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> reply(@Nullable Object value) {
        if (value == null) {
            return Map.of();
        }
        if (!(value instanceof Map)) {
            throw new WebDriverException("Unexpected reply: " + value);
        }
        return (Map<String, Object>) value;
    }
}
