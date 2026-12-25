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

package io.appium.java_client.docs;

import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.plugins.detoxxcuitest.DetoxBy;
import io.appium.java_client.plugins.detoxxcuitest.DetoxContext;
import io.appium.java_client.plugins.detoxxcuitest.DetoxDirection;
import io.appium.java_client.plugins.detoxxcuitest.DetoxEdge;
import io.appium.java_client.plugins.detoxxcuitest.DetoxOptions;
import io.appium.java_client.plugins.detoxxcuitest.DetoxSpeed;
import io.appium.java_client.plugins.detoxxcuitest.DetoxSwipeOptions;
import io.appium.java_client.plugins.detoxxcuitest.DetoxXcuitestPlugin;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBy;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;

@SuppressWarnings("unused")
class DetoxXcuitestPluginSnippets {
    void session() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 17")
                .setApp("/path/to/MyApp.app");
        DetoxOptions.enabled().applyTo(options);  // appium:detox = true

        var driver = new XCUITestDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            var detox = new DetoxXcuitestPlugin<>(driver);
            driver.context(DetoxContext.DETOX.getName());  // waits for the app to connect to Detox
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

            var list = driver.findElement(DetoxBy.predicate("type == 'UITableView'"));
            detox.scrollTo(list, DetoxEdge.BOTTOM);
            System.out.println(detox.detoxStatus());

            driver.context(DetoxContext.NATIVE_APP.getName());  // back to XCUITest
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }

    void options(XCUITestOptions platformOptions) {
        // --8<-- [start:options]
        DetoxOptions.builder()
                .connectTimeout(Duration.ofMinutes(1))
                .maxTimerWait(Duration.ofSeconds(2))
                .blacklistUrls(List.of(".*analytics.*"))
                .build()
                .applyTo(platformOptions);
        // --8<-- [end:options]
    }

    void gestures(DetoxXcuitestPlugin<XCUITestDriver> detox, WebElement list, WebElement row, WebElement slider) {
        // --8<-- [start:gestures]
        detox.scroll(list, DetoxDirection.DOWN, 300);
        detox.swipe(row, DetoxDirection.LEFT, new DetoxSwipeOptions().setSpeed(DetoxSpeed.SLOW));
        detox.multiTap(row, 2);
        detox.adjustSlider(slider, 0.25);
        // --8<-- [end:gestures]
    }

    // --8<-- [start:page]
    static class SettingsScreen {
        @DetoxFindBy(predicate = "type == 'UIButton' AND label == 'Save'")
        private WebElement save;

        @DetoxFindBy(accessibility = "row")
        private List<WebElement> rows;
    }
    // --8<-- [end:page]

    // --8<-- [start:both-contexts]
    static class LoginScreen {
        @XCUITestFindBy(iOSNsPredicate = "name == 'login'")  // NATIVE_APP
        @FindBy(id = "login")                                // DETOX: the testID
        private WebElement login;
    }
    // --8<-- [end:both-contexts]

    void pageObject(DetoxXcuitestPlugin<XCUITestDriver> detox) {
        // --8<-- [start:page-init]
        var screen = new SettingsScreen();
        PageFactory.initElements(new AppiumFieldDecorator(detox.pageContext()), screen);

        detox.driver().context(DetoxContext.DETOX.getName());
        screen.save.click();
        // --8<-- [end:page-init]
    }
}
