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

import io.appium.java_client.drivers.uiautomator2.nativekey.AndroidKey;
import io.appium.java_client.drivers.uiautomator2.nativekey.KeyEvent;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Pins the {@code mobile:} script and the arguments of every command that the driver sends to the server.
 * The numbers are doubles because the stub parses the request body as generic JSON.
 */
class UiAutomator2ScriptArgumentsTest {
    private final StubAppiumServer server = new StubAppiumServer("Android");

    @AfterEach
    void stopServer() {
        server.close();
    }

    private static final class Case {
        private final String name;
        private final Consumer<UiAutomator2Driver> call;
        private final String script;
        private final Map<String, Object> args;

        Case(String name, Consumer<UiAutomator2Driver> call, String script, Map<String, Object> args) {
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

    private static Case of(String name, Consumer<UiAutomator2Driver> call, String script, Map<String, Object> args) {
        return new Case(name, call, script, args);
    }

    static Stream<Case> commands() {
        return Stream.of(
                of("sendSMS", d -> d.sendSMS("+123", "hi"), "mobile: sendSms",
                        Map.of("phoneNumber", "+123", "message", "hi")),
                of("makeGsmCall", d -> d.makeGsmCall("+123", GsmCallActions.ACCEPT), "mobile: gsmCall",
                        Map.of("phoneNumber", "+123", "action", "accept")),
                of("setGsmSignalStrength", d -> d.setGsmSignalStrength(GsmSignalStrength.GOOD), "mobile: gsmSignal",
                        Map.of("strength", (double) GsmSignalStrength.GOOD.ordinal())),
                of("setGsmVoice", d -> d.setGsmVoice(GsmVoiceState.ROAMING), "mobile: gsmVoice",
                        Map.of("state", "roaming")),
                of("setNetworkSpeed", d -> d.setNetworkSpeed(NetworkSpeed.HSDPA), "mobile: networkSpeed",
                        Map.of("speed", "hsdpa")),
                of("setPowerCapacity", d -> d.setPowerCapacity(42), "mobile: powerCapacity",
                        Map.of("percent", 42.0)),
                of("setPowerAC", d -> d.setPowerAC(PowerACState.ON), "mobile: powerAc",
                        Map.of("state", "on")),
                of("fingerPrint", d -> d.fingerPrint(3), "mobile: fingerprint",
                        Map.of("fingerprintId", 3.0)),
                of("openNotifications", UiAutomator2Driver::openNotifications, "mobile: openNotifications", Map.of()),
                of("toggleLocationServices", UiAutomator2Driver::toggleLocationServices, "mobile: toggleGps",
                        Map.of()),
                of("hideKeyboard", UiAutomator2Driver::hideKeyboard, "mobile: hideKeyboard", Map.of()),
                of("lockDevice", UiAutomator2Driver::lockDevice, "mobile: lock", Map.of("seconds", 0.0)),
                of("lockDevice(duration)", d -> d.lockDevice(Duration.ofSeconds(7)), "mobile: lock",
                        Map.of("seconds", 7.0)),
                of("runAppInBackground", d -> d.runAppInBackground(Duration.ofMillis(4500)), "mobile: backgroundApp",
                        Map.of("seconds", 4.5)),
                of("installApp", d -> d.installApp("/tmp/a.apk"), "mobile: installApp",
                        Map.of("app", "/tmp/a.apk", "appPath", "/tmp/a.apk")),
                of("activateApp", d -> d.activateApp("com.foo"), "mobile: activateApp",
                        Map.of("bundleId", "com.foo", "appId", "com.foo")),
                of("getDeviceTime(format)", d -> d.getDeviceTime("YYYY"), "mobile: getDeviceTime",
                        Map.of("format", "YYYY")),
                of("getAppStringMap(language)", d -> d.getAppStringMap("en"), "mobile: getAppStrings",
                        Map.of("language", "en")),
                of("getAppStringMap(language, file)", d -> d.getAppStringMap("en", "f.xml"), "mobile: getAppStrings",
                        Map.of("language", "en", "stringFile", "f.xml")),
                of("pushFile", d -> d.pushFile("/sdcard/a.txt", "aGk=".getBytes()), "mobile: pushFile",
                        Map.of("remotePath", "/sdcard/a.txt", "payload", "aGk=")),
                of("setClipboardText(label)", d -> d.setClipboardText("lbl", "hi"), "mobile: setClipboard",
                        Map.of("label", "lbl", "contentType", "plaintext", "content", "aGk=")),
                of("setClipboardText", d -> d.setClipboardText("hi"), "mobile: setClipboard",
                        Map.of("contentType", "plaintext", "content", "aGk="))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("commands")
    void sendsTheScriptWithTheArguments(Case c) {
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());

        c.call.accept(driver);

        assertEquals("POST /session/s1/execute/sync", server.lastRequest());
        assertEquals(c.script, server.lastBody().get("script"));
        assertEquals(c.args.isEmpty() ? List.of() : List.of(c.args), server.lastBody().get("args"));
    }

    @Test
    void pressKeySendsTheKeyEvent() {
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());

        driver.pressKey(new KeyEvent(AndroidKey.ENTER));

        assertEquals("mobile: pressKey", server.lastBody().get("script"));
        var args = scriptArgs();
        assertEquals((double) AndroidKey.ENTER.getCode(), args.get("keycode"));
        assertFalse(args.containsKey("isLongPress"));
    }

    @Test
    void longPressKeyAddsTheLongPressFlag() {
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());

        driver.longPressKey(new KeyEvent(AndroidKey.SPACE));

        assertEquals("mobile: pressKey", server.lastBody().get("script"));
        var args = scriptArgs();
        assertEquals((double) AndroidKey.SPACE.getCode(), args.get("keycode"));
        assertEquals(true, args.get("isLongPress"));
    }

    @Test
    void replaceElementValueSendsTheElementId() {
        server.respond("POST /session/s1/element",
                "{\"value\":{\"element-6066-11e4-a52e-4f735466cecf\":\"el1\"}}");
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());
        var element = (AppiumWebElement) driver.findElement(By.id("edit"));

        driver.replaceElementValue(element, "new");

        assertEquals("mobile: replaceElementValue", server.lastBody().get("script"));
        assertEquals(Map.of("elementId", "el1", "text", "new"), scriptArgs());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> scriptArgs() {
        return ((List<Map<String, Object>>) server.lastBody().get("args")).get(0);
    }
}
