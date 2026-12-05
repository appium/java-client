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

package io.appium.java_client;

import io.appium.java_client.annotations.ExtensionApi;

/**
 * What to do when a command that is being added has the same name as a command the driver already knows, either
 * a standard one or one that was added earlier, and a different method or URL. Adding the very same definition
 * again is never a clash.
 *
 * @see CanAddCommands
 */
@ExtensionApi
public enum CommandClashPolicy {
    /** Keep the known command, ignore the new one and log a warning. */
    KEEP_EXISTING,
    /**
     * Replace the known command with the new one and log it. This is the only way to override a standard command.
     */
    REPLACE,
    /**
     * Throw an {@link IllegalArgumentException} naming the clashing commands and add none of the given ones.
     */
    FAIL
}
