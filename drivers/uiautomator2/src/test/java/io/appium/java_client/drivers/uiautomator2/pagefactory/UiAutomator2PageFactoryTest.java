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

package io.appium.java_client.drivers.uiautomator2.pagefactory;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Locators;
import io.appium.java_client.pagefactory.NativeLocators;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UiAutomator2PageFactoryTest {
    private static void assertLocator(By by, String strategy, String value) {
        var parameters = ((By.Remotable) by).getRemoteParameters();
        assertEquals(strategy, parameters.using());
        assertEquals(value, parameters.value());
    }

    @Test
    void registersTheAnnotationsOfTheDriver() {
        NativeLocators locators = UiAutomator2PageFactory.LOCATORS;

        assertEquals(UiAutomator2FindBy.class, locators.singleLocator().orElseThrow());
        assertEquals(UiAutomator2FindBys.class, locators.chainedLocator().orElseThrow());
        assertEquals(UiAutomator2FindAll.class, locators.allLocator().orElseThrow());
        assertEquals(UiAutomator2HowToUseLocators.class, locators.groupStrategyAnnotation().orElseThrow());
        assertEquals(UiAutomator2OverrideWidget.class, locators.widgetOverrideAnnotation().orElseThrow());
    }

    @Test
    void registersTheStrategiesOfTheDriver() {
        NativeLocators locators = UiAutomator2PageFactory.LOCATORS;

        assertEquals(List.of("androidClassChain", "androidPredicate", "uiAutomator"),
                StreamSupport.stream(locators.strategyNames().spliterator(), false)
                        .sorted().collect(Collectors.toList()));
        assertLocator(locators.strategy("androidClassChain").orElseThrow().apply("c"), "-android class chain", "c");
        assertLocator(locators.strategy("androidPredicate").orElseThrow().apply("p"),
                "-android predicate string", "p");
        assertLocator(locators.strategy("uiAutomator").orElseThrow().apply("u"), "-android uiautomator", "u");
        assertLocator(UiAutomator2Locators.androidUIAutomator("u"), "-android uiautomator", "u");
    }
}
