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

package io.appium.java_client.drivers.linux.clipboard;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * Reads and writes the text of the clipboard of the session.
 */
public interface HasClipboard extends ExecutesMethod {
    /**
     * Sets the text of the clipboard.
     *
     * @param text the text, at most 1 MiB in UTF-8
     */
    default void setClipboardText(String text) {
        // The driver rejects the line breaks of the MIME encoding
        var content = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
        CommandExecutionHelper.executeScript(this, "linux: setClipboard", Map.of("content", content));
    }

    /**
     * Gets the text of the clipboard.
     *
     * @return the text, or an empty string if the clipboard holds no text
     */
    default String getClipboardText() {
        String content = requireNonNull(CommandExecutionHelper.executeScript(this, "linux: getClipboard"));
        return new String(Base64.getDecoder().decode(content), StandardCharsets.UTF_8);
    }
}
