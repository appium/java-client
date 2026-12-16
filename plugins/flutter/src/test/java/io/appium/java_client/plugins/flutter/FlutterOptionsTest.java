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

import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.MutableCapabilities;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlutterOptionsTest {

    @Test
    void enabledSendsTrue() {
        assertEquals(Boolean.TRUE, FlutterOptions.enabled().toCapabilityValue());
        assertEquals(Boolean.TRUE, FlutterOptions.builder().build().toCapabilityValue());
    }

    @Test
    void sendsOnlyTheOptionsThatAreSet() {
        var options = FlutterOptions.builder()
                .vmServicePort(8283)
                .connectTimeout(Duration.ofSeconds(90))
                .isolateId("isolates/1")
                .appId("com.example.app")
                .initialContext(FlutterContext.NATIVE_APP)
                .adbPort(5038)
                .remoteAdbHost("adb.example.com")
                .build();

        assertEquals(Map.of(
                "vmServicePort", 8283,
                "connectTimeout", 90_000L,
                "isolateId", "isolates/1",
                "appId", "com.example.app",
                "initialContext", "NATIVE_APP",
                "adbPort", 5038,
                "remoteAdbHost", "adb.example.com"), options.toCapabilityValue());
    }

    @Test
    void appliesTheCapabilityToCapabilities() {
        var caps = new MutableCapabilities(new ImmutableCapabilities("appium:app", "/app.apk"));

        var result = FlutterOptions.builder().vmServiceUrl("ws://127.0.0.1:8283/ws").build().applyTo(caps);

        assertSame(caps, result);
        assertEquals(Map.of("vmServiceUrl", "ws://127.0.0.1:8283/ws"), caps.getCapability("appium:flutter"));
        assertEquals("/app.apk", caps.getCapability("appium:app"));

        FlutterOptions.enabled().applyTo(caps);
        assertEquals(Boolean.TRUE, caps.getCapability("appium:flutter"));
    }

    @Test
    void acceptsTheSchemesOfTheVmService() {
        var urls = List.of("ws://h:1/ws", "wss://h:1/ws", "http://h:1/", "https://h:1/", "WS://h:1/ws",
                "ws://127.0.0.1:8283/ws?token=a|b");
        for (var url : urls) {
            assertEquals(Map.of("vmServiceUrl", url),
                    FlutterOptions.builder().vmServiceUrl(url).build().toCapabilityValue());
        }
    }

    @Test
    void rejectsWhatThePluginRejects() {
        var builder = FlutterOptions.builder();
        assertThrows(IllegalArgumentException.class, () -> builder.vmServicePort(0));
        assertThrows(IllegalArgumentException.class, () -> builder.vmServicePort(65536));
        assertThrows(IllegalArgumentException.class, () -> builder.adbPort(-1));
        assertThrows(IllegalArgumentException.class, () -> builder.vmServiceUrl("ftp://host/"));
        assertThrows(IllegalArgumentException.class, () -> builder.vmServiceUrl("localhost:8283"));
        assertThrows(IllegalArgumentException.class, () -> builder.vmServiceUrl("not a url"));
        assertThrows(IllegalArgumentException.class, () -> builder.vmServiceUrl("://host"));
        assertThrows(IllegalArgumentException.class, () -> builder.connectTimeout(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> builder.isolateId(""));
        assertThrows(IllegalArgumentException.class, () -> builder.isolateId("  "));
        assertThrows(IllegalArgumentException.class, () -> builder.appId(" \t"));
        assertThrows(IllegalArgumentException.class, () -> builder.remoteAdbHost(" "));
        assertThrows(IllegalArgumentException.class,
                () -> builder.connectTimeout(Duration.ofSeconds(Long.MAX_VALUE)));
        assertThrows(NullPointerException.class, () -> builder.initialContext(null));
    }

    @Test
    void rejectsPortAndUrlTogether() {
        var builder = FlutterOptions.builder().vmServicePort(8283).vmServiceUrl("ws://127.0.0.1:8283/ws");
        assertThrows(IllegalStateException.class, builder::build);
    }
}
