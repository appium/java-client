package io.appium.java_client;

import io.appium.java_client.remote.CapabilityType;
import io.appium.java_client.remote.SupportsContextSwitching;
import io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriverException;

import static io.appium.java_client.internal.Strings.isNullOrEmpty;
import static java.util.Locale.ROOT;
import static java.util.Objects.requireNonNull;

/**
 * The interface for the drivers that can check whether they are in a web browser context.
 */
public interface HasBrowserCheck extends ExecutesMethod, HasCapabilities {
    /** The name of the native app context. */
    String NATIVE_CONTEXT = "NATIVE_APP";

    /**
     * Validates if the driver is currently in a web browser context.
     *
     * @return true or false.
     */
    default boolean isBrowser() {
        String browserName = CapabilityHelpers.getCapability(getCapabilities(),
                CapabilityType.BROWSER_NAME, String.class);
        if (!isNullOrEmpty(browserName)) {
            try {
                return requireNonNull(
                        CommandExecutionHelper.executeScript(this, "return !!window.navigator;")
                );
            } catch (WebDriverException ign) {
                // ignore
            }
        }
        if (!(this instanceof SupportsContextSwitching)) {
            return false;
        }
        try {
            var context = ((SupportsContextSwitching) this).getContext();
            return context != null && !context.toUpperCase(ROOT).contains(NATIVE_CONTEXT);
        } catch (WebDriverException e) {
            return false;
        }
    }
}
