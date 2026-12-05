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

package io.appium.java_client.drivers.xcuitest.options;

import io.appium.java_client.drivers.xcuitest.options.app.SupportsAppInstallStrategyOption;
import io.appium.java_client.drivers.xcuitest.options.app.SupportsAppPushTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.app.SupportsAppTimeZoneOption;
import io.appium.java_client.drivers.xcuitest.options.app.SupportsBundleIdOption;
import io.appium.java_client.drivers.xcuitest.options.app.SupportsInitialDeeplinkUrlOption;
import io.appium.java_client.drivers.xcuitest.options.app.SupportsLocalizableStringsDirOption;
import io.appium.java_client.drivers.xcuitest.options.general.SupportsIncludeDeviceCapsToSessionInfoOption;
import io.appium.java_client.drivers.xcuitest.options.general.SupportsResetLocationServiceOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsCommandTimeoutsOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsIosSyslogFileOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsLaunchWithIdbOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsResetOnSessionStartOnlyOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsShowIosLogOption;
import io.appium.java_client.drivers.xcuitest.options.other.SupportsUseJsonSourceOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsAutoFillPasswordsOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsCalendarAccessAuthorizedOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsCalendarFormatOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsConnectHardwareKeyboardOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsCustomSslCertOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsEnforceFreshSimulatorCreationOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsForceSimulatorSoftwareKeyboardPresenceOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsIosSimulatorLogsPredicateOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsKeepKeyChainsOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsKeychainsExcludePatternsOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsPermissionsOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsReduceMotionOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsReduceTransparencyOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsScaleFactorOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsShutdownOtherSimulatorsOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorDevicesSetPathOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorLogLevelOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorPasteboardAutomaticSyncOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorStartupTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorTracePointerOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSimulatorWindowCenterOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsSkipSyncUiDialogTranslationOption;
import io.appium.java_client.drivers.xcuitest.options.simulator.SupportsWebkitResponseTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsAllowProvisioningDeviceRegistrationOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsAppLaunchStateTimeoutSecOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsAutoAcceptAlertsOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsAutoDismissAlertsOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsDerivedDataPathOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsDisableAutomaticScreenshotsOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsForceAppLaunchOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsIosInstallPauseOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsKeychainOptions;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsMaxTypingFrequencyOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsMjpegScreenshotUrlOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsMjpegServerPortOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsPrebuildWdaOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsPrebuiltWdaPathOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsProcessArgumentsOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsResultBundlePathOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsScreenshotQualityOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsShouldTerminateAppOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsShouldUseSingletonTestManagerOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsShowXcodeLogOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsSimpleIsVisibleCheckOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUpdatedWdaBundleIdOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUpdatedWdaBundleIdSuffixOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUseNativeCachingStrategyOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUseNewWdaOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUsePrebuiltWdaOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUsePreinstalledWdaOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUseSimpleBuildTestOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsUseXctestrunFileOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWaitForIdleTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWaitForQuiescenceOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaBaseUrlOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaBindingIpOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaConnectionTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaEventloopIdleDelayOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaLaunchTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaLocalPortOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaRemotePortOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaStartupRetriesOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWdaStartupRetryIntervalOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsWebDriverAgentUrlOption;
import io.appium.java_client.drivers.xcuitest.options.wda.SupportsXcodeCertificateOptions;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsAbsoluteWebLocationsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsAdditionalWebviewBundleIdsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsEnableAsyncExecuteFromHttpsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsFullContextListOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsIgnoredWebviewBundleIdsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsIncludeSafariInWebviewsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsNativeWebTapOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsNativeWebTapStrictOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariAllowPopupsOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariGarbageCollectOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariIgnoreFraudWarningOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariIgnoreWebHostnamesOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariInitialUrlOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariLogAllCommunicationHexDumpOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariLogAllCommunicationOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariOpenLinksInBackgroundOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariSocketChunkSizeOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsSafariWebInspectorMaxFrameLengthOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsWebviewAtomWaitTimeoutOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsWebviewConnectRetriesOption;
import io.appium.java_client.drivers.xcuitest.options.webview.SupportsWebviewConnectTimeoutOption;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.SupportsAppOption;
import io.appium.java_client.remote.options.SupportsAutoWebViewOption;
import io.appium.java_client.remote.options.SupportsClearSystemFilesOption;
import io.appium.java_client.remote.options.SupportsDeviceNameOption;
import io.appium.java_client.remote.options.SupportsEnablePerformanceLoggingOption;
import io.appium.java_client.remote.options.SupportsEnforceAppInstallOption;
import io.appium.java_client.remote.options.SupportsIsHeadlessOption;
import io.appium.java_client.remote.options.SupportsLanguageOption;
import io.appium.java_client.remote.options.SupportsLocaleOption;
import io.appium.java_client.remote.options.SupportsOrientationOption;
import io.appium.java_client.remote.options.SupportsOtherAppsOption;
import io.appium.java_client.remote.options.SupportsSkipLogCaptureOption;
import io.appium.java_client.remote.options.SupportsUdidOption;
import org.openqa.selenium.Capabilities;

import java.util.Map;

/**
 * Provides options specific to the XCUITest Driver.
 *
 * <p>For more details, refer to the
 * <a href="https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/">capabilities documentation</a></p>
 */
@SuppressWarnings("deprecation")
public class XCUITestOptions extends BaseOptions<XCUITestOptions> implements
        // General options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#general
        SupportsDeviceNameOption<XCUITestOptions>,
        SupportsUdidOption<XCUITestOptions>,
        SupportsIncludeDeviceCapsToSessionInfoOption<XCUITestOptions>,
        SupportsResetLocationServiceOption<XCUITestOptions>,
        // Localization Options
        SupportsLocalizableStringsDirOption<XCUITestOptions>,
        SupportsLanguageOption<XCUITestOptions>,
        SupportsLocaleOption<XCUITestOptions>,
        // App Options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#app
        SupportsAppOption<XCUITestOptions>,
        SupportsBundleIdOption<XCUITestOptions>,
        SupportsOtherAppsOption<XCUITestOptions>,
        SupportsAppPushTimeoutOption<XCUITestOptions>,
        SupportsAppInstallStrategyOption<XCUITestOptions>,
        SupportsEnforceAppInstallOption<XCUITestOptions>,
        SupportsAppTimeZoneOption<XCUITestOptions>,
        SupportsInitialDeeplinkUrlOption<XCUITestOptions>,
        // WebDriverAgent options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#webdriveragent
        SupportsXcodeCertificateOptions<XCUITestOptions>,
        SupportsKeychainOptions<XCUITestOptions>,
        SupportsUpdatedWdaBundleIdOption<XCUITestOptions>,
        SupportsUpdatedWdaBundleIdSuffixOption<XCUITestOptions>,
        SupportsDerivedDataPathOption<XCUITestOptions>,
        SupportsWebDriverAgentUrlOption<XCUITestOptions>,
        SupportsUseNewWdaOption<XCUITestOptions>,
        SupportsWdaLaunchTimeoutOption<XCUITestOptions>,
        SupportsWdaConnectionTimeoutOption<XCUITestOptions>,
        SupportsWdaStartupRetriesOption<XCUITestOptions>,
        SupportsWdaStartupRetryIntervalOption<XCUITestOptions>,
        SupportsWdaLocalPortOption<XCUITestOptions>,
        SupportsWdaRemotePortOption<XCUITestOptions>,
        SupportsWdaBindingIpOption<XCUITestOptions>,
        SupportsWdaBaseUrlOption<XCUITestOptions>,
        SupportsShowXcodeLogOption<XCUITestOptions>,
        SupportsUsePrebuiltWdaOption<XCUITestOptions>,
        SupportsPrebuildWdaOption<XCUITestOptions>,
        SupportsUsePreinstalledWdaOption<XCUITestOptions>,
        SupportsPrebuiltWdaPathOption<XCUITestOptions>,
        SupportsShouldUseSingletonTestManagerOption<XCUITestOptions>,
        SupportsWaitForIdleTimeoutOption<XCUITestOptions>,
        SupportsUseXctestrunFileOption<XCUITestOptions>,
        SupportsUseSimpleBuildTestOption<XCUITestOptions>,
        SupportsWdaEventloopIdleDelayOption<XCUITestOptions>,
        SupportsAppLaunchStateTimeoutSecOption<XCUITestOptions>,
        SupportsIosInstallPauseOption<XCUITestOptions>,
        SupportsProcessArgumentsOption<XCUITestOptions>,
        SupportsAllowProvisioningDeviceRegistrationOption<XCUITestOptions>,
        SupportsResultBundlePathOption<XCUITestOptions>,
        SupportsMaxTypingFrequencyOption<XCUITestOptions>,
        SupportsSimpleIsVisibleCheckOption<XCUITestOptions>,
        SupportsWaitForQuiescenceOption<XCUITestOptions>,
        SupportsMjpegServerPortOption<XCUITestOptions>,
        SupportsMjpegScreenshotUrlOption<XCUITestOptions>,
        SupportsScreenshotQualityOption<XCUITestOptions>,
        SupportsAutoAcceptAlertsOption<XCUITestOptions>,
        SupportsAutoDismissAlertsOption<XCUITestOptions>,
        SupportsDisableAutomaticScreenshotsOption<XCUITestOptions>,
        SupportsShouldTerminateAppOption<XCUITestOptions>,
        SupportsForceAppLaunchOption<XCUITestOptions>,
        SupportsUseNativeCachingStrategyOption<XCUITestOptions>,
        // Simulator options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#simulator
        SupportsOrientationOption<XCUITestOptions>,
        SupportsScaleFactorOption<XCUITestOptions>,
        SupportsConnectHardwareKeyboardOption<XCUITestOptions>,
        SupportsForceSimulatorSoftwareKeyboardPresenceOption<XCUITestOptions>,
        SupportsCalendarAccessAuthorizedOption<XCUITestOptions>,
        SupportsCalendarFormatOption<XCUITestOptions>,
        SupportsIsHeadlessOption<XCUITestOptions>,
        SupportsSimulatorWindowCenterOption<XCUITestOptions>,
        SupportsSimulatorStartupTimeoutOption<XCUITestOptions>,
        SupportsSimulatorTracePointerOption<XCUITestOptions>,
        SupportsShutdownOtherSimulatorsOption<XCUITestOptions>,
        SupportsEnforceFreshSimulatorCreationOption<XCUITestOptions>,
        SupportsKeepKeyChainsOption<XCUITestOptions>,
        SupportsKeychainsExcludePatternsOption<XCUITestOptions>,
        SupportsReduceMotionOption<XCUITestOptions>,
        SupportsReduceTransparencyOption<XCUITestOptions>,
        SupportsAutoFillPasswordsOption<XCUITestOptions>,
        SupportsPermissionsOption<XCUITestOptions>,
        SupportsIosSimulatorLogsPredicateOption<XCUITestOptions>,
        SupportsSimulatorLogLevelOption<XCUITestOptions>,
        SupportsSimulatorPasteboardAutomaticSyncOption<XCUITestOptions>,
        SupportsSimulatorDevicesSetPathOption<XCUITestOptions>,
        SupportsSkipSyncUiDialogTranslationOption<XCUITestOptions>,
        SupportsCustomSslCertOption<XCUITestOptions>,
        // Web context options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#web-context
        SupportsAutoWebViewOption<XCUITestOptions>,
        SupportsAbsoluteWebLocationsOption<XCUITestOptions>,
        SupportsSafariGarbageCollectOption<XCUITestOptions>,
        SupportsIncludeSafariInWebviewsOption<XCUITestOptions>,
        SupportsSafariLogAllCommunicationOption<XCUITestOptions>,
        SupportsSafariLogAllCommunicationHexDumpOption<XCUITestOptions>,
        SupportsSafariSocketChunkSizeOption<XCUITestOptions>,
        SupportsSafariWebInspectorMaxFrameLengthOption<XCUITestOptions>,
        SupportsAdditionalWebviewBundleIdsOption<XCUITestOptions>,
        SupportsIgnoredWebviewBundleIdsOption<XCUITestOptions>,
        SupportsWebviewConnectTimeoutOption<XCUITestOptions>,
        SupportsWebviewAtomWaitTimeoutOption<XCUITestOptions>,
        SupportsSafariIgnoreWebHostnamesOption<XCUITestOptions>,
        SupportsNativeWebTapOption<XCUITestOptions>,
        SupportsNativeWebTapStrictOption<XCUITestOptions>,
        SupportsSafariInitialUrlOption<XCUITestOptions>,
        SupportsSafariAllowPopupsOption<XCUITestOptions>,
        SupportsSafariIgnoreFraudWarningOption<XCUITestOptions>,
        SupportsSafariOpenLinksInBackgroundOption<XCUITestOptions>,
        SupportsWebviewConnectRetriesOption<XCUITestOptions>,
        SupportsWebkitResponseTimeoutOption<XCUITestOptions>,
        SupportsEnableAsyncExecuteFromHttpsOption<XCUITestOptions>,
        SupportsFullContextListOption<XCUITestOptions>,
        SupportsEnablePerformanceLoggingOption<XCUITestOptions>,
        // Other options: https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/#other
        SupportsResetOnSessionStartOnlyOption<XCUITestOptions>,
        SupportsCommandTimeoutsOption<XCUITestOptions>,
        SupportsUseJsonSourceOption<XCUITestOptions>,
        SupportsSkipLogCaptureOption<XCUITestOptions>,
        SupportsLaunchWithIdbOption<XCUITestOptions>,
        SupportsShowIosLogOption<XCUITestOptions>,
        SupportsIosSyslogFileOption<XCUITestOptions>,
        SupportsClearSystemFilesOption<XCUITestOptions> {
    /** The automation name of the driver. */
    public static final String AUTOMATION_NAME = "XCuiTest";
    private static final String PLATFORM_NAME = "iOS";

    /** The browser name of Safari. */
    public static final String BROWSER_SAFARI = "Safari";

    /** Creates options with the default capabilities set. */
    public XCUITestOptions() {
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities.
     *
     * @param source The capabilities to copy.
     */
    public XCUITestOptions(Capabilities source) {
        super(source);
        setCommonOptions();
    }

    /**
     * Creates options from the given capabilities map.
     *
     * @param source The capabilities to copy.
     */
    public XCUITestOptions(Map<String, ?> source) {
        super(source);
        setCommonOptions();
    }

    private void setCommonOptions() {
        setPlatformName(PLATFORM_NAME);
        setAutomationName(AUTOMATION_NAME);
    }
}
