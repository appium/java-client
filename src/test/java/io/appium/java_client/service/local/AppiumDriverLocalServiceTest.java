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

import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumDriverLocalServiceTest {
    private static final File JAVA = new File(System.getProperty("java.home"), "bin/java");
    // Answers after 3 seconds if the file "busy" exists, and with an error while the file "broken" exists.
    // The arguments are --port <port>
    private static final String SERVER = "var server = com.sun.net.httpserver.HttpServer.create("
            + "new java.net.InetSocketAddress(\"127.0.0.1\", Integer.parseInt(args[1])), 0);"
            + "var busy = new java.io.File(\"%1$s/busy\"); var broken = new java.io.File(\"%1$s/broken\");"
            + "server.createContext(\"/\", exchange -> {"
            + "  if (busy.delete()) { try { Thread.sleep(3000); } catch (InterruptedException e) { } }"
            + "  exchange.sendResponseHeaders(broken.exists() ? 500 : 200, 2);"
            + "  exchange.getResponseBody().write(\"{}\".getBytes()); exchange.close(); });"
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
        return String.format(SERVER, tempDir.toString().replace("\\", "/"));
    }

    @Test
    void warnsIfAnotherServerListensAtTheSameAddress() throws IOException {
        var first = build(newBuilder(serverSource()));
        first.start();
        var port = first.getUrl().getPort();
        var second = build(newBuilder(serverSource()).withIPAddress("0.0.0.0").usingPort(port)
                .withArgument(GeneralServerFlag.BASEPATH, "/wd/hub"));
        Files.createFile(tempDir.resolve("busy"));

        var log = new ByteArrayOutputStream();
        var originalErr = System.err;
        System.setErr(new PrintStream(log, true));
        try {
            second.start();
        } finally {
            System.setErr(originalErr);
        }

        assertTrue(log.toString().contains(
                "Another process already listens at http://127.0.0.1:" + port + "/wd/hub/"), log::toString);
        assertTrue(first.isRunning());
    }

    @Test
    void keepsTheServerProcessOfAnEarlierStartIfItAnswersWithAnError() throws IOException {
        var service = build(newBuilder(serverSource()));
        service.start();
        var broken = Files.createFile(tempDir.resolve("broken"));

        assertThrows(AppiumServerHasNotBeenStartedLocallyException.class, service::start);

        Files.delete(broken);
        assertTrue(service.isRunning());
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

    @Test
    void namesSlf4jLoggersAfterTheModulesOfTheServerLog() throws IOException, InterruptedException {
        // The server colors the prefixes by default and puts the session signature before the module.
        // A driver module ends with an instance id, and a plugin of a session names its driver too
        var loggersOfLines = new LinkedHashMap<String, String>();
        loggersOfLines.put("\u001b[38;5;112m[Appium]\u001b[0m Welcome to Appium v4.2.0", "appium.service.appium INFO");
        loggersOfLines.put("\u001b[38;5;32m[edec93be]\u001b[0m\u001b[38;5;166m[FakeDriver@a82b]\u001b[0m Started",
                "appium.service.fakedriver INFO");
        loggersOfLines.put("[debug] [FakeDriver@4c1e] Stopped", "appium.service.fakedriver DEBUG");
        loggersOfLines.put("[edec93be][FakePlugin@1a2b <FakeDriver@a82b>] Handled", "appium.service.fakeplugin INFO");
        loggersOfLines.put("[debug] [FakePlugin@5d6e <FakeDriver@4c1e>] Skipped", "appium.service.fakeplugin DEBUG");
        loggersOfLines.put("[user@example] Own prefix", "appium.service.user@example INFO");
        loggersOfLines.put("[edec93be][HTTP] --> GET /status", "appium.service.http INFO");
        loggersOfLines.put("[HTTP] <-- GET /status 200", "appium.service.http INFO");
        loggersOfLines.put("[debug] [ADB] Getting connected devices", "appium.service.adb DEBUG");
        loggersOfLines.put("[edec93be] has no module", "appium.service INFO");
        loggersOfLines.put("at a line [without] a module", "appium.service INFO");
        var printedLines = new StringBuilder();
        loggersOfLines.keySet().forEach(line -> printedLines
                .append("System.out.println(\"").append(line.replace("\u001b", "\\u001b")).append("\");"));
        var service = build(newBuilder(printedLines + serverSource()));
        var actualLoggers = new ConcurrentHashMap<String, String>();
        var allLinesLogged = new CountDownLatch(loggersOfLines.size());
        service.clearOutPutStreams();
        service.addSlf4jLogMessageConsumer((message, context) -> {
            if (loggersOfLines.containsKey(message.strip())
                    && actualLoggers.put(message.strip(), context.getName() + " " + context.getLevel()) == null) {
                allLinesLogged.countDown();
            }
        });

        service.start();

        assertTrue(allLinesLogged.await(30, TimeUnit.SECONDS), actualLoggers::toString);
        assertEquals(loggersOfLines, actualLoggers);
    }
}
