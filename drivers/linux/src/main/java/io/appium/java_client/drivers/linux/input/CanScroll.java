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

package io.appium.java_client.drivers.linux.input;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

/**
 * Scrolls with the mouse wheel. It needs the native helper of the driver.
 */
public interface CanScroll extends ExecutesMethod {
    /**
     * Scrolls the window under a position.
     *
     * @param options the position and the distance
     */
    default void scroll(ScrollOptions options) {
        CommandExecutionHelper.executeScript(this, "linux: scroll", options.toArguments());
    }
}
