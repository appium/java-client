package io.appium.java_client.pagefactory_tests.widget.tests.combined;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.WebElementWidget;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.pagefactory_tests.widget.tests.DefaultStubWidget;
import io.appium.java_client.pagefactory_tests.widget.tests.StubWebElement;
import io.appium.java_client.proxy.MethodCallListener;
import io.appium.java_client.remote.AppiumRemoteWebDriver;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.remote.CommandPayload;
import io.appium.java_client.remote.Response;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.pagefactory.DefaultFieldDecorator;
import io.appium.java_client.support.pagefactory.ElementLocator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static io.appium.java_client.pagefactory.utils.ProxyFactory.getEnhancedInterfaceProxy;
import static io.appium.java_client.support.PageFactory.initElements;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WebElementWidgetTest {
    @Test
    void acceptsAnOptedInWidgetInSeleniumElementConditions() {
        var driver = new WidgetDriver();
        var page = new Page();
        initElements(new AppiumFieldDecorator(driver), page);

        assertSame(page.widget, new WebDriverWait(driver, Duration.ofSeconds(1))
                .until(ExpectedConditions.elementToBeClickable(page.widget)));
    }

    @Test
    void decoratesAnOverriddenWidgetInterfaceThatExtendsWebElement() {
        var page = new InterfacePage();
        initElements(new AppiumFieldDecorator(new WidgetDriver()), page);

        assertEquals("root content", page.widget.getText());
        assertEquals("nested content", page.widget.nested().getText());
    }

    @Test
    void sendsInterfaceWidgetsAsElementReferencesInScripts() {
        var driver = new ScriptDriver();
        var page = new InterfacePage();
        initElements(new AppiumFieldDecorator(driver), page);

        var first = Map.of(AppiumWebElement.ELEMENT_KEY, "appium-el-1");
        var second = Map.of(AppiumWebElement.ELEMENT_KEY, "appium-el-2");
        assertEquals(List.of(first, second),
                driver.executeScript("return arguments", page.widget, page.widgets.get(1)));
        assertEquals(List.of(List.of(first, second)), driver.executeScript("return arguments", page.widgets));

        var root = driver.findElement(By.id("widget"));
        for (var widget : List.of(page.widget, page.widgets.get(0))) {
            assertEquals(root, widget);
            assertEquals(widget, root);
            assertEquals(root.hashCode(), widget.hashCode());
            assertEquals(root, PointerInput.Origin.fromElement(widget).asArg());
        }
    }

    @Test
    void keepsOrdinaryInterfaceProxiesSeparateFromWidgetProxies() {
        var plain = getEnhancedInterfaceProxy(ElementRow.class, new MethodCallListener() { });
        var page = new InterfacePage();
        initElements(new AppiumFieldDecorator(new ScriptDriver()), page);

        assertFalse(plain instanceof WrapsElement);
        assertInstanceOf(WrapsElement.class, page.widget);
    }

    @Test
    void addsRequestedInterfacesToAnInterfaceProxy() {
        var listener = new MethodCallListener() { };

        assertInstanceOf(WrapsElement.class,
                getEnhancedInterfaceProxy(ElementRow.class, listener, WrapsElement.class));
        assertInstanceOf(WrappedRow.class,
                getEnhancedInterfaceProxy(WrappedRow.class, listener, WrapsElement.class));
    }

    @Test
    void comparesAllWidgetsByTheirRootElement() {
        var driver = new ScriptDriver();
        var page = new Page();
        var interfacePage = new InterfacePage();
        initElements(new AppiumFieldDecorator(driver), page);
        initElements(new AppiumFieldDecorator(driver), interfacePage);
        var root = driver.findElement(By.id("widget"));
        var sameRoot = List.of(root, new PlainWidget(root), page.widget, page.widgets.get(0),
                interfacePage.widget, interfacePage.widgets.get(0));

        for (var first : sameRoot) {
            for (var second : sameRoot) {
                assertEquals(first, second);
                assertEquals(first.hashCode(), second.hashCode());
            }
            for (var other : List.of(page.widgets.get(1), interfacePage.widgets.get(1))) {
                assertNotEquals(first, other);
                assertNotEquals(other, first);
            }
        }
    }

    @Test
    void comparesAnOverriddenRoot() {
        var page = new MovedRootPage();
        initElements(new AppiumFieldDecorator(new ScriptDriver()), page);

        for (var widget : List.of(page.widget, page.widgets.get(0))) {
            assertEquals(page.expected.get(1), widget);
            assertEquals(widget, page.expected.get(1));
            assertEquals(page.expected.get(1).hashCode(), widget.hashCode());
            assertNotEquals(widget, page.expected.get(0));
        }
    }

    @Test
    void doesNotEqualPlainWidgetsWithTheSameRoot() {
        var driver = new ScriptDriver();
        var page = new Page();
        var interfacePage = new InterfacePage();
        initElements(new AppiumFieldDecorator(driver), page);
        initElements(new AppiumFieldDecorator(driver), interfacePage);
        var root = driver.findElement(By.id("widget"));

        for (var plain : List.of(page.legacy, new LegacyWidget(root))) {
            for (var widget : List.of(page.widget, page.widgets.get(0), new PlainWidget(root),
                    interfacePage.widget, interfacePage.widgets.get(0))) {
                assertNotEquals(widget, plain);
                assertNotEquals(plain, widget);
            }
        }
    }

    @Test
    void keepsIdentityOfWidgetsThatImplementWebElementThemselves() {
        var page = new HandWrittenPage();
        initElements(new AppiumFieldDecorator(new ScriptDriver()), page);

        assertEquals(System.identityHashCode(page.row), page.row.hashCode());
        assertNotEquals(page.row, page.sameRow);
    }

    static Stream<Arguments> elementCommands() {
        var child = new StubWebElement(new AbstractStubWebDriver.StubAndroidDriver(), By.id("child"));
        return Stream.of(
                Arguments.of("click", new Object[0], null),
                Arguments.of("submit", new Object[0], null),
                Arguments.of("sendKeys", new Object[]{new CharSequence[]{"hello", " world"}}, null),
                Arguments.of("clear", new Object[0], null),
                Arguments.of("getTagName", new Object[0], "button"),
                Arguments.of("getDomProperty", new Object[]{"value"}, "property"),
                Arguments.of("getDomProperty", new Object[]{"missing"}, null),
                Arguments.of("getDomAttribute", new Object[]{"value"}, "attribute"),
                Arguments.of("getDomAttribute", new Object[]{"missing"}, null),
                Arguments.of("getAttribute", new Object[]{"value"}, "value"),
                Arguments.of("getAttribute", new Object[]{"missing"}, null),
                Arguments.of("getAriaRole", new Object[0], "button"),
                Arguments.of("getAccessibleName", new Object[0], "Continue"),
                Arguments.of("getAriaRole", new Object[0], null),
                Arguments.of("getAccessibleName", new Object[0], null),
                Arguments.of("isSelected", new Object[0], true),
                Arguments.of("isEnabled", new Object[0], false),
                Arguments.of("getText", new Object[0], "Content"),
                Arguments.of("findElement", new Object[]{By.id("child")}, child),
                Arguments.of("findElements", new Object[]{By.id("child")}, List.of(child)),
                Arguments.of("getShadowRoot", new Object[0], child),
                Arguments.of("isDisplayed", new Object[0], true),
                Arguments.of("getLocation", new Object[0], new Point(12, 34)),
                Arguments.of("getSize", new Object[0], new Dimension(56, 78)),
                Arguments.of("getRect", new Object[0], new Rectangle(12, 34, 78, 56)),
                Arguments.of("getCssValue", new Object[]{"color"}, "rgb(1, 2, 3)"),
                Arguments.of("getScreenshotAs", new Object[]{OutputType.BYTES}, new byte[]{1, 2, 3})
        );
    }

    @ParameterizedTest(name = "{0} ({index})")
    @MethodSource("elementCommands")
    void forwardsElementCommandsToTheRoot(String name, Object[] arguments, Object result)
            throws ReflectiveOperationException {
        Method command = Arrays.stream(WebElement.class.getMethods())
                .filter(method -> method.getName().equals(name)).findFirst().orElseThrow();
        var calls = new ArrayList<Method>();
        var parameters = new ArrayList<Object[]>();
        var root = (WebElement) Proxy.newProxyInstance(WebElement.class.getClassLoader(),
                new Class<?>[]{WebElement.class}, (proxy, method, args) -> {
                    calls.add(method);
                    parameters.add(args == null ? new Object[0] : args);
                    return result;
                });
        WebElement widget = new PlainWidget(root);

        assertEquals(result, command.invoke(widget, arguments));
        assertEquals(List.of(command), calls);
        assertArrayEquals(arguments, parameters.get(0));
    }

    @Test
    void preservesRootExceptions() {
        var failure = new StaleElementReferenceException("root no longer exists");
        var root = (WebElement) Proxy.newProxyInstance(WebElement.class.getClassLoader(),
                new Class<?>[]{WebElement.class}, (proxy, method, args) -> {
                    throw failure;
                });

        assertSame(failure, assertThrows(StaleElementReferenceException.class, new PlainWidget(root)::getText));
    }

    @Test
    void decoratesPlainWidgetsAndTheirNestedElements() {
        var driver = new WidgetDriver();
        var page = new Page();
        initElements(new AppiumFieldDecorator(driver), page);

        WebElement single = page.widget;
        assertInstanceOf(PlainWidget.class, single);
        assertEquals("nested content", page.widget.nested().getText());
        assertSame(driver, page.widget.getWrappedDriver());
        assertEquals("root content", page.widget.getText());
        assertEquals(7, page.legacy.getText());
        assertEquals(2, page.widgets.size());
        page.widgets.forEach(widget -> {
            assertInstanceOf(PlainWidget.class, widget);
            assertEquals("nested content", widget.nested().getText());
        });
    }

    @Test
    void defaultDecoratorSkipsWidgetsButRejectsIncompatibleElementFields() {
        var root = new StubWebElement(new AbstractStubWebDriver.StubAndroidDriver(), By.id("root"));
        var page = new MixedPage();
        page.widget = new PlainWidget(root);
        page.row = page.widget;
        var original = page.widget;
        ElementLocator locator = new ElementLocator() {
            @Override
            public WebElement findElement() {
                return root;
            }

            @Override
            public List<WebElement> findElements() {
                return List.of(root);
            }
        };

        initElements(new DefaultFieldDecorator(field -> locator), page);

        assertSame(original, page.widget);
        assertSame(original, page.row);
        assertSame(root, assertInstanceOf(WrapsElement.class, page.element).getWrappedElement());

        class IncompatiblePage {
            private AppiumWebElement element;
        }

        assertThrows(IllegalArgumentException.class,
                () -> initElements(new DefaultFieldDecorator(field -> locator), new IncompatiblePage()));
    }

    @Test
    void defaultDecoratorKeepsPlainElementFieldsWithAnOverride() {
        var root = new StubWebElement(new AbstractStubWebDriver.StubAndroidDriver(), By.id("root"));
        ElementLocator locator = new ElementLocator() {
            @Override
            public WebElement findElement() {
                return root;
            }

            @Override
            public List<WebElement> findElements() {
                return List.of(root);
            }
        };
        var page = new OverriddenElementPage();

        initElements(new DefaultFieldDecorator(field -> locator), page);

        assertSame(root, assertInstanceOf(WrapsElement.class, page.element).getWrappedElement());
        assertEquals(List.of(root), page.elements);
        assertNull(page.row);
        assertNull(page.genericRow);
    }

    private abstract static class GenericRowPage<T extends WebElement> {
        @OverrideWidget(html = PlainWidget.class)
        protected T genericRow;
    }

    private static class OverriddenElementPage extends GenericRowPage<ElementRow> {
        @FindBy(id = "x")
        @OverrideWidget(html = PlainWidget.class)
        private WebElement element;
        @FindBy(id = "x")
        @OverrideWidget(html = PlainWidget.class)
        private List<WebElement> elements;
        @OverrideWidget(html = PlainWidget.class)
        private ElementRow row;
    }

    private static class MixedPage {
        private PlainWidget widget;
        @OverrideWidget(html = PlainWidget.class)
        private ElementRow row;
        private WebElement element;
    }

    @Test
    void keepsExistingWidgetSourceCompatible() {
        var root = new StubWebElement(new AbstractStubWebDriver.StubAndroidDriver(), By.id("legacy"));
        assertEquals(7, new LegacyWidget(root).getText());
        assertFalse(WebElement.class.isAssignableFrom(Widget.class));
    }

    @Test
    void preservesOverridesAndTheInheritedRootAccessor() {
        var driver = new AbstractStubWebDriver.StubAndroidDriver();
        var constructorRoot = new StubWebElement(new WidgetDriver(), By.id("constructor"));
        var child = new StubWebElement(driver, By.id("child"));
        var exposedRoot = new StubWebElement(driver, By.id("exposed")) {
            @Override
            public StubWebElement findElement(By by) {
                return child;
            }

            @Override
            public List<WebElement> findElements(By by) {
                return List.of(child);
            }

            @Override
            public String getAccessibleName() {
                return "exposed root";
            }
        };
        var widget = new PlainWidget(constructorRoot) {
            @Override
            public WebElement getWrappedElement() {
                return exposedRoot;
            }

            @Override
            public String getText() {
                return "subclass override";
            }
        };

        assertEquals("subclass override", widget.getText());
        assertEquals("exposed root", widget.getAccessibleName());
        assertSame(child, widget.findElement(By.id("child")));
        assertEquals(List.of(child), widget.findElements(By.id("child")));
        assertSame(driver, widget.getWrappedDriver());
    }

    public static class LegacyWidget extends Widget {
        protected LegacyWidget(WebElement element) {
            super(element);
        }

        public int getText() {
            return 7;
        }

        private void click() {
            // A pre-existing domain method, unrelated to WebElement.
        }
    }

    public static class MovedRootWidget extends PlainWidget {
        protected MovedRootWidget(WebElement element) {
            super(element);
        }

        @Override
        public WebElement getWrappedElement() {
            var element = (AppiumWebElement) super.getWrappedElement();
            return ((ScriptDriver) element.getWrappedDriver()).element("appium-el-2");
        }
    }

    private static class MovedRootPage {
        @AndroidFindBy(id = "widget")
        private MovedRootWidget widget;

        @AndroidFindBy(id = "widgets")
        private List<MovedRootWidget> widgets;

        @AndroidFindBy(id = "widgets")
        private List<PlainWidget> expected;
    }

    private static class HandWrittenPage {
        @AndroidFindBy(id = "row")
        private DefaultStubWidget row;

        @AndroidFindBy(id = "row")
        private DefaultStubWidget sameRow;
    }

    private static class ScriptDriver extends AppiumRemoteWebDriver {
        private AppiumWebElement element(String id) {
            var element = new AppiumWebElement();
            element.setId(id);
            element.setParent(this);
            return element;
        }

        @Override
        public WebElement findElement(By by) {
            return element("appium-el-1");
        }

        @Override
        public List<WebElement> findElements(By by) {
            return List.of(element("appium-el-1"), element("appium-el-2"));
        }

        @Override
        protected Response execute(CommandPayload payload) {
            var response = new Response();
            response.setValue(payload.getParameters().get("args"));
            return response;
        }
    }

    private static class WidgetDriver extends AbstractStubWebDriver.StubAndroidDriver {
        private final StubWebElement nested = new StubWebElement(this, By.id("nested")) {
            @Override
            public String getText() {
                return "nested content";
            }
        };

        private StubWebElement root(By by) {
            return new StubWebElement(this, by) {
                @Override
                public boolean isDisplayed() {
                    return true;
                }

                @Override
                public boolean isEnabled() {
                    return true;
                }

                @Override
                public String getText() {
                    return "root content";
                }

                @Override
                public StubWebElement findElement(By child) {
                    return nested;
                }

                @Override
                public List<WebElement> findElements(By child) {
                    return List.of(nested);
                }
            };
        }

        @Override
        public StubWebElement findElement(By by) {
            return root(by);
        }

        @Override
        public List<WebElement> findElements(By by) {
            return List.of(root(by), root(by));
        }
    }

    private static class Page {
        @AndroidFindBy(id = "legacy")
        private LegacyWidget legacy;

        @AndroidFindBy(id = "widget")
        private PlainWidget widget;

        @AndroidFindBy(id = "widgets")
        private List<PlainWidget> widgets;
    }

    public interface ElementRow extends WebElement {
        WebElement nested();
    }

    public interface WrappedRow extends ElementRow, WrapsElement {
    }

    private static class InterfacePage {
        @AndroidFindBy(id = "widget")
        @OverrideWidget(androidUIAutomator = PlainWidget.class, html = PlainWidget.class)
        private ElementRow widget;

        @AndroidFindBy(id = "widgets")
        @OverrideWidget(androidUIAutomator = PlainWidget.class, html = PlainWidget.class)
        private List<ElementRow> widgets;
    }

    public static class PlainWidget extends WebElementWidget implements ElementRow {
        @AndroidFindBy(id = "nested")
        private WebElement nested;

        protected PlainWidget(PlainWidget copy) {
            super(copy.getWrappedElement());
        }

        protected PlainWidget(WebElement element) {
            super(element);
        }

        @Override
        public WebElement nested() {
            return nested;
        }
    }
}
