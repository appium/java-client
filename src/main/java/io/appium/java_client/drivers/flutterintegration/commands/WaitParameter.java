package io.appium.java_client.drivers.flutterintegration.commands;

import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.internal.Require;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The parameters of the Flutter commands that wait for an element.
 */
@Accessors(chain = true)
@Getter
@Setter
public class WaitParameter extends FlutterCommandParameter {
    /**
     * Creates a new instance.
     */
    public WaitParameter() {
    }

    private WebElement element;
    private FlutterBy locator;
    private Duration timeout;

    @Override
    public Map<String, Object> toJson() {
        Require.precondition(element != null || locator != null,
                "Must supply a valid element or locator to wait for");
        Map<String, Object> params = new HashMap<>();
        Optional.ofNullable(element)
                .ifPresent(element -> params.put("element", element));
        Optional.ofNullable(locator)
                .ifPresent(locator -> params.put("locator", parseFlutterLocator(locator)));
        Optional.ofNullable(timeout)
                .ifPresent(timeout -> params.put("timeout", timeout));

        return Collections.unmodifiableMap(params);
    }
}
