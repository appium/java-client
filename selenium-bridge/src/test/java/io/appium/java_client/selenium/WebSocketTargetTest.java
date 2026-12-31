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

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebSocketTargetTest {
    @ParameterizedTest
    @CsvSource({
        "http://127.0.0.1:4723,        ws://127.0.0.1:4723/bidi/s1,       SERVER_HOST",
        "http://localhost:4723,        ws://127.0.0.1:4723/bidi/s1,       SERVER_HOST",
        "http://127.0.0.1:4723,        ws://[::1]:4723/bidi/s1,           SERVER_HOST",
        "http://hub.example.com/wd,    wss://HUB.example.com/bidi/s1,     SERVER_HOST",
        "http://0.0.0.0:4723,          ws://127.0.0.1:4723/bidi/s1,       SERVER_HOST",
        "http://[::]:4723,             ws://[::1]:4723/bidi/s1,           SERVER_HOST",
        "http://203.0.113.1:4723,      ws://[::ffff:203.0.113.1]/bidi/s1, SERVER_HOST",
        "http://127.0.0.1:4723,        ws://203.0.113.5:4723/bidi/s1,     OTHER_HOST",
        "http://203.0.113.1:4723,      ws://10.0.0.5:4723/bidi/s1,        OTHER_HOST",
        "http://203.0.113.1:4723,      ws://127.0.0.1:9222/bidi/s1,       REFUSED",
        "http://203.0.113.1:4723,      ws://[::1]:9222/bidi/s1,           REFUSED",
        "http://203.0.113.1:4723,      ws://0.0.0.0:4723/bidi/s1,         REFUSED",
        "http://127.0.0.1:4723,        ws://169.254.169.254/,             REFUSED",
        "http://127.0.0.1:4723,        ws://224.0.0.1/,                   REFUSED",
        "http://127.0.0.1:4723,        ws://unknown.invalid/,             REFUSED",
        "http://127.0.0.1:4723,        ws:opaque,                         REFUSED",
        "http://127.0.0.1:4723,        not a url,                         REFUSED",
    })
    void classifiesTheWebSocketUrl(String serverUrl, String webSocketUrl, WebSocketTarget expected) {
        assertEquals(expected, WebSocketTarget.of(webSocketUrl, URI.create(serverUrl)));
    }
}
