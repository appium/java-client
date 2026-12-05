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

import io.appium.java_client.annotations.ExtensionApi;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.PageLoadStrategy;

import java.util.Optional;

import static java.util.Locale.ROOT;

/**
 * Support for the {@code pageLoadStrategy} capability: the page load strategy.
  *
  * @param <T> the concrete options type, returned for chaining
 */
@ExtensionApi
public interface SupportsPageLoadStrategyOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code pageLoadStrategy} capability.
     */
    String PAGE_LOAD_STRATEGY_OPTION = "pageLoadStrategy";

    /**
     * Defines the current session’s page load strategy.
     *
     * @param strategy Page load strategy.
     * @return self instance for chaining.
     */
    default T setPageLoadStrategy(PageLoadStrategy strategy) {
        return amend(PAGE_LOAD_STRATEGY_OPTION, strategy.toString());
    }

    /**
     * Get the current session’s page load strategy.
     *
     * @return Page load strategy.
     */
    default Optional<PageLoadStrategy> getPageLoadStrategy() {
        return Optional.ofNullable(getCapability(PAGE_LOAD_STRATEGY_OPTION))
                .map(String::valueOf)
                .map(strategy -> strategy.toUpperCase(ROOT))
                .map(PageLoadStrategy::valueOf);
    }
}
