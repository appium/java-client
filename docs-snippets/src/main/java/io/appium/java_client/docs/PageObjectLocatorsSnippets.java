package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AccessibilityId;
import io.appium.java_client.pagefactory.AndroidBy;
import io.appium.java_client.pagefactory.AndroidFindAll;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AndroidFindBys;
import io.appium.java_client.pagefactory.HowToUseLocators;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.iOSXCUITBy;
import io.appium.java_client.pagefactory.iOSXCUITFindAll;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.support.FindAll;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.How;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

@SuppressWarnings("unused")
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

    // --8<-- [start:shared-accessibility]
    public class CheckoutPage {
        @AccessibilityId("Save")
        @FindBy(id = "save-web")
        private WebElement save;

        @AccessibilityId("Cancel")
        @AndroidFindBy(id = "com.example.app:id/cancel")
        private WebElement cancel;
    }
    // --8<-- [end:shared-accessibility]

    // --8<-- [start:android]
    public class AndroidPage {
        @AndroidFindBy(accessibility = "Save")
        private WebElement save;

        @AndroidFindBy(id = "com.example.app:id/title")
        private WebElement title;

        @AndroidFindBy(androidPredicate = "text == 'Gallery' AND clickable == true")
        private WebElement gallery;

        @AndroidFindBy(androidClassChain = "**/android.widget.TextView[`text == 'Hello World'`]")
        private List<WebElement> labels;

        @AndroidFindBy(xpath = "//android.widget.Button[@text='OK']")
        private WebElement ok;
    }
    // --8<-- [end:android]

    // --8<-- [start:espresso]
    public class EspressoPage {
        @AndroidFindBy(accessibility = "Save")
        private WebElement save;

        @AndroidFindBy(androidViewMatcher = "{\"name\": \"hasEntry\", \"args\": [\"title\", \"WebView3\"]}")
        private WebElement webView;

        @AndroidFindBy(androidDataMatcher = "{\"name\": \"hasEntry\", \"args\": [\"title\", \"TextClock\"]}")
        private WebElement clock;
    }
    // --8<-- [end:espresso]

    // --8<-- [start:ios]
    public class IosPage {
        @iOSXCUITFindBy(accessibility = "Save")
        private WebElement save;

        @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND label == 'Save'")
        private WebElement saveButton;

        @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name BEGINSWITH 'Item'`]")
        private List<WebElement> items;

        @iOSXCUITFindBy(xpath = "//XCUIElementTypeButton[@name='OK']")
        private WebElement ok;
    }
    // --8<-- [end:ios]

    // --8<-- [start:cross-platform]
    public class CrossPlatformPage {
        @FindBy(css = "button.save")           // browser or WebView
        @AndroidFindBy(accessibility = "Save") // native Android
        @iOSXCUITFindBy(accessibility = "Save") // native iOS
        private WebElement save;

        @FindBy(css = "ul.items > li")
        @AndroidFindBy(id = "com.example.app:id/item")
        @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell")
        private List<WebElement> items;
    }
    // --8<-- [end:cross-platform]

    // --8<-- [start:chain]
    public class ChainPage {
        // The list first, then the first text view inside of it
        @AndroidFindBy(id = "com.example.app:id/list")
        @AndroidFindBy(className = "android.widget.TextView")
        @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeTable")
        @iOSXCUITFindBy(className = "XCUIElementTypeStaticText")
        private WebElement firstItem;
    }
    // --8<-- [end:chain]

    // --8<-- [start:find-bys-all]
    public class SetsPage {
        // The same chain as two repeated @AndroidFindBy annotations
        @AndroidFindBys({
            @AndroidBy(id = "com.example.app:id/list"),
            @AndroidBy(className = "android.widget.TextView")
        })
        private WebElement firstItem;

        // Any of the two locators matches
        @iOSXCUITFindAll({
            @iOSXCUITBy(accessibility = "OK"),
            @iOSXCUITBy(accessibility = "Done")
        })
        private WebElement confirm;
    }
    // --8<-- [end:find-bys-all]

    // --8<-- [start:priority]
    public class PriorityPage {
        // Chain: the form, then any of the two buttons, then the label of the button
        @AndroidFindBy(id = "com.example.app:id/form")
        @AndroidFindAll(value = {
            @AndroidBy(accessibility = "OK"),
            @AndroidBy(accessibility = "Done")
        }, priority = 1)
        @AndroidFindBy(className = "android.widget.TextView", priority = 2)
        private WebElement label;
    }
    // --8<-- [end:priority]

    // --8<-- [start:group-strategy]
    public class AllPossiblePage {
        // The first locator that finds something wins, on both platforms
        @HowToUseLocators(
                androidAutomation = LocatorGroupStrategy.ALL_POSSIBLE,
                iOSXCUITAutomation = LocatorGroupStrategy.ALL_POSSIBLE)
        @AndroidFindBy(accessibility = "Save")
        @AndroidFindBy(id = "com.example.app:id/save")
        @iOSXCUITFindBy(accessibility = "Save")
        @iOSXCUITFindBy(iOSNsPredicate = "label == 'Save'")
        private WebElement save;
    }

    // The strategy of a class applies to all its fields. Name both platforms:
    // the one that is left out is CHAIN, not the default of the decorator.
    @HowToUseLocators(
            androidAutomation = LocatorGroupStrategy.ALL_POSSIBLE,
            iOSXCUITAutomation = LocatorGroupStrategy.ALL_POSSIBLE)
    public class AllPossibleClassPage {
        @AndroidFindBy(accessibility = "Save")
        @AndroidFindBy(id = "com.example.app:id/save")
        @iOSXCUITFindBy(accessibility = "Save")
        @iOSXCUITFindBy(iOSNsPredicate = "label == 'Save'")
        private WebElement save;
    }
    // --8<-- [end:group-strategy]

    // --8<-- [start:by-fields]
    public class LocatorsPage {
        @AndroidFindBy(accessibility = "Save")
        @iOSXCUITFindBy(accessibility = "Save")
        private AppiumBy saveBy;

        @FindBy(css = "button.save")
        @AndroidFindBy(id = "com.example.app:id/save")
        @iOSXCUITFindBy(accessibility = "Save")
        private By saveLocator;
    }
    // --8<-- [end:by-fields]
}
