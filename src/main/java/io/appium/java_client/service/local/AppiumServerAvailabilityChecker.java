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

import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

/**
 * Checks the availability of an Appium server by polling its status endpoint.
 */
public class AppiumServerAvailabilityChecker {
    /**
     * Creates a new instance.
     */
    public AppiumServerAvailabilityChecker() {
    }

    private static final Duration CONNECT_TIMEOUT = Duration.ofMillis(500);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(1);
    private static final Duration MAX_POLL_INTERVAL = Duration.ofMillis(320);
    private static final Duration MIN_POLL_INTERVAL = Duration.ofMillis(10);

    /**
     * Verifies a possibility of establishing a connection
     * to a running Appium server.
     *
     * @param serverStatusUrl The URL of /status endpoint.
     * @param timeout Wait timeout. If the server responds with non-200 error
     *                code then we are not going to retry, but throw an exception
     *                immediately.
     * @return true in case of success
     * @throws InterruptedException If the API is interrupted
     * @throws ConnectionTimeout If it is not possible to successfully open
     *         an HTTP connection to the server's /status endpoint.
     * @throws ConnectionError If an HTTP connection was opened successfully,
     *         but non-200 error code was received.
     */
    public boolean waitUntilAvailable(URL serverStatusUrl, Duration timeout) throws InterruptedException {
        return waitUntilAvailable(serverStatusUrl, timeout, () -> true);
    }

    boolean waitUntilAvailable(
            URL serverStatusUrl, Duration timeout, BooleanSupplier isServerAlive) throws InterruptedException {
        var interval = MIN_POLL_INTERVAL;
        var start = Instant.now();
        IOException lastError = null;
        while (Duration.between(start, Instant.now()).compareTo(timeout) <= 0) {
            HttpURLConnection connection = null;
            try {
                connection = connectToUrl(serverStatusUrl);
                return checkResponse(connection);
            } catch (IOException e) {
                lastError = e;
            } finally {
                Optional.ofNullable(connection).ifPresent(HttpURLConnection::disconnect);
            }
            if (!isServerAlive.getAsBoolean()) {
                throw new ServerExited(lastError);
            }
            //noinspection BusyWait
            Thread.sleep(interval.toMillis());
            interval = interval.compareTo(MAX_POLL_INTERVAL) >= 0 ? interval : interval.multipliedBy(2);
        }
        throw new ConnectionTimeout(timeout, lastError);
    }

    boolean isListening(URL url) {
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress(url.getHost(), url.getPort()), (int) CONNECT_TIMEOUT.toMillis());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private HttpURLConnection connectToUrl(URL url) throws IOException {
        var connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout((int) CONNECT_TIMEOUT.toMillis());
        connection.setReadTimeout((int) READ_TIMEOUT.toMillis());
        connection.connect();
        return connection;
    }

    private boolean checkResponse(HttpURLConnection connection) throws IOException {
        var responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            return true;
        }
        var is = responseCode < HttpURLConnection.HTTP_BAD_REQUEST
                ? connection.getInputStream()
                : connection.getErrorStream();
        throw new ConnectionError(connection.getURL(), responseCode, is);
    }

    static class ServerExited extends RuntimeException {
        ServerExited(Throwable cause) {
            super(ServerExited.class.getSimpleName(), cause);
        }
    }

    /**
     * Thrown if the server status endpoint responds with an error.
     */
    @Getter
    public static class ConnectionError extends RuntimeException {
        private static final int MAX_PAYLOAD_LEN = 1024;
        private static final int MAX_READ_CHARS = 64 * 1024;
        private static final int READ_BUFFER_SIZE = 1024;
        private static final Duration MAX_READ_DURATION = Duration.ofSeconds(2);

        /** The server status URL. */
        private final URL statusUrl;
        /** The response code received from the status URL. */
        private final int responseCode;
        /** The tail of the first 64K chars of the response body, if any. */
        private final Optional<String> payload;

        /**
         * Thrown on server connection errors.
         *
         * @param statusUrl Appium server status URL.
         * @param responseCode The response code received from the URL above.
         * @param body The response body stream received from the URL above, or {@code null} if none.
         */
        public ConnectionError(URL statusUrl, int responseCode, @Nullable InputStream body) {
            super(ConnectionError.class.getSimpleName());
            this.statusUrl = statusUrl;
            this.responseCode = responseCode;
            this.payload = readResponseStreamSafely(body);
        }

        private static Optional<String> readResponseStreamSafely(@Nullable InputStream is) {
            return readResponseStreamSafely(is, MAX_READ_DURATION, System::nanoTime);
        }

        static Optional<String> readResponseStreamSafely(
                @Nullable InputStream is, Duration maxReadDuration, LongSupplier nanoTime) {
            if (is == null) {
                return Optional.empty();
            }
            var startNanos = nanoTime.getAsLong();
            var maxReadNanos = maxReadDuration.toNanos();
            try (var reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                var window = new StringBuilder(MAX_PAYLOAD_LEN * 2);
                var buffer = new char[READ_BUFFER_SIZE];
                var truncated = false;
                var totalRead = 0;
                int read;
                while (totalRead < MAX_READ_CHARS
                        && nanoTime.getAsLong() - startNanos < maxReadNanos
                        && (read = reader.read(buffer)) != -1) {
                    var toAppend = Math.min(read, MAX_READ_CHARS - totalRead);
                    window.append(buffer, 0, toAppend);
                    totalRead += toAppend;
                    if (window.length() > MAX_PAYLOAD_LEN) {
                        window.delete(0, window.length() - MAX_PAYLOAD_LEN);
                        if (window.length() > 0 && Character.isLowSurrogate(window.charAt(0))) {
                            window.deleteCharAt(0);
                        }
                        truncated = true;
                    }
                }
                var result = window.toString().trim();
                if (result.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(truncated ? "…" + result : result);
            } catch (IOException e) {
                return Optional.empty();
            }
        }
    }

    /**
     * Thrown if the server does not respond in time.
     */
    @Getter
    public static class ConnectionTimeout extends RuntimeException {
        /** The timeout value. */
        private final Duration timeout;

        /**
         * Thrown on server timeout errors.
         *
         * @param timeout Timeout value.
         * @param cause Timeout cause.
         */
        public ConnectionTimeout(Duration timeout, Throwable cause) {
            super(ConnectionTimeout.class.getSimpleName(), cause);
            this.timeout = timeout;
        }
    }
}
