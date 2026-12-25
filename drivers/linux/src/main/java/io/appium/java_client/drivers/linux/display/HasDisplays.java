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

package io.appium.java_client.drivers.linux.display;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;
import org.openqa.selenium.OutputType;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * The monitors of the session and their screenshots. These need the native helper of the driver.
 */
public interface HasDisplays extends ExecutesMethod {
    /**
     * Lists the monitors ordered by position.
     *
     * @return the displays
     */
    default List<Display> listDisplays() {
        List<Map<String, Object>> displays = requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: listDisplays"));
        return displays.stream().map(Display::new).collect(Collectors.toUnmodifiableList());
    }

    /**
     * Takes a screenshot of each display.
     *
     * @return the screenshots ordered by display position
     */
    default List<DisplayScreenshot> takeDisplayScreenshots() {
        return toScreenshots(CommandExecutionHelper.executeScript(this, "linux: screenshots"));
    }

    /**
     * Takes a screenshot of one display.
     *
     * @param displayId the id of the display, see {@link #listDisplays()}
     * @return the screenshot
     */
    default DisplayScreenshot takeDisplayScreenshot(String displayId) {
        return toScreenshots(CommandExecutionHelper.executeScript(this, "linux: screenshots",
                Map.of("displayId", requireNonNull(displayId)))).get(0);
    }

    /**
     * Takes a screenshot of the current window with its decorations.
     *
     * @param <X> the result type
     * @param outputType the form, e.g. {@link OutputType#FILE}
     * @return the PNG picture
     */
    default <X> X takeWindowScreenshot(OutputType<X> outputType) {
        return outputType.convertFromBase64Png(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: windowScreenshot")));
    }

    private static List<DisplayScreenshot> toScreenshots(Object result) {
        //noinspection unchecked
        return ((List<Map<String, Object>>) requireNonNull(result)).stream()
                .map(DisplayScreenshot::new)
                .collect(Collectors.toUnmodifiableList());
    }
}
