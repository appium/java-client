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

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.internal.Strings;
import io.appium.java_client.ws.StringWebSocketClient;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Shared endpoint resolution and WebSocket startup helpers for device log broadcast listeners.
 *
 * @deprecated The logs broadcasting web socket of the Appium drivers is deprecated and will be removed
 *     together with this API. Subscribe to the BiDi {@code log.entryAdded} event instead, see the
 *     <a href="https://github.com/appium/java-client/blob/master/docs/selenium-bridge.md#bidi">Selenium
 *     bridge documentation</a>.
 */
@NullMarked
@Deprecated(since = "11.1.0", forRemoval = true)
@SuppressWarnings("removal")
public final class LogBroadcastEndpoints {
    private LogBroadcastEndpoints() {
    }

    /**
     * Returns the current Appium server URL for {@code driver}, throwing if it is unset.
     *
     * @param driver the driver whose command executor holds the server address
     * @return the current Appium server URL
     */
    @Deprecated(since = "11.1.0", forRemoval = true)
    public static URL requireServerUrl(ExecutesMethod driver) {
        AppiumRemoteWebDriver remoteWebDriver = (AppiumRemoteWebDriver) driver;
        URL serverUrl = ((AppiumCommandExecutor) remoteWebDriver.getCommandExecutor()).getAddressOfRemoteServer();
        if (serverUrl == null) {
            throw new IllegalArgumentException("The Appium server address is not set");
        }
        return serverUrl;
    }

    /**
     * Starts server-side log streaming and connects the WebSocket client to the broadcast endpoint.
     * Uses the currently connected server scheme when {@code host} and {@code port} match
     * {@link AppiumCommandExecutor#getAddressOfRemoteServer()}, or the executor's initial server URL
     * scheme otherwise (defaulting to {@code ws} if unset).
     *
     * @param driver the driver executing {@code mobile: startLogsBroadcast}
     * @param clientSupplier supplier for the target WebSocket client, invoked after starting server streaming
     * @param host the target WebSocket host
     * @param port the target WebSocket port, or a negative value to omit the port
     * @param deviceLogType the log endpoint suffix (such as {@code logcat} or {@code syslog})
     */
    @Deprecated(since = "11.1.0", forRemoval = true)
    public static void startBroadcast(
            ExecutesMethod driver,
            Supplier<StringWebSocketClient> clientSupplier,
            String host,
            int port,
            String deviceLogType
    ) {
        var remoteWebDriver = (AppiumRemoteWebDriver) driver;
        var executor = (AppiumCommandExecutor) remoteWebDriver.getCommandExecutor();
        URL connectedServerUrl = executor.getAddressOfRemoteServer();
        URL schemeSource = matchesConnectedServer(connectedServerUrl, host, port)
                ? connectedServerUrl
                : executor.getInitialServerUrl();
        URI endpoint = buildBroadcastUri(
                schemeSource,
                host,
                port,
                remoteWebDriver.getSessionId(),
                deviceLogType
        );
        CommandExecutionHelper.executeScript(driver, "mobile: startLogsBroadcast");
        clientSupplier.get().connect(endpoint);
    }

    private static boolean matchesConnectedServer(
            @Nullable URL connectedServerUrl,
            @Nullable String host,
            int port
    ) {
        if (connectedServerUrl == null || host == null || host.isBlank()) {
            return false;
        }
        return Strings.formatHost(host).equalsIgnoreCase(connectedServerUrl.getHost())
                && effectivePort(port, connectedServerUrl)
                        == effectivePort(connectedServerUrl.getPort(), connectedServerUrl);
    }

    private static int effectivePort(int port, URL url) {
        return port < 0 ? url.getDefaultPort() : port;
    }

    @Deprecated(since = "11.1.0", forRemoval = true)
    static URI buildBroadcastUri(
            @Nullable URL serverUrl,
            String host,
            int port,
            @Nullable SessionId sessionId,
            String deviceLogType
    ) {
        String protocol = serverUrl == null ? null : serverUrl.getProtocol();
        String scheme = "https".equalsIgnoreCase(protocol) || "wss".equalsIgnoreCase(protocol) ? "wss" : "ws";
        String validatedHost = requireNonNull(host, "Host");
        if (validatedHost.isBlank()) {
            throw new IllegalArgumentException("Host must not be blank");
        }
        String path = "/ws/session/" + sessionId + "/appium/device/" + deviceLogType;
        int normalizedPort = port < 0 ? -1 : port;
        try {
            URI endpoint = new URI(
                    scheme,
                    null,
                    Strings.formatHost(validatedHost),
                    normalizedPort,
                    path,
                    null,
                    null
            );
            if (endpoint.getHost() == null
                    || endpoint.getPort() != normalizedPort
                    || endpoint.getRawUserInfo() != null
                    || endpoint.getRawQuery() != null
                    || endpoint.getRawFragment() != null
                    || !path.equals(endpoint.getPath())) {
                throw new IllegalArgumentException("Cannot build the log broadcast web socket endpoint");
            }
            return endpoint;
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Cannot build the log broadcast web socket endpoint", e);
        }
    }
}
