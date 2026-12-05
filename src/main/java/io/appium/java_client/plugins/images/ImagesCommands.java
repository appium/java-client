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

package io.appium.java_client.plugins.images;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.plugins.images.comparison.BaseComparisonOptions;
import io.appium.java_client.plugins.images.comparison.ComparisonMode;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The commands (routes) of the Appium images plugin.
 */
public final class ImagesCommands {
    /** The command that compares images. */
    public static final String COMPARE_IMAGES = "compareImages";

    /**
     * The commands of the plugin, to be added to a driver with {@code addCommands}.
     */
    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            COMPARE_IMAGES, AppiumCommand.postC("/session/:sessionId/appium/compare_images"));

    private ImagesCommands() {
    }

    /**
     * Forms a {@link Map} of parameters for images comparison.
     *
     * @param mode one of possible comparison modes
     * @param img1Data base64-encoded data of the first image
     * @param img2Data base64-encoded data of the second image
     * @param options comparison options
     * @return key-value pairs
     */
    public static Map.Entry<String, Map<String, ?>> compareImagesCommand(
            ComparisonMode mode, byte[] img1Data, byte[] img2Data, @Nullable BaseComparisonOptions options) {
        var args = new HashMap<String, Object>();
        args.put("mode", mode.toString());
        args.put("firstImage", new String(img1Data, StandardCharsets.UTF_8));
        args.put("secondImage", new String(img2Data, StandardCharsets.UTF_8));
        Optional.ofNullable(options).ifPresent(opts -> args.put("options", options.build()));
        return Map.entry(COMPARE_IMAGES, Collections.unmodifiableMap(args));
    }
}
