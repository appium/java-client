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

package io.appium.java_client.drivers.safari;

import io.appium.java_client.drivers.safari.options.SafariOptions;
import io.appium.java_client.drivers.safari.options.WebrtcData;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Proxy;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static io.appium.java_client.remote.options.SupportsProxyOption.PROXY_OPTION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
class SafariOptionsTest {
    @Test
    void canBuildSafariOptions() {
        SafariOptions options = new SafariOptions();
        assertEquals(Platform.IOS, options.getPlatformName());
        assertEquals(SafariOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .safariUseSimulator()
                .setWebkitWebrtc(new WebrtcData()
                        .withDisableIceCandidateFiltering(true)
                        .withDisableInsecureMediaCapture(true)
            );
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertTrue(options.doesSafariUseSimulator().orElse(false));
        assertTrue(options.getWebkitWebrtc().orElse(null)
                .doesDisableIceCandidateFiltering().orElse(false));
        assertTrue(options.getWebkitWebrtc().orElse(null)
                .doesDisableInsecureMediaCapture().orElse(false));
    }

    @Test
    void preservesCustomPlatformName() {
        var macSafari = new SafariOptions().setPlatformName(Platform.MAC.toString());
        assertEquals(macSafari, macSafari.clone());
        assertEquals(Platform.MAC, macSafari.merge(new ImmutableCapabilities("browserVersion", "17"))
                .getPlatformName());
        assertEquals(Platform.MAC, new SafariOptions(Map.of("platformName", "Mac")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "  ")).getPlatformName());
    }

    @Test
    void canRoundTripProxyOptions() {
        assertTrue(new SafariOptions().getProxy().isEmpty());

        Proxy httpProxy = new Proxy()
                .setHttpProxy("127.0.0.1:8080")
                .setSslProxy("127.0.0.1:8443")
                .setNoProxy("localhost, 127.0.0.1");
        assertEquals(Optional.of(httpProxy), new SafariOptions().setProxy(httpProxy).getProxy());

        Proxy pacProxy = new Proxy().setProxyAutoconfigUrl("http://example.com/proxy.pac");
        assertEquals(Optional.of(pacProxy), new SafariOptions().setProxy(pacProxy).getProxy());
    }

    @Test
    void canReadDirectProxyAndJsonStringCapabilities() {
        Proxy direct = new Proxy().setHttpProxy("127.0.0.1:8080");
        SafariOptions options = new SafariOptions();
        options.setCapability(PROXY_OPTION, direct);
        Proxy read = options.getProxy().orElseThrow();
        assertEquals(direct, read);
        assertNotSame(direct, read);
        read.setHttpProxy("127.0.0.1:9999");
        assertEquals("127.0.0.1:8080", options.getProxy().orElseThrow().getHttpProxy());

        options.setCapability(
                PROXY_OPTION,
                "{\"proxyType\":\"manual\",\"socksProxy\":\"127.0.0.1:1080\",\"socksVersion\":5}"
        );
        Proxy expected = new Proxy().setSocksProxy("127.0.0.1:1080").setSocksVersion(5);
        assertEquals(Optional.of(expected), options.getProxy());

        options.setCapability(PROXY_OPTION, "null");
        assertTrue(options.getProxy().isEmpty());

        Proxy unspacedNoProxy = new Proxy().setNoProxy("localhost,127.0.0.1");
        options.setCapability(PROXY_OPTION, unspacedNoProxy);
        assertEquals("localhost, 127.0.0.1", options.getProxy().orElseThrow().getNoProxy());

        Map<String, Object> deserializedMap = Map.of(
                "proxyType", "manual",
                "socksProxy", "127.0.0.1:1080",
                "socksVersion", 5.0
        );
        SafariOptions copied = new SafariOptions(Map.of(PROXY_OPTION, deserializedMap));
        assertEquals(Optional.of(expected), copied.getProxy());
        SafariOptions merged = new SafariOptions().merge(new ImmutableCapabilities(PROXY_OPTION, deserializedMap));
        assertEquals(Optional.of(expected), merged.getProxy());

        SafariOptions badType = new SafariOptions(Map.of(
                PROXY_OPTION, Map.of("proxyType", "http", "httpProxy", "user:secret@h:1")
        ));
        IllegalArgumentException mapErr = assertThrows(IllegalArgumentException.class, badType::getProxy);
        assertTrue(mapErr.getMessage().contains(PROXY_OPTION));
        assertFalse(mapErr.getMessage().contains("secret"));
        assertNotNull(mapErr.getCause());

        SafariOptions badJson = new SafariOptions(Map.of(PROXY_OPTION, "http://user:secret@host:8080"));
        IllegalArgumentException jsonErr = assertThrows(IllegalArgumentException.class, badJson::getProxy);
        assertTrue(jsonErr.getMessage().contains(PROXY_OPTION));
        assertFalse(jsonErr.getMessage().contains("secret"));
        assertNotNull(jsonErr.getCause());
    }
}
