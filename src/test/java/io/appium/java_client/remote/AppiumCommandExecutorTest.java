package io.appium.java_client.remote;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileCommand;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.http.ClientConfig;
import io.appium.java_client.http.Contents;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.http.HttpResponse;
import io.appium.java_client.http.Message;
import io.appium.java_client.http.WebSocket;
import io.appium.java_client.internal.json.WireJson;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriverException;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ConnectException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumCommandExecutorTest {
    private static final String APPIUM_URL = "https://appium.example.com";
    private static final File NODE = new File(Path.of(System.getProperty("java.home"), "bin", "java").toString());

    @TempDir
    Path tempDir;

    private static final class RecordingHttpClient implements HttpClient {
        private final ClientConfig config;
        private final AtomicBoolean closed = new AtomicBoolean(false);
        private final String sessionCapabilitiesJson;
        private final List<String> socketUris = new ArrayList<>();
        private final List<String> sessionRequestBodies = new ArrayList<>();
        private @Nullable Function<HttpRequest, HttpResponse> deleteHandler;
        private @Nullable Runnable closeHook;

        RecordingHttpClient(ClientConfig config, String sessionCapabilitiesJson) {
            this.config = config;
            this.sessionCapabilitiesJson = sessionCapabilitiesJson;
        }

        @Override
        public HttpResponse execute(HttpRequest request) {
            if ("/session".equals(request.getUri())) {
                sessionRequestBodies.add(Contents.string(request));
            }
            if (HttpMethod.DELETE.equals(request.getMethod()) && deleteHandler != null) {
                return deleteHandler.apply(request);
            }
            String body = "/session".equals(request.getUri())
                    ? "{\"value\":{\"sessionId\":\"s1\",\"capabilities\":" + sessionCapabilitiesJson + "}}"
                    : "{\"value\":null}";
            return new HttpResponse()
                    .setStatus(200)
                    .setHeader("Content-Type", "application/json; charset=utf-8")
                    .setContent(Contents.utf8String(body));
        }

        @Override
        public WebSocket openSocket(HttpRequest request, WebSocket.Listener listener) {
            socketUris.add(request.getUri());
            return new WebSocket() {
                @Override
                public WebSocket send(Message message) {
                    return this;
                }

                @Override
                public void close() {
                }
            };
        }

        @Override
        public void close() {
            closed.set(true);
            if (closeHook != null) {
                closeHook.run();
            }
        }
    }

    private AppiumCommandExecutor createExecutor() {
        URL baseUrl;
        try {
            baseUrl = new URL(APPIUM_URL);
        } catch (MalformedURLException e) {
            throw new AssertionError(e);
        }
        AppiumClientConfig clientConfig = AppiumClientConfig.defaultConfig().baseUrl(baseUrl);
        return new AppiumCommandExecutor(MobileCommand.commandRepository, clientConfig);
    }

    @Test
    void getAdditionalCommands() {
        assertNotNull(createExecutor().getAdditionalCommands());
    }

    @Test
    void getHttpClientFactory() {
        assertNotNull(createExecutor().getHttpClientFactory());
    }

    @Test
    void overrideServerUrl() throws MalformedURLException {
        List<RecordingHttpClient> created = new ArrayList<>();
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, "{\"platformName\":\"Android\"}");
            created.add(client);
            return client;
        };
        AppiumClientConfig initialConfig = AppiumClientConfig.defaultConfig()
                .baseUrl(new URL(APPIUM_URL))
                .readTimeout(Duration.ofSeconds(45));
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository, null, factory, initialConfig);
        final HttpClient firstClient = executor.getClient();

        URL overrideUrl = new URL("https://203.0.113.1:4443/wd/hub");
        executor.overrideServerUrl(overrideUrl);

        assertEquals(2, created.size());
        assertTrue(created.get(0).closed.get());
        assertFalse(created.get(1).closed.get());
        assertNotSame(firstClient, executor.getClient());
        assertSame(created.get(1), executor.getClient());
        assertEquals(overrideUrl, executor.getAddressOfRemoteServer());
        assertEquals(overrideUrl, executor.getAppiumClientConfig().baseUrl());
        assertEquals(URI.create("https://203.0.113.1:4443/wd/hub"), created.get(1).config.baseUri());
        assertEquals(Duration.ofSeconds(45), created.get(1).config.readTimeout());
        assertEquals(URI.create("https://203.0.113.1:4443/wd/hub"), executor.getAppiumClientConfig().baseUri());
        assertEquals(Duration.ofSeconds(45), executor.getAppiumClientConfig().readTimeout());
    }

    @Test
    void overrideServerUrlRejectsLoopbackTarget() throws MalformedURLException {
        List<RecordingHttpClient> created = new ArrayList<>();
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, "{\"platformName\":\"Android\"}");
            created.add(client);
            return client;
        };
        URL initialUrl = new URL(APPIUM_URL);
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository, null, factory,
                AppiumClientConfig.defaultConfig().baseUrl(initialUrl));

        assertThrows(SessionNotCreatedException.class,
                () -> executor.overrideServerUrl(new URL("https://127.0.0.1:4443/wd/hub")));
        assertEquals(1, created.size());
        assertFalse(created.get(0).closed.get());
        assertEquals(initialUrl, executor.getAddressOfRemoteServer());
        assertEquals(initialUrl, executor.getAppiumClientConfig().baseUrl());
    }

    @Test
    void populatesBaseUrlFromLocalServiceWhenUnsetInClientConfig() throws IOException {
        File mainJs = Files.createFile(tempDir.resolve("main.js")).toFile();
        var service = new AppiumServiceBuilder()
                .usingDriverExecutable(NODE)
                .withAppiumJS(mainJs)
                .usingPort(4777)
                .withIPAddress("127.0.0.1")
                .build();
        AppiumClientConfig customConfig = AppiumClientConfig.defaultConfig()
                .readTimeout(Duration.ofSeconds(90));

        try (AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository, service, customConfig)) {
            assertEquals(service.getUrl(), executor.getAddressOfRemoteServer());
            assertEquals(service.getUrl(), executor.getAppiumClientConfig().baseUrl());
            assertEquals(Duration.ofSeconds(90), executor.getAppiumClientConfig().readTimeout());
        }
    }

    @Test
    void acceptsNullableLocalServiceWithClientConfig() throws MalformedURLException {
        URL baseUrl = new URL(APPIUM_URL);
        try (AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository,
                (AppiumDriverLocalService) null,
                AppiumClientConfig.defaultConfig().baseUrl(baseUrl)
        )) {
            assertEquals(baseUrl, executor.getAddressOfRemoteServer());
        }
    }

    @Test
    void directConnectSupportsUppercaseProtocolIpv6LiteralAndRelativePath() throws MalformedURLException {
        String caps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"HTTPS\","
                + "\"appium:directConnectHost\":\"2001:db8::1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"wd/hub\"}";
        HttpClient.Factory factory = cfg -> new RecordingHttpClient(cfg, caps);
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository, null, factory,
                AppiumClientConfig.defaultConfig().baseUrl(new URL(APPIUM_URL)).directConnect(true));

        AndroidDriver driver = new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu"));
        try {
            URL expected = new URL("https://[2001:db8::1]:4443/wd/hub");
            assertEquals(expected, executor.getAddressOfRemoteServer());
            assertEquals(expected, executor.getAppiumClientConfig().baseUrl());
            assertEquals(expected, driver.getRemoteAddress());

            URL nextOverride = new URL("https://203.0.113.2:4443/wd/hub");
            executor.overrideServerUrl(nextOverride);
            assertEquals(nextOverride, driver.getRemoteAddress());
        } finally {
            driver.quit();
        }
    }

    @Test
    @SuppressWarnings("removal")
    void logBroadcastsFollowConnectedServerForTargetHostAndInitialSchemeOtherwise()
            throws MalformedURLException {
        String androidCaps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> androidClients = new ArrayList<>();
        AppiumCommandExecutor androidExecutor = newDirectConnectExecutor(
                new URL("http://hub.example.com:4723"), androidCaps, androidClients
        );

        AndroidDriver androidDriver = new AndroidDriver(
                androidExecutor,
                new UiAutomator2Options().setDeviceName("emu")
        );
        try {
            assertEquals(new URL("https://203.0.113.1:4443/wd/hub"), androidDriver.getRemoteAddress());
            androidDriver.startLogcatBroadcast();
            androidDriver.startLogcatBroadcast("10.0.0.5");
            androidDriver.startLogcatBroadcast("hub.example.com", 4723);

            assertEquals(
                    List.of(
                            "wss://203.0.113.1:4443/ws/session/s1/appium/device/logcat",
                            "ws://10.0.0.5:4723/ws/session/s1/appium/device/logcat",
                            "ws://hub.example.com:4723/ws/session/s1/appium/device/logcat"
                    ),
                    androidClients.get(1).socketUris
            );
        } finally {
            androidDriver.quit();
        }

        String iosCaps = "{\"platformName\":\"iOS\",\"appium:automationName\":\"XCUITest\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"2001:db8::1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> iosClients = new ArrayList<>();
        AppiumCommandExecutor iosExecutor = newDirectConnectExecutor(
                new URL("http://hub.example.com:4723"), iosCaps, iosClients
        );

        IOSDriver iosDriver = new IOSDriver(
                iosExecutor,
                new XCUITestOptions().setDeviceName("iPhone 16")
        );
        try {
            assertEquals(new URL("https://[2001:db8::1]:4443/wd/hub"), iosDriver.getRemoteAddress());
            iosDriver.startSyslogBroadcast();
            iosDriver.startSyslogBroadcast("log.internal");
            iosDriver.startSyslogBroadcast("hub.example.com", 4723);
            iosDriver.startSyslogBroadcast("2001:db8::1", 4443);

            assertEquals(
                    List.of(
                            "ws://localhost:4723/ws/session/s1/appium/device/syslog",
                            "ws://log.internal:4723/ws/session/s1/appium/device/syslog",
                            "ws://hub.example.com:4723/ws/session/s1/appium/device/syslog",
                            "wss://[2001:db8::1]:4443/ws/session/s1/appium/device/syslog"
                    ),
                    iosClients.get(1).socketUris
            );
        } finally {
            iosDriver.quit();
        }
    }

    @Test
    @SuppressWarnings("removal")
    void startLogcatBroadcastDelegatesToTwoArgOverride() throws MalformedURLException {
        String androidCaps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> clients = new ArrayList<>();
        AppiumCommandExecutor executor = newDirectConnectExecutor(
                new URL("http://hub.example.com:4723"), androidCaps, clients
        );
        List<String> recordedEndpoints = new ArrayList<>();

        AndroidDriver driver = new AndroidDriver(
                executor,
                new UiAutomator2Options().setDeviceName("emu")
        ) {
            @Override
            public void startLogcatBroadcast(String host, int port) {
                recordedEndpoints.add(host + ":" + port);
            }
        };
        try {
            driver.startLogcatBroadcast();
            assertEquals(List.of("203.0.113.1:4443"), recordedEndpoints);
            assertTrue(clients.get(1).socketUris.isEmpty());
        } finally {
            driver.quit();
        }
    }

    @Test
    @SuppressWarnings("removal")
    void logBroadcastsKeepConnectedWssAndInitialHttpsSchemeAfterOverride() throws MalformedURLException {
        String androidCaps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> androidClients = new ArrayList<>();
        AppiumCommandExecutor androidExecutor = newDirectConnectExecutor(
                new URL("https://grid.example.com"), androidCaps, androidClients
        );

        AndroidDriver androidDriver = new AndroidDriver(
                androidExecutor,
                new UiAutomator2Options().setDeviceName("emu")
        );
        try {
            androidDriver.startLogcatBroadcast();
            androidDriver.startLogcatBroadcast("10.0.0.5");
            androidDriver.startLogcatBroadcast("10.0.0.5", 443);
            assertEquals(
                    List.of(
                            "wss://203.0.113.1:4443/ws/session/s1/appium/device/logcat",
                            "wss://10.0.0.5:4723/ws/session/s1/appium/device/logcat",
                            "wss://10.0.0.5:443/ws/session/s1/appium/device/logcat"
                    ),
                    androidClients.get(1).socketUris
            );

            androidExecutor.overrideServerUrl(new URL("http://203.0.113.2:4723/wd/hub"));
            androidDriver.startLogcatBroadcast();
            assertEquals(
                    List.of(
                            "wss://203.0.113.1:4443/ws/session/s1/appium/device/logcat",
                            "wss://10.0.0.5:4723/ws/session/s1/appium/device/logcat",
                            "wss://10.0.0.5:443/ws/session/s1/appium/device/logcat",
                            "ws://203.0.113.2:4723/ws/session/s1/appium/device/logcat"
                    ),
                    androidClients.get(1).socketUris
            );
        } finally {
            androidDriver.quit();
        }
    }

    @Test
    @SuppressWarnings("removal")
    void logBroadcastsHandleNullInitialBaseUrlForDefaultLogcatAndExplicitOverloads()
            throws MalformedURLException {
        String androidCaps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> clients = new ArrayList<>();
        AppiumCommandExecutor executor = newDirectConnectExecutor(null, androidCaps, clients);

        AndroidDriver driver = new AndroidDriver(
                executor,
                new UiAutomator2Options().setDeviceName("emu")
        );
        try {
            assertEquals(new URL("https://203.0.113.1:4443/wd/hub"), driver.getRemoteAddress());
            driver.startLogcatBroadcast();
            driver.startLogcatBroadcast("10.0.0.5", 4723);
            assertEquals(
                    List.of(
                            "wss://203.0.113.1:4443/ws/session/s1/appium/device/logcat",
                            "ws://10.0.0.5:4723/ws/session/s1/appium/device/logcat"
                    ),
                    clients.get(1).socketUris
            );
        } finally {
            driver.quit();
        }

        List<RecordingHttpClient> overriddenClients = new ArrayList<>();
        AppiumCommandExecutor overriddenExecutor = newDirectConnectExecutor(null, androidCaps, overriddenClients);
        AndroidDriver overriddenDriver = new AndroidDriver(
                overriddenExecutor,
                new UiAutomator2Options().setDeviceName("emu")
        );
        try {
            overriddenExecutor.overrideServerUrl(new URL("https://203.0.113.2/wd/hub"));
            overriddenDriver.startLogcatBroadcast();

            assertEquals(
                    List.of("wss://203.0.113.2/ws/session/s1/appium/device/logcat"),
                    overriddenClients.get(2).socketUris
            );
        } finally {
            overriddenDriver.quit();
        }

        String iosCaps = "{\"platformName\":\"iOS\",\"appium:automationName\":\"XCUITest\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"2001:db8::1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> iosClients = new ArrayList<>();
        AppiumCommandExecutor iosExecutor = newDirectConnectExecutor(null, iosCaps, iosClients);

        IOSDriver iosDriver = new IOSDriver(
                iosExecutor,
                new XCUITestOptions().setDeviceName("iPhone 16")
        );
        try {
            iosDriver.startSyslogBroadcast();
            iosDriver.startSyslogBroadcast("10.0.0.5", 4723);

            assertEquals(
                    List.of(
                            "ws://localhost:4723/ws/session/s1/appium/device/syslog",
                            "ws://10.0.0.5:4723/ws/session/s1/appium/device/syslog"
                    ),
                    iosClients.get(1).socketUris
            );
        } finally {
            iosDriver.quit();
        }
    }

    @Test
    @SuppressWarnings("removal")
    void logBroadcastDefaultsToWsAndThrowsOnZeroArgWhenRemoteServerAddressIsNull() throws MalformedURLException {
        RecordingHttpClient client = new RecordingHttpClient(
                AppiumClientConfig.defaultConfig(),
                "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\"}"
        );
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository,
                null,
                cfg -> client,
                AppiumClientConfig.defaultConfig()
        );

        AndroidDriver driver = new AndroidDriver(
                executor,
                new UiAutomator2Options().setDeviceName("emu")
        );
        try {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    driver::startLogcatBroadcast
            );
            assertEquals("The Appium server address is not set", exception.getMessage());
            assertTrue(client.socketUris.isEmpty());

            driver.startLogcatBroadcast("10.0.0.5", 4723);
            assertEquals(
                    List.of("ws://10.0.0.5:4723/ws/session/s1/appium/device/logcat"),
                    client.socketUris
            );
        } finally {
            driver.quit();
        }
    }

    private static AppiumCommandExecutor newDirectConnectExecutor(
            @Nullable URL initialBaseUrl,
            String caps,
            List<RecordingHttpClient> clients
    ) {
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, caps);
            clients.add(client);
            return client;
        };
        AppiumClientConfig config = AppiumClientConfig.defaultConfig().directConnect(true);
        if (initialBaseUrl != null) {
            config = config.baseUrl(initialBaseUrl);
        }
        return new AppiumCommandExecutor(MobileCommand.commandRepository, null, factory, config);
    }

    @Test
    void blankDirectConnectValuesFailWithSessionNotCreatedException() throws MalformedURLException {
        for (String invalidCaps : List.of(
                "{\"platformName\":\"Android\","
                        + "\"appium:directConnectProtocol\":\"https\","
                        + "\"appium:directConnectHost\":\"x\","
                        + "\"appium:directConnectPort\":\"\","
                        + "\"appium:directConnectPath\":\"/wd/hub\"}",
                "{\"platformName\":\"Android\","
                        + "\"appium:directConnectProtocol\":\"\","
                        + "\"appium:directConnectHost\":\"\","
                        + "\"appium:directConnectPort\":\"\","
                        + "\"appium:directConnectPath\":\"\"}")) {
            HttpClient.Factory factory = cfg -> new RecordingHttpClient(cfg, invalidCaps);
            AppiumCommandExecutor executor = new AppiumCommandExecutor(
                    MobileCommand.commandRepository,
                    null,
                    factory,
                    AppiumClientConfig.defaultConfig()
                            .baseUrl(new URL("http://hub.example.com:4723"))
                            .directConnect(true)
            );

            assertThrows(
                    SessionNotCreatedException.class,
                    () -> new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu"))
            );
        }
    }

    @Test
    void directConnectPathWithSpaceThrowsSessionNotCreatedExceptionWithoutLeakingRuntimeException()
            throws MalformedURLException {
        String capsWithSpacePath = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/my hub\"}";
        URL initialUrl = new URL("http://hub.example.com:4723");
        HttpClient.Factory factory = cfg -> new RecordingHttpClient(cfg, capsWithSpacePath);
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository,
                null,
                factory,
                AppiumClientConfig.defaultConfig().baseUrl(initialUrl).directConnect(true)
        );

        assertThrows(
                SessionNotCreatedException.class,
                () -> new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu"))
        );
        assertEquals(initialUrl, executor.getAddressOfRemoteServer());
        assertEquals(initialUrl, executor.getAppiumClientConfig().baseUrl());
        assertEquals(
                new URL("https://my_host:4443/wd/hub"),
                AppiumClientConfig.defaultConfig().baseUrl(new URL("https://my_host:4443/wd/hub")).baseUrl()
        );
    }

    @Test
    @SuppressWarnings("removal")
    void logBroadcastMatchesEffectiveDefaultPortAcrossExplicitAndOmittedPorts() throws MalformedURLException {
        String caps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<RecordingHttpClient> clients = new ArrayList<>();
        AppiumCommandExecutor executor = newDirectConnectExecutor(
                new URL("http://hub.example.com:4723"),
                caps,
                clients
        );

        AndroidDriver driver = new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu"));
        try {
            driver.startLogcatBroadcast("203.0.113.1", 443);
            driver.startLogcatBroadcast("203.0.113.1", -1);
            driver.startLogcatBroadcast("203.0.113.1", 8443);
            assertEquals(
                    List.of(
                            "wss://203.0.113.1:443/ws/session/s1/appium/device/logcat",
                            "wss://203.0.113.1/ws/session/s1/appium/device/logcat",
                            "ws://203.0.113.1:8443/ws/session/s1/appium/device/logcat"
                    ),
                    clients.get(1).socketUris
            );

            executor.overrideServerUrl(new URL("https://203.0.113.1/wd/hub"));
            driver.startLogcatBroadcast("203.0.113.1", 443);
            assertEquals(
                    List.of(
                            "wss://203.0.113.1:443/ws/session/s1/appium/device/logcat",
                            "wss://203.0.113.1/ws/session/s1/appium/device/logcat",
                            "ws://203.0.113.1:8443/ws/session/s1/appium/device/logcat",
                            "wss://203.0.113.1:443/ws/session/s1/appium/device/logcat"
                    ),
                    clients.get(1).socketUris
            );
        } finally {
            driver.quit();
        }
    }

    private static Stream<Arguments> iosPlatformNameCases() {
        return Stream.of(
                Arguments.of("XCUITestOptions custom platform",
                        new XCUITestOptions().setPlatformName(MobilePlatform.TVOS), MobilePlatform.TVOS),
                Arguments.of("ImmutableCapabilities custom platform",
                        new ImmutableCapabilities("platformName", MobilePlatform.TVOS), MobilePlatform.TVOS),
                Arguments.of("empty string platformName defaults to IOS",
                        new ImmutableCapabilities("platformName", ""), "IOS"),
                Arguments.of("Platform.ANY defaults to IOS",
                        new ImmutableCapabilities("platformName", Platform.ANY), "IOS"),
                Arguments.of("blank platformName defaults to IOS",
                        new ImmutableCapabilities("platformName", "  "), "IOS"),
                Arguments.of("missing platformName defaults to IOS",
                        new ImmutableCapabilities("appium:automationName", AutomationName.IOS_XCUI_TEST), "IOS")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("iosPlatformNameCases")
    void iosDriverResolvesPlatformName(String description, Capabilities caps, String expected)
            throws MalformedURLException {
        assertEquals(expected, sentPlatformName(IOSDriver::new, caps));
    }

    private static Stream<Arguments> androidPlatformNameCases() {
        return Stream.of(
                Arguments.of("custom platform preserved",
                        new ImmutableCapabilities("platformName", "HarmonyOS"), "HarmonyOS"),
                Arguments.of("empty string platformName defaults to ANDROID",
                        new ImmutableCapabilities("platformName", ""), "ANDROID"),
                Arguments.of("missing platformName defaults to ANDROID",
                        new ImmutableCapabilities("appium:automationName", AutomationName.ANDROID_UIAUTOMATOR2),
                        "ANDROID")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("androidPlatformNameCases")
    void androidDriverResolvesPlatformName(String description, Capabilities caps, String expected)
            throws MalformedURLException {
        assertEquals(expected, sentPlatformName(AndroidDriver::new, caps));
    }

    @SuppressWarnings("unchecked")
    private String sentPlatformName(
            BiFunction<AppiumCommandExecutor, Capabilities, AppiumDriver> driverFactory,
            Capabilities caps
    ) throws MalformedURLException {
        List<RecordingHttpClient> clients = new ArrayList<>();
        HttpClient.Factory factory = cfg -> {
            var client = new RecordingHttpClient(cfg, "{\"platformName\":\"tvOS\"}");
            clients.add(client);
            return client;
        };
        var cfg = AppiumClientConfig.defaultConfig().baseUrl(new URL(APPIUM_URL));
        var executor = new AppiumCommandExecutor(MobileCommand.commandRepository, null, factory, cfg);
        AppiumDriver driver = driverFactory.apply(executor, caps);
        try {
            var payload = (Map<String, Object>) WireJson.fromJson(clients.get(0).sessionRequestBodies.get(0));
            var sentCaps = (Map<String, Object>) payload.get("capabilities");
            return (String) ((List<Map<String, Object>>) sentCaps.get("firstMatch")).get(0).get("platformName");
        } finally {
            driver.quit();
        }
    }

    private AppiumCommandExecutor newQuitTestExecutor(List<RecordingHttpClient> clients,
            @Nullable Function<HttpRequest, HttpResponse> deleteHandler,
            @Nullable Runnable closeHook, @Nullable Runnable stopHook) throws MalformedURLException {
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, "{\"platformName\":\"Android\"}");
            client.deleteHandler = deleteHandler;
            client.closeHook = closeHook;
            clients.add(client);
            return client;
        };
        return new AppiumCommandExecutor(MobileCommand.commandRepository, null, factory,
                AppiumClientConfig.defaultConfig().baseUrl(new URL(APPIUM_URL))) {
            @Override
            void stopService() {
                (stopHook != null ? stopHook : (Runnable) super::stopService).run();
            }
        };
    }

    private AndroidDriver newQuitTestDriver(List<RecordingHttpClient> clients,
            @Nullable Function<HttpRequest, HttpResponse> deleteHandler,
            @Nullable Runnable closeHook, @Nullable Runnable stopHook) throws MalformedURLException {
        return new AndroidDriver(newQuitTestExecutor(clients, deleteHandler, closeHook, stopHook),
                new UiAutomator2Options().setDeviceName("emu"));
    }

    private static HttpResponse connectionRefused(HttpRequest req) {
        throw new UncheckedIOException(new ConnectException("Connection refused"));
    }

    @Test
    void quitClosesHttpClientWhenTransportFails() throws MalformedURLException {
        List<RecordingHttpClient> clients = new ArrayList<>();
        AndroidDriver driver = newQuitTestDriver(clients, AppiumCommandExecutorTest::connectionRefused, null, null);
        WebDriverException thrown = assertThrows(WebDriverException.class, driver::quit);
        assertInstanceOf(ConnectException.class, thrown.getCause());
        assertNull(driver.getSessionId());
        assertTrue(clients.get(0).closed.get());
    }

    @Test
    void quitClosesHttpClientWhenResponseDecodeFails() throws MalformedURLException {
        List<RecordingHttpClient> clients = new ArrayList<>();
        AndroidDriver driver = newQuitTestDriver(clients, req -> new HttpResponse().setStatus(500)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setContent(Contents.utf8String("")), null, null);
        assertThrows(WireJson.WireJsonException.class, driver::quit);
        assertNull(driver.getSessionId());
        assertTrue(clients.get(0).closed.get());
    }

    @Test
    void quitPreservesPrimaryFailureAndSuppressesCleanupFailures() throws MalformedURLException {
        IllegalStateException closeFailure = new IllegalStateException("close failed");
        IllegalStateException stopFailure = new IllegalStateException("stop failed");
        List<String> cleanupOrder = new ArrayList<>();
        List<RecordingHttpClient> clients = new ArrayList<>();
        AndroidDriver driver = newQuitTestDriver(clients, AppiumCommandExecutorTest::connectionRefused, () -> {
            cleanupOrder.add("close");
            throw closeFailure;
        }, () -> {
            cleanupOrder.add("stop");
            throw stopFailure;
        });
        WebDriverException thrown = assertThrows(WebDriverException.class, driver::quit);
        assertInstanceOf(ConnectException.class, thrown.getCause());
        assertEquals(List.of("close", "stop"), cleanupOrder);
        assertEquals(2, thrown.getSuppressed().length);
        assertSame(closeFailure, thrown.getSuppressed()[0]);
        assertSame(stopFailure, thrown.getSuppressed()[1]);
        assertNull(driver.getSessionId());
        assertTrue(clients.get(0).closed.get());
    }

    @Test
    void quitPropagatesClientCloseFailureWhenQuitRequestSucceeds() throws MalformedURLException {
        IllegalStateException closeFailure = new IllegalStateException("close failed");
        List<String> cleanupOrder = new ArrayList<>();
        List<RecordingHttpClient> clients = new ArrayList<>();
        AndroidDriver driver = newQuitTestDriver(clients, null, () -> {
            cleanupOrder.add("close");
            throw closeFailure;
        }, () -> cleanupOrder.add("stop"));
        UnreachableBrowserException thrown = assertThrows(UnreachableBrowserException.class, driver::quit);
        assertSame(closeFailure, thrown.getCause());
        assertEquals(List.of("close", "stop"), cleanupOrder);
        assertNull(driver.getSessionId());
        assertTrue(clients.get(0).closed.get());
    }

    @Test
    void quitPropagatesServiceStopFailureWhenQuitRequestSucceeds() throws MalformedURLException {
        IllegalStateException stopFailure = new IllegalStateException("stop failed");
        List<RecordingHttpClient> clients = new ArrayList<>();
        AndroidDriver driver = newQuitTestDriver(clients, null, null, () -> {
            throw stopFailure;
        });
        UnreachableBrowserException thrown = assertThrows(UnreachableBrowserException.class, driver::quit);
        assertSame(stopFailure, thrown.getCause());
        assertNull(driver.getSessionId());
        assertTrue(clients.get(0).closed.get());
    }

    @Test
    void quitWithNullSessionIdDoesNotCloseHttpClient() throws MalformedURLException {
        AtomicBoolean serviceStopped = new AtomicBoolean();
        List<RecordingHttpClient> clients = new ArrayList<>();
        AppiumCommandExecutor executor = newQuitTestExecutor(clients, null, null, () -> serviceStopped.set(true));
        assertNotNull(executor.execute(new Command(null, DriverCommand.QUIT)));
        assertFalse(clients.get(0).closed.get());
        assertTrue(serviceStopped.get());
    }

    @Test
    void directConnectFailureTerminatesCreatedSessionAndCleansUp() throws MalformedURLException {
        String caps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"http\","
                + "\"appium:directConnectHost\":\"203.0.113.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        List<String> deleteUris = new ArrayList<>();
        AtomicBoolean serviceStopped = new AtomicBoolean();
        List<RecordingHttpClient> clients = new ArrayList<>();
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, caps);
            client.deleteHandler = req -> {
                deleteUris.add(req.getUri());
                return new HttpResponse()
                        .setStatus(200)
                        .setHeader("Content-Type", "application/json; charset=utf-8")
                        .setContent(Contents.utf8String("{\"value\":null}"));
            };
            clients.add(client);
            return client;
        };
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository,
                null,
                factory,
                AppiumClientConfig.defaultConfig().baseUrl(new URL(APPIUM_URL)).directConnect(true)
        ) {
            @Override
            void stopService() {
                serviceStopped.set(true);
            }
        };

        assertThrows(SessionNotCreatedException.class,
                () -> new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu")));
        assertEquals(List.of("/session/s1"), deleteUris);
        assertNull(executor.getCommandCodec());
        assertTrue(clients.get(0).closed.get());
        assertTrue(serviceStopped.get());
    }

    @Test
    void directConnectFailurePreservesPrimaryExceptionWhenCleanupFails() throws MalformedURLException {
        String caps = "{\"platformName\":\"Android\",\"appium:automationName\":\"UiAutomator2\","
                + "\"appium:directConnectProtocol\":\"https\","
                + "\"appium:directConnectHost\":\"127.0.0.1\","
                + "\"appium:directConnectPort\":4443,"
                + "\"appium:directConnectPath\":\"/wd/hub\"}";
        IllegalStateException closeFailure = new IllegalStateException("close failed");
        IllegalStateException stopFailure = new IllegalStateException("stop failed");
        List<RecordingHttpClient> clients = new ArrayList<>();
        HttpClient.Factory factory = cfg -> {
            RecordingHttpClient client = new RecordingHttpClient(cfg, caps);
            client.deleteHandler = AppiumCommandExecutorTest::connectionRefused;
            client.closeHook = () -> {
                throw closeFailure;
            };
            clients.add(client);
            return client;
        };
        AppiumCommandExecutor executor = new AppiumCommandExecutor(
                MobileCommand.commandRepository,
                null,
                factory,
                AppiumClientConfig.defaultConfig().baseUrl(new URL(APPIUM_URL)).directConnect(true)
        ) {
            @Override
            void stopService() {
                throw stopFailure;
            }
        };

        SessionNotCreatedException thrown = assertThrows(SessionNotCreatedException.class,
                () -> new AndroidDriver(executor, new UiAutomator2Options().setDeviceName("emu")));
        assertTrue(thrown.getMessage().contains("127.0.0.1"));
        assertEquals(3, thrown.getSuppressed().length);
        assertSame(closeFailure, thrown.getSuppressed()[1]);
        assertSame(stopFailure, thrown.getSuppressed()[2]);
        assertNull(executor.getCommandCodec());
        assertTrue(clients.get(0).closed.get());
    }
}
