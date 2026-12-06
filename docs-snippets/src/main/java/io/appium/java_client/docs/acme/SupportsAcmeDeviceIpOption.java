package io.appium.java_client.docs.acme;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

// --8<-- [start:optionMixin]
public interface SupportsAcmeDeviceIpOption<T extends BaseOptions<T>> extends Capabilities, CanSetCapability<T> {
    String DEVICE_IP_OPTION = "deviceIp";

    default T setDeviceIp(String ip) {
        return amend(DEVICE_IP_OPTION, ip);
    }

    default Optional<String> getDeviceIp() {
        return new CapabilityReader(this).get(DEVICE_IP_OPTION, String.class);
    }
}
// --8<-- [end:optionMixin]
