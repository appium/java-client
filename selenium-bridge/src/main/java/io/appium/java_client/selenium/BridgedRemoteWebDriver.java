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

import io.appium.java_client.remote.AppiumCommandExecutor;
import io.appium.java_client.remote.AppiumRemoteWebDriver;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.http.ClientConfig;
import org.openqa.selenium.remote.http.HttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A Selenium {@link RemoteWebDriver} that works in the session of an Appium driver. Commands go through the
 * command executor of the Appium driver. If the session was created with the {@code webSocketUrl} capability,
 * the BiDi connection is made by Selenium itself when the bridge is created, so Selenium BiDi modules and the
 * {@code Augmenter} can be used.
 *
 * <p>The {@code webSocketUrl} comes from the server, so it is checked first. It must start with {@code ws://}
 * or {@code wss://}. The BiDi connection only uses the credentials of the client if it points to the host of
 * the server. Another host must not resolve to a loopback, link-local, unspecified or multicast address,
 * otherwise there is no BiDi connection.
 *
 * <p>The BiDi connection stays open until {@link #closeBiDi()} or {@link #quit()}. Quitting the bridge quits
 * the session of the Appium driver. Elements are not interchangeable between the drivers.
 */
public class BridgedRemoteWebDriver extends RemoteWebDriver implements WrapsDriver {
    private static final Logger LOG = LoggerFactory.getLogger(BridgedRemoteWebDriver.class);
    private AppiumRemoteWebDriver delegate;
    private WebSocketClients webSocketClients;
    private volatile boolean biDiClosed;

    /**
     * Used by the Selenium {@code Augmenter}, which subclasses the driver and copies its fields.
     */
    protected BridgedRemoteWebDriver() {
        super();
    }

    BridgedRemoteWebDriver(AppiumRemoteWebDriver delegate, HttpClient.Factory webSocketClientFactory) {
        this(delegate, checkWebSocketUrl(delegate), webSocketClientFactory);
    }

    private BridgedRemoteWebDriver(AppiumRemoteWebDriver delegate, @Nullable WebSocketTarget target,
                                   HttpClient.Factory webSocketClientFactory) {
        this(delegate, new SeleniumCommandExecutor(delegate, target != WebSocketTarget.REFUSED),
                new WebSocketClients(target == WebSocketTarget.WITHOUT_CREDENTIALS
                        ? withoutCredentials(delegate, webSocketClientFactory) : webSocketClientFactory),
                toSeleniumConfig(delegate, true));
    }

    private BridgedRemoteWebDriver(AppiumRemoteWebDriver delegate, SeleniumCommandExecutor executor,
                                   WebSocketClients webSocketClients, ClientConfig clientConfig) {
        super(executor, new ImmutableCapabilities(), webSocketClients.asFactory(), clientConfig);
        this.delegate = delegate;
        this.webSocketClients = webSocketClients;
        executor.enableQuit();
    }

    @Override
    public WebDriver getWrappedDriver() {
        return delegate;
    }

    /**
     * Closes the BiDi connection, while the session stays open. The BiDi modules that were created with
     * this driver cannot be used afterwards.
     */
    public void closeBiDi() {
        biDiClosed = true;
        webSocketClients.closeAll();
    }

    boolean isBiDiClosed() {
        return biDiClosed;
    }

    /**
     * Quits the session of the Appium driver and closes the BiDi connection.
     */
    @Override
    public void quit() {
        Throwable quitFailure = null;
        try {
            super.quit();
        } catch (RuntimeException | Error e) {
            quitFailure = e;
            throw e;
        } finally {
            closeBiDiAfterQuit(quitFailure);
        }
    }

    private void closeBiDiAfterQuit(@Nullable Throwable quitFailure) {
        // Fields can still be null if super(...) fails and RemoteWebDriver invokes quit() during cleanup
        if (webSocketClients == null) {
            return;
        }
        try {
            closeBiDi();
        } catch (RuntimeException | Error closeFailure) {
            if (quitFailure == null) {
                throw closeFailure;
            }
            if (closeFailure != quitFailure) {
                quitFailure.addSuppressed(closeFailure);
            }
        }
    }

    @Nullable
    private static WebSocketTarget checkWebSocketUrl(AppiumRemoteWebDriver delegate) {
        var webSocketUrl = delegate.getCapabilities().getCapability("webSocketUrl");
        if (!(webSocketUrl instanceof String)) {
            return null;
        }
        var target = WebSocketTarget.of((String) webSocketUrl, serverUrls(delegate));
        if (target == WebSocketTarget.REFUSED) {
            LOG.warn("BiDi is not available: refusing to connect to the webSocketUrl {}",
                    WebSocketTarget.redact((String) webSocketUrl));
        }
        return target;
    }

    private static List<URL> serverUrls(AppiumRemoteWebDriver delegate) {
        if (!(delegate.getCommandExecutor() instanceof AppiumCommandExecutor)) {
            return List.of();
        }
        var executor = (AppiumCommandExecutor) delegate.getCommandExecutor();
        return Stream.of(executor.getAddressOfRemoteServer(), executor.getInitialServerUrl())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // Only BiDi is affected: the config of the driver keeps the credentials, e.g. for DevTools
    private static HttpClient.Factory withoutCredentials(AppiumRemoteWebDriver delegate,
                                                         HttpClient.Factory factory) {
        var config = toSeleniumConfig(delegate, false);
        return webSocketConfig -> factory.createClient(config.baseUri(webSocketConfig.baseUri()));
    }

    private static ClientConfig toSeleniumConfig(AppiumRemoteWebDriver delegate, boolean withCredentials) {
        var config = ClientConfig.defaultConfig();
        if (!(delegate.getCommandExecutor() instanceof AppiumCommandExecutor)) {
            return config;
        }
        var source = ((AppiumCommandExecutor) delegate.getCommandExecutor()).getAppiumClientConfig();
        config = config.baseUri(source.baseUri())
                .connectionTimeout(source.connectionTimeout())
                .readTimeout(source.readTimeout())
                .wsTimeout(source.wsTimeout());
        if (source.proxy() != null) {
            config = config.proxy(source.proxy());
        }
        if (withCredentials && source.credentials() != null) {
            config = config.authenticateAs(source.credentials());
        }
        if (source.sslContext() != null) {
            config = config.sslContext(source.sslContext());
        }
        if (source.version() != null) {
            config = config.version(source.version());
        }
        return config;
    }
}
