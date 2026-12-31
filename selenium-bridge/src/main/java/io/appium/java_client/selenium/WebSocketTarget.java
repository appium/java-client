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

package io.appium.java_client.selenium;

import io.appium.java_client.internal.DirectConnectUrlSafety;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.SessionNotCreatedException;

import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

/**
 * How far the {@code webSocketUrl} that the server returned can be trusted.
 */
enum WebSocketTarget {
    /** The host of the Appium server: connect with the credentials of the client. */
    SERVER_HOST,
    /** Another host: connect without the credentials. */
    OTHER_HOST,
    /** Do not connect. */
    REFUSED;

    static WebSocketTarget of(String webSocketUrl, @Nullable URI serverUrl) {
        URI target;
        try {
            target = new URI(webSocketUrl.trim());
        } catch (URISyntaxException e) {
            // Selenium does not connect to such URLs either
            return REFUSED;
        }
        var host = target.getHost();
        if (host == null) {
            return REFUSED;
        }
        var serverHost = serverUrl == null ? null : serverUrl.getHost();
        if (serverHost != null && (host.equalsIgnoreCase(serverHost) || isSameMachine(serverHost, host))) {
            return SERVER_HOST;
        }
        try {
            DirectConnectUrlSafety.requireSafeOverrideTarget(new URI("http", null, host, -1, null, null, null)
                    .toURL());
            return OTHER_HOST;
        } catch (SessionNotCreatedException | URISyntaxException | MalformedURLException e) {
            return REFUSED;
        }
    }

    // Appium advertises an address of its machine, which can differ from the one the client uses
    private static boolean isSameMachine(String serverHost, String host) {
        var server = resolve(serverHost);
        var target = resolve(host);
        return !server.isEmpty() && !target.isEmpty()
                && (server.containsAll(target) || areLocal(server) && areLocal(target));
    }

    private static List<InetAddress> resolve(String host) {
        try {
            return Arrays.asList(InetAddress.getAllByName(host));
        } catch (UnknownHostException e) {
            return List.of();
        }
    }

    private static boolean areLocal(List<InetAddress> addresses) {
        return addresses.stream().allMatch(WebSocketTarget::isLocal);
    }

    private static boolean isLocal(InetAddress address) {
        // 0.0.0.0 is the default address of AppiumServiceBuilder
        if (address.isLoopbackAddress() || address.isAnyLocalAddress()) {
            return true;
        }
        try {
            return NetworkInterface.getByInetAddress(address) != null;
        } catch (SocketException e) {
            return false;
        }
    }
}
