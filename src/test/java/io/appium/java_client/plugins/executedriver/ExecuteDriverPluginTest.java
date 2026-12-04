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

package io.appium.java_client.plugins.executedriver;

import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.CanAddCommands;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.MobileCommand;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.remote.AppiumW3CHttpCommandCodec;
import io.appium.java_client.remote.Command;
import io.appium.java_client.remote.Response;
import io.appium.java_client.remote.SessionId;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriverException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecuteDriverPluginTest {

    private static class FakeDriver implements ExecutesMethod, CanAddCommands {
        private final Map<String, AppiumCommandInfo> commands = new HashMap<>();
        private final List<String> calls = new ArrayList<>();
        private final List<Map<String, ?>> parameters = new ArrayList<>();

        @Override
        public Response execute(String driverCommand, Map<String, ?> params) {
            calls.add(driverCommand);
            parameters.add(params);
            Response response = new Response();
            response.setValue(Map.of("result", "done", "logs", Map.of("warn", List.of("careful"))));
            return response;
        }

        @Override
        public Response execute(String driverCommand) {
            return execute(driverCommand, Map.of());
        }

        @Override
        public void addCommands(Map<String, AppiumCommandInfo> toAdd, CommandClashPolicy policy) {
            toAdd.forEach((name, info) -> {
                AppiumCommandInfo known = commands.putIfAbsent(name, info);
                if (known != null && !known.equals(info) && policy == CommandClashPolicy.FAIL) {
                    throw new IllegalArgumentException("clash: " + name);
                }
            });
        }
    }

    @Test
    void registersTheCommandOfThePlugin() {
        FakeDriver driver = new FakeDriver();
        new ExecuteDriverPlugin<>(driver);

        assertEquals(MobileCommand.postC("/session/:sessionId/appium/execute_driver"),
                driver.commands.get("executeDriverScript"));
    }

    @Test
    void theRegisteredRouteReachesTheServerRoute() {
        AppiumCommandInfo info = ExecuteDriverCommands.COMMANDS.get(ExecuteDriverCommands.EXECUTE_DRIVER_SCRIPT);
        AppiumW3CHttpCommandCodec codec = new AppiumW3CHttpCommandCodec();
        codec.defineCommand(ExecuteDriverCommands.EXECUTE_DRIVER_SCRIPT, info.getMethod(), info.getUrl());

        var request = codec.encode(
                new Command(new SessionId("s1"), ExecuteDriverCommands.EXECUTE_DRIVER_SCRIPT, Map.of()));
        assertEquals("/session/s1/appium/execute_driver", request.getUri());
        assertEquals(HttpMethod.POST, request.getMethod());
    }

    @Test
    void keepsTheExactDriverType() {
        FakeDriver driver = new FakeDriver();

        assertSame(driver, new ExecuteDriverPlugin<>(driver).driver());
    }

    @Test
    void executesAScriptThroughTheDriver() {
        FakeDriver driver = new FakeDriver();
        ScriptValue value = new ExecuteDriverPlugin<>(driver).executeDriverScript("return 1;",
                new ScriptOptions().withTimeout(5000).withScriptType(ScriptType.WEBDRIVERIO));

        assertEquals("done", value.getResult());
        assertEquals(List.of("careful"), value.getLogs().get("warn"));
        assertEquals(List.of("executeDriverScript"), driver.calls);
        Map<String, ?> params = driver.parameters.get(0);
        assertEquals("return 1;", params.get("script"));
        assertEquals(5000L, params.get("timeout"));
        assertEquals("webdriverio", params.get("type"));
    }

    @Test
    void failsWhenTheDriverKnowsTheCommandWithAnotherRoute() {
        FakeDriver driver = new FakeDriver();
        driver.commands.put("executeDriverScript", MobileCommand.postC("/session/:sessionId/other"));

        assertThrows(IllegalArgumentException.class, () -> new ExecuteDriverPlugin<>(driver));
    }

    @Test
    void registersTheSameCommandTwiceWithoutAClash() {
        FakeDriver driver = new FakeDriver();
        new ExecuteDriverPlugin<>(driver);
        AppiumCommandInfo registered = driver.commands.get("executeDriverScript");

        new ExecuteDriverPlugin<>(driver);

        assertEquals(1, driver.commands.size());
        assertSame(registered, driver.commands.get("executeDriverScript"));
    }

    @Test
    void failsWithAHintWhenTheResponseIsNotAMap() {
        FakeDriver driver = new FakeDriver() {
            @Override
            public Response execute(String driverCommand, Map<String, ?> params) {
                return new Response();
            }
        };

        WebDriverException e = assertThrows(WebDriverException.class,
                () -> new ExecuteDriverPlugin<>(driver).executeDriverScript("return 1;"));
        assertTrue(e.getMessage().contains("execute_driver_script"), e.getMessage());
    }

    @Test
    void usesEmptyLogsWhenTheServerSendsNone() {
        FakeDriver driver = new FakeDriver() {
            @Override
            public Response execute(String driverCommand, Map<String, ?> params) {
                Response response = new Response();
                response.setValue(Map.of("result", 1));
                return response;
            }
        };

        ScriptValue value = new ExecuteDriverPlugin<>(driver).executeDriverScript("return 1;");
        assertEquals(1, value.getResult());
        assertEquals(Map.of(), value.getLogs());
    }
}
