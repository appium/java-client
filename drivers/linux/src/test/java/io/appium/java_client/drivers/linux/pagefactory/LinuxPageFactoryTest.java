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

package io.appium.java_client.drivers.linux.pagefactory;

import io.appium.java_client.drivers.linux.LinuxDriver;
import io.appium.java_client.drivers.linux.options.LinuxOptions;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinuxPageFactoryTest {
    private final StubAppiumServer server = new StubAppiumServer("Linux")
            .respond("POST /session/s1/element",
                    "{\"value\":{\"element-6066-11e4-a52e-4f735466cecf\":\"e1\"}}")
            .respond("GET /session/s1/element/e1/text", "{\"value\":\"t\"}");

    static class Page {
        @LinuxFindBy(linuxPredicate = "name == 'a'")
        WebElement predicate;

        @LinuxFindBy(linuxClassChain = "**/button")
        WebElement classChain;

        @LinuxFindBy(accessibility = "b")
        WebElement accessibility;

        @LinuxFindBy(id = "c")
        WebElement id;

        @LinuxFindBy(className = "button")
        WebElement className;

        WebElement unannotated;
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private void assertFind(WebElement element, String using, String value) {
        element.getText();
        var index = server.requests().lastIndexOf("POST /session/s1/element");
        assertEquals(Map.of("using", using, "value", value), server.bodies().get(index));
    }

    @Test
    void annotatedFieldsUseTheStrategiesOfTheDriver() {
        var page = new Page();
        PageFactory.initElements(
                new AppiumFieldDecorator(new LinuxDriver(server.url(), new LinuxOptions())), page);

        assertFind(page.predicate, "-linux predicate string", "name == 'a'");
        assertFind(page.classChain, "-linux class chain", "**/button");
        assertFind(page.accessibility, "accessibility id", "b");
        assertFind(page.id, "id", "c");
        assertFind(page.className, "class name", "button");
        assertFind(page.unannotated, "id", "unannotated");
    }
}
