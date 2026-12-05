package io.appium.java_client.drivers.xcuitest;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public class XCUITestScreenRecordTest extends AppXCUITestTest {

    @Test
    public void verifyBasicScreenRecordingWorks() throws InterruptedException {
        driver.startRecordingScreen(
                new XCUITestStartScreenRecordingOptions()
                        .withTimeLimit(Duration.ofSeconds(10))
        );
        Thread.sleep(5000);
        String result = driver.stopRecordingScreen();
        assertThat(result, is(not(emptyString())));
    }

}
