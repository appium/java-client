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
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlutterFinderTest {

    @SuppressWarnings("unchecked")
    private static Map<String, Object> decode(FlutterFinder finder) {
        var json = new String(Base64.getUrlDecoder().decode(finder.getId()), StandardCharsets.UTF_8);
        return new Gson().fromJson(json, Map.class);
    }

    // the ids of the Kotlin finder library
    @Test
    void encodesLikeTheFinderLibraries() {
        assertEquals("eyJmaW5kZXJUeXBlIjoiQnlUeXBlIiwidHlwZSI6Im15VGV4dCJ9", FlutterFinder.byType("myText").getId());
        assertEquals("eyJmaW5kZXJUeXBlIjoiQnlUb29sdGlwTWVzc2FnZSIsInRleHQiOiJteVRleHQifQ",
                FlutterFinder.byTooltip("myText").getId());
        assertEquals("eyJmaW5kZXJUeXBlIjoiUGFnZUJhY2sifQ", FlutterFinder.pageBack().getId());
        assertEquals("eyJmaW5kZXJUeXBlIjoiQnlTZW1hbnRpY3NMYWJlbCIsImlzUmVnRXhwIjpmYWxzZSwibGFiZWwiOiJzaW1wbGUifQ",
                FlutterFinder.bySemanticsLabel("simple").getId());
        assertEquals("eyJmaW5kZXJUeXBlIjoiQnlTZW1hbnRpY3NMYWJlbCIsImlzUmVnRXhwIjp0cnVlLCJsYWJlbCI6ImNvbXBsaWNhdGVkIn0",
                FlutterFinder.bySemanticsLabel(Pattern.compile("complicated")).getId());
        assertEquals("eyJmaW5kZXJUeXBlIjoiQnlWYWx1ZUtleSIsImtleVZhbHVlU3RyaW5nIjo0Miwia2V5VmFsdWVUeXBlIjoiaW50In0",
                FlutterFinder.byValueKey(42).getId());
    }

    @Test
    void describesTheLeafFinders() {
        assertEquals(Map.of("finderType", "ByValueKey", "keyValueString", "42", "keyValueType", "String"),
                decode(FlutterFinder.byValueKey("42")));
        assertEquals(Map.of("finderType", "ByText", "text", "Login & <go>"),
                decode(FlutterFinder.byText("Login & <go>")));
    }

    @Test
    void nestsTheFindersAsJsonStrings() {
        var finder = FlutterFinder.descendant(
                FlutterFinder.byType("ListView"), FlutterFinder.byText("Item"), true, false);

        var map = decode(finder);
        assertEquals("Descendant", map.get("finderType"));
        assertEquals("true", map.get("matchRoot"));
        assertEquals("false", map.get("firstMatchOnly"));
        assertEquals("{\"finderType\":\"ByType\",\"type\":\"ListView\"}", map.get("of"));
        assertEquals("{\"finderType\":\"ByText\",\"text\":\"Item\"}", map.get("matching"));

        var ancestor = FlutterFinder.ancestor(FlutterFinder.byText("Item"), FlutterFinder.byType("Card"));
        assertEquals("Ancestor", decode(ancestor).get("finderType"));
        assertEquals("false", decode(ancestor).get("matchRoot"));
    }

    @Test
    void nestsOnlyStringValues() {
        var key = FlutterFinder.byValueKey(42);
        var exact = FlutterFinder.bySemanticsLabel("Login");
        var regex = FlutterFinder.bySemanticsLabel(Pattern.compile("Log.*"));
        var keyJson = "{\"finderType\":\"ByValueKey\",\"keyValueString\":\"42\",\"keyValueType\":\"int\"}";
        var exactJson = "{\"finderType\":\"BySemanticsLabel\",\"isRegExp\":\"false\",\"label\":\"Login\"}";
        var regexJson = "{\"finderType\":\"BySemanticsLabel\",\"isRegExp\":\"true\",\"label\":\"Log.*\"}";

        var descendant = decode(FlutterFinder.descendant(key, exact));
        assertEquals(keyJson, descendant.get("of"));
        assertEquals(exactJson, descendant.get("matching"));
        var ancestor = decode(FlutterFinder.ancestor(regex, key));
        assertEquals(regexJson, ancestor.get("of"));
        assertEquals(keyJson, ancestor.get("matching"));
        // the standalone ids keep the typed values
        assertEquals(42.0, decode(key).get("keyValueString"));
        assertEquals(Boolean.TRUE, decode(regex).get("isRegExp"));
    }

    @Test
    void isAValue() {
        assertEquals(FlutterFinder.byText("a"), FlutterFinder.byText("a"));
        assertEquals(FlutterFinder.byText("a").hashCode(), FlutterFinder.byText("a").hashCode());
        assertNotEquals(FlutterFinder.byText("a"), FlutterFinder.byText("b"));
        assertThrows(UnsupportedOperationException.class, () -> FlutterFinder.byText("a").toMap().clear());
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> FlutterFinder.byText(null));
        assertThrows(NullPointerException.class, () -> FlutterFinder.descendant(null, FlutterFinder.pageBack()));
        assertThrows(NullPointerException.class, () -> FlutterFinder.ancestor(FlutterFinder.pageBack(), null));
    }
}
