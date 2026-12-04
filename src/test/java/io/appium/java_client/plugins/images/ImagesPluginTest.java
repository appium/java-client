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

import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.CanAddCommands;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.HasSettings;
import io.appium.java_client.MobileCommand;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.plugins.images.comparison.SimilarityMatchingResult;
import io.appium.java_client.remote.AppiumW3CHttpCommandCodec;
import io.appium.java_client.remote.Command;
import io.appium.java_client.remote.Response;
import io.appium.java_client.remote.SessionId;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImagesPluginTest {

    private static final class FakeDriver implements HasSettings, CanAddCommands {
        private final Map<String, AppiumCommandInfo> commands = new HashMap<>();
        private final List<String> calls = new ArrayList<>();
        private final List<Map<String, ?>> parameters = new ArrayList<>();

        @Override
        public Response execute(String driverCommand, Map<String, ?> params) {
            calls.add(driverCommand);
            parameters.add(params);
            Response response = new Response();
            response.setValue(Map.of("score", 0.75));
            return response;
        }

        @Override
        public Response execute(String driverCommand) {
            return execute(driverCommand, Map.of());
        }

        @Override
        public void addCommands(Map<String, AppiumCommandInfo> toAdd, CommandClashPolicy policy) {
            commands.putAll(toAdd);
        }
    }

    @Test
    void registersTheCommandsOfThePlugin() {
        FakeDriver driver = new FakeDriver();
        new ImagesPlugin<>(driver);

        assertEquals(MobileCommand.postC("/session/:sessionId/appium/compare_images"),
                driver.commands.get("compareImages"));
    }

    @Test
    void theRegisteredRouteReachesTheServerRoute() {
        AppiumCommandInfo info = ImagesCommands.COMMANDS.get(ImagesCommands.COMPARE_IMAGES);
        AppiumW3CHttpCommandCodec codec = new AppiumW3CHttpCommandCodec();
        codec.defineCommand(ImagesCommands.COMPARE_IMAGES, info.getMethod(), info.getUrl());

        var request = codec.encode(new Command(new SessionId("s1"), ImagesCommands.COMPARE_IMAGES, Map.of()));
        assertEquals("/session/s1/appium/compare_images", request.getUri());
        assertEquals(HttpMethod.POST, request.getMethod());
    }

    @Test
    void keepsTheExactDriverType() {
        FakeDriver driver = new FakeDriver();

        assertSame(driver, new ImagesPlugin<>(driver).driver());
    }

    @Test
    void comparesImagesThroughTheDriver() {
        FakeDriver driver = new FakeDriver();
        SimilarityMatchingResult result = new ImagesPlugin<>(driver)
                .getImagesSimilarity("first".getBytes(), "second".getBytes());

        assertEquals(0.75, result.getScore());
        assertEquals(List.of("compareImages"), driver.calls);
        Map<String, ?> params = driver.parameters.get(0);
        assertEquals("getSimilarity", params.get("mode"));
        assertEquals("first", params.get("firstImage"));
        assertEquals("second", params.get("secondImage"));
    }

    @Test
    void setsASettingThroughTheDriver() {
        FakeDriver driver = new FakeDriver();
        new ImagesPlugin<>(driver).setSetting(ImagesSetting.IMAGE_MATCH_THRESHOLD, 0.8);

        assertEquals(List.of("setSettings"), driver.calls);
        assertEquals(Map.of("settings", Map.of("imageMatchThreshold", 0.8)), driver.parameters.get(0));
    }

    @Test
    void appliesOptionsInTheConstructor() {
        FakeDriver driver = new FakeDriver();
        new ImagesPlugin<>(driver, ImagesOptions.builder()
                .matchThreshold(0.8)
                .matchMethod("TM_CCORR_NORMED")
                .fixScreenshotDims(false)
                .elementTapStrategy(ImagesOptions.TapStrategy.TOUCH_ACTIONS)
                .build());

        assertEquals(List.of("setSettings"), driver.calls);
        assertEquals(Map.of("settings", Map.of(
                "imageMatchThreshold", 0.8,
                "imageMatchMethod", "TM_CCORR_NORMED",
                "fixImageFindScreenshotDims", false,
                "imageElementTapStrategy", "touchActions")), driver.parameters.get(0));
    }

    @Test
    void sendsNoSettingsForEmptyOptions() {
        FakeDriver driver = new FakeDriver();
        new ImagesPlugin<>(driver, ImagesOptions.builder().build());

        assertEquals(List.of(), driver.calls);
    }

    @Test
    void validatesTheOptions() {
        assertThrows(IllegalArgumentException.class, () -> ImagesOptions.builder().matchThreshold(1.1));
        assertThrows(IllegalArgumentException.class, () -> ImagesOptions.builder().matchThreshold(-0.1));
        assertThrows(IllegalArgumentException.class, () -> ImagesOptions.builder().defaultTemplateScale(0));
        assertThrows(IllegalArgumentException.class, () -> ImagesOptions.builder().matchMethod(""));
    }

    @Test
    void createsTheImageLocator() {
        By by = ImagesBy.image("aGVsbG8=");
        By.Remotable.Parameters parameters = ((By.Remotable) by).getRemoteParameters();

        assertEquals("-image", parameters.using());
        assertEquals("aGVsbG8=", parameters.value());
        assertEquals("AppiumBy.image: aGVsbG8=", by.toString());
    }
}
