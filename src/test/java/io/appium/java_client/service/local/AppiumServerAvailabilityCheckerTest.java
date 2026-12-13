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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumServerAvailabilityCheckerTest {
    private final AppiumServerAvailabilityChecker checker = new AppiumServerAvailabilityChecker();

    private static HttpServer startServer(int statusCode, String body) throws IOException {
        byte[] bytes = body == null ? null : body.getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/status", exchange -> {
            exchange.sendResponseHeaders(statusCode, bytes == null ? -1 : bytes.length);
            if (bytes != null) {
                try (var os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
            exchange.close();
        });
        server.start();
        return server;
    }

    private AppiumServerAvailabilityChecker.ConnectionError expectConnectionError(
            int statusCode, String body
    ) throws Exception {
        HttpServer server = startServer(statusCode, body);
        try {
            URL url = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/status").toURL();
            return assertThrows(
                    AppiumServerAvailabilityChecker.ConnectionError.class,
                    () -> checker.waitUntilAvailable(url, Duration.ofSeconds(2))
            );
        } finally {
            server.stop(0);
        }
    }

    private static Optional<String> payloadOf(URL url, InputStream is) {
        return new AppiumServerAvailabilityChecker.ConnectionError(url, 500, is).getPayload();
    }

    private static InputStream utf8(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void handlesOkBodylessErrorsAndTailTruncation() throws Exception {
        HttpServer okServer = startServer(200, "{\"value\":{\"ready\":true}}");
        try {
            URL url = URI.create("http://127.0.0.1:" + okServer.getAddress().getPort() + "/status").toURL();
            assertTrue(checker.waitUntilAvailable(url, Duration.ofSeconds(2)));
        } finally {
            okServer.stop(0);
        }

        var bodyless = expectConnectionError(503, null);
        assertEquals(503, bodyless.getResponseCode());
        assertEquals(Optional.empty(), bodyless.getPayload());

        assertEquals(Optional.of("starting"), expectConnectionError(202, "starting").getPayload());
        assertEquals(Optional.of("line 1\nline 2\nline 3"),
                expectConnectionError(500, "line 1\nline 2\nline 3\n").getPayload());

        String tail = "B".repeat(500);
        assertEquals(Optional.of("…" + "A".repeat(524) + tail),
                expectConnectionError(500, "A".repeat(1000) + tail).getPayload());

        String line2 = "2".repeat(600);
        String line3 = "3".repeat(100);
        assertEquals(Optional.of("…" + line2 + "\n" + line3),
                expectConnectionError(500, "1".repeat(600) + "\n" + line2 + "\n" + line3).getPayload());
    }

    @Test
    void handlesConnectionErrorStreamBoundariesAndFailures() throws Exception {
        URL url = URI.create("http://127.0.0.1:4723/status").toURL();
        assertEquals(Optional.empty(), payloadOf(url, null));
        assertEquals(Optional.empty(), payloadOf(url, utf8("   \n\t\n ")));

        String exact = "X".repeat(1024);
        assertEquals(Optional.of(exact), payloadOf(url, utf8(exact)));
        assertEquals(Optional.of(exact), payloadOf(url, utf8("   \n" + exact)));
        assertEquals(Optional.of("…" + exact), payloadOf(url, utf8("Y" + exact)));
        assertEquals(Optional.of("…" + exact), payloadOf(url, utf8("Y" + exact + "\n\n")));

        InputStream failing = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("stream failure");
            }
        };
        assertEquals(Optional.empty(), payloadOf(url, failing));
    }
}
