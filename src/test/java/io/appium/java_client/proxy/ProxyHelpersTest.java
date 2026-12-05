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

package io.appium.java_client.proxy;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.AppiumRemoteWebDriver;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.remote.UnreachableBrowserException;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

import static io.appium.java_client.internal.pagefactory.utils.ProxyFactory.getEnhancedProxy;
import static io.appium.java_client.proxy.Helpers.createProxy;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProxyHelpersTest {

    public abstract static class AbstractAction {
        public abstract String run();
    }

    @Test
    void unhandledAbstractMethodRetainsAbstractMethodError() {
        AbstractAction proxy = getEnhancedProxy(AbstractAction.class, new MethodCallListener() { });
        assertThrows(AbstractMethodError.class, proxy::run);
    }

    public static class FakeBETADriver extends AppiumDriver {
        public FakeBETADriver(URL url, Capabilities caps) {
            super(url, caps);
        }

        @Override
        protected void startSession(Capabilities capabilities) {
        }

        @Override
        public WebElement findElement(By locator) {
            AppiumWebElement webElement = new AppiumWebElement();
            webElement.setId(locator.toString());
            webElement.setParent(this);
            return webElement;
        }

        @Override
        public List<WebElement> findElements(By locator) {
            List<WebElement> webElements = new ArrayList<>();

            AppiumWebElement webElement1 = new AppiumWebElement();
            webElement1.setId("1234");
            webElement1.setParent(this);
            webElements.add(webElement1);

            AppiumWebElement webElement2 = new AppiumWebElement();
            webElement2.setId("5678");
            webElement2.setParent(this);
            webElements.add(webElement2);

            return webElements;
        }
    }

    @Test
    void shouldFireBeforeAndAfterEvents() {
        final StringBuilder acc = new StringBuilder();
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                acc.append("beforeCall ").append(method.getName()).append("\n");
                // should be ignored
                throw new IllegalStateException();
            }

            @Override
            public void afterCall(Object target, Method method, Object[] args, Object result) {
                acc.append("afterCall ").append(method.getName()).append("\n");
                // should be ignored
                throw new IllegalStateException();
            }
        };
        AppiumRemoteWebDriver driver = createProxy(AppiumRemoteWebDriver.class, Collections.singletonList(listener));

        assertThrows(
                UnreachableBrowserException.class,
                () -> driver.get("http://example.com/")
        );

        assertThat(acc.toString().trim(), is(equalTo(
                String.join("\n",
                        "beforeCall get",
                        "beforeCall getSessionId",
                        "afterCall getSessionId",
                        "beforeCall getCapabilities",
                        "afterCall getCapabilities",
                        "beforeCall getCapabilities",
                        "afterCall getCapabilities")
        )));
    }

    @Test
    void shouldFireErrorEvents() {
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public Object onError(Object obj, Method method, Object[] args, Throwable e) {
                throw new IllegalStateException();
            }
        };
        AppiumRemoteWebDriver driver = createProxy(AppiumRemoteWebDriver.class, Collections.singletonList(listener));
        assertThrows(
                IllegalStateException.class,
                () -> driver.get("http://example.com/")
        );
    }

    @Test
    void shouldFireCallEvents() throws MalformedURLException {
        final StringBuilder acc = new StringBuilder();
        MethodCallListener listener = new MethodCallListener() {
            @Override
            public Object call(Object obj, Method method, Object[] args, Callable<?> original) {
                acc.append("onCall ").append(method.getName()).append("\n");
                throw new IllegalStateException();
            }

            @Override
            public Object onError(Object obj, Method method, Object[] args, Throwable e) throws Throwable {
                acc.append("onError ").append(method.getName()).append("\n");
                throw e;
            }
        };
        FakeBETADriver driver = createProxy(
                FakeBETADriver.class,
                new Object[] {new URL("http://localhost:4723/"), new ImmutableCapabilities("platformName", "beta")},
                new Class[] {URL.class, Capabilities.class},
                listener
        );

        assertThrows(
                IllegalStateException.class,
                () -> driver.get("http://example.com/")
        );

        assertThat(acc.toString().trim(), is(equalTo(
                String.join("\n",
                        "onCall get",
                        "onError get")
        )));
    }


    @Test
    void shouldFireEventsForAllWebDriverCommands() throws MalformedURLException {
        final StringBuilder acc = new StringBuilder();

        var remoteWebElementListener = new ElementAwareWebDriverListener() {
            @Override
            public void beforeCall(Object target, Method method, Object[] args) {
                acc.append("beforeCall ").append(method.getName()).append("\n");
            }
        };

        FakeBETADriver driver = createProxy(
                FakeBETADriver.class,
                new Object[] {new URL("http://localhost:4723/"), new ImmutableCapabilities("platformName", "beta")},
                new Class[] {URL.class, Capabilities.class},
                remoteWebElementListener
        );

        WebElement element = driver.findElement(By.id("button"));

        assertThrows(
                NoSuchSessionException.class,
                element::click
        );

        List<WebElement> elements = driver.findElements(By.id("button"));

        assertThrows(
                NoSuchSessionException.class,
                () -> elements.get(1).isSelected()
        );

        assertThat(acc.toString().trim(), is(equalTo(
                String.join("\n",
                        "beforeCall findElement",
                        "beforeCall click",
                        "beforeCall getSessionId",
                        "beforeCall getCapabilities",
                        "beforeCall getCapabilities",
                        "beforeCall findElements",
                        "beforeCall isSelected",
                        "beforeCall getSessionId",
                        "beforeCall getCapabilities",
                        "beforeCall getCapabilities"
                )
        )));
    }
}
