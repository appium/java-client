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

package io.appium.java_client.plugins.storage;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The green path of the plugin against a real server: add, list, delete and reset (no session, no driver).
 */
class StorageE2eTest {
    private static AppiumDriverLocalService service;
    private static StorageClient storage;

    @BeforeAll
    static void startServer() {
        service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withArgument(GeneralServerFlag.USE_PLUGINS, "storage")
                .build();
        service.start();
        storage = new StorageClient(service.getUrl());
    }

    @AfterAll
    static void stopServer() {
        if (service != null) {
            service.stop();
        }
    }

    @Test
    void addsListsAndDeletesAFile(@TempDir Path dir) throws IOException {
        storage.reset();
        var file = Files.writeString(dir.resolve("hello.txt"), "hello storage");

        storage.add(file.toFile());
        List<StorageItem> items = storage.list();
        assertEquals(1, items.size());
        assertEquals("hello.txt", items.get(0).getName());
        assertEquals(Files.size(file), items.get(0).getSize());

        assertTrue(storage.delete("hello.txt"));
        assertTrue(storage.list().isEmpty());
    }

    @Test
    void resetRemovesAllFiles(@TempDir Path dir) throws IOException {
        storage.reset();
        storage.add(Files.writeString(dir.resolve("a.txt"), "a").toFile());
        storage.add(Files.writeString(dir.resolve("b.txt"), "b").toFile(), "renamed.txt");
        assertEquals(2, storage.list().size());

        storage.reset();

        assertTrue(storage.list().isEmpty());
    }
}
