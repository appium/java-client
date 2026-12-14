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

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumServerAvailabilityCheckerTest {
    private final AppiumServerAvailabilityChecker checker = new AppiumServerAvailabilityChecker();

    private static HttpServer startServer(int statusCode, String body) throws IOException {
        byte[] bytes = body == null ? null : body.getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/status", ex -> {
            ex.sendResponseHeaders(statusCode, bytes == null ? -1 : bytes.length);
            if (bytes != null) {
                ex.getResponseBody().write(bytes);
            }
            ex.close();
        });
        server.start();
        return server;
    }

    private static URL statusUrl(int port) throws Exception {
        return URI.create("http://127.0.0.1:" + port + "/status").toURL();
    }

    private static Optional<String> payloadOf(InputStream is) throws Exception {
        return new AppiumServerAvailabilityChecker.ConnectionError(statusUrl(4723), 500, is).getPayload();
    }

    private static InputStream utf8(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void returnsTrueOnHttpOk() throws Exception {
        HttpServer server = startServer(200, "{\"value\":{\"ready\":true}}");
        try {
            assertTrue(checker.waitUntilAvailable(statusUrl(server.getAddress().getPort()), Duration.ofSeconds(2)));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void throwsConnectionTimeoutWhenServerDoesNotRespond() throws Exception {
        try (var socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            var timeout = Duration.ofMillis(100);
            var error = assertThrows(AppiumServerAvailabilityChecker.ConnectionTimeout.class,
                    () -> checker.waitUntilAvailable(statusUrl(socket.getLocalPort()), timeout));
            assertEquals(timeout, error.getTimeout());
            assertNotNull(error.getCause());
        }
    }

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
        "503, NULL, NULL", "202, starting, starting",
        "500, 'line 1\nline 2\nline 3\n', 'line 1\nline 2\nline 3'", "500, 'café error 🚀', 'café error 🚀'"
    })
    void readsStatusErrorPayloads(int code, String body, String expected) throws Exception {
        HttpServer server = startServer(code, body);
        try {
            var error = assertThrows(AppiumServerAvailabilityChecker.ConnectionError.class,
                    () -> checker.waitUntilAvailable(statusUrl(server.getAddress().getPort()), Duration.ofSeconds(2)));
            assertEquals(code, error.getResponseCode());
            assertEquals(Optional.ofNullable(expected), error.getPayload());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void truncatesLongPayloadsToTail() throws Exception {
        assertEquals(Optional.of("…" + "A".repeat(524) + "B".repeat(500)),
                payloadOf(utf8("A".repeat(1000) + "B".repeat(500))));
        assertEquals(Optional.of("…" + "1".repeat(322) + "\n" + "2".repeat(600) + "\n" + "3".repeat(100)),
                payloadOf(utf8("1".repeat(600) + "\n" + "2".repeat(600) + "\n" + "3".repeat(100))));
    }

    @Test
    void handlesNullBlankAndExactLengthPayloads() throws Exception {
        assertEquals(Optional.empty(), payloadOf(null));
        assertEquals(Optional.empty(), payloadOf(utf8(" \n\t ")));
        String exact = "X".repeat(1024);
        assertEquals(Optional.of(exact), payloadOf(utf8(exact)));
        assertEquals(Optional.of("…" + exact), payloadOf(utf8("Y" + exact)));
    }

    @Test
    void avoidsSplittingLeadingSurrogatePairOnTruncation() throws Exception {
        var payload = payloadOf(utf8("🚀".repeat(600) + "A")).orElseThrow();
        assertTrue(payload.startsWith("…🚀"));
        assertFalse(Character.isLowSurrogate(payload.charAt(1)));
        assertEquals("…" + "🚀".repeat(511) + "A", payload);
    }

    @Test
    void capsEndlessStreamAndStopsAtReadDeadline() throws Exception {
        assertEquals(Optional.of("…" + "A".repeat(1024)), payloadOf(new InputStream() {
            @Override public int read() {
                return 'A';
            }
        }));
        var elapsedNanos = new long[1];
        var slowStream = new InputStream() {
            @Override public int read() {
                return -1;
            }

            @Override public int read(byte[] b, int off, int len) {
                elapsedNanos[0] += Duration.ofMillis(20).toNanos();
                b[off] = 'B';
                return 1;
            }
        };
        var slowPayload = AppiumServerAvailabilityChecker.ConnectionError
                .readResponseStreamSafely(slowStream, Duration.ofMillis(50), () -> elapsedNanos[0]);
        assertEquals(Optional.of("BBB"), slowPayload);
    }

    @Test
    void returnsEmptyOnReadFailure() throws Exception {
        assertEquals(Optional.empty(), payloadOf(new InputStream() {
            @Override public int read() throws IOException {
                throw new IOException("fail");
            }
        }));
    }
}
