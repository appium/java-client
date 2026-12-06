package io.appium.java_client.docs;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.proxy.ElementAwareWebDriverListener;
import io.appium.java_client.proxy.MethodCallListener;
import io.appium.java_client.proxy.NotImplementedException;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static io.appium.java_client.proxy.Helpers.createProxy;

class EventListenerSnippets {
    // The listener the docs refer to; it overrides only the events it needs
    static class MyListener implements WebDriverListener {
        @Override
        public void beforeGet(WebDriver driver, String url) {
            System.out.println("Opening " + url);
        }
    }

    static void eventFiringDecorator(URL serverUrl, UiAutomator2Options options) {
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

    static void classTypeDoesNotWork() throws Exception {
        // --8<-- [start:class-type-cast]
        IOSDriver driver = new IOSDriver(URI.create("http://doesnot.matter/").toURL(), new ImmutableCapabilities()) {
            @Override
            protected void startSession(Capabilities capabilities) {
                // Skip the actual session start to keep the example short
            }
        };
        WebDriverListener webDriverListener = new WebDriverListener() {
        };
        // Throws ClassCastException: the decorated object is a proxy of the WebDriver interfaces, not an IOSDriver
        IOSDriver decoratedDriver = (IOSDriver) new EventFiringDecorator<>(webDriverListener).decorate(driver);
        // --8<-- [end:class-type-cast]
    }

    static void createProxyWithListener() throws Exception {
        // --8<-- [start:create-proxy]
        StringBuilder acc = new StringBuilder();
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                if (!method.getName().equals("get")) {
                    // The callback is skipped for this method
                    throw new NotImplementedException();
                }
                acc.append("beforeCall ").append(method.getName()).append("\n");
            }

            @Override
            public void afterCall(Object target, Method method, Object[] args, Object result) {
                if (!method.getName().equals("get")) {
                    throw new NotImplementedException();
                }
                acc.append("afterCall ").append(method.getName()).append("\n");
            }
        };

        IOSDriver decoratedDriver = createProxy(
                IOSDriver.class,
                new Object[] {URI.create("http://localhost:4723/").toURL(), new XCUITestOptions()},
                new Class[] {URL.class, Capabilities.class},
                listener
        );

        decoratedDriver.get("http://example.com/");
        // acc now contains "beforeCall get" and "afterCall get", one per line
        // --8<-- [end:create-proxy]
    }

    static void elementAwareListener() throws Exception {
        // --8<-- [start:element-aware-listener]
        StringBuilder acc = new StringBuilder();
        var listener = new ElementAwareWebDriverListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                acc.append("beforeCall ").append(method.getName()).append("\n");
            }
        };

        IOSDriver decoratedDriver = createProxy(
                IOSDriver.class,
                new Object[] {URI.create("http://localhost:4723/").toURL(), new XCUITestOptions()},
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
}
