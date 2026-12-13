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

package io.appium.java_client.drivers.options;

import io.appium.java_client.android.options.EspressoOptions;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.android.options.localization.AppLocale;
import io.appium.java_client.android.options.server.EspressoBuildConfig;
import io.appium.java_client.android.options.signing.KeystoreConfig;
import io.appium.java_client.chromium.options.ChromiumOptions;
import io.appium.java_client.gecko.options.GeckoOptions;
import io.appium.java_client.gecko.options.Verbosity;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.ios.options.other.CommandTimeouts;
import io.appium.java_client.ios.options.simulator.Permissions;
import io.appium.java_client.mac.options.AppleScriptData;
import io.appium.java_client.mac.options.Mac2Options;
import io.appium.java_client.remote.AutomationName;
import io.appium.java_client.remote.MobilePlatform;
import io.appium.java_client.safari.options.SafariOptions;
import io.appium.java_client.safari.options.WebrtcData;
import io.appium.java_client.wincore.options.WincoreOptions;
import io.appium.java_client.windows.options.PowerShellData;
import io.appium.java_client.windows.options.WindowsOptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Proxy;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.List;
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
public class OptionsBuildingTest {
    @Test
    public void canBuildXcuiTestOptions() throws MalformedURLException {
        XCUITestOptions options = new XCUITestOptions();
        assertEquals(Platform.IOS, options.getPlatformName());
        assertEquals(AutomationName.IOS_XCUI_TEST, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .noReset()
                .setWdaBaseUrl("http://localhost:8000")
                .setPermissions(new Permissions()
                        .withAppPermissions("com.apple.MobileSafari",
                                Map.of("calendar", "YES")))
                .setSafariWebInspectorMaxFrameLength(10)
                .setCommandTimeouts(new CommandTimeouts()
                        .withCommandTimeout("yolo", Duration.ofSeconds(1)));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(new URL("http://localhost:8000"), options.getWdaBaseUrl().orElse(null));
        assertNotNull(options.getPermissions()
                .map(v -> v.getAppPermissions("com.apple.MobileSafari"))
                .orElse(null));
        assertEquals(10L, (long) options.getSafariWebInspectorMaxFrameLength().orElse(0));
        assertEquals(1L, options.getCommandTimeouts().orElse(null).left()
                .getCommandTimeout("yolo").orElse(null).getSeconds());
    }

    @Test
    public void canBuildUiAutomator2Options() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options();
        assertEquals(Platform.ANDROID, options.getPlatformName());
        assertEquals(AutomationName.ANDROID_UIAUTOMATOR2, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .noReset()
                .setAdbExecTimeout(Duration.ofSeconds(3))
                .suppressKillServer()
                .setMjpegScreenshotUrl(new URL("http://yolo.com"))
                .setKeystoreConfig(new KeystoreConfig("path", "password", "keyAlias", "keyPassword"));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(Duration.ofSeconds(3), options.getAdbExecTimeout().orElse(null));
        assertEquals(new URL("http://yolo.com"), options.getMjpegScreenshotUrl().orElse(null));
        assertEquals("path", options.getKeystoreConfig().orElse(null).getPath());
        assertEquals("keyAlias", options.getKeystoreConfig().orElse(null).getKeyAlias());
        assertTrue(options.doesSuppressKillServer().orElse(false));
    }

    @Test
    public void canBuildEspressoOptions() {
        EspressoOptions options = new EspressoOptions();
        assertEquals(Platform.ANDROID, options.getPlatformName());
        assertEquals(AutomationName.ESPRESSO, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .forceEspressoRebuild()
                .setAppLocale(new AppLocale()
                        .withCountry("CN")
                        .withLanguage("zh")
                        .withVariant("hans"))
                .setEspressoBuildConfig(new EspressoBuildConfig()
                        .withAdditionalAppDependencies(List.of(
                                "com.dep1:1.2.3",
                                "com.dep2:1.2.3"
                        ))
            );
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals("CN", options.getAppLocale().orElse(null).getCountry().orElse(null));
        assertEquals(2, options.getEspressoBuildConfig().orElse(null)
                .left().getAdditionalAppDependencies().orElse(null).size());
        assertTrue(options.doesForceEspressoRebuild().orElse(false));
    }

    @Test
    public void canBuildWindowsOptions() {
        WindowsOptions options = new WindowsOptions();
        assertEquals(Platform.WINDOWS, options.getPlatformName());
        assertEquals(AutomationName.WINDOWS, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .setPrerun(new PowerShellData().withScript("yolo prescript"))
                .setPostrun(new PowerShellData().withCommand("yolo command"));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals("yolo prescript", options.getPrerun().orElse(null).getScript().orElse(null));
        assertEquals("yolo command", options.getPostrun().orElse(null).getCommand().orElse(null));
    }

    @Test
    public void canBuildWincoreOptions() {
        WincoreOptions options = new WincoreOptions();
        assertEquals(Platform.WINDOWS, options.getPlatformName());
        assertEquals(AutomationName.WINCORE, options.getAutomationName().orElse(null));
        options.setShouldCloseApp(false)
                .setDelayBeforeClick(Duration.ofMillis(150))
                .setSmoothPointerMove("ease-in")
                .setPerfMetrics(true)
                .setForceQuit(true)
                .setPrerun(new PowerShellData().withScript("yolo prescript"));
        assertEquals(false, options.isShouldCloseApp().orElse(null));
        assertEquals(Duration.ofMillis(150), options.getDelayBeforeClick().orElse(null));
        assertEquals("ease-in", options.getSmoothPointerMove().orElse(null));
        assertTrue(options.isPerfMetrics().orElse(false));
        assertTrue(options.isForceQuit().orElse(false));
        assertEquals("yolo prescript", options.getPrerun().orElse(null).getScript().orElse(null));
        assertEquals(150L, options.asMap().get("appium:delayBeforeClick"));
        assertEquals(true, options.asMap().get("ms:forcequit"));
    }

    @Test
    public void wincoreWaitForAppLaunchRespectsTheDriverUnitDetection() {
        var options = new WincoreOptions();
        var cases = new Object[][] {
            {Duration.ofSeconds(90), 90L, Duration.ofSeconds(90)},
            {Duration.ofSeconds(120), 120L, Duration.ofSeconds(120)},
            {Duration.ofSeconds(121), 121_000L, Duration.ofSeconds(121)},
            {Duration.ofMinutes(3), 180_000L, Duration.ofMinutes(3)},
            {Duration.ofMillis(1500), 1500L, Duration.ofMillis(1500)},
            {Duration.ofMillis(50), 1L, Duration.ofSeconds(1)},
        };
        for (var c : cases) {
            options.setWaitForAppLaunch((Duration) c[0]);
            assertEquals(c[1], options.asMap().get("ms:waitForAppLaunch"));
            assertEquals(c[2], options.doesWaitForAppLaunch().orElse(null));
        }
    }

    @Test
    public void canBuildMac2Options() {
        Mac2Options options = new Mac2Options();
        assertEquals(Platform.MAC, options.getPlatformName());
        assertEquals(AutomationName.MAC2, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .skipAppKill()
                .setPrerun(new AppleScriptData().withScript("yolo prescript"))
                .setPostrun(new AppleScriptData().withCommand("yolo command"));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals("yolo prescript", options.getPrerun().orElse(null).getScript().orElse(null));
        assertEquals("yolo command", options.getPostrun().orElse(null).getCommand().orElse(null));
        assertTrue(options.doesSkipAppKill().orElse(false));
        assertFalse(options.doesEventTimings().isPresent());
    }

    @Test
    public void canBuildGeckoOptions() {
        GeckoOptions options = new GeckoOptions();
        options.setPlatformName(Platform.MAC.toString());
        assertEquals(Platform.MAC, options.getPlatformName());
        assertEquals(AutomationName.GECKO, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .setVerbosity(Verbosity.TRACE)
                .setMozFirefoxOptions(Map.of(
                        "profile", "yolo"
                ));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(Verbosity.TRACE, options.getVerbosity().orElse(null));
        assertEquals("yolo", options.getMozFirefoxOptions().orElse(null)
                .get("profile"));
    }

    @Test
    public void canBuildSafariOptions() {
        SafariOptions options = new SafariOptions();
        assertEquals(Platform.IOS, options.getPlatformName());
        assertEquals(AutomationName.SAFARI, options.getAutomationName().orElse(null));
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
    public void canBuildChromiumOptions() {
        // Given
        // When
        ChromiumOptions options = new ChromiumOptions();

        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .setPlatformName(Platform.MAC.name())
                .withBrowserName("Chrome")
                .setAutodownloadEnabled(true)
                .setBuildCheckDisabled(true)
                .setChromeDriverPort(5485)
                .setExecutable("/absolute/executable/path")
                .setLogPath("/wonderful/log/path")
                .setVerbose(true);

        // Then
        assertEquals(AutomationName.CHROMIUM, options.getAutomationName().orElse(null));
        assertEquals("Chrome", options.getBrowserName());
        assertTrue(options.isAutodownloadEnabled().orElse(null));
        assertTrue(options.isBuildCheckDisabled().orElse(null));
        assertEquals(5485, options.getChromeDriverPort().orElse(null));
        assertFalse(options.getExecutableDir().isPresent());
        assertEquals("/absolute/executable/path", options.getExecutable().orElse(null));
        assertEquals("/wonderful/log/path", options.getLogPath().orElse(null));
        assertFalse(options.isUseSystemExecutable().isPresent());
        assertTrue(options.isVerbose().orElse(null));
    }

    @Test
    public void preservesCustomPlatformNameOnCopyCloneAndMerge() {
        var macSafari = new SafariOptions().setPlatformName(Platform.MAC.toString());
        assertEquals(macSafari, macSafari.clone());
        var mergedSafari = macSafari.merge(new ImmutableCapabilities("browserVersion", "17"));
        assertEquals(Platform.MAC, mergedSafari.getPlatformName());
        assertEquals(Platform.MAC, new SafariOptions(Map.of("platformName", "Mac")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "  ")).getPlatformName());

        var tvOpts = new XCUITestOptions().setPlatformName(MobilePlatform.TVOS);
        assertEquals(tvOpts, tvOpts.clone());
        var mergedTv = tvOpts.merge(new ImmutableCapabilities("appium:udid", "tv-1"));
        assertEquals(MobilePlatform.TVOS, mergedTv.getCapability("platformName"));
        var copiedTv = new XCUITestOptions(Map.of("platformName", MobilePlatform.TVOS));
        assertEquals(MobilePlatform.TVOS, copiedTv.getCapability("platformName"));
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", "")).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", Platform.ANY)).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", "  ")).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("appium:udid", "tv-1")).getPlatformName());
    }

    @Test
    public void canRoundTripProxyOptions() {
        assertTrue(new SafariOptions().getProxy().isEmpty());

        Proxy httpProxy = new Proxy()
                .setHttpProxy("127.0.0.1:8080")
                .setSslProxy("127.0.0.1:8443")
                .setNoProxy("localhost, 127.0.0.1");
        assertEquals(Optional.of(httpProxy), new SafariOptions().setProxy(httpProxy).getProxy());

        Proxy socksProxy = new Proxy().setSocksProxy("127.0.0.1:1080").setSocksVersion(5);
        assertEquals(Optional.of(socksProxy), new GeckoOptions().setProxy(socksProxy).getProxy());

        Proxy pacProxy = new Proxy().setProxyAutoconfigUrl("http://example.com/proxy.pac");
        assertEquals(Optional.of(pacProxy), new SafariOptions().setProxy(pacProxy).getProxy());
    }

    @Test
    public void canReadDirectProxyAndJsonStringCapabilities() {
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
