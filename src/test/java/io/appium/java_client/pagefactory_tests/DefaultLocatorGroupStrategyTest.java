/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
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

import io.appium.java_client.internal.pagefactory.DefaultElementByBuilder;
import io.appium.java_client.internal.pagefactory.bys.ContentMappedBy;
import io.appium.java_client.internal.pagefactory.bys.builder.ByChained;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.pagefactory_tests.widget.tests.StubWebElement;
import io.appium.java_client.support.pagefactory.ByAll;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaHowToUseLocators;
import io.appium.java_client.teststubs.alpha.StubAlphaPageFactory;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import io.appium.java_client.teststubs.beta.StubBetaHowToUseLocators;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;
import static io.appium.java_client.pagefactory.LocatorGroupStrategy.CHAIN;
import static io.appium.java_client.support.PageFactory.initElements;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DefaultLocatorGroupStrategyTest {

    private interface ByRecorder {
        List<By> recordedBys();
    }

    private static class RecordingStubElement extends StubWebElement {
        private final List<By> recordedBys;

        RecordingStubElement(WebDriver driver, By by, List<By> recordedBys) {
            super(driver, by);
            this.recordedBys = recordedBys;
        }

        @Override
        public RecordingStubElement findElement(By by) {
            if (by instanceof ContentMappedBy) {
                return (RecordingStubElement) by.findElement(this);
            }
            recordedBys.add(by);
            return new RecordingStubElement(getWrappedDriver(), by, recordedBys);
        }

        @Override
        public List<WebElement> findElements(By by) {
            if (by instanceof ContentMappedBy) {
                return by.findElements(this);
            }
            recordedBys.add(by);
            return List.of(
                    new RecordingStubElement(getWrappedDriver(), by, recordedBys),
                    new RecordingStubElement(getWrappedDriver(), by, recordedBys)
            );
        }
    }

    private static class RecordingAlphaDriver extends AbstractStubWebDriver.StubAlphaDriver implements ByRecorder {
        private final List<By> recordedBys = new ArrayList<>();

        @Override
        public List<By> recordedBys() {
            return recordedBys;
        }

        @Override
        public StubWebElement findElement(By by) {
            if (by instanceof ContentMappedBy) {
                return (StubWebElement) by.findElement(this);
            }
            recordedBys.add(by);
            return new RecordingStubElement(this, by, recordedBys);
        }

        @Override
        public List<WebElement> findElements(By by) {
            if (by instanceof ContentMappedBy) {
                return by.findElements(this);
            }
            recordedBys.add(by);
            return List.of(
                    new RecordingStubElement(this, by, recordedBys),
                    new RecordingStubElement(this, by, recordedBys)
            );
        }
    }

    private static class RecordingBETADriver extends AbstractStubWebDriver.StubBetaDriver implements ByRecorder {
        private final List<By> recordedBys = new ArrayList<>();

        @Override
        public List<By> recordedBys() {
            return recordedBys;
        }

        @Override
        public StubWebElement findElement(By by) {
            if (by instanceof ContentMappedBy) {
                return (StubWebElement) by.findElement(this);
            }
            recordedBys.add(by);
            return new RecordingStubElement(this, by, recordedBys);
        }

        @Override
        public List<WebElement> findElements(By by) {
            if (by instanceof ContentMappedBy) {
                return by.findElements(this);
            }
            recordedBys.add(by);
            return List.of(
                    new RecordingStubElement(this, by, recordedBys),
                    new RecordingStubElement(this, by, recordedBys)
            );
        }
    }

    private static By lastRecordedBy(ByRecorder recorder, Runnable lookup) {
        recorder.recordedBys().clear();
        lookup.run();
        List<By> bys = recorder.recordedBys();
        return bys.get(bys.size() - 1);
    }

    public static class UnannotatedPage {
        @StubAlphaFindBy(id = "submit")
        @StubAlphaFindBy(id = "done")
        @StubBetaFindBy(id = "submit")
        @StubBetaFindBy(id = "done")
        private WebElement submitButton;

        @StubAlphaHowToUseLocators(CHAIN)
        @StubBetaHowToUseLocators(CHAIN)
        @StubAlphaFindBy(id = "parent")
        @StubAlphaFindBy(id = "child")
        @StubBetaFindBy(id = "parent")
        @StubBetaFindBy(id = "child")
        private WebElement explicitChainElement;

        @StubAlphaHowToUseLocators(ALL_POSSIBLE)
        @StubAlphaFindBy(id = "one")
        @StubAlphaFindBy(id = "two")
        @StubBetaFindBy(id = "one")
        @StubBetaFindBy(id = "two")
        private WebElement alphaOnlyAllPossibleElement;

        @StubAlphaFindBy(id = "root")
        @StubBetaFindBy(id = "root")
        private SubWidget widget;

        @StubAlphaFindBy(id = "itemRoot")
        @StubBetaFindBy(id = "itemRoot")
        private List<SubWidget> widgets;

        @StubAlphaFindBy(id = "annotatedWidget1")
        @StubAlphaFindBy(id = "annotatedWidget2")
        @StubBetaFindBy(id = "annotatedWidget1")
        @StubBetaFindBy(id = "annotatedWidget2")
        private ClassAnnotatedWidget annotatedWidget;
    }

    public static class SubWidget extends Widget {
        @StubAlphaFindBy(id = "inner1")
        @StubAlphaFindBy(id = "inner2")
        @StubBetaFindBy(id = "inner1")
        @StubBetaFindBy(id = "inner2")
        private WebElement innerButton;

        protected SubWidget(WebElement element) {
            super(element);
        }

        public WebElement getInnerButton() {
            return innerButton;
        }
    }

    @StubAlphaHowToUseLocators(CHAIN)
    @StubBetaHowToUseLocators(CHAIN)
    public static class ClassAnnotatedWidget extends Widget {
        @StubAlphaFindBy(id = "widgetInner1")
        @StubAlphaFindBy(id = "widgetInner2")
        @StubBetaFindBy(id = "widgetInner1")
        @StubBetaFindBy(id = "widgetInner2")
        private WebElement innerElement;

        protected ClassAnnotatedWidget(WebElement element) {
            super(element);
        }

        public WebElement getInnerElement() {
            return innerElement;
        }
    }

    @StubAlphaHowToUseLocators(ALL_POSSIBLE)
    @StubBetaHowToUseLocators(ALL_POSSIBLE)
    public static class ClassAnnotatedPage {
        @StubAlphaFindBy(id = "submit")
        @StubAlphaFindBy(id = "done")
        @StubBetaFindBy(id = "submit")
        @StubBetaFindBy(id = "done")
        protected WebElement submitButton;

        @StubAlphaHowToUseLocators(CHAIN)
        @StubBetaHowToUseLocators(CHAIN)
        @StubAlphaFindBy(id = "parent")
        @StubAlphaFindBy(id = "child")
        @StubBetaFindBy(id = "parent")
        @StubBetaFindBy(id = "child")
        protected WebElement explicitChainElement;
    }

    public static class InheritedClassAnnotatedPage extends ClassAnnotatedPage {
        @StubAlphaFindBy(id = "cancel")
        @StubAlphaFindBy(id = "close")
        @StubBetaFindBy(id = "cancel")
        @StubBetaFindBy(id = "close")
        private WebElement cancelButton;
    }

    public static class UnannotatedBasePage {
        @StubAlphaFindBy(id = "base1")
        @StubAlphaFindBy(id = "base2")
        @StubBetaFindBy(id = "base1")
        @StubBetaFindBy(id = "base2")
        protected WebElement baseElement;
    }

    @StubAlphaHowToUseLocators(ALL_POSSIBLE)
    @StubBetaHowToUseLocators(ALL_POSSIBLE)
    public static class AnnotatedSubclassOfUnannotatedBasePage extends UnannotatedBasePage {
    }

    @StubAlphaHowToUseLocators(ALL_POSSIBLE)
    @StubBetaHowToUseLocators(ALL_POSSIBLE)
    public interface AllPossibleLocatorsMarker {
    }

    public static class InterfaceAnnotatedPage implements AllPossibleLocatorsMarker {
        @StubAlphaFindBy(id = "iface1")
        @StubAlphaFindBy(id = "iface2")
        @StubBetaFindBy(id = "iface1")
        @StubBetaFindBy(id = "iface2")
        private WebElement interfaceElement;
    }

    @StubAlphaHowToUseLocators(ALL_POSSIBLE)
    @StubBetaHowToUseLocators(ALL_POSSIBLE)
    public static class EnclosingAnnotatedContainer {
        public static class NestedPage {
            @StubAlphaFindBy(id = "nested1")
            @StubAlphaFindBy(id = "nested2")
            @StubBetaFindBy(id = "nested1")
            @StubBetaFindBy(id = "nested2")
            private WebElement nestedElement;
        }
    }

    @Test
    public void defaultsToChainWhenNotConfigured() {
        RecordingAlphaDriver alphaDriver = new RecordingAlphaDriver();
        UnannotatedPage alphaPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(alphaDriver), alphaPage);
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.submitButton.isDisplayed())
        );

        RecordingBETADriver betaDriver = new RecordingBETADriver();
        UnannotatedPage betaPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(betaDriver), betaPage);
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(betaDriver, () -> betaPage.submitButton.isDisplayed())
        );
    }

    @Test
    public void rejectsNullDefaultLocatorGroupStrategy() {
        RecordingAlphaDriver driver = new RecordingAlphaDriver();
        assertThrows(
                NullPointerException.class,
                () -> new AppiumFieldDecorator(driver, (LocatorGroupStrategy) null)
        );
        assertThrows(
                NullPointerException.class,
                () -> new AppiumFieldDecorator(driver, Duration.ZERO, null)
        );
        assertThrows(
                NullPointerException.class,
                () -> new DefaultElementByBuilder(StubAlphaPageFactory.LOCATORS, null)
        );
    }

    @Test
    public void programmaticDefaultLocatorStrategyAppliesToUnannotatedFieldsWidgetsAndWidgetLists() {
        RecordingAlphaDriver alphaDriver = new RecordingAlphaDriver();
        UnannotatedPage alphaPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(alphaDriver, ALL_POSSIBLE), alphaPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.widget.getInnerButton().isDisplayed())
        );
        assertEquals(2, alphaPage.widgets.size());
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.widgets.get(0).getInnerButton().isDisplayed())
        );
        // ClassAnnotatedWidget carries @HowToUseLocators(CHAIN), overriding the decorator's ALL_POSSIBLE
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.annotatedWidget.getInnerElement().isDisplayed())
        );
        // Single-platform field annotation @StubAlphaHowToUseLocators(ALL_POSSIBLE):
        // Alpha uses ALL_POSSIBLE, while beta ignores it and uses the decorator's default
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> alphaPage.alphaOnlyAllPossibleElement.isDisplayed())
        );

        RecordingBETADriver betaDriver = new RecordingBETADriver();
        UnannotatedPage betaPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(betaDriver, Duration.ZERO, ALL_POSSIBLE), betaPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(betaDriver, () -> betaPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(betaDriver, () -> betaPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(betaDriver, () -> betaPage.widget.getInnerButton().isDisplayed())
        );
        assertEquals(2, betaPage.widgets.size());
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(betaDriver, () -> betaPage.widgets.get(0).getInnerButton().isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(betaDriver, () -> betaPage.annotatedWidget.getInnerElement().isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(betaDriver, () -> betaPage.alphaOnlyAllPossibleElement.isDisplayed())
        );
    }

    @Test
    public void explicitNativeLocatorsReachTheWidgetsOfADriverWithoutRegistration() {
        RecordingAlphaDriver driver = new RecordingAlphaDriver() {
            @Override
            public NativeLocators nativeLocators() {
                return NativeLocators.NONE;
            }
        };
        UnannotatedPage page = new UnannotatedPage();
        initElements(
                new AppiumFieldDecorator(driver, Duration.ZERO, ALL_POSSIBLE, StubAlphaPageFactory.LOCATORS),
                page
        );

        assertInstanceOf(ByAll.class, lastRecordedBy(driver, () -> page.submitButton.isDisplayed()));
        assertInstanceOf(ByAll.class, lastRecordedBy(driver, () -> page.widget.getInnerButton().isDisplayed()));
    }

    @Test
    public void classLevelHowToUseLocatorsAppliesAcrossHierarchyInterfacesAndEnclosingClasses() {
        RecordingAlphaDriver alphaDriver = new RecordingAlphaDriver();
        InheritedClassAnnotatedPage inheritedPage = new InheritedClassAnnotatedPage();
        initElements(new AppiumFieldDecorator(alphaDriver), inheritedPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> inheritedPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(alphaDriver, () -> inheritedPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> inheritedPage.cancelButton.isDisplayed())
        );

        AnnotatedSubclassOfUnannotatedBasePage subclassPage = new AnnotatedSubclassOfUnannotatedBasePage();
        initElements(new AppiumFieldDecorator(alphaDriver), subclassPage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> subclassPage.baseElement.isDisplayed())
        );

        InterfaceAnnotatedPage interfacePage = new InterfaceAnnotatedPage();
        initElements(new AppiumFieldDecorator(alphaDriver), interfacePage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> interfacePage.interfaceElement.isDisplayed())
        );

        EnclosingAnnotatedContainer.NestedPage nestedPage = new EnclosingAnnotatedContainer.NestedPage();
        initElements(new AppiumFieldDecorator(alphaDriver), nestedPage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(alphaDriver, () -> nestedPage.nestedElement.isDisplayed())
        );
    }
}
