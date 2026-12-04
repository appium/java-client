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


package io.appium.java_client.remote.options;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CapabilityReaderTest {
    private static CapabilityReader reader(Object... keysAndValues) {
        var caps = new MutableCapabilities();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            caps.setCapability((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return new CapabilityReader(caps);
    }

    @Test
    void looksUpThePlainAndThePrefixedNames() {
        assertEquals("a", reader("appium:name", "a").get("name", String.class).orElseThrow());
        assertEquals("b", reader("name", "b").get("name", String.class).orElseThrow());
        assertEquals("b", reader("name", "b", "appium:name", "a").get("name", String.class).orElseThrow());
        assertEquals("a", reader("appium:name", "a").get("appium:name", String.class).orElseThrow());
        assertTrue(reader("other", "a").get("name", String.class).isEmpty());
    }

    @Test
    void getsTypedValuesOnlyIfTheTypeMatches() {
        assertEquals(5, reader("n", 5).get("n", Integer.class).orElseThrow());
        assertTrue(reader("n", "5").get("n", Integer.class).isEmpty());
        assertEquals("5", reader("n", 5).get("n", String.class).orElseThrow());
        // the plain name has the wrong type, so the prefixed one is used
        assertEquals(7, reader("n", "x", "appium:n", 7).get("n", Integer.class).orElseThrow());
    }

    @Test
    void convertsBooleans() {
        assertTrue(reader("b", true).getBoolean("b").orElseThrow());
        assertTrue(reader("b", "TRUE").getBoolean("b").orElseThrow());
        assertEquals(false, reader("b", "yes").getBoolean("b").orElseThrow());
        assertTrue(reader().getBoolean("b").isEmpty());
    }

    @Test
    void convertsNumbers() {
        assertEquals(3, reader("n", 3L).getInteger("n").orElseThrow());
        assertEquals(3, reader("n", "3").getInteger("n").orElseThrow());
        assertEquals(4L, reader("n", 4).getLong("n").orElseThrow());
        assertEquals(1.5, reader("n", "1.5").getDouble("n").orElseThrow());
        assertEquals(2.0, reader("n", 2).getDouble("n").orElseThrow());
        assertThrows(NumberFormatException.class, () -> reader("n", "x").getInteger("n"));
        assertTrue(reader().getInteger("n").isEmpty());
    }

    @Test
    void convertsDurations() {
        assertEquals(Duration.ofMillis(1500), reader("d", 1500).getDuration("d").orElseThrow());
        assertEquals(Duration.ofSeconds(2), reader("d", "2").getDuration("d", Duration::ofSeconds).orElseThrow());
        assertTrue(reader().getDuration("d").isEmpty());
    }

    @Test
    void convertsUrls() throws MalformedURLException {
        var url = new URL("http://localhost:4723");
        assertEquals(url, reader("u", "http://localhost:4723").getUrl("u").orElseThrow());
        assertEquals(url, reader("u", url).getUrl("u").orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> reader("u", "not a url").getUrl("u"));
    }

    @Test
    void readsPlainMapsByTheExactNames() {
        var reader = new CapabilityReader(Map.of("launchDisplayId", "2", "appium:foo", 1));
        assertEquals(2, reader.getInteger("launchDisplayId").orElseThrow());
        assertTrue(reader.getInteger("other").isEmpty());
        // no appium: fallback for plain maps
        assertTrue(reader.getInteger("foo").isEmpty());
        assertEquals(1, reader.getInteger("appium:foo").orElseThrow());
    }

    @Test
    void acceptsPrefixedNamesInTypedGetters() {
        var reader = reader("appium:flag", "true", "appium:n", 5);
        assertTrue(reader.getBoolean("appium:flag").orElseThrow());
        assertTrue(reader.getBoolean("flag").orElseThrow());
        assertEquals(5, reader.getInteger("appium:n").orElseThrow());
    }

    @Test
    void rejectsNullSources() {
        assertThrows(NullPointerException.class, () -> new CapabilityReader((Capabilities) null));
        assertThrows(NullPointerException.class, () -> new CapabilityReader((Map<String, ?>) null));
    }

    @Test
    void readsImmutableCapabilities() {
        var reader = new CapabilityReader(new ImmutableCapabilities("appium:newCommandTimeout", 60));
        assertEquals(60, reader.getInteger("newCommandTimeout").orElseThrow());
    }
}
