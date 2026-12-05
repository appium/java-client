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

package io.appium.java_client.pagefactory_tests;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.PageFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

import static java.time.Duration.ofSeconds;

public class MobileBrowserCompatibilityTest {

    private WebDriver driver;

    private AppiumDriverLocalService service;

    @UiAutomator2FindBy(className = "someClass")
    @UiAutomator2FindBy(xpath = "//someTag")
    private AppiumWebElement btnG; //this element should be found by id = 'btnG' or name = 'btnG'

    @FindBy(name = "q")
    @UiAutomator2FindBy(uiAutomator = "new UiSelector().resourceId(\"android:id/someId\")")
    private WebElement searchTextField;

    @UiAutomator2FindBy(className = "someClass")
    @FindBys({@FindBy(className = "r"), @FindBy(tagName = "a")})
    private List<WebElement> foundLinks;

    /**
     * The setting up.
     */
    @BeforeEach
    public void setUp() {
        service = AppiumDriverLocalService.buildDefaultService();
        service.start();

        UiAutomator2Options options = new UiAutomator2Options()
                .withBrowserName(UiAutomator2Options.BROWSER_DEFAULT)
                .setDeviceName("Android Emulator");
        driver = new UiAutomator2Driver(service.getUrl(), options);
        //This time out is set because test can be run on slow Android SDK emulator
        PageFactory.initElements(new AppiumFieldDecorator(driver, ofSeconds(5)), this);
    }

    /**
     * finishing.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }

        if (service != null) {
            service.stop();
        }
    }

    @Test
    public void test() {
        driver.get("https://www.google.com");

        searchTextField.sendKeys("Hello");
        btnG.click();
        Assertions.assertNotEquals(0, foundLinks.size());
    }

}
