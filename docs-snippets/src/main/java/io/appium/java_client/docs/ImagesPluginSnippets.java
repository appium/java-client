package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.Setting;
import io.appium.java_client.ScreenshotState;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.imagecomparison.FeatureDetector;
import io.appium.java_client.imagecomparison.FeaturesMatchingOptions;
import io.appium.java_client.imagecomparison.MatchingFunction;
import io.appium.java_client.imagecomparison.OccurrenceMatchingOptions;
import io.appium.java_client.imagecomparison.SimilarityMatchingOptions;
import org.openqa.selenium.OutputType;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

@SuppressWarnings("unused")
class ImagesPluginSnippets {
    void findByImage(AndroidDriver driver) throws IOException {
        // --8<-- [start:find]
        var template = Base64.getEncoder().encodeToString(
                Files.readAllBytes(new File("/path/to/button.png").toPath()));

        var button = driver.findElement(AppiumBy.image(template));
        button.click();

        var all = driver.findElements(AppiumBy.image(template));
        // --8<-- [end:find]
    }

    void imageElement(AndroidDriver driver, String template) {
        // --8<-- [start:element]
        driver.setSetting(Setting.GET_MATCHED_IMAGE_RESULT, true);

        var element = driver.findElement(AppiumBy.image(template));
        var area = element.getRect();
        var score = element.getAttribute("score");   // similarity in the range 0..1
        var visual = element.getAttribute("visual"); // the matched region as base64, needs the setting above
        // --8<-- [end:element]
    }

    void settings(AndroidDriver driver) {
        // --8<-- [start:settings]
        driver.setSetting(Setting.IMAGE_MATCH_THRESHOLD, 0.7);
        driver.setSetting(Setting.IMAGE_ELEMENT_TAP_STRATEGY, "w3cActions");

        driver.setSettings(Map.of(
                Setting.FIX_IMAGE_FIND_SCREENSHOT_DIMENSIONS.toString(), false,
                Setting.CHECK_IMAGE_ELEMENT_STALENESS.toString(), false,
                Setting.DEFAULT_IMAGE_TEMPLATE_SCALE.toString(), 0.5));
        // --8<-- [end:settings]
    }

    void similarity(AndroidDriver driver) throws IOException {
        // --8<-- [start:similarity]
        var result = driver.getImagesSimilarity(
                new File("/path/to/expected.png"),
                new File("/path/to/actual.png"),
                new SimilarityMatchingOptions().withEnabledVisualization());

        System.out.println(result.getScore()); // 1 for identical images
        result.storeVisualization(new File("/tmp/similarity.png"));
        // --8<-- [end:similarity]
    }

    void occurrence(AndroidDriver driver) throws IOException {
        // --8<-- [start:occurrence]
        var screenshot = Base64.getEncoder().encode(driver.getScreenshotAs(OutputType.BYTES));
        var logo = Base64.getEncoder().encode(Files.readAllBytes(new File("/path/to/logo.png").toPath()));

        var result = driver.findImageOccurrence(screenshot, logo, new OccurrenceMatchingOptions()
                .withThreshold(0.9));
        var rect = result.getRect();
        System.out.printf("found at %d,%d with score %.2f%n", rect.getX(), rect.getY(), result.getScore());

        var many = driver.findImageOccurrence(screenshot, logo, new OccurrenceMatchingOptions().enableMultiple());
        for (var match : many.getMultiple()) {
            System.out.println(match.getRect());
        }
        // --8<-- [end:occurrence]
    }

    void features(AndroidDriver driver) throws IOException {
        // --8<-- [start:features]
        var result = driver.matchImagesFeatures(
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

    void screenshotState(AndroidDriver driver) {
        // --8<-- [start:state]
        var state = new ScreenshotState(driver, () -> {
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
