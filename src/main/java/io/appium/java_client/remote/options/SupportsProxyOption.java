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

package io.appium.java_client.remote.options;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.appium.java_client.annotations.ExtensionApi;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Proxy;

import java.util.Map;
import java.util.Optional;

/**
 * Support for the {@code proxy} capability: the proxy configuration.
 *
 * @param <T> the concrete options type, returned for chaining
 */
@ExtensionApi
public interface SupportsProxyOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code proxy} capability.
     */
    String PROXY_OPTION = "proxy";

    /**
     * Defines the current session’s proxy configuration.
     *
     * @param proxy Session proxy config.
     * @return self instance for chaining.
     */
    default T setProxy(Proxy proxy) {
        return amend(PROXY_OPTION, proxy.toJson());
    }

    /**
     * Get the current session’s proxy configuration.
     * Returns a defensive copy; {@code noProxy} entries are normalized to {@code ", "}
     * when copied through {@link Proxy#toJson()}.
     *
     * @return Proxy config.
     * @throws IllegalArgumentException if the stored {@code proxy} capability cannot be parsed as a {@link Proxy}.
     */
    @SuppressWarnings("unchecked")
    default Optional<Proxy> getProxy() {
        return Optional.ofNullable(getCapability(PROXY_OPTION))
                .map(v -> {
                    try {
                        if (v instanceof Proxy) {
                            return new Proxy(((Proxy) v).toJson());
                        }
                        if (v instanceof Map<?, ?>) {
                            return new Proxy((Map<String, ?>) v);
                        }
                        Map<String, ?> map = new Gson().fromJson(String.valueOf(v), Map.class);
                        return map == null ? null : new Proxy(map);
                    } catch (IllegalArgumentException | IllegalStateException
                            | ClassCastException | JsonSyntaxException e) {
                        throw new IllegalArgumentException(
                                String.format("Invalid '%s' capability value", PROXY_OPTION),
                                e
                        );
                    }
                });
    }
}
