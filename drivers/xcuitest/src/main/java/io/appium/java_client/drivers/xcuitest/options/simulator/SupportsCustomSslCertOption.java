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

package io.appium.java_client.drivers.xcuitest.options.simulator;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Provides getters and setters for the {@code customSSLCert} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsCustomSslCertOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code customSSLCert} capability.
     */
    String CUSTOM_SSLCERT_OPTION = "customSSLCert";

    /**
     * Adds a root SSL certificate to iOS Simulators and real devices.
     * The certificate content must be provided in PEM format. On real devices
     * running iOS/tvOS 18+ the appium-ios-remotexpc package must be installed.
     *
     * @param cert Certificate content in PEM format.
     * @return self instance for chaining.
     */
    default T setCustomSSLCert(String cert) {
        return amend(CUSTOM_SSLCERT_OPTION, cert);
    }

    /**
     * Get the SSL certificate content.
     *
     * @return Certificate content.
     */
    default Optional<String> getCustomSSLCert() {
        return Optional.ofNullable((String) getCapability(CUSTOM_SSLCERT_OPTION));
    }
}
