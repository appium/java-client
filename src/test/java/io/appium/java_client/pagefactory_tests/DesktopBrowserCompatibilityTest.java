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
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestHowToUseLocators;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver.StubBrowserDriver;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.PageFactory;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;
import static java.time.Duration.ofSeconds;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class DesktopBrowserCompatibilityTest {
    @XCUITestHowToUseLocators(ALL_POSSIBLE)
    @UiAutomator2FindBy(className = "someClass")
    @XCUITestFindBy(xpath = "//selector[1]") @XCUITestFindBy(xpath = "//someTag")
    @FindBys({@FindBy(id = "main"), @FindBy(tagName = "p")})
    private List<WebElement> foundLinks;
    private List<WebElement> main; //this list is located by id="main"
    private WebDriver trap1;
    private List<UiAutomator2Driver> trap2;

    @Test public void browserDriverTest() {
        WebDriver driver = new StubBrowserDriver();
        PageFactory.initElements(new AppiumFieldDecorator(driver, ofSeconds(15)), this);
        assertNotEquals(0, foundLinks.size());
        assertNotEquals(0, main.size());
        assertNull(trap1);
        assertNull(trap2);
        foundLinks.forEach(element -> assertFalse(Widget.class.isAssignableFrom(element.getClass())));
    }
}
