package io.appium.java_client.pagefactory_tests.widget.tests;

import io.appium.java_client.contexts.HasBrowserCheck;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2PageFactory;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestPageFactory;
import io.appium.java_client.pagefactory.HasNativeLocators;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.remote.Response;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.logging.Logs;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public abstract class AbstractStubWebDriver implements
        WebDriver,
        HasBrowserCheck,
        HasCapabilities {
    private Duration implicitWait = Duration.ZERO;
    private int implicitWaitClears;

    /**
     * How many times the implicit wait was set to zero.
     *
     * @return the number of clears
     */
    public int implicitWaitClears() {
        return implicitWaitClears;
    }

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return null;
    }

    @Override
    public Response execute(String driverCommand) {
        return null;
    }

    @Override
    public boolean isBrowser() {
        return false;
    }

    @Override
    public void get(String url) {
        //this is just stub and it does nothing.
    }

    @Override
    public String getCurrentUrl() {
        return null;
    }

    @Override
    public String getTitle() {
        return null;
    }

    @Override
    public List<WebElement> findElements(By by) {
        return List.of(new StubWebElement(this, by), new StubWebElement(this, by));
    }

    @Override
    public StubWebElement findElement(By by) {
        return new StubWebElement(this, by);
    }

    @Override
    public String getPageSource() {
        return null;
    }

    @Override
    public void close() {
        //this is just stub and it does nothing.
    }

    @Override
    public void quit() {
        //this is just stub and it does nothing.
    }

    @Override
    public Set<String> getWindowHandles() {
        return null;
    }

    @Override
    public String getWindowHandle() {
        return null;
    }

    @Override
    public TargetLocator switchTo() {
        return null;
    }

    @Override
    public Navigation navigate() {
        return null;
    }

    public String getPlatformName() {
        return "";
    }

    public String getAutomationName() {
        return "";
    }

    @Override
    public Capabilities getCapabilities() {
        return new ImmutableCapabilities(
                "appium:platformName", getPlatformName(),
                "appium:automationName", getAutomationName()
        );
    }

    @Override
    public Options manage() {
        return new Options() {
            @Override
            public void addCookie(Cookie cookie) {
                //does nothing
            }

            @Override
            public void deleteCookieNamed(String name) {
                //does nothing
            }

            @Override
            public void deleteCookie(Cookie cookie) {
                //does nothing
            }

            @Override
            public void deleteAllCookies() {
                //does nothing
            }

            @Override
            public Set<Cookie> getCookies() {
                return new HashSet<>();
            }

            @Override
            public Cookie getCookieNamed(String name) {
                return new Cookie(name, "");
            }

            @Override
            public Timeouts timeouts() {
                return new Timeouts() {
                    public Timeouts implicitlyWait(Duration duration) {
                        if (duration == null || duration.isZero()) {
                            implicitWaitClears++;
                        }
                        implicitWait = duration == null ? Duration.ZERO : duration;
                        return this;
                    }

                    @Override
                    public Duration getImplicitWaitTimeout() {
                        return implicitWait;
                    }

                    public Timeouts scriptTimeout(Duration duration) {
                        return this;
                    }

                    public Timeouts pageLoadTimeout(Duration duration) {
                        return this;
                    }
                };
            }

            @Override
            public Window window() {
                return null;
            }

            @Override
            public Logs logs() {
                return null;
            }
        };
    }

    public static class StubAndroidDriver extends AbstractStubWebDriver implements HasNativeLocators {

        @Override
        public NativeLocators nativeLocators() {
            return UiAutomator2PageFactory.LOCATORS;
        }

        @Override
        public String getPlatformName() {
            return "Android";
        }

        @Override
        public String getAutomationName() {
            return "UIAutomator2";
        }
    }

    public static class StubIOSXCUITDriver extends AbstractStubWebDriver implements HasNativeLocators {

        @Override
        public NativeLocators nativeLocators() {
            return XCUITestPageFactory.LOCATORS;
        }

        @Override
        public String getPlatformName() {
            return "iOS";
        }

        @Override
        public String getAutomationName() {
            return "XCuiTest";
        }
    }

    /** A driver with native locators of its own that no page object in the tests uses. */
    public static class StubOtherDriver extends AbstractStubWebDriver implements HasNativeLocators {

        @Override
        public NativeLocators nativeLocators() {
            return NativeLocators.builder()
                    .widgetOverride(OtherOverrideWidget.class, OtherOverrideWidget::value)
                    .build();
        }

        @Override
        public String getPlatformName() {
            return "Other";
        }

        @Override
        public String getAutomationName() {
            return "Other";
        }
    }

    public static class StubBrowserDriver extends AbstractStubWebDriver {

        @Override
        public String getPlatformName() {
            return "";
        }

        @Override
        public String getAutomationName() {
            return "";
        }
    }

    public static class StubAndroidBrowserOrWebViewDriver extends AbstractStubWebDriver implements HasNativeLocators {

        @Override
        public NativeLocators nativeLocators() {
            return UiAutomator2PageFactory.LOCATORS;
        }

        @Override
        public String getPlatformName() {
            return "Android";
        }

        @Override
        public String getAutomationName() {
            return "Android";
        }

        @Override
        public boolean isBrowser() {
            return true;
        }
    }
}
