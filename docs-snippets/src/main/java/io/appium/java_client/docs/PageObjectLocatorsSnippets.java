package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.espresso.pagefactory.EspressoFindBy;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2By;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindAll;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBys;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2HowToUseLocators;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindAll;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestHowToUseLocators;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.support.FindAll;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.How;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

@SuppressWarnings({"unused", "deprecation"})
class PageObjectLocatorsSnippets {
    // --8<-- [start:find-by]
    public class SearchPage {
        @FindBy(id = "search")
        private WebElement searchBox;

        @FindBy(how = How.CSS, using = "a.result")
        private List<WebElement> results;

        // The form first, then the button inside of it
        @FindBys({@FindBy(css = "form"), @FindBy(css = "input[type=submit]")})
        private WebElement submit;

        // Any of the two
        @FindAll({@FindBy(id = "ok"), @FindBy(name = "ok")})
        private WebElement ok;
    }
    // --8<-- [end:find-by]

    // --8<-- [start:uiautomator2]
    public class AndroidPage {
        @UiAutomator2FindBy(accessibility = "Save")
        private WebElement save;

        @UiAutomator2FindBy(id = "com.example.app:id/title")
        private WebElement title;

        @UiAutomator2FindBy(androidPredicate = "text == 'Gallery' AND clickable == true")
        private WebElement gallery;

        @UiAutomator2FindBy(androidClassChain = "**/android.widget.TextView[`text == 'Hello World'`]")
        private List<WebElement> labels;

        @UiAutomator2FindBy(xpath = "//android.widget.Button[@text='OK']")
        private WebElement ok;
    }
    // --8<-- [end:uiautomator2]

    // --8<-- [start:xcuitest]
    public class IosPage {
        @XCUITestFindBy(accessibility = "Save")
        private WebElement save;

        @XCUITestFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND label == 'Save'")
        private WebElement saveButton;

        @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name BEGINSWITH 'Item'`]")
        private List<WebElement> items;

        @XCUITestFindBy(xpath = "//XCUIElementTypeButton[@name='OK']")
        private WebElement ok;
    }
    // --8<-- [end:xcuitest]

    // --8<-- [start:espresso]
    public class EspressoPage {
        @EspressoFindBy(accessibility = "Save")
        private WebElement save;

        @EspressoFindBy(id = "com.example.app:id/title")
        private WebElement title;
    }
    // --8<-- [end:espresso]

    // --8<-- [start:cross-platform]
    public class CrossPlatformPage {
        @FindBy(css = "button.save")                // browser or WebView
        @UiAutomator2FindBy(accessibility = "Save") // native Android
        @XCUITestFindBy(accessibility = "Save")     // native iOS
        private WebElement save;

        @FindBy(css = "ul.items > li")
        @UiAutomator2FindBy(id = "com.example.app:id/item")
        @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeCell")
        private List<WebElement> items;
    }
    // --8<-- [end:cross-platform]

    // --8<-- [start:chain]
    public class ChainPage {
        // The list first, then the first text view inside of it
        @UiAutomator2FindBy(id = "com.example.app:id/list")
        @UiAutomator2FindBy(className = "android.widget.TextView")
        @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeTable")
        @XCUITestFindBy(className = "XCUIElementTypeStaticText")
        private WebElement firstItem;
    }
    // --8<-- [end:chain]

    // --8<-- [start:find-bys-all]
    public class SetsPage {
        // The same chain as two repeated @UiAutomator2FindBy annotations
        @UiAutomator2FindBys({
            @UiAutomator2By(id = "com.example.app:id/list"),
            @UiAutomator2By(className = "android.widget.TextView")
        })
        private WebElement firstItem;

        // Any of the two locators matches
        @XCUITestFindAll({
            @XCUITestBy(accessibility = "OK"),
            @XCUITestBy(accessibility = "Done")
        })
        private WebElement confirm;
    }
    // --8<-- [end:find-bys-all]

    // --8<-- [start:priority]
    public class PriorityPage {
        // Chain: the form, then any of the two buttons, then the label of the button
        @UiAutomator2FindBy(id = "com.example.app:id/form")
        @UiAutomator2FindAll(value = {
            @UiAutomator2By(accessibility = "OK"),
            @UiAutomator2By(accessibility = "Done")
        }, priority = 1)
        @UiAutomator2FindBy(className = "android.widget.TextView", priority = 2)
        private WebElement label;
    }
    // --8<-- [end:priority]

    // --8<-- [start:group-strategy]
    public class AllPossiblePage {
        // The first locator that finds something wins
        @UiAutomator2HowToUseLocators(LocatorGroupStrategy.ALL_POSSIBLE)
        @UiAutomator2FindBy(accessibility = "Save")
        @UiAutomator2FindBy(id = "com.example.app:id/save")
        @XCUITestHowToUseLocators(LocatorGroupStrategy.ALL_POSSIBLE)
        @XCUITestFindBy(accessibility = "Save")
        @XCUITestFindBy(iOSNsPredicate = "label == 'Save'")
        private WebElement save;
    }

    // The strategy of a class applies to all its fields
    @XCUITestHowToUseLocators(LocatorGroupStrategy.ALL_POSSIBLE)
    public class IosAllPossiblePage {
        @XCUITestFindBy(accessibility = "Save")
        @XCUITestFindBy(iOSNsPredicate = "label == 'Save'")
        private WebElement save;
    }
    // --8<-- [end:group-strategy]

    // --8<-- [start:by-fields]
    public class LocatorsPage {
        @UiAutomator2FindBy(accessibility = "Save")
        @XCUITestFindBy(accessibility = "Save")
        private AppiumBy saveBy;

        @FindBy(css = "button.save")
        @UiAutomator2FindBy(id = "com.example.app:id/save")
        @XCUITestFindBy(accessibility = "Save")
        private By saveLocator;
    }
    // --8<-- [end:by-fields]
}
