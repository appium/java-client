package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2OverrideWidget;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestOverrideWidget;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.FindBy;
import org.openqa.selenium.WebElement;

import java.util.List;

@SuppressWarnings("unused")
class PageObjectWidgetsSnippets {
    // --8<-- [start:row-widget]
    @UiAutomator2FindBy(id = "com.example.app:id/row")
    @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    public class ProductRow extends Widget {
        @UiAutomator2FindBy(id = "com.example.app:id/title")
        @XCUITestFindBy(accessibility = "title")
        private WebElement title;

        @UiAutomator2FindBy(id = "com.example.app:id/price")
        @XCUITestFindBy(accessibility = "price")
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
    public class CatalogPage {
        // No locator: the one of the ProductRow class finds each row
        private List<ProductRow> rows;

        // The locator of the field replaces the one of the class
        @UiAutomator2FindBy(id = "com.example.app:id/featured")
        @XCUITestFindBy(accessibility = "featured")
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

    // --8<-- [start:nested-widgets]
    @UiAutomator2FindBy(id = "com.example.app:id/products")
    @XCUITestFindBy(accessibility = "products")
    public class ProductList extends Widget {
        // The rows are searched inside of the root element of the list
        private List<ProductRow> rows;

        protected ProductList(WebElement root) {
            super(root);
        }

        public ProductRow row(int index) {
            return rows.get(index);
        }
    }

    public class ShopPage {
        private ProductList products;
    }
    // --8<-- [end:nested-widgets]

    // --8<-- [start:widget-inheritance]
    @UiAutomator2FindBy(id = "com.example.app:id/row")
    public class BaseRow extends Widget {
        protected BaseRow(WebElement root) {
            super(root);
        }
    }

    // Found by the locator of BaseRow
    public class SimpleRow extends BaseRow {
        protected SimpleRow(WebElement root) {
            super(root);
        }
    }

    // Found by its own locator, which replaces the one of BaseRow
    @UiAutomator2FindBy(id = "com.example.app:id/wide_row")
    public class WideRow extends BaseRow {
        protected WideRow(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:widget-inheritance]

    // --8<-- [start:cross-platform-widget]
    @FindBy(css = ".row")
    @UiAutomator2FindBy(id = "com.example.app:id/row")
    @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    public class SharedRow extends Widget {
        @FindBy(css = ".title")
        @UiAutomator2FindBy(id = "com.example.app:id/title")
        @XCUITestFindBy(accessibility = "title")
        private WebElement title;

        protected SharedRow(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:cross-platform-widget]

    // --8<-- [start:override-widget]
    public abstract class Dialog extends Widget {
        protected Dialog(WebElement root) {
            super(root);
        }

        public abstract void confirm();
    }

    @FindBy(css = ".modal")
    public class WebDialog extends Dialog {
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

    @UiAutomator2FindBy(id = "android:id/parentPanel")
    public class AndroidDialog extends Dialog {
        @UiAutomator2FindBy(id = "android:id/button1")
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

    @XCUITestFindBy(iOSClassChain = "**/XCUIElementTypeAlert")
    public class IosDialog extends Dialog {
        @XCUITestFindBy(accessibility = "OK")
        private WebElement ok;

        protected IosDialog(WebElement root) {
            super(root);
        }

        @Override
        public void confirm() {
            ok.click();
        }
    }

    public class DialogPage {
        @OverrideWidget(html = WebDialog.class)
        @UiAutomator2OverrideWidget(AndroidDialog.class)
        @XCUITestOverrideWidget(IosDialog.class)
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

    public class AndroidBanner extends Widget implements Banner {
        @UiAutomator2FindBy(id = "com.example.app:id/banner_text")
        private WebElement text;

        protected AndroidBanner(WebElement root) {
            super(root);
        }

        @Override
        public String text() {
            return text.getText();
        }
    }

    public class IosBanner extends Widget implements Banner {
        @XCUITestFindBy(accessibility = "banner_text")
        private WebElement text;

        protected IosBanner(WebElement root) {
            super(root);
        }

        @Override
        public String text() {
            return text.getText();
        }
    }

    public class BannerPage {
        @UiAutomator2FindBy(id = "com.example.app:id/banner")
        @XCUITestFindBy(accessibility = "banner")
        @UiAutomator2OverrideWidget(AndroidBanner.class)
        @XCUITestOverrideWidget(IosBanner.class)
        private Banner banner;

        @UiAutomator2FindBy(id = "com.example.app:id/banner")
        @XCUITestFindBy(accessibility = "banner")
        @UiAutomator2OverrideWidget(AndroidBanner.class)
        @XCUITestOverrideWidget(IosBanner.class)
        private List<Banner> banners;
    }
    // --8<-- [end:override-interface]
}
