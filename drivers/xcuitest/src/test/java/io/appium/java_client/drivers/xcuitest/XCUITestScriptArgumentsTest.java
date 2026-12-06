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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pins the {@code mobile:} script and the arguments of every command that the driver sends to the server.
 * The numbers are doubles because the stub parses the request body as generic JSON.
 */
class XCUITestScriptArgumentsTest {
    private final StubAppiumServer server = new StubAppiumServer("iOS");

    @AfterEach
    void stopServer() {
        server.close();
    }

    private static final class Case {
        private final String name;
        private final Consumer<XCUITestDriver> call;
        private final String script;
        private final Map<String, Object> args;

        Case(String name, Consumer<XCUITestDriver> call, String script, Map<String, Object> args) {
            this.name = name;
            this.call = call;
            this.script = script;
            this.args = args;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static Case of(String name, Consumer<XCUITestDriver> call, String script, Map<String, Object> args) {
        return new Case(name, call, script, args);
    }

    private static URL url(String value) {
        try {
            return new URL(value);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
    }

    static Stream<Case> commands() {
        return Stream.of(
                of("lockDevice", XCUITestDriver::lockDevice, "mobile: lock", Map.of("seconds", 0.0)),
                of("lockDevice(duration)", d -> d.lockDevice(Duration.ofSeconds(7)), "mobile: lock",
                        Map.of("seconds", 7.0)),
                of("runAppInBackground", d -> d.runAppInBackground(Duration.ofMillis(4500)), "mobile: backgroundApp",
                        Map.of("seconds", 4.5)),
                of("installApp", d -> d.installApp("/tmp/a.app"), "mobile: installApp",
                        Map.of("app", "/tmp/a.app", "appPath", "/tmp/a.app")),
                of("activateApp", d -> d.activateApp("com.foo"), "mobile: activateApp",
                        Map.of("bundleId", "com.foo", "appId", "com.foo")),
                of("getDeviceTime(format)", d -> d.getDeviceTime("YYYY"), "mobile: getDeviceTime",
                        Map.of("format", "YYYY")),
                of("getAppStringMap(language)", d -> d.getAppStringMap("en"), "mobile: getAppStrings",
                        Map.of("language", "en")),
                of("getAppStringMap(language, file)", d -> d.getAppStringMap("en", "f.strings"),
                        "mobile: getAppStrings", Map.of("language", "en", "stringFile", "f.strings")),
                of("pushFile", d -> d.pushFile("@com.foo/a.txt", "aGk=".getBytes()), "mobile: pushFile",
                        Map.of("remotePath", "@com.foo/a.txt", "payload", "aGk=")),
                of("hideKeyboard", XCUITestDriver::hideKeyboard, "mobile: hideKeyboard", Map.of()),
                of("hideKeyboard(key)", d -> d.hideKeyboard("done"), "mobile: hideKeyboard",
                        Map.of("keys", List.of("done"))),
                of("shake", XCUITestDriver::shake, "mobile: shake", Map.of()),
                of("performTouchID", d -> d.performTouchID(true), "mobile: sendBiometricMatch",
                        Map.of("type", "touchId", "match", true)),
                of("toggleTouchIDEnrollment", d -> d.toggleTouchIDEnrollment(false), "mobile: enrollBiometric",
                        Map.of("isEnabled", false)),
                of("setClipboardText", d -> d.setClipboardText("hi"), "mobile: setClipboard",
                        Map.of("contentType", "plaintext", "content", "aGk=")),
                of("setClipboardUrl", d -> d.setClipboardUrl(url("https://appium.io")), "mobile: setClipboard",
                        Map.of("contentType", "url", "content", "aHR0cHM6Ly9hcHBpdW0uaW8="))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("commands")
    void sendsTheScriptWithTheArguments(Case c) {
        var driver = new XCUITestDriver(server.url(), new XCUITestOptions());

        c.call.accept(driver);

        assertEquals("POST /session/s1/execute/sync", server.lastRequest());
        assertEquals(c.script, server.lastBody().get("script"));
        assertEquals(c.args.isEmpty() ? List.of() : List.of(c.args), server.lastBody().get("args"));
    }
}
