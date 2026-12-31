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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebSocketTargetTest {
    // Fake DNS records, other hosts are IP literals or localhost
    private static final Map<String, String> RECORDS = Map.of(
            "hub.test", "203.0.113.1",
            "tenant.test", "203.0.113.1",
            "machine.test", "203.0.113.1 fe80::1",
            "linklocal.test", "fe80::1",
            "remotelinklocal.test", "fe80::dead:beef",
            "metadata.test", "203.0.113.1 169.254.169.254",
            "unknown.test", "");

    @ParameterizedTest
    @CsvSource({
        "http://127.0.0.1:4723,    ws://127.0.0.1:4723/bidi/s1,     WITH_CREDENTIALS",
        "http://localhost:4723,    ws://127.0.0.1:4723/bidi/s1,     WITH_CREDENTIALS",
        "http://127.0.0.1:4723,    ws://[::1]:4723/bidi/s1,         WITH_CREDENTIALS",
        "http://0.0.0.0:4723,      ws://127.0.0.1:4723/bidi/s1,     WITH_CREDENTIALS",
        "http://[::]:4723,         ws://[::1]:4723/bidi/s1,         WITH_CREDENTIALS",
        "http://0.0.0.0:4723,      ws://0.0.0.0:4723/bidi/s1,       WITH_CREDENTIALS",
        "http://127.0.0.1:4723,    ws://0.0.0.0:9222/bidi/s1,       REFUSED",
        "http://[fe80::dead:beef], ws://remotelinklocal.test/,      REFUSED",
        "http://hub.test/wd,       wss://HUB.test/bidi/s1,          WITH_CREDENTIALS",
        "https://hub.test,         wss://hub.test/bidi/s1,          WITH_CREDENTIALS",
        "https://hub.test,         ws://hub.test/bidi/s1,           WITHOUT_CREDENTIALS",
        "https://127.0.0.1:4723,   ws://127.0.0.1:4723/bidi/s1,     WITHOUT_CREDENTIALS",
        "http://hub.test,          ws://tenant.test/bidi/s1,        WITHOUT_CREDENTIALS",
        "http://127.0.0.1:4723,    ws://203.0.113.5:4723/bidi/s1,   WITHOUT_CREDENTIALS",
        "http://203.0.113.1:4723,  ws://10.0.0.5:4723/bidi/s1,      WITHOUT_CREDENTIALS",
        "http://203.0.113.1:4723,  ws://machine.test/bidi/s1,       WITHOUT_CREDENTIALS",
        "http://203.0.113.9:4723,  ws://machine.test/bidi/s1,       REFUSED",
        "http://203.0.113.1:4723,  ws://linklocal.test/bidi/s1,     REFUSED",
        "http://203.0.113.1:4723,  ws://metadata.test/bidi/s1,      REFUSED",
        "http://203.0.113.1:4723,  ws://127.0.0.1:9222/bidi/s1,     REFUSED",
        "http://203.0.113.1:4723,  ws://[::1]:9222/bidi/s1,         REFUSED",
        "http://203.0.113.1:4723,  ws://0.0.0.0:4723/bidi/s1,       REFUSED",
        "http://127.0.0.1:4723,    ws://169.254.169.254/,           REFUSED",
        "http://127.0.0.1:4723,    ws://224.0.0.1/,                 REFUSED",
        "http://127.0.0.1:4723,    ws://unknown.test/,              REFUSED",
        "http://hub.test,          WS://hub.test.,                  REFUSED",
        "http://127.0.0.1:4723,    Ws://127.0.0.1:4723/bidi/s1,     REFUSED",
        "http://127.0.0.1:4723,    http://127.0.0.1:4723/bidi/s1,   REFUSED",
        "http://127.0.0.1:4723,    ws:opaque,                       REFUSED",
        "http://127.0.0.1:4723,    not a url,                       REFUSED",
    })
    void classifiesTheWebSocketUrl(String serverUrl, String webSocketUrl, WebSocketTarget expected) {
        var serverUrls = List.of(toUrl(serverUrl));

        assertEquals(expected, WebSocketTarget.of(webSocketUrl, serverUrls, WebSocketTargetTest::resolve));
    }

    @Test
    void acceptsAnyOfTheServerUrls() {
        var serverUrls = List.of(toUrl("https://203.0.113.9"), toUrl("http://hub.test"));

        assertEquals(WebSocketTarget.WITH_CREDENTIALS,
                WebSocketTarget.of("ws://hub.test/bidi/s1", serverUrls, WebSocketTargetTest::resolve));
    }

    @ParameterizedTest
    @CsvSource({
        "http://hub.test,  https://hub.test",
        "https://hub.test, http://hub.test",
    })
    void withholdsCredentialsIfAnyMatchingServerUrlIsHttps(String first, String second) {
        var serverUrls = List.of(toUrl(first), toUrl(second));

        assertEquals(WebSocketTarget.WITHOUT_CREDENTIALS,
                WebSocketTarget.of("ws://hub.test/bidi/s1", serverUrls, WebSocketTargetTest::resolve));
    }

    @Test
    void redactsTheUrl() {
        assertEquals("ws://hub.test:80", WebSocketTarget.redact("ws://user:secret@hub.test:80/s1?token=t"));
    }

    private static URL toUrl(String url) {
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static List<InetAddress> resolve(String host) {
        return Arrays.stream(RECORDS.getOrDefault(host, host).split(" "))
                .filter(address -> !address.isEmpty())
                .map(address -> {
                    try {
                        return InetAddress.getByName(address);
                    } catch (UnknownHostException e) {
                        throw new IllegalArgumentException(e);
                    }
                })
                .collect(Collectors.toList());
    }
}
