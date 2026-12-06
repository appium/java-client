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

package io.appium.java_client.internal.http;

import io.appium.java_client.http.ClientConfig;
import io.appium.java_client.http.ConnectionFailedException;
import io.appium.java_client.http.Filter;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.http.WebSocket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.Credentials;
import org.openqa.selenium.WebDriverException;

import javax.net.ssl.SSLContext;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdkWebSocketTest {
    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    private ServerSocket serverSocket;
    private final CompletableFuture<String> clientFrame = new CompletableFuture<>();
    private final CompletableFuture<String> handshakeHeaders = new CompletableFuture<>();
    private JdkHttpClient client;

    @BeforeEach
    void startServer() throws IOException {
        serverSocket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(this::serve, "test-websocket-server");
        thread.setDaemon(true);
        thread.start();
    }

    @AfterEach
    void stop() throws IOException {
        if (client != null) {
            client.close();
        }
        serverSocket.close();
    }

    private void serve() {
        try (Socket socket = serverSocket.accept()) {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            String request = readHeaders(in);
            handshakeHeaders.complete(request);
            String key = request.lines().filter(l -> l.toLowerCase().startsWith("sec-websocket-key:"))
                    .map(l -> l.substring(l.indexOf(':') + 1).trim()).findFirst().orElseThrow();
            String accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1")
                    .digest((key + GUID).getBytes(StandardCharsets.US_ASCII)));
            out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            writeFrame(out, 0x1, "hello from server".getBytes(StandardCharsets.UTF_8));
            clientFrame.complete(readTextFrame(new DataInputStream(in)));
            writeFrame(out, 0x8, new byte[]{0x03, (byte) 0xe8});
            out.flush();
            Thread.sleep(500);
        } catch (IOException | InterruptedException | NoSuchAlgorithmException e) {
            clientFrame.completeExceptionally(e);
        }
    }

    private static String readHeaders(InputStream in) throws IOException {
        var buffer = new ByteArrayOutputStream();
        while (!buffer.toString(StandardCharsets.US_ASCII).endsWith("\r\n\r\n")) {
            int b = in.read();
            if (b < 0) {
                break;
            }
            buffer.write(b);
        }
        return buffer.toString(StandardCharsets.US_ASCII);
    }

    private static void writeFrame(OutputStream out, int opcode, byte[] payload) throws IOException {
        out.write(0x80 | opcode);
        out.write(payload.length);
        out.write(payload);
        out.flush();
    }

    private static String readTextFrame(DataInputStream in) throws IOException {
        int first = in.readUnsignedByte();
        assertEquals(0x1, first & 0x0f);
        int length = in.readUnsignedByte() & 0x7f;
        byte[] mask = new byte[4];
        in.readFully(mask);
        byte[] payload = new byte[length];
        in.readFully(payload);
        for (int i = 0; i < length; i++) {
            payload[i] ^= mask[i % 4];
        }
        return new String(payload, StandardCharsets.UTF_8);
    }

    private ClientConfig config() {
        return config(Duration.ofSeconds(5), Duration.ofSeconds(5), Duration.ofSeconds(5));
    }

    private ClientConfig config(Duration wsTimeout, Duration readTimeout, Duration connectionTimeout) {
        return config(URI.create("http://127.0.0.1:" + serverSocket.getLocalPort()),
                wsTimeout, readTimeout, connectionTimeout);
    }

    private ClientConfig config(URI uri, Duration wsTimeout, Duration readTimeout, Duration connectionTimeout) {
        return new ClientConfig() {
            @Override
            public URI baseUri() {
                return uri;
            }

            @Override
            public Duration connectionTimeout() {
                return connectionTimeout;
            }

            @Override
            public Duration readTimeout() {
                return readTimeout;
            }

            @Override
            public Duration wsTimeout() {
                return wsTimeout;
            }

            @Override
            public Filter filter() {
                return handler -> handler;
            }

            @Override
            public Proxy proxy() {
                return null;
            }

            @Override
            public Credentials credentials() {
                return null;
            }

            @Override
            public SSLContext sslContext() {
                return null;
            }

            @Override
            public String version() {
                return "HTTP_1_1";
            }
        };
    }

    @Test
    void exchangesTextMessagesAndReportsClose() throws Exception {
        BlockingQueue<String> received = new LinkedBlockingQueue<>();
        CompletableFuture<Integer> closeCode = new CompletableFuture<>();
        client = new JdkHttpClient(config());

        var listener = new WebSocket.Listener() {
            @Override
            public void onText(CharSequence data) {
                received.add(data.toString());
            }

            @Override
            public void onClose(int code, String reason) {
                closeCode.complete(code);
            }
        };

        WebSocket socket = client.openSocket(
                new HttpRequest(HttpMethod.GET, "/ws/path").setHeader("X-Test", "1"), listener);
        socket.sendText("hello from client");

        assertEquals("hello from server", received.poll(5, TimeUnit.SECONDS));
        assertEquals("hello from client", clientFrame.get(5, TimeUnit.SECONDS));
        assertEquals(1000, closeCode.get(5, TimeUnit.SECONDS));
        String headers = handshakeHeaders.get(5, TimeUnit.SECONDS);
        assertTrue(headers.startsWith("GET /ws/path HTTP/1.1"), headers);
        assertTrue(headers.toLowerCase().contains("x-test: 1"), headers);
    }

    /** A socket whose close frame fails, as if the JDK had answered a close frame of the server meanwhile. */
    private static final class FailingCloseSocket implements java.net.http.WebSocket {
        private final boolean outputClosedAfterFailure;
        private int outputClosedChecks;

        FailingCloseSocket(boolean outputClosedAfterFailure) {
            this.outputClosedAfterFailure = outputClosedAfterFailure;
        }

        @Override
        public CompletableFuture<java.net.http.WebSocket> sendClose(int statusCode, String reason) {
            return CompletableFuture.failedFuture(new IOException("Output closed"));
        }

        // Open when the client looks first, closed (or not) when it looks again after the failure
        @Override
        public boolean isOutputClosed() {
            return outputClosedChecks++ > 0 && outputClosedAfterFailure;
        }

        @Override
        public CompletableFuture<java.net.http.WebSocket> sendText(CharSequence data, boolean last) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletableFuture<java.net.http.WebSocket> sendBinary(ByteBuffer data, boolean last) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletableFuture<java.net.http.WebSocket> sendPing(ByteBuffer message) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletableFuture<java.net.http.WebSocket> sendPong(ByteBuffer message) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void request(long n) {
        }

        @Override
        public String getSubprotocol() {
            return "";
        }

        @Override
        public boolean isInputClosed() {
            return true;
        }

        @Override
        public void abort() {
        }
    }

    @Test
    void closingASocketThatTheServerClosedMeanwhileIsNotAnError() {
        client = new JdkHttpClient(config());
        var socket = client.new JdkWebSocket(new FailingCloseSocket(true), CompletableFuture.completedFuture(1000));

        socket.close();
    }

    @Test
    void closingFailsWhenTheOutputIsStillOpen() {
        client = new JdkHttpClient(config());
        var socket = client.new JdkWebSocket(new FailingCloseSocket(false), CompletableFuture.completedFuture(1000));

        assertThrows(WebDriverException.class, socket::close);
    }

    @Test
    void failsIfTheServerDoesNotAcceptTheConnection() throws IOException {
        int port = serverSocket.getLocalPort();
        serverSocket.close();
        client = new JdkHttpClient(config());

        assertThrows(ConnectionFailedException.class,
                () -> client.openSocket(new HttpRequest(HttpMethod.GET, "http://127.0.0.1:" + port + "/ws"),
                        new WebSocket.Listener() { }));
    }

    static Stream<Arguments> handshakeTimeoutCases() {
        return Stream.of(
                Arguments.of("positive wsTimeout",
                        Duration.ofMillis(200), Duration.ofMinutes(5)),
                Arguments.of("zero wsTimeout falls back to readTimeout",
                        Duration.ZERO, Duration.ofMillis(200)),
                Arguments.of("negative wsTimeout falls back to readTimeout",
                        Duration.ofMillis(-100), Duration.ofMillis(200))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("handshakeTimeoutCases")
    void timesOutWhenHandshakeDoesNotComplete(String description, Duration wsTimeout,
                                              Duration readTimeout) throws Exception {
        try (ServerSocket stallServer = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread thread = new Thread(() -> {
                try (Socket ignored = stallServer.accept()) {
                    Thread.sleep(10_000);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } catch (IOException ignored) {
                    // Closed when stallServer closes
                }
            });
            thread.setDaemon(true);
            thread.start();

            try {
                client = new JdkHttpClient(config(
                        URI.create("http://127.0.0.1:" + stallServer.getLocalPort()),
                        wsTimeout, readTimeout, Duration.ofSeconds(10)));

                long startNanos = System.nanoTime();
                ConnectionFailedException ex = assertThrows(ConnectionFailedException.class,
                        () -> client.openSocket(
                                new HttpRequest(HttpMethod.GET, "/ws"), new WebSocket.Listener() { }));
                long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

                assertTrue(ex.getMessage().contains("initial request timeout"),
                        "Expected timeout message, got: " + ex.getMessage());
                assertTrue(elapsedMillis >= 150,
                        "Should wait at least 150ms, took " + elapsedMillis + "ms");
                assertTrue(elapsedMillis < 3000,
                        "Should time out near the effective timeout, took " + elapsedMillis + "ms");
            } finally {
                thread.interrupt();
            }
        }
    }
}
