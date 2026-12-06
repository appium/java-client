package io.appium.java_client.docs.acme;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

// --8<-- [start:optionMixin]
public interface SupportsAcmeDeviceIpOption<T extends BaseOptions<T>> extends Capabilities, CanSetCapability<T> {
    String DEVICE_IP_OPTION = "deviceIp";

    default T setDeviceIp(String ip) {
        return amend(DEVICE_IP_OPTION, ip);
    }

    default Optional<String> getDeviceIp() {
        return Optional.ofNullable(getCapability(DEVICE_IP_OPTION)).map(String::valueOf);
    }
}
// --8<-- [end:optionMixin]
