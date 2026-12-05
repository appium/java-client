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

package io.appium.java_client.drivers.espresso.pagefactory;

import io.appium.java_client.drivers.espresso.EspressoLocators;
import io.appium.java_client.pagefactory.NativeLocators;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EspressoPageFactoryTest {
    private static void assertLocator(By by, String strategy, String value) {
        var parameters = ((By.Remotable) by).getRemoteParameters();
        assertEquals(strategy, parameters.using());
        assertEquals(value, parameters.value());
    }

    @Test
    void registersTheAnnotationsOfTheDriver() {
        NativeLocators locators = EspressoPageFactory.LOCATORS;

        assertEquals(EspressoFindBy.class, locators.singleLocator().orElseThrow());
        assertEquals(EspressoFindBys.class, locators.chainedLocator().orElseThrow());
        assertEquals(EspressoFindAll.class, locators.allLocator().orElseThrow());
        assertEquals(EspressoHowToUseLocators.class, locators.groupStrategyAnnotation().orElseThrow());
        assertEquals(EspressoOverrideWidget.class, locators.widgetOverrideAnnotation().orElseThrow());
    }

    @Test
    void registersTheStrategiesOfTheDriver() {
        NativeLocators locators = EspressoPageFactory.LOCATORS;

        assertEquals(List.of("androidDataMatcher", "androidViewMatcher"),
                StreamSupport.stream(locators.strategyNames().spliterator(), false)
                        .sorted().collect(Collectors.toList()));
        assertLocator(locators.strategy("androidDataMatcher").orElseThrow().apply("d"), "-android datamatcher", "d");
        assertLocator(locators.strategy("androidViewMatcher").orElseThrow().apply("v"),
                "-android viewmatcher", "v");
        assertLocator(EspressoLocators.androidViewTag("t"), "-android viewtag", "t");
    }
}
