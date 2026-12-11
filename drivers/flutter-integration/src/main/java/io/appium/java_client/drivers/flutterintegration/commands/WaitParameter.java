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
    /**
     * How long to wait. The server takes whole seconds, so a partial second is rounded up.
     * The server waits 5 seconds if it is not set.
     */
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
        // A Duration would be sent as an object of its properties, but the server expects a number of seconds
        Optional.ofNullable(timeout)
                .ifPresent(timeout -> params.put("timeout", toWholeSeconds(timeout)));

        return Collections.unmodifiableMap(params);
    }

    private static long toWholeSeconds(Duration duration) {
        return duration.getNano() > 0 ? duration.getSeconds() + 1 : duration.getSeconds();
    }
}
