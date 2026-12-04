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

package io.appium.java_client.plugins.storage;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.http.Contents;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.http.HttpHeader;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.http.HttpResponse;
import io.appium.java_client.http.WebSocket;
import io.appium.java_client.remote.AppiumW3CHttpResponseCodec;
import org.openqa.selenium.WebDriverException;

import java.io.File;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static io.appium.java_client.plugins.storage.StorageUtils.calcSha1Digest;
import static io.appium.java_client.plugins.storage.StorageUtils.streamFileToWebSocket;

/**
 * This is a Java implementation of the Appium server storage plugin client.
 * See <a href="https://github.com/appium/appium/blob/master/packages/storage-plugin/README.md">the plugin README</a>
 * for more details.
 */
public class StorageClient {
    /** The route prefix of the storage plugin. */
    public static final String PREFIX = "/appium/storage";
    private static final String LEGACY_PREFIX = "/storage";
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() { }.getType();
    private final Gson gson = new Gson();
    private final AppiumW3CHttpResponseCodec responseCodec = new AppiumW3CHttpResponseCodec();

    private final URL baseUrl;
    private final HttpClient httpClient;
    // Candidate route roots, the most recent plugin layout first:
    // v3+ mounts the routes under the server base path, v2 at the server root, <1.2.0 also under the legacy prefix
    private final List<URL> routeRoots;
    private volatile int routeRootIndex = 0;

    /**
     * Creates a client of the storage plugin.
     *
     * @param baseUrl the address of the Appium server, including the base path if there is one
     */
    public StorageClient(URL baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.Factory.createDefault()
                .createClient(AppiumClientConfig.defaultConfig().baseUrl(baseUrl));
        this.routeRoots = buildRouteRoots(baseUrl);
    }

    /**
     * Creates a client of the storage plugin.
     *
     * @param clientConfig the client config, which base URL is the address of the Appium server
     */
    public StorageClient(AppiumClientConfig clientConfig) {
        this(clientConfig, HttpClient.Factory.createDefault());
    }

    /**
     * Creates a client of the storage plugin.
     *
     * @param clientConfig the client config, which base URL is the address of the Appium server
     * @param httpClientFactory the factory that creates the HTTP client
     */
    public StorageClient(AppiumClientConfig clientConfig, HttpClient.Factory httpClientFactory) {
        this.httpClient = httpClientFactory.createClient(clientConfig);
        this.baseUrl = clientConfig.baseUrl();
        this.routeRoots = buildRouteRoots(baseUrl);
    }

    /**
     * Creates a client of the storage plugin that talks to the server of the given driver in the same way:
     * the same address, HTTP client config (e.g. authentication headers or proxy) and HTTP client factory.
     * The plugin does not need the session, so the client stays usable after the driver is quit.
     *
     * @param driver the driver; with direct connect enabled the direct connect address is used
     */
    public StorageClient(AppiumDriver driver) {
        this(driver.getAppiumClientConfig(), driver.getHttpClientFactory());
    }

    /**
     * Adds a local file to the server storage.
     * The remote file name is be set to the same value as the local file name.
     *
     * @param file File instance.
     */
    public void add(File file) {
        add(file, file.getName());
    }

    /**
     * Adds a local file to the server storage.
     *
     * @param file File instance.
     * @param name The remote file name.
     */
    public void add(File file, String name) {
        var httpResponse = execute(HttpMethod.POST, "add", Map.of(
                "name", name,
                "sha1", calcSha1Digest(file)
        ));
        Map<String, Object> value = requireResponseValue(httpResponse);
        final var wsTtlMs = (Long) value.get("ttlMs");
        //noinspection unchecked
        var wsInfo = (Map<String, Object>) value.get("ws");
        var streamWsPathname = (String) wsInfo.get("stream");
        var eventWsPathname = (String) wsInfo.get("events");
        final var completion = new CountDownLatch(1);
        final var lastException = new AtomicReference<Throwable>(null);
        try (var streamWs = httpClient.openSocket(
                new HttpRequest(HttpMethod.POST, withPath(baseUrl, streamWsPathname).toString()),
                new WebSocket.Listener() {}
        ); var eventsWs = httpClient.openSocket(
                new HttpRequest(HttpMethod.POST, withPath(baseUrl, eventWsPathname).toString()),
                new EventWsListener(lastException, completion)
        )) {
            streamFileToWebSocket(file, streamWs);
            streamWs.close();
            if (!completion.await(wsTtlMs, TimeUnit.MILLISECONDS)) {
                throw new IllegalStateException(String.format(
                        "Could not receive a confirmation about adding '%s' to the server storage within %sms timeout",
                        name, wsTtlMs
                ));
            }
            var exc = lastException.get();
            if (exc != null) {
                throw exc instanceof RuntimeException ? (RuntimeException) exc : new WebDriverException(exc);
            }
        } catch (InterruptedException e) {
            throw new WebDriverException(e);
        }
    }

    /**
     * Lists items that exist in the storage.
     *
     * @return All storage items.
     */
    public List<StorageItem> list() {
        var httpResponse = execute(HttpMethod.GET, "list", null);
        List<Map<String, Object>> items = requireResponseValue(httpResponse);
        return items.stream().map(item -> new StorageItem(
                (String) item.get("name"),
                (String) item.get("path"),
                (Long) item.get("size")
        )).collect(Collectors.toList());
    }

    /**
     * Deletes an item from the server storage.
     *
     * @param name The name of the item to be deleted.
     * @return true if the dletion was successful.
     */
    public boolean delete(String name) {
        var httpResponse = execute(HttpMethod.POST, "delete", Map.of(
                "name", name
        ));
        return requireResponseValue(httpResponse);
    }

    /**
     * Resets all items of the server storage.
     */
    public void reset() {
        var httpResponse = execute(HttpMethod.POST, "reset", null);
        requireResponseValue(httpResponse);
    }

    private static List<URL> buildRouteRoots(URL baseUrl) {
        var serverRoots = baseUrl.getPath().replace("/", "").isEmpty()
                ? List.of(baseUrl) : List.of(baseUrl, withPath(baseUrl, "/"));
        return Stream.of(PREFIX, LEGACY_PREFIX)
                .flatMap(prefix -> serverRoots.stream().map(root -> withPath(root, root.getPath() + prefix)))
                .collect(Collectors.toList());
    }

    /**
     * Executes the storage endpoint, trying the next route root on 404. Only a successful route is remembered.
     */
    private HttpResponse execute(HttpMethod method, String endpoint, Map<String, Object> payload) {
        HttpResponse response = null;
        for (int i = routeRootIndex; i < routeRoots.size(); i++) {
            var root = routeRoots.get(i);
            var request = new HttpRequest(method, withPath(root, root.getPath() + "/" + endpoint).toString());
            response = httpClient.execute(payload == null ? request : setJsonPayload(request, payload));
            if (response.getStatus() != HttpURLConnection.HTTP_NOT_FOUND) {
                if (response.isSuccessful()) {
                    routeRootIndex = i;
                }
                break;
            }
        }
        return response;
    }

    /**
     * Replaces the path of the URL. The web socket paths reported by the plugin are always server-root-relative.
     */
    private static URL withPath(URL url, String path) {
        try {
            var uri = url.toURI();
            return new URI(
                    uri.getScheme(),
                    uri.getUserInfo(),
                    uri.getHost(),
                    uri.getPort(),
                    ("/" + path).replaceAll("(/{2,})", "/"),
                    uri.getQuery(),
                    uri.getFragment()
            ).toURL();
        } catch (URISyntaxException | MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private HttpRequest setJsonPayload(HttpRequest request, Map<String, Object> payload) {
        var strData = gson.toJson(payload);
        var data = strData.getBytes(StandardCharsets.UTF_8);
        request.setHeader(HttpHeader.ContentLength.getName(), String.valueOf(data.length));
        request.setHeader(HttpHeader.ContentType.getName(), "application/json; charset=utf-8");
        request.setContent(Contents.bytes(data));
        return request;
    }

    private <T> T requireResponseValue(HttpResponse httpResponse) {
        var response = responseCodec.decode(httpResponse);
        var value = response.getValue();
        if (value instanceof WebDriverException) {
            throw (WebDriverException) value;
        }
        //noinspection unchecked
        return (T) response.getValue();
    }

    private final class EventWsListener implements WebSocket.Listener {
        private final AtomicReference<Throwable> lastException;
        private final CountDownLatch completion;

        public EventWsListener(AtomicReference<Throwable> lastException, CountDownLatch completion) {
            this.lastException = lastException;
            this.completion = completion;
        }

        @Override
        public void onBinary(byte[] data) {
            extractException(new String(data, StandardCharsets.UTF_8)).ifPresent(lastException::set);
            completion.countDown();
        }

        @Override
        public void onText(CharSequence data) {
            extractException(data.toString()).ifPresent(lastException::set);
            completion.countDown();
        }

        @Override
        public void onError(Throwable cause) {
            lastException.set(cause);
            completion.countDown();
        }

        private Optional<WebDriverException> extractException(String payload) {
            try {
                Map<String, Object> record = gson.fromJson(payload, MAP_TYPE);
                //noinspection unchecked
                var value = (Map<String, Object>) record.get("value");
                if (Boolean.TRUE.equals(value.get("success"))) {
                    return Optional.empty();
                }
                // The server reports a W3C error body; the error code is kept in the message
                var message = String.valueOf(value.get("message"));
                var code = value.get("error");
                return Optional.of(new WebDriverException(
                        code == null || "unknown error".equals(code)
                                ? message : String.format("%s (error code: \"%s\")", message, code)));
            } catch (Exception e) {
                return Optional.of(new WebDriverException(payload, e));
            }
        }
    }
}
