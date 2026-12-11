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
import io.appium.java_client.internal.pagefactory.bys.builder.AppiumByBuilder;
import io.appium.java_client.internal.pagefactory.bys.builder.HowToUseSelectors;
import io.appium.java_client.pagefactory.NativeLocators;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

        assertEquals(List.of("androidDataMatcher", "androidText", "androidViewMatcher"),
                StreamSupport.stream(locators.strategyNames().spliterator(), false)
                        .sorted().collect(Collectors.toList()));
        assertLocator(locators.strategy("androidDataMatcher").orElseThrow().apply("d"), "-android datamatcher", "d");
        assertLocator(locators.strategy("androidViewMatcher").orElseThrow().apply("v"),
                "-android viewmatcher", "v");
        assertLocator(locators.strategy("androidText").orElseThrow().apply("x"), "text", "x");
        assertLocator(EspressoLocators.androidViewTag("t"), "-android viewtag", "t");
    }

    @EspressoFindBy(androidText = "")
    private Object emptyText;

    @EspressoFindBy(androidText = "OK")
    private Object okText;

    @EspressoFindBy(id = "x")
    private Object byId;

    @EspressoFindBy
    private Object nothing;

    private static By build(String field) throws NoSuchFieldException {
        var annotation = EspressoPageFactoryTest.class.getDeclaredField(field).getAnnotation(EspressoFindBy.class);
        var builder = new AppiumByBuilder(EspressoPageFactory.LOCATORS) {
            @Override public By buildBy() {
                return null;
            }

            @Override public boolean isLookupCached() {
                return false;
            }

            @Override public By buildDefaultBy() {
                return null;
            }

            @Override public By buildNativeBy() {
                return null;
            }

            @Override public void assertValidAnnotations() {
            }
        };
        return builder.createBy(new java.lang.annotation.Annotation[]{annotation}, HowToUseSelectors.USE_ONE);
    }

    @Test
    void annotationFillsTheLocatorWithAnEmptyText() throws NoSuchFieldException {
        assertLocator(build("emptyText"), "text", "");
        assertLocator(build("okText"), "text", "OK");
        assertLocator(build("byId"), "id", "x");
        var e = assertThrows(IllegalArgumentException.class, () -> build("nothing"));
        assertTrue(e.getMessage().startsWith("@EspressoFindBy: one of "), e.getMessage());
    }

    @Test
    void androidTextAllowsAnEmptyValue() {
        assertLocator(EspressoLocators.androidText(""), "text", "");
        assertThrows(IllegalArgumentException.class, () -> EspressoLocators.androidViewTag(""));
    }
}
