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

package io.appium.java_client.drivers.espresso;

import io.appium.java_client.drivers.espresso.options.EspressoOptions;
import io.appium.java_client.http.Contents;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.http.HttpResponse;
import io.appium.java_client.http.WebSocket;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EspressoDriverTest {
    private static final String SESSION_RESPONSE = "{\"value\":{\"sessionId\":\"s1\",\"capabilities\":{}}}";

    private static String newSessionBody(MutableCapabilities capabilities) throws MalformedURLException {
        List<String> bodies = new ArrayList<>();
        HttpClient.Factory transport = config -> new HttpClient() {
            @Override
            public HttpResponse execute(HttpRequest request) {
                bodies.add(Contents.string(request));
                return new HttpResponse().setStatus(200)
                        .setHeader("Content-Type", "application/json; charset=utf-8")
                        .setContent(Contents.utf8String(SESSION_RESPONSE));
            }

            @Override
            public WebSocket openSocket(HttpRequest request, WebSocket.Listener listener) {
                throw new UnsupportedOperationException();
            }
        };
        new EspressoDriver(new URL("http://localhost:4723"), transport, capabilities);
        return bodies.get(0);
    }

    @Test
    void defaultsThePlatformAndAutomationNames() throws MalformedURLException {
        String body = newSessionBody(new EspressoOptions().setDeviceName("emu"));
        assertTrue(body.contains("\"appium:automationName\":\"Espresso\""), body);
        assertTrue(body.toLowerCase().contains("\"platformname\":\"android\""), body);
    }

    @Test
    void keepsTheExplicitAutomationName() throws MalformedURLException {
        String body = newSessionBody(new EspressoOptions().setAutomationName("Custom"));
        assertTrue(body.contains("\"appium:automationName\":\"Custom\""), body);
    }
}
