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

package io.appium.java_client.drivers.xcuitest.pagefactory;

import io.appium.java_client.drivers.xcuitest.XCUITestLocators;
import io.appium.java_client.pagefactory.NativeLocators;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XCUITestPageFactoryTest {
    private static void assertLocator(By by, String strategy, String value) {
        var parameters = ((By.Remotable) by).getRemoteParameters();
        assertEquals(strategy, parameters.using());
        assertEquals(value, parameters.value());
    }

    @Test
    void registersTheAnnotationsOfTheDriver() {
        NativeLocators locators = XCUITestPageFactory.LOCATORS;

        assertEquals(XCUITestFindBy.class, locators.singleLocator().orElseThrow());
        assertEquals(XCUITestFindBys.class, locators.chainedLocator().orElseThrow());
        assertEquals(XCUITestFindAll.class, locators.allLocator().orElseThrow());
        assertEquals(XCUITestHowToUseLocators.class, locators.groupStrategyAnnotation().orElseThrow());
        assertEquals(XCUITestOverrideWidget.class, locators.widgetOverrideAnnotation().orElseThrow());
    }

    @Test
    void registersTheStrategiesOfTheDriver() {
        NativeLocators locators = XCUITestPageFactory.LOCATORS;

        assertEquals(List.of("iOSClassChain", "iOSNsPredicate"),
                StreamSupport.stream(locators.strategyNames().spliterator(), false).sorted().collect(Collectors.toList()));
        assertLocator(locators.strategy("iOSClassChain").orElseThrow().apply("c"), "-ios class chain", "c");
        assertLocator(locators.strategy("iOSNsPredicate").orElseThrow().apply("p"), "-ios predicate string", "p");
    }
}
