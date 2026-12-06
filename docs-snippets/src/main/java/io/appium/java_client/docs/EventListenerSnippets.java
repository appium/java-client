package io.appium.java_client.docs;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.proxy.ElementAwareWebDriverListener;
import io.appium.java_client.proxy.MethodCallListener;
import io.appium.java_client.proxy.NotImplementedException;
import io.appium.java_client.serverevents.CommandEvent;
import io.appium.java_client.serverevents.CustomEvent;
import io.appium.java_client.serverevents.ServerEvents;
import io.appium.java_client.serverevents.TimedEvent;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

import static io.appium.java_client.proxy.Helpers.createProxy;

@SuppressWarnings("unused")
class EventListenerSnippets {
    // The listener the docs refer to; it overrides only the events it needs
    static class MyListener implements WebDriverListener {
        @Override
        public void beforeGet(WebDriver driver, String url) {
            System.out.println("Opening " + url);
        }
    }

    void eventFiringDecorator(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:event-firing-decorator]
        WebDriver original = new AndroidDriver(serverUrl, options);
        // MyListener implements WebDriverListener or its descendant
        WebDriverListener listener = new MyListener();
        WebDriver decorated = new EventFiringDecorator<>(listener).decorate(original);
        // Fires, in this order: beforeAnyCall, beforeAnyWebDriverCall, beforeGet,
        // afterGet, afterAnyWebDriverCall, afterAnyCall
        decorated.get("http://example.com/");
        // Fires, in this order: beforeAnyCall, beforeAnyWebDriverCall, beforeFindElement,
        // afterFindElement, afterAnyWebDriverCall, afterAnyCall
        WebElement header = decorated.findElement(By.tagName("h1"));
        // If any of these calls throws, the onError event is fired
        // --8<-- [end:event-firing-decorator]
    }

    void classTypeDoesNotWork() throws Exception {
        // --8<-- [start:class-type-cast]
        IOSDriver driver = new IOSDriver(
                URI.create("http://127.0.0.1:4723").toURL(), new XCUITestOptions());
        WebDriverListener webDriverListener = new WebDriverListener() {
        };
        // Throws ClassCastException: the decorated object is a proxy of the interfaces of the driver,
        // not an IOSDriver
        IOSDriver decoratedDriver = (IOSDriver) new EventFiringDecorator<>(webDriverListener)
                .decorate(driver);
        // --8<-- [end:class-type-cast]
    }

    void createProxyWithListener() throws Exception {
        // --8<-- [start:create-proxy]
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                if (!method.getName().equals("get")) {
                    // The callback is skipped for this method
                    throw new NotImplementedException();
                }
                System.out.println("beforeCall " + method.getName());
            }

            @Override
            public void afterCall(Object target, Method method, Object[] args, Object result) {
                if (!method.getName().equals("get")) {
                    throw new NotImplementedException();
                }
                System.out.println("afterCall " + method.getName());
            }
        };

        IOSDriver decoratedDriver = createProxy(
                IOSDriver.class,
                new Object[] {URI.create("http://127.0.0.1:4723").toURL(), new XCUITestOptions()},
                new Class[] {URL.class, Capabilities.class},
                listener
        );

        // The listener sees this call, and the instance is a real IOSDriver
        decoratedDriver.get("http://example.com/");
        // --8<-- [end:create-proxy]
    }

    void replaceBehavior() throws Exception {
        // --8<-- [start:replace-call]
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public Object call(Object target, Method method, Object[] args, Callable<?> original)
                    throws Throwable {
                if (method.getName().equals("getTitle")) {
                    return "A fixed title";
                }
                // UNSET runs the original method; any other value replaces its result
                return UNSET;
            }

            @Override
            public Object onError(Object target, Method method, Object[] args, Throwable e) throws Throwable {
                System.out.println(method.getName() + " failed: " + e.getMessage());
                // Rethrow to keep the failure, or return a value to recover from it
                throw e;
            }
        };
        AndroidDriver driver = createProxy(
                AndroidDriver.class,
                new Object[] {URI.create("http://127.0.0.1:4723").toURL(), new UiAutomator2Options()},
                new Class[] {URL.class, Capabilities.class},
                listener
        );
        // --8<-- [end:replace-call]
    }

    void elementAwareListener() throws Exception {
        // --8<-- [start:element-aware-listener]
        var listener = new ElementAwareWebDriverListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                System.out.println("beforeCall " + method.getName());
            }
        };

        IOSDriver decoratedDriver = createProxy(
                IOSDriver.class,
                new Object[] {URI.create("http://127.0.0.1:4723").toURL(), new XCUITestOptions()},
                new Class[] {URL.class, Capabilities.class},
                listener
        );

        WebElement element = decoratedDriver.findElement(By.id("button"));
        element.click();

        List<WebElement> elements = decoratedDriver.findElements(By.id("button"));
        elements.get(1).isSelected();
        // The listener also saw the calls on the elements (click, isSelected), not only on the driver
        // --8<-- [end:element-aware-listener]
    }

    static class LoginPage {
        @AndroidFindBy(accessibility = "login")
        private WebElement loginButton;

        void login() {
            loginButton.click();
        }
    }

    void decoratedPageObject(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:page-object]
        WebDriver decorated = new EventFiringDecorator<>(new MyListener())
                .decorate(new AndroidDriver(serverUrl, options));
        var page = new LoginPage();
        PageFactory.initElements(new AppiumFieldDecorator(decorated), page);
        page.login(); // the listener sees the click on the element
        // --8<-- [end:page-object]
    }

    void serverEvents(AndroidDriver driver) throws IOException {
        // --8<-- [start:server-events]
        CustomEvent event = new CustomEvent();
        event.setVendor("appium");
        event.setEventName("funEvent");
        driver.logEvent(event);

        ServerEvents events = driver.getEvents();
        for (CommandEvent command : events.commands) {
            System.out.println(command.name + ": " + (command.endTimestamp - command.startTimestamp) + " ms");
        }
        for (TimedEvent timed : events.events) {
            System.out.println(timed.name + " at " + timed.occurrences);
        }
        // The raw JSON of the server, to keep it with the test report
        events.save(Path.of("server-events.json"));
        // --8<-- [end:server-events]
    }
}
