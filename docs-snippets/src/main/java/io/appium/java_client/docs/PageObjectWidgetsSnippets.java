package io.appium.java_client.docs;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.WebElementWidget;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.support.FindBy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

@SuppressWarnings("unused")
class PageObjectWidgetsSnippets {
    // --8<-- [start:row-widget]
    @AndroidFindBy(id = "com.example.app:id/row")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    public static class ProductRow extends Widget {
        @AndroidFindBy(id = "com.example.app:id/title")
        @iOSXCUITFindBy(accessibility = "title")
        private WebElement title;

        @AndroidFindBy(id = "com.example.app:id/price")
        @iOSXCUITFindBy(accessibility = "price")
        private WebElement price;

        protected ProductRow(WebElement root) {
            super(root);
        }

        public String title() {
            return title.getText();
        }

        public String price() {
            return price.getText();
        }

        public void open() {
            getWrappedElement().click();
        }
    }
    // --8<-- [end:row-widget]

    // --8<-- [start:rows-page]
    public static class CatalogPage {
        // No locator: the one of the ProductRow class finds each row
        private List<ProductRow> rows;

        // The locator of the field replaces the one of the class
        @AndroidFindBy(id = "com.example.app:id/featured")
        @iOSXCUITFindBy(accessibility = "featured")
        private ProductRow featured;

        public int count() {
            return rows.size();
        }

        public ProductRow row(int index) {
            return rows.get(index);
        }

        public ProductRow featured() {
            return featured;
        }
    }
    // --8<-- [end:rows-page]

    // --8<-- [start:element-widget]
    @AndroidFindBy(id = "com.example.app:id/row")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    public static class ElementRow extends WebElementWidget {
        protected ElementRow(WebElement root) {
            super(root);
        }
    }

    public static void openWhenReady(WebDriver driver, ElementRow row) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(row))
                .click();
    }
    // --8<-- [end:element-widget]

    // --8<-- [start:nested-widgets]
    @AndroidFindBy(id = "com.example.app:id/products")
    @iOSXCUITFindBy(accessibility = "products")
    public static class ProductList extends Widget {
        // The rows are searched inside of the root element of the list
        private List<ProductRow> rows;

        protected ProductList(WebElement root) {
            super(root);
        }

        public ProductRow row(int index) {
            return rows.get(index);
        }
    }

    public static class ShopPage {
        private ProductList products;
    }
    // --8<-- [end:nested-widgets]

    // --8<-- [start:widget-inheritance]
    @AndroidFindBy(id = "com.example.app:id/row")
    public static class BaseRow extends Widget {
        protected BaseRow(WebElement root) {
            super(root);
        }
    }

    // Found by the locator of BaseRow
    public static class SimpleRow extends BaseRow {
        protected SimpleRow(WebElement root) {
            super(root);
        }
    }

    // Found by its own locator, which replaces the one of BaseRow
    @AndroidFindBy(id = "com.example.app:id/wide_row")
    public static class WideRow extends BaseRow {
        protected WideRow(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:widget-inheritance]

    // --8<-- [start:cross-platform-widget]
    @FindBy(css = ".row")
    @AndroidFindBy(id = "com.example.app:id/row")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    public static class SharedRow extends Widget {
        @FindBy(css = ".title")
        @AndroidFindBy(id = "com.example.app:id/title")
        @iOSXCUITFindBy(accessibility = "title")
        private WebElement title;

        protected SharedRow(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:cross-platform-widget]

    // --8<-- [start:override-widget]
    public abstract static class Dialog extends Widget {
        protected Dialog(WebElement root) {
            super(root);
        }

        public abstract void confirm();
    }

    @FindBy(css = ".modal")
    public static class WebDialog extends Dialog {
        @FindBy(css = "button.ok")
        private WebElement ok;

        protected WebDialog(WebElement root) {
            super(root);
        }

        @Override
        public void confirm() {
            ok.click();
        }
    }

    @AndroidFindBy(id = "android:id/parentPanel")
    public static class AndroidDialog extends Dialog {
        @AndroidFindBy(id = "android:id/button1")
        private WebElement ok;

        protected AndroidDialog(WebElement root) {
            super(root);
        }

        @Override
        public void confirm() {
            ok.click();
        }

        public void dismissAndroidPermissionDialog() {
            ok.click();
        }
    }

    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeAlert")
    public static class IosDialog extends Dialog {
        @iOSXCUITFindBy(accessibility = "OK")
        private WebElement ok;

        protected IosDialog(WebElement root) {
            super(root);
        }

        @Override
        public void confirm() {
            ok.click();
        }
    }

    public static class DialogPage {
        @OverrideWidget(
                html = WebDialog.class,
                androidUIAutomator = AndroidDialog.class,
                iOSXCUITAutomation = IosDialog.class)
        private Dialog dialog;

        public void accept() {
            dialog.confirm();
        }

        public void dismissOnAndroid() {
            ((AndroidDialog) dialog.getSelfReference()).dismissAndroidPermissionDialog();
        }
    }
    // --8<-- [end:override-widget]

    // --8<-- [start:override-interface]
    public interface Banner {
        String text();
    }

    public static class AndroidBanner extends Widget implements Banner {
        @AndroidFindBy(id = "com.example.app:id/banner_text")
        private WebElement text;

        protected AndroidBanner(WebElement root) {
            super(root);
        }

        @Override
        public String text() {
            return text.getText();
        }
    }

    public static class IosBanner extends Widget implements Banner {
        @iOSXCUITFindBy(accessibility = "banner_text")
        private WebElement text;

        protected IosBanner(WebElement root) {
            super(root);
        }

        @Override
        public String text() {
            return text.getText();
        }
    }

    public static class BannerPage {
        @AndroidFindBy(id = "com.example.app:id/banner")
        @iOSXCUITFindBy(accessibility = "banner")
        @OverrideWidget(androidUIAutomator = AndroidBanner.class, iOSXCUITAutomation = IosBanner.class)
        private Banner banner;

        @AndroidFindBy(id = "com.example.app:id/banner")
        @iOSXCUITFindBy(accessibility = "banner")
        @OverrideWidget(androidUIAutomator = AndroidBanner.class, iOSXCUITAutomation = IosBanner.class)
        private List<Banner> banners;
    }
    // --8<-- [end:override-interface]
}
