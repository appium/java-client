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

import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2HowToUseLocators;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2PageFactory;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestHowToUseLocators;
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

    private static class RecordingAndroidDriver extends AbstractStubWebDriver.StubAndroidDriver implements ByRecorder {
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

    private static class RecordingIOSDriver extends AbstractStubWebDriver.StubIOSXCUITDriver implements ByRecorder {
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
        @UiAutomator2FindBy(id = "submit")
        @UiAutomator2FindBy(id = "done")
        @XCUITestFindBy(id = "submit")
        @XCUITestFindBy(id = "done")
        private WebElement submitButton;

        @UiAutomator2HowToUseLocators(CHAIN)
        @XCUITestHowToUseLocators(CHAIN)
        @UiAutomator2FindBy(id = "parent")
        @UiAutomator2FindBy(id = "child")
        @XCUITestFindBy(id = "parent")
        @XCUITestFindBy(id = "child")
        private WebElement explicitChainElement;

        @UiAutomator2HowToUseLocators(ALL_POSSIBLE)
        @UiAutomator2FindBy(id = "one")
        @UiAutomator2FindBy(id = "two")
        @XCUITestFindBy(id = "one")
        @XCUITestFindBy(id = "two")
        private WebElement androidOnlyAllPossibleElement;

        @UiAutomator2FindBy(id = "root")
        @XCUITestFindBy(id = "root")
        private SubWidget widget;

        @UiAutomator2FindBy(id = "itemRoot")
        @XCUITestFindBy(id = "itemRoot")
        private List<SubWidget> widgets;

        @UiAutomator2FindBy(id = "annotatedWidget1")
        @UiAutomator2FindBy(id = "annotatedWidget2")
        @XCUITestFindBy(id = "annotatedWidget1")
        @XCUITestFindBy(id = "annotatedWidget2")
        private ClassAnnotatedWidget annotatedWidget;
    }

    public static class SubWidget extends Widget {
        @UiAutomator2FindBy(id = "inner1")
        @UiAutomator2FindBy(id = "inner2")
        @XCUITestFindBy(id = "inner1")
        @XCUITestFindBy(id = "inner2")
        private WebElement innerButton;

        protected SubWidget(WebElement element) {
            super(element);
        }

        public WebElement getInnerButton() {
            return innerButton;
        }
    }

    @UiAutomator2HowToUseLocators(CHAIN)
    @XCUITestHowToUseLocators(CHAIN)
    public static class ClassAnnotatedWidget extends Widget {
        @UiAutomator2FindBy(id = "widgetInner1")
        @UiAutomator2FindBy(id = "widgetInner2")
        @XCUITestFindBy(id = "widgetInner1")
        @XCUITestFindBy(id = "widgetInner2")
        private WebElement innerElement;

        protected ClassAnnotatedWidget(WebElement element) {
            super(element);
        }

        public WebElement getInnerElement() {
            return innerElement;
        }
    }

    @UiAutomator2HowToUseLocators(ALL_POSSIBLE)
    @XCUITestHowToUseLocators(ALL_POSSIBLE)
    public static class ClassAnnotatedPage {
        @UiAutomator2FindBy(id = "submit")
        @UiAutomator2FindBy(id = "done")
        @XCUITestFindBy(id = "submit")
        @XCUITestFindBy(id = "done")
        protected WebElement submitButton;

        @UiAutomator2HowToUseLocators(CHAIN)
        @XCUITestHowToUseLocators(CHAIN)
        @UiAutomator2FindBy(id = "parent")
        @UiAutomator2FindBy(id = "child")
        @XCUITestFindBy(id = "parent")
        @XCUITestFindBy(id = "child")
        protected WebElement explicitChainElement;
    }

    public static class InheritedClassAnnotatedPage extends ClassAnnotatedPage {
        @UiAutomator2FindBy(id = "cancel")
        @UiAutomator2FindBy(id = "close")
        @XCUITestFindBy(id = "cancel")
        @XCUITestFindBy(id = "close")
        private WebElement cancelButton;
    }

    public static class UnannotatedBasePage {
        @UiAutomator2FindBy(id = "base1")
        @UiAutomator2FindBy(id = "base2")
        @XCUITestFindBy(id = "base1")
        @XCUITestFindBy(id = "base2")
        protected WebElement baseElement;
    }

    @UiAutomator2HowToUseLocators(ALL_POSSIBLE)
    @XCUITestHowToUseLocators(ALL_POSSIBLE)
    public static class AnnotatedSubclassOfUnannotatedBasePage extends UnannotatedBasePage {
    }

    @UiAutomator2HowToUseLocators(ALL_POSSIBLE)
    @XCUITestHowToUseLocators(ALL_POSSIBLE)
    public interface AllPossibleLocatorsMarker {
    }

    public static class InterfaceAnnotatedPage implements AllPossibleLocatorsMarker {
        @UiAutomator2FindBy(id = "iface1")
        @UiAutomator2FindBy(id = "iface2")
        @XCUITestFindBy(id = "iface1")
        @XCUITestFindBy(id = "iface2")
        private WebElement interfaceElement;
    }

    @UiAutomator2HowToUseLocators(ALL_POSSIBLE)
    @XCUITestHowToUseLocators(ALL_POSSIBLE)
    public static class EnclosingAnnotatedContainer {
        public static class NestedPage {
            @UiAutomator2FindBy(id = "nested1")
            @UiAutomator2FindBy(id = "nested2")
            @XCUITestFindBy(id = "nested1")
            @XCUITestFindBy(id = "nested2")
            private WebElement nestedElement;
        }
    }

    @Test
    public void defaultsToChainWhenNotConfigured() {
        RecordingAndroidDriver androidDriver = new RecordingAndroidDriver();
        UnannotatedPage androidPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(androidDriver), androidPage);
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(androidDriver, () -> androidPage.submitButton.isDisplayed())
        );

        RecordingIOSDriver iosDriver = new RecordingIOSDriver();
        UnannotatedPage iosPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(iosDriver), iosPage);
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(iosDriver, () -> iosPage.submitButton.isDisplayed())
        );
    }

    @Test
    public void rejectsNullDefaultLocatorGroupStrategy() {
        RecordingAndroidDriver driver = new RecordingAndroidDriver();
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
                () -> new DefaultElementByBuilder(UiAutomator2PageFactory.LOCATORS, null)
        );
    }

    @Test
    public void programmaticDefaultLocatorStrategyAppliesToUnannotatedFieldsWidgetsAndWidgetLists() {
        RecordingAndroidDriver androidDriver = new RecordingAndroidDriver();
        UnannotatedPage androidPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(androidDriver, ALL_POSSIBLE), androidPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> androidPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(androidDriver, () -> androidPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> androidPage.widget.getInnerButton().isDisplayed())
        );
        assertEquals(2, androidPage.widgets.size());
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> androidPage.widgets.get(0).getInnerButton().isDisplayed())
        );
        // ClassAnnotatedWidget carries @HowToUseLocators(CHAIN), overriding the decorator's ALL_POSSIBLE
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(androidDriver, () -> androidPage.annotatedWidget.getInnerElement().isDisplayed())
        );
        // Single-platform field annotation @UiAutomator2HowToUseLocators(ALL_POSSIBLE):
        // Android uses ALL_POSSIBLE, while iOS ignores it and uses the decorator's default
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> androidPage.androidOnlyAllPossibleElement.isDisplayed())
        );

        RecordingIOSDriver iosDriver = new RecordingIOSDriver();
        UnannotatedPage iosPage = new UnannotatedPage();
        initElements(new AppiumFieldDecorator(iosDriver, Duration.ZERO, ALL_POSSIBLE), iosPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(iosDriver, () -> iosPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(iosDriver, () -> iosPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(iosDriver, () -> iosPage.widget.getInnerButton().isDisplayed())
        );
        assertEquals(2, iosPage.widgets.size());
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(iosDriver, () -> iosPage.widgets.get(0).getInnerButton().isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(iosDriver, () -> iosPage.annotatedWidget.getInnerElement().isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(iosDriver, () -> iosPage.androidOnlyAllPossibleElement.isDisplayed())
        );
    }

    @Test
    public void explicitNativeLocatorsReachTheWidgetsOfADriverWithoutRegistration() {
        RecordingAndroidDriver driver = new RecordingAndroidDriver() {
            @Override
            public NativeLocators nativeLocators() {
                return NativeLocators.NONE;
            }
        };
        UnannotatedPage page = new UnannotatedPage();
        initElements(
                new AppiumFieldDecorator(driver, Duration.ZERO, ALL_POSSIBLE, UiAutomator2PageFactory.LOCATORS),
                page
        );

        assertInstanceOf(ByAll.class, lastRecordedBy(driver, () -> page.submitButton.isDisplayed()));
        assertInstanceOf(ByAll.class, lastRecordedBy(driver, () -> page.widget.getInnerButton().isDisplayed()));
    }

    @Test
    public void classLevelHowToUseLocatorsAppliesAcrossHierarchyInterfacesAndEnclosingClasses() {
        RecordingAndroidDriver androidDriver = new RecordingAndroidDriver();
        InheritedClassAnnotatedPage inheritedPage = new InheritedClassAnnotatedPage();
        initElements(new AppiumFieldDecorator(androidDriver), inheritedPage);

        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> inheritedPage.submitButton.isDisplayed())
        );
        assertInstanceOf(
                ByChained.class,
                lastRecordedBy(androidDriver, () -> inheritedPage.explicitChainElement.isDisplayed())
        );
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> inheritedPage.cancelButton.isDisplayed())
        );

        AnnotatedSubclassOfUnannotatedBasePage subclassPage = new AnnotatedSubclassOfUnannotatedBasePage();
        initElements(new AppiumFieldDecorator(androidDriver), subclassPage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> subclassPage.baseElement.isDisplayed())
        );

        InterfaceAnnotatedPage interfacePage = new InterfaceAnnotatedPage();
        initElements(new AppiumFieldDecorator(androidDriver), interfacePage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> interfacePage.interfaceElement.isDisplayed())
        );

        EnclosingAnnotatedContainer.NestedPage nestedPage = new EnclosingAnnotatedContainer.NestedPage();
        initElements(new AppiumFieldDecorator(androidDriver), nestedPage);
        assertInstanceOf(
                ByAll.class,
                lastRecordedBy(androidDriver, () -> nestedPage.nestedElement.isDisplayed())
        );
    }
}
