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

package io.appium.java_client.plugin;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.http.ClientConfig;
import io.appium.java_client.http.Contents;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.http.HttpResponse;
import io.appium.java_client.http.WebSocket;
import io.appium.java_client.plugins.storage.StorageClient;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageDriverTest {
    private static final String SESSION_RESPONSE = "{\"value\":{\"sessionId\":\"s1\",\"capabilities\":"
            + "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\"}}}";

    private static final class Transport implements HttpClient.Factory {
        private final List<ClientConfig> configs = new ArrayList<>();
        private final List<HttpRequest> requests = new ArrayList<>();

        @Override
        public HttpClient createClient(ClientConfig config) {
            configs.add(config);
            return new HttpClient() {
                @Override
                public HttpResponse execute(HttpRequest request) {
                    requests.add(request);
                    String body = request.getUri().endsWith("/session") ? SESSION_RESPONSE : "{\"value\":[]}";
                    return new HttpResponse().setStatus(200).setHeader("Content-Type", "application/json")
                            .setContent(Contents.utf8String(body));
                }

                @Override
                public WebSocket openSocket(HttpRequest request, WebSocket.Listener listener) {
                    throw new UnsupportedOperationException();
                }
            };
        }
    }

    private static AppiumDriver newDriver(Transport transport) throws MalformedURLException {
        return new AppiumDriver(new URL("https://appium.example.com:4723/wd/hub"), transport,
                new UiAutomator2Options().setDeviceName("emu"));
    }

    @Test
    void exposesTheClientSetupOfTheDriver() throws MalformedURLException {
        Transport transport = new Transport();
        AppiumDriver driver = newDriver(transport);

        assertEquals(driver.getRemoteAddress(), driver.getAppiumClientConfig().baseUrl());
        assertSame(transport, driver.getHttpClientFactory());
    }

    @Test
    void createsTheStorageClientFromTheDriver() throws MalformedURLException {
        Transport transport = new Transport();
        AppiumDriver driver = newDriver(transport);
        int clientsBefore = transport.configs.size();

        assertTrue(new StorageClient(driver).list().isEmpty());

        // a new client of the driver's factory and config talks to the server of the driver
        assertEquals(clientsBefore + 1, transport.configs.size());
        assertEquals(driver.getRemoteAddress().toString(), transport.configs.get(clientsBefore).baseUri().toString());
        assertTrue(transport.requests.get(transport.requests.size() - 1).getUri().endsWith("/list"));
    }
}
