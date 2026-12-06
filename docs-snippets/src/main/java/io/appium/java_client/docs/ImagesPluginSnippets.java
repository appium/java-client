package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.plugins.images.ImagesBy;
import io.appium.java_client.plugins.images.ImagesOptions;
import io.appium.java_client.plugins.images.ImagesPlugin;
import io.appium.java_client.plugins.images.ImagesSetting;
import io.appium.java_client.plugins.images.ScreenshotState;
import io.appium.java_client.plugins.images.comparison.FeatureDetector;
import io.appium.java_client.plugins.images.comparison.FeaturesMatchingOptions;
import io.appium.java_client.plugins.images.comparison.MatchingFunction;
import io.appium.java_client.plugins.images.comparison.OccurrenceMatchingOptions;
import io.appium.java_client.plugins.images.comparison.SimilarityMatchingOptions;
import org.openqa.selenium.OutputType;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Base64;

@SuppressWarnings("unused")
class ImagesPluginSnippets {
    void wrap(UiAutomator2Driver driver) {
        // --8<-- [start:wrap]
        var images = new ImagesPlugin<>(driver);

        // or set the image settings of the session at the same time
        var tuned = new ImagesPlugin<>(driver, ImagesOptions.builder()
                .matchThreshold(0.8)
                .elementTapStrategy(ImagesOptions.TapStrategy.W3C_ACTIONS)
                .build());
        // --8<-- [end:wrap]
    }

    void findByImage(ImagesPlugin<UiAutomator2Driver> images) throws IOException {
        // --8<-- [start:find]
        var driver = images.driver(); // still a UiAutomator2Driver

        var button = driver.findElement(ImagesBy.image(new File("/path/to/button.png")));
        button.click();

        var all = driver.findElements(ImagesBy.image(new File("/path/to/icon.png")));
        // --8<-- [end:find]
    }

    void imageElement(ImagesPlugin<UiAutomator2Driver> images) throws IOException {
        // --8<-- [start:element]
        images.setSetting(ImagesSetting.GET_MATCHED_IMAGE_RESULT, true);

        var element = images.driver().findElement(ImagesBy.image(new File("/path/to/button.png")));
        var area = element.getRect();
        var score = element.getAttribute("score");   // similarity in the range 0..1
        var visual = element.getAttribute("visual"); // the matched region as base64, needs the setting above
        // --8<-- [end:element]
    }

    void settings(ImagesPlugin<UiAutomator2Driver> images) {
        // --8<-- [start:settings]
        images.setSetting(ImagesSetting.IMAGE_MATCH_THRESHOLD, 0.7)
                .setSetting(ImagesSetting.GET_MATCHED_IMAGE_RESULT, true);

        images.setSettings(ImagesOptions.builder()
                .fixScreenshotDims(false)
                .checkElementStaleness(false)
                .defaultTemplateScale(0.5)
                .build());
        // --8<-- [end:settings]
    }

    void similarity(ImagesPlugin<UiAutomator2Driver> images) throws IOException {
        // --8<-- [start:similarity]
        var result = images.getImagesSimilarity(
                new File("/path/to/expected.png"),
                new File("/path/to/actual.png"),
                new SimilarityMatchingOptions().withEnabledVisualization());

        System.out.println(result.getScore()); // 1 for identical images
        result.storeVisualization(new File("/tmp/similarity.png"));
        // --8<-- [end:similarity]
    }

    void occurrence(ImagesPlugin<UiAutomator2Driver> images, UiAutomator2Driver driver) throws IOException {
        // --8<-- [start:occurrence]
        var screenshot = Base64.getEncoder().encode(driver.getScreenshotAs(OutputType.BYTES));
        var logo = Base64.getEncoder().encode(Files.readAllBytes(new File("/path/to/logo.png").toPath()));

        var result = images.findImageOccurrence(screenshot, logo, new OccurrenceMatchingOptions()
                .withThreshold(0.9));
        var rect = result.getRect();
        System.out.printf("found at %d,%d with score %.2f%n", rect.getX(), rect.getY(), result.getScore());

        var many = images.findImageOccurrence(screenshot, logo, new OccurrenceMatchingOptions().enableMultiple());
        for (var match : many.getMultiple()) {
            System.out.println(match.getRect());
        }
        // --8<-- [end:occurrence]
    }

    void features(ImagesPlugin<UiAutomator2Driver> images) throws IOException {
        // --8<-- [start:features]
        var result = images.matchImagesFeatures(
                new File("/path/to/full.png"),
                new File("/path/to/rotated-or-scaled.png"),
                new FeaturesMatchingOptions()
                        .withDetectorName(FeatureDetector.ORB)
                        .withMatchFunc(MatchingFunction.BRUTE_FORCE_HAMMING)
                        .withGoodMatchesFactor(40));

        System.out.printf("%d of %d points match%n", result.getCount(), result.getTotalCount());
        var area = result.getRect1();
        // --8<-- [end:features]
    }

    void screenshotState(ImagesPlugin<UiAutomator2Driver> images, UiAutomator2Driver driver) {
        // --8<-- [start:state]
        var state = new ScreenshotState(images, () -> {
            try {
                return ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }).remember();

        driver.findElement(AppiumBy.accessibilityId("Refresh")).click();
        state.verifyChanged(Duration.ofSeconds(5), 0.9); // throws ScreenshotComparisonTimeout otherwise
        // --8<-- [end:state]
    }
}
