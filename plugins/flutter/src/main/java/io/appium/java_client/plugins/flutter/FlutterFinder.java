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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import static java.util.Objects.requireNonNull;

/**
 * A description of a Flutter widget, in the format of the {@code appium-flutter-finder} libraries. The Flutter
 * plugin has no find command: the {@linkplain #getId() id} of a finder is the id of the element, and a finder is
 * also the argument of the {@code flutter:} scripts. A finder is plain immutable data, so it needs no driver:
 *
 * <pre>
 * var increment = FlutterFinder.byValueKey("increment");
 * flutter.waitFor(increment);
 * flutter.element(increment).click();
 * </pre>
 */
public final class FlutterFinder {
    private static final Gson JSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final Map<String, Object> description;
    private final String id;

    private FlutterFinder(Map<String, Object> description) {
        this.description = Collections.unmodifiableMap(description);
        this.id = ENCODER.encodeToString(JSON.toJson(description).getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, Object> of(String finderType) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("finderType", finderType);
        return map;
    }

    /**
     * Finds the widget by the value of its {@code ValueKey}.
     *
     * @param key the key value
     * @return the finder
     */
    public static FlutterFinder byValueKey(String key) {
        Map<String, Object> map = of("ByValueKey");
        map.put("keyValueString", requireNonNull(key, "The key"));
        map.put("keyValueType", "String");
        return new FlutterFinder(map);
    }

    /**
     * Finds the widget by the value of its {@code ValueKey<int>}.
     *
     * @param key the key value
     * @return the finder
     */
    public static FlutterFinder byValueKey(int key) {
        Map<String, Object> map = of("ByValueKey");
        map.put("keyValueString", key);
        map.put("keyValueType", "int");
        return new FlutterFinder(map);
    }

    /**
     * Finds the widgets that show exactly this text.
     *
     * @param text the text
     * @return the finder
     */
    public static FlutterFinder byText(String text) {
        Map<String, Object> map = of("ByText");
        map.put("text", requireNonNull(text, "The text"));
        return new FlutterFinder(map);
    }

    /**
     * Finds the widgets of this type.
     *
     * @param type the name of the widget class, e.g. {@code ElevatedButton}
     * @return the finder
     */
    public static FlutterFinder byType(String type) {
        Map<String, Object> map = of("ByType");
        map.put("type", requireNonNull(type, "The type"));
        return new FlutterFinder(map);
    }

    /**
     * Finds the widgets with this semantics label.
     *
     * @param label the exact label
     * @return the finder
     */
    public static FlutterFinder bySemanticsLabel(String label) {
        Map<String, Object> map = of("BySemanticsLabel");
        map.put("isRegExp", false);
        map.put("label", requireNonNull(label, "The label"));
        return new FlutterFinder(map);
    }

    /**
     * Finds the widgets whose semantics label matches the regular expression. The flags of the pattern are not
     * sent, only its source, which the app compiles as a Dart {@code RegExp}.
     *
     * @param label the pattern of the label
     * @return the finder
     */
    public static FlutterFinder bySemanticsLabel(Pattern label) {
        Map<String, Object> map = of("BySemanticsLabel");
        map.put("isRegExp", true);
        map.put("label", requireNonNull(label, "The label").pattern());
        return new FlutterFinder(map);
    }

    /**
     * Finds the widgets with this tooltip message.
     *
     * @param message the tooltip text
     * @return the finder
     */
    public static FlutterFinder byTooltip(String message) {
        Map<String, Object> map = of("ByTooltipMessage");
        map.put("text", requireNonNull(message, "The message"));
        return new FlutterFinder(map);
    }

    /**
     * Finds the back button of the page.
     *
     * @return the finder
     */
    public static FlutterFinder pageBack() {
        return new FlutterFinder(of("PageBack"));
    }

    /**
     * Finds the widgets that match {@code matching} below those that match {@code of}.
     *
     * @param of the finder of the ancestor widgets
     * @param matching the finder of the descendants
     * @return the finder
     */
    public static FlutterFinder descendant(FlutterFinder of, FlutterFinder matching) {
        return descendant(of, matching, false, false);
    }

    /**
     * Finds the widgets that match {@code matching} below those that match {@code of}.
     *
     * @param of the finder of the ancestor widgets
     * @param matching the finder of the descendants
     * @param matchRoot whether the widgets of {@code of} can match too
     * @param firstMatchOnly whether to return the first match only
     * @return the finder
     */
    public static FlutterFinder descendant(
            FlutterFinder of, FlutterFinder matching, boolean matchRoot, boolean firstMatchOnly) {
        return hierarchy("Descendant", of, matching, matchRoot, firstMatchOnly);
    }

    /**
     * Finds the widgets that match {@code matching} above those that match {@code of}.
     *
     * @param of the finder of the descendant widgets
     * @param matching the finder of the ancestors
     * @return the finder
     */
    public static FlutterFinder ancestor(FlutterFinder of, FlutterFinder matching) {
        return ancestor(of, matching, false, false);
    }

    /**
     * Finds the widgets that match {@code matching} above those that match {@code of}.
     *
     * @param of the finder of the descendant widgets
     * @param matching the finder of the ancestors
     * @param matchRoot whether the widgets of {@code of} can match too
     * @param firstMatchOnly whether to return the first match only
     * @return the finder
     */
    public static FlutterFinder ancestor(
            FlutterFinder of, FlutterFinder matching, boolean matchRoot, boolean firstMatchOnly) {
        return hierarchy("Ancestor", of, matching, matchRoot, firstMatchOnly);
    }

    private static FlutterFinder hierarchy(
            String type, FlutterFinder of, FlutterFinder matching, boolean matchRoot, boolean firstMatchOnly) {
        Map<String, Object> map = of(type);
        map.put("firstMatchOnly", String.valueOf(firstMatchOnly));
        map.put("matchRoot", String.valueOf(matchRoot));
        map.put("of", nested(requireNonNull(of, "The 'of' finder")));
        map.put("matching", nested(requireNonNull(matching, "The 'matching' finder")));
        return new FlutterFinder(map);
    }

    // Flutter decodes a nested finder as a Map<String, String>, so every value is a string
    private static String nested(FlutterFinder finder) {
        Map<String, String> strings = new LinkedHashMap<>();
        finder.description.forEach((key, value) -> strings.put(key, String.valueOf(value)));
        return JSON.toJson(strings);
    }

    /**
     * Returns the id of the finder: the base64url encoded JSON of its description. It is the id of the element
     * and the form in which the {@code flutter:} scripts take a finder.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the description of the finder, the JSON object that the id encodes.
     *
     * @return the unmodifiable map
     */
    public Map<String, Object> toMap() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof FlutterFinder && id.equals(((FlutterFinder) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FlutterFinder" + JSON.toJson(description);
    }
}
