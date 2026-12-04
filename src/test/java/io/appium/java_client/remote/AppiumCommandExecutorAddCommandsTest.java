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

package io.appium.java_client.remote;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.MobileCommand;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumCommandExecutorAddCommandsTest {
    private static final AppiumCommandInfo COMPARE = MobileCommand.postC("/session/:sessionId/appium/compare");
    private static final AppiumCommandInfo OTHER = MobileCommand.getC("/session/:sessionId/appium/other");

    private static AppiumCommandExecutor createExecutor() {
        try {
            return new AppiumCommandExecutor(MobileCommand.commandRepository,
                    AppiumClientConfig.defaultConfig().baseUrl(new URL("http://localhost:4723")));
        } catch (MalformedURLException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void addsNewCommands() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("plugin", COMPARE), CommandClashPolicy.FAIL);

        assertEquals(COMPARE, executor.getAdditionalCommands().get("plugin"));
        assertEquals(MobileCommand.commandRepository.get("getSettings"),
                executor.getAdditionalCommands().get("getSettings"));
    }

    @Test
    void ignoresTheSameDefinitionWithAnyPolicy() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("plugin", COMPARE), CommandClashPolicy.FAIL);

        for (CommandClashPolicy policy : CommandClashPolicy.values()) {
            executor.addCommands(Map.of("plugin", MobileCommand.postC("/session/:sessionId/appium/compare")), policy);
            assertEquals(COMPARE, executor.getAdditionalCommands().get("plugin"));
        }
    }

    @Test
    void keepsTheKnownCommandOnAClashByDefault() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("plugin", COMPARE));
        executor.addCommands(Map.of("plugin", OTHER, "another", OTHER));

        assertEquals(COMPARE, executor.getAdditionalCommands().get("plugin"));
        assertEquals(OTHER, executor.getAdditionalCommands().get("another"));
    }

    @Test
    void replacesTheKnownCommandWhenAsked() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("plugin", COMPARE));
        executor.addCommands(Map.of("plugin", OTHER), CommandClashPolicy.REPLACE);

        assertEquals(OTHER, executor.getAdditionalCommands().get("plugin"));
    }

    @Test
    void failsOnAClashAndAddsNothing() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("plugin", COMPARE));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> executor.addCommands(
                Map.of("plugin", OTHER, "another", OTHER), CommandClashPolicy.FAIL));

        assertTrue(e.getMessage().contains("'plugin'"), e.getMessage());
        assertEquals(COMPARE, executor.getAdditionalCommands().get("plugin"));
        assertNull(executor.getAdditionalCommands().get("another"));
    }

    @Test
    void protectsTheCoreCommandsByDefault() {
        AppiumCommandExecutor executor = createExecutor();
        AppiumCommandInfo core = MobileCommand.commandRepository.get("getSettings");
        executor.addCommands(Map.of("getSettings", OTHER));

        assertEquals(core, executor.getAdditionalCommands().get("getSettings"));
    }

    @Test
    void protectsTheStandardCommandsUnlessReplaceIsAsked() {
        AppiumCommandExecutor executor = createExecutor();
        executor.addCommands(Map.of("getTitle", OTHER));
        assertFalse(executor.getAdditionalCommands().containsKey("getTitle"));

        assertThrows(IllegalArgumentException.class,
                () -> executor.addCommands(Map.of("getTitle", OTHER), CommandClashPolicy.FAIL));

        executor.addCommands(Map.of("getTitle", OTHER), CommandClashPolicy.REPLACE);
        assertEquals(OTHER, executor.getAdditionalCommands().get("getTitle"));
    }

    @Test
    void definesTheCommandsInTheRunningSessionAndInTheNextOnes() {
        AppiumCommandExecutor executor = createExecutor();
        AppiumW3CHttpCommandCodec codec = new AppiumW3CHttpCommandCodec();
        executor.setCommandCodec(codec);
        assertFalse(codec.isSupported("plugin"));

        executor.addCommands(Map.of("plugin", COMPARE));
        assertTrue(codec.isSupported("plugin"));

        AppiumW3CHttpCommandCodec next = new AppiumW3CHttpCommandCodec();
        executor.setCommandCodec(next);
        executor.refreshAdditionalCommands();
        assertTrue(next.isSupported("plugin"));
    }

    @Test
    void rejectsNullCommands() {
        AppiumCommandExecutor executor = createExecutor();
        HashMap<String, AppiumCommandInfo> commands = new HashMap<>();
        commands.put("plugin", null);

        assertThrows(NullPointerException.class, () -> executor.addCommands(commands));
    }
}
