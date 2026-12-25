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

package io.appium.java_client.plugins.detoxxcuitest;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The {@code mobile: detox*} methods of the plugin. All of them work only in the {@link DetoxContext#DETOX} context,
 * with elements found in it. A plain tap, typing and clearing are the usual element commands.
 *
 * @see <a href="https://github.com/appium/appium-ios/blob/main/packages/detox-plugin/docs/gestures.md">Gestures of the
 *     plugin</a>
 */
public interface ExecutesDetoxCommands extends ExecutesMethod {

    /**
     * Reports what Detox is waiting for in the app.
     *
     * @return the synchronization status of the app
     */
    default Map<String, Object> detoxStatus() {
        return requireNonNull(CommandExecutionHelper.executeScript(this, "mobile: detoxStatus"), "Status");
    }

    /**
     * Reloads the React Native bundle and waits until it is ready.
     */
    default void reloadReactNative() {
        CommandExecutionHelper.executeScript(this, "mobile: detoxReloadReactNative");
    }

    /**
     * Swipes across the element.
     *
     * @param element the element
     * @param direction where to swipe
     */
    default void swipe(WebElement element, DetoxDirection direction) {
        swipe(element, direction, new DetoxSwipeOptions());
    }

    /**
     * Swipes across the element.
     *
     * @param element the element
     * @param direction where to swipe
     * @param options how to swipe
     */
    default void swipe(WebElement element, DetoxDirection direction, DetoxSwipeOptions options) {
        var args = new HashMap<>(options.toArguments());
        args.put("direction", direction.getName());
        executeGesture("detoxSwipe", element, args);
    }

    /**
     * Scrolls the scroll view.
     *
     * @param element the scroll view
     * @param direction where to scroll
     * @param points how far; a negative value scrolls the opposite way
     */
    default void scroll(WebElement element, DetoxDirection direction, double points) {
        scroll(element, direction, points, new DetoxScrollOptions());
    }

    /**
     * Scrolls the scroll view.
     *
     * @param element the scroll view
     * @param direction where to scroll
     * @param points how far; a negative value scrolls the opposite way
     * @param options how to scroll
     */
    default void scroll(WebElement element, DetoxDirection direction, double points, DetoxScrollOptions options) {
        var args = new HashMap<>(options.toArguments());
        args.put("direction", direction.getName());
        args.put("pixels", DetoxArgs.finite(points, "points"));
        executeGesture("detoxScroll", element, args);
    }

    /**
     * Scrolls the scroll view to its edge.
     *
     * @param element the scroll view
     * @param edge the edge
     */
    default void scrollTo(WebElement element, DetoxEdge edge) {
        scrollTo(element, edge, new DetoxScrollOptions());
    }

    /**
     * Scrolls the scroll view to its edge.
     *
     * @param element the scroll view
     * @param edge the edge
     * @param options how to scroll
     */
    default void scrollTo(WebElement element, DetoxEdge edge, DetoxScrollOptions options) {
        var args = new HashMap<>(options.toArguments());
        args.put("edge", edge.getName());
        executeGesture("detoxScrollTo", element, args);
    }

    /**
     * Long-presses the element.
     *
     * @param element the element
     */
    default void longPress(WebElement element) {
        longPress(element, new DetoxLongPressOptions());
    }

    /**
     * Long-presses the element.
     *
     * @param element the element
     * @param options where and how long
     */
    default void longPress(WebElement element, DetoxLongPressOptions options) {
        executeGesture("detoxLongPress", element, options.toArguments());
    }

    /**
     * Long-presses the element, drags it onto the target and drops it.
     *
     * @param element the element to drag
     * @param target where to drop it
     * @param pressDuration how long to press before dragging
     */
    default void longPressAndDrag(WebElement element, WebElement target, Duration pressDuration) {
        longPressAndDrag(element, target, pressDuration, new DetoxDragOptions());
    }

    /**
     * Long-presses the element, drags it onto the target and drops it.
     *
     * @param element the element to drag
     * @param target where to drop it
     * @param pressDuration how long to press before dragging
     * @param options how to drag
     */
    default void longPressAndDrag(
            WebElement element, WebElement target, Duration pressDuration, DetoxDragOptions options) {
        var args = new HashMap<>(options.toArguments());
        args.put("targetElementId", DetoxArgs.elementId(target));
        args.put("duration", DetoxArgs.millis(pressDuration, "The press duration"));
        executeGesture("detoxLongPressAndDrag", element, args);
    }

    /**
     * Taps a point of the element.
     *
     * @param element the element
     * @param x points from the left edge of the element
     * @param y points from the top edge of the element
     */
    default void tap(WebElement element, double x, double y) {
        executeGesture("detoxTap", element,
                Map.of("x", DetoxArgs.finite(x, "x"), "y", DetoxArgs.finite(y, "y")));
    }

    /**
     * Taps the element several times in a row.
     *
     * @param element the element
     * @param times how many taps, 2 is a double tap
     */
    default void multiTap(WebElement element, int times) {
        executeGesture("detoxMultiTap", element, Map.of("times", DetoxArgs.atLeast(times, 1, "times")));
    }

    /**
     * Pinches the element.
     *
     * @param element the element
     * @param scale above 0; below 1 zooms out, above 1 zooms in
     */
    default void pinch(WebElement element, double scale) {
        pinch(element, scale, new DetoxPinchOptions());
    }

    /**
     * Pinches the element.
     *
     * @param element the element
     * @param scale above 0; below 1 zooms out, above 1 zooms in
     * @param options how to pinch
     */
    default void pinch(WebElement element, double scale, DetoxPinchOptions options) {
        if (!(DetoxArgs.finite(scale, "scale") > 0)) {
            throw new IllegalArgumentException("scale must be larger than zero: " + scale);
        }
        var args = new HashMap<>(options.toArguments());
        args.put("scale", scale);
        executeGesture("detoxPinch", element, args);
    }

    /**
     * Pinches the element inward or outward.
     *
     * @param element the element
     * @param direction the direction
     */
    default void pinch(WebElement element, DetoxPinchDirection direction) {
        pinch(element, direction, new DetoxPinchOptions());
    }

    /**
     * Pinches the element inward or outward.
     *
     * @param element the element
     * @param direction the direction
     * @param options how to pinch
     */
    default void pinch(WebElement element, DetoxPinchDirection direction, DetoxPinchOptions options) {
        var args = new HashMap<>(options.toArguments());
        args.put("direction", direction.getName());
        executeGesture("detoxPinchWithAngle", element, args);
    }

    /**
     * Taps a key of the keyboard of a text input.
     *
     * @param element the text input
     * @param key the key
     */
    default void tapKey(WebElement element, DetoxKey key) {
        executeGesture("detoxTapKey", element, Map.of("key", key.getName()));
    }

    /**
     * Replaces the whole text of a text input without typing it.
     *
     * @param element the text input
     * @param text the new text
     */
    default void replaceText(WebElement element, String text) {
        executeGesture("detoxReplaceText", element, Map.of("text", requireNonNull(text, "Text")));
    }

    /**
     * Moves a {@code UISlider}.
     *
     * @param element the slider
     * @param position from 0 (minimum) to 1 (maximum)
     */
    default void adjustSlider(WebElement element, double position) {
        executeGesture("detoxAdjustSlider", element,
                Map.of("position", DetoxArgs.fraction(position, "position")));
    }

    /**
     * Selects a value in a {@code UIPickerView}.
     *
     * @param element the picker
     * @param column the wheel, from 0
     * @param value the title shown in the wheel
     */
    default void setPickerColumn(WebElement element, int column, String value) {
        executeGesture("detoxSetPickerColumn", element, Map.of(
                "column", DetoxArgs.atLeast(column, 0, "column"),
                "value", requireNonNull(value, "Value")));
    }

    /**
     * Sets the date of a {@code UIDatePicker}. Fractions of a second are dropped.
     *
     * @param element the date picker
     * @param date the date
     */
    default void setDatePickerDate(WebElement element, OffsetDateTime date) {
        executeGesture("detoxSetDatePicker", element, Map.of(
                "date", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssXXX").format(date)));
    }

    private void executeGesture(String name, WebElement element, Map<String, ?> arguments) {
        var args = new HashMap<String, Object>(arguments);
        args.put("elementId", DetoxArgs.elementId(element));
        CommandExecutionHelper.executeScript(this, "mobile: " + name, args);
    }
}
