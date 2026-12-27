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

package io.appium.java_client.service.local;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumDriverLocalServiceTest {
    private static final File JAVA = new File(System.getProperty("java.home"), "bin/java");
    // Answers /status, but only after 3 seconds if the file "busy" exists; the arguments are --port <port>
    private static final String SERVER = "var server = com.sun.net.httpserver.HttpServer.create("
            + "new java.net.InetSocketAddress(\"127.0.0.1\", Integer.parseInt(args[1])), 0);"
            + "var busy = new java.io.File(\"%s\");"
            + "server.createContext(\"/status\", exchange -> {"
            + "  if (busy.delete()) { try { Thread.sleep(3000); } catch (InterruptedException e) { } }"
            + "  exchange.sendResponseHeaders(200, -1); exchange.close(); });"
            + "server.start();";

    @TempDir
    Path tempDir;

    private final List<AppiumDriverLocalService> services = new ArrayList<>();

    @AfterEach
    void stopServices() {
        services.forEach(AppiumDriverLocalService::stop);
    }

    private AppiumServiceBuilder newBuilder(String body) throws IOException {
        var source = Files.writeString(tempDir.resolve("Main.java"),
                "public class Main { public static void main(String[] args) throws Exception { " + body + " } }");
        return new AppiumServiceBuilder().usingDriverExecutable(JAVA).withAppiumJS(source.toFile())
                .withIPAddress("127.0.0.1").usingAnyFreePort().withTimeout(Duration.ofSeconds(60));
    }

    private AppiumDriverLocalService build(AppiumServiceBuilder builder) {
        var service = builder.build();
        services.add(service);
        return service;
    }

    private String serverSource() {
        return String.format(SERVER, tempDir.resolve("busy").toString().replace("\\", "/"));
    }

    @Test
    void failsToStartIfAnotherServerListensAtTheSameAddress() throws IOException {
        var first = build(newBuilder(serverSource()));
        first.start();
        var second = build(newBuilder(serverSource()).usingPort(first.getUrl().getPort()));

        var error = assertThrows(AppiumServerHasNotBeenStartedLocallyException.class, second::start);

        assertTrue(error.getMessage().contains("another process already listens at " + first.getUrl()));
        assertTrue(first.isRunning());
    }

    @Test
    void failsToStartAsSoonAsTheServerProcessExits() throws IOException {
        var service = build(newBuilder("System.err.println(\"unrecognized arguments\"); System.exit(1);"));

        var error = assertTimeout(Duration.ofSeconds(30), () ->
                assertThrows(AppiumServerHasNotBeenStartedLocallyException.class, service::start));

        assertTrue(error.getMessage().contains("has exited before it started to listen"));
        assertTrue(error.getMessage().contains("unrecognized arguments"));
    }

    @Test
    void keepsTheServerProcessIfItIsTooBusyToAnswer() throws IOException {
        var service = build(newBuilder(serverSource()));
        service.start();
        Files.createFile(tempDir.resolve("busy"));

        service.start();

        assertTrue(service.isRunning());
        service.stop();
        // Fails with "Address already in use" if the server still runs
        new ServerSocket(service.getUrl().getPort(), 1, InetAddress.getByName("127.0.0.1")).close();
    }
}
