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

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * How far the {@code webSocketUrl} that the server returned can be trusted.
 */
enum WebSocketTarget {
    /** The host of the Appium server: connect with the credentials of the client. */
    WITH_CREDENTIALS,
    /** Connect without the credentials. */
    WITHOUT_CREDENTIALS,
    /** Do not connect. */
    REFUSED;

    static WebSocketTarget of(String webSocketUrl, List<URL> serverUrls) {
        return of(webSocketUrl, serverUrls, WebSocketTarget::resolve);
    }

    static WebSocketTarget of(String webSocketUrl, List<URL> serverUrls,
                              Function<String, List<InetAddress>> resolver) {
        var url = webSocketUrl.trim();
        // Selenium takes other spellings, like WS://, for relative paths and connects to another host
        if (!url.startsWith("ws://") && !url.startsWith("wss://")) {
            return REFUSED;
        }
        var host = parseHost(url);
        if (host == null) {
            return REFUSED;
        }
        var matches = serverUrls.stream()
                .filter(serverUrl -> isSameHost(serverUrl.getHost(), host, resolver))
                .collect(Collectors.toList());
        if (matches.isEmpty()) {
            return isAllowedHost(host, serverUrls, resolver) ? WITHOUT_CREDENTIALS : REFUSED;
        }
        // The credentials of an https server must not be sent in clear text
        var downgrade = url.startsWith("ws://")
                && matches.stream().anyMatch(serverUrl -> "https".equalsIgnoreCase(serverUrl.getProtocol()));
        return downgrade ? WITHOUT_CREDENTIALS : WITH_CREDENTIALS;
    }

    /**
     * Returns the parts of the URL that are safe to log.
     */
    static String redact(String webSocketUrl) {
        try {
            var url = new URI(webSocketUrl.trim());
            return url.getHost() == null ? "<invalid URL>"
                    : new URI(url.getScheme(), null, url.getHost(), url.getPort(), null, null, null).toString();
        } catch (URISyntaxException e) {
            return "<invalid URL>";
        }
    }

    @Nullable
    private static String parseHost(String url) {
        try {
            return new URI(url).getHost();
        } catch (URISyntaxException e) {
            return null;
        }
    }

    // Appium advertises an address of its machine, which can differ from the one the client uses
    private static boolean isSameHost(String serverHost, String host, Function<String, List<InetAddress>> resolver) {
        if (host.equalsIgnoreCase(serverHost)) {
            return true;
        }
        var target = resolver.apply(host);
        // Supported servers do not advertise the unspecified address
        return isThisMachine(resolver.apply(serverHost)) && isThisMachine(target)
                && target.stream().noneMatch(InetAddress::isAnyLocalAddress);
    }

    private static boolean isAllowedHost(String host, List<URL> serverUrls,
                                         Function<String, List<InetAddress>> resolver) {
        var addresses = resolver.apply(host);
        // A machine name can have IPv6 link-local addresses next to the one that the client uses
        var serverAddresses = serverUrls.stream()
                .flatMap(serverUrl -> resolver.apply(serverUrl.getHost()).stream())
                .collect(Collectors.toSet());
        var isServerMachine = addresses.stream()
                .anyMatch(address -> serverAddresses.contains(address)
                        && !DirectConnectUrlSafety.isDisallowed(address));
        return !addresses.isEmpty() && addresses.stream()
                .filter(address -> !(isServerMachine
                        && address instanceof Inet6Address && address.isLinkLocalAddress()))
                .noneMatch(DirectConnectUrlSafety::isDisallowed);
    }

    private static List<InetAddress> resolve(String host) {
        try {
            return Arrays.asList(InetAddress.getAllByName(host));
        } catch (UnknownHostException e) {
            return List.of();
        }
    }

    private static boolean isThisMachine(List<InetAddress> addresses) {
        return !addresses.isEmpty() && addresses.stream().allMatch(WebSocketTarget::isLocal);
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
