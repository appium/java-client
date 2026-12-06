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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AndroidSearchingTest extends BaseAndroidTest {

    @BeforeEach
    public void setup() {
        startActivity(".ApiDemos");
    }

    @Test public void findByAccessibilityIdTest() {
        assertNotEquals(driver.findElement(AppiumBy.accessibilityId("Graphics")).getText(), null);
        assertEquals(driver.findElements(AppiumBy.accessibilityId("Graphics")).size(), 1);
    }

    @Test public void findByAndroidUIAutomatorTest() {
        assertNotEquals(driver
                .findElement(UiAutomator2Locators
                .androidUIAutomator("new UiSelector().clickable(true)")).getText(), null);
        assertNotEquals(driver
                .findElements(UiAutomator2Locators
                .androidUIAutomator("new UiSelector().clickable(true)")).size(), 0);
        assertNotEquals(driver
                .findElements(UiAutomator2Locators
                .androidUIAutomator("new UiSelector().clickable(true)")).size(), 1);
    }

    @Test public void findByXPathTest() {
        By byXPath = By.xpath("//android.widget.TextView[contains(@text, 'Animat')]");
        assertNotNull(driver.findElement(byXPath).getText());
        assertEquals(driver.findElements(byXPath).size(), 1);
    }

    @Test public void findInsideAnElementTest() {
        // the activity is still being laid out after the start, so the parent may go stale
        var wait = new WebDriverWait(driver, Duration.ofSeconds(20)).ignoring(StaleElementReferenceException.class);
        assertNotNull(wait.until(d -> d.findElement(By.id("android:id/content"))
                .findElement(AppiumBy.accessibilityId("Graphics"))).getText());
        assertNotEquals(0, wait.until(d -> d.findElement(By.id("android:id/content"))
                .findElements(AppiumBy.accessibilityId("Graphics"))).size());
    }
}
