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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AndroidSearchingTest extends BaseAndroidTest {
    private static final By CLICKABLE = UiAutomator2Locators.androidUIAutomator("new UiSelector().clickable(true)");

    @BeforeEach
    public void setup() {
        startActivity(".ApiDemos");
    }

    // The elements are not read: the activity is still laid out after the start and they may go stale.

    @Test public void findByAccessibilityIdTest() {
        assertNotNull(driver.findElement(AppiumBy.accessibilityId("Graphics")));
        assertEquals(1, driver.findElements(AppiumBy.accessibilityId("Graphics")).size());
    }

    @Test public void findByAndroidUIAutomatorTest() {
        assertNotNull(driver.findElement(CLICKABLE));
        assertTrue(driver.findElements(CLICKABLE).size() > 1);
    }

    @Test public void findByXPathTest() {
        By byXPath = By.xpath("//android.widget.TextView[contains(@text, 'Animat')]");
        assertNotNull(driver.findElement(byXPath));
        assertEquals(1, driver.findElements(byXPath).size());
    }

    @Test public void findInsideAnElementTest() {
        var wait = new WebDriverWait(driver, Duration.ofSeconds(20)).ignoring(StaleElementReferenceException.class);
        assertNotNull(wait.until(d -> d.findElement(By.id("android:id/content"))
                .findElement(AppiumBy.accessibilityId("Graphics"))));
        assertEquals(1, wait.until(d -> d.findElement(By.id("android:id/content"))
                .findElements(AppiumBy.accessibilityId("Graphics"))).size());
    }
}
