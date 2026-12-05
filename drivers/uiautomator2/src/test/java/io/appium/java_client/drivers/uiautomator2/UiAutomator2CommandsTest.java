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

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pins the routes of the driver commands. Set GOLDEN_UPDATE=1 to regenerate the file.
 */
class UiAutomator2CommandsTest {
    private static final Path ROUTES = Path.of("src", "test", "resources", "command-routes.txt");

    @Test
    void routesOfTheCommandsDoNotChange() throws IOException {
        List<String> actual = UiAutomator2Commands.COMMANDS.entrySet().stream()
                .map(e -> e.getKey() + " " + e.getValue().getMethod() + " " + e.getValue().getUrl())
                .sorted()
                .collect(Collectors.toList());
        if ("1".equals(System.getenv("GOLDEN_UPDATE"))) {
            Files.write(ROUTES, actual);
        }
        assertEquals(Files.readAllLines(ROUTES), actual);
    }
}
