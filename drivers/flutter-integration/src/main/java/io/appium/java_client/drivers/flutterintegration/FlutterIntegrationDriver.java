package io.appium.java_client.drivers.flutterintegration;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.remote.AppiumCommandExecutor;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriverException;

import java.lang.reflect.InvocationTargetException;
import java.net.URL;

/**
 * The driver of the Appium Flutter Integration driver. One class serves all the platforms:
 * the server starts a UiAutomator2, XCUITest or Mac2 session inside, depending on the
 * {@code platformName} capability, and passes the capabilities of that driver through.
 * Set them next to the Flutter ones, for example with
 * {@link FlutterDriverOptions#merge(Capabilities)}.
 */
public class FlutterIntegrationDriver extends AppiumDriver implements FlutterIntegrationTestDriver {
    private static final String AUTOMATION_NAME = FlutterDriverOptions.AUTOMATION_NAME;

    private static Capabilities withDefaultNames(Capabilities capabilities) {
        return ensureAutomationName(capabilities, AUTOMATION_NAME);
    }

    /**
     * Creates a new instance based on command {@code executor} and {@code capabilities}.
     *
     * @param executor the command executor that sends the commands to the server
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(AppiumCommandExecutor executor, Capabilities capabilities) {
        super(executor, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the server address and {@code capabilities}.
     *
     * @param remoteAddress the address of the remote Appium server
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(URL remoteAddress, Capabilities capabilities) {
        super(remoteAddress, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the server address, a custom HTTP client factory
     * and {@code capabilities}.
     *
     * @param remoteAddress the address of the remote Appium server
     * @param httpClientFactory the factory that creates the HTTP client
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(
            URL remoteAddress, HttpClient.Factory httpClientFactory, Capabilities capabilities) {
        super(remoteAddress, httpClientFactory, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the local Appium service and {@code capabilities}.
     *
     * @param service the local Appium service to start and connect to
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(AppiumDriverLocalService service, Capabilities capabilities) {
        super(service, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the local Appium service, a custom HTTP client factory
     * and {@code capabilities}.
     *
     * @param service the local Appium service to start and connect to
     * @param httpClientFactory the factory that creates the HTTP client
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(
            AppiumDriverLocalService service, HttpClient.Factory httpClientFactory, Capabilities capabilities) {
        super(service, httpClientFactory, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the local Appium service builder and {@code capabilities}.
     *
     * @param builder the builder of the local Appium service to start and connect to
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(AppiumServiceBuilder builder, Capabilities capabilities) {
        super(builder, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the local Appium service builder, a custom HTTP client
     * factory and {@code capabilities}.
     *
     * @param builder the builder of the local Appium service to start and connect to
     * @param httpClientFactory the factory that creates the HTTP client
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(
            AppiumServiceBuilder builder, HttpClient.Factory httpClientFactory, Capabilities capabilities) {
        super(builder, httpClientFactory, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on a custom HTTP client factory and {@code capabilities}.
     * The default local Appium service is used.
     *
     * @param httpClientFactory the factory that creates the HTTP client
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(HttpClient.Factory httpClientFactory, Capabilities capabilities) {
        super(httpClientFactory, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on the HTTP client configuration and {@code capabilities}.
     *
     * @param appiumClientConfig the HTTP client configuration
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(AppiumClientConfig appiumClientConfig, Capabilities capabilities) {
        super(appiumClientConfig, withDefaultNames(capabilities));
    }

    /**
     * Creates a new instance based on {@code capabilities} using the default local Appium service.
     *
     * @param capabilities the capabilities of the session to create
     */
    public FlutterIntegrationDriver(Capabilities capabilities) {
        super(withDefaultNames(capabilities));
    }

    /**
     * Connects to a running session at the given address.
     * This API is supposed to be used for <b>debugging purposes only</b>.
     *
     * @param remoteSessionAddress the address of the <b>running</b> session including the session identifier
     * @param platformName the platform of the session, for example {@code Android}, {@code iOS} or {@code Mac}
     */
    public FlutterIntegrationDriver(URL remoteSessionAddress, String platformName) {
        super(remoteSessionAddress, platformName, AUTOMATION_NAME);
    }

    /**
     * Creates a driver of the platform that talks to the <b>same session</b>, to call the commands
     * of UiAutomator2, XCUITest or Mac2 that this driver does not have. The server forwards them to
     * the embedded driver. For example:
     *
     * <pre>
     * UiAutomator2Driver android = driver.makeNativeDriver(UiAutomator2Driver.class);
     * android.installApp("/path/to/app.apk");
     * </pre>
     *
     * <p>It calls the {@code (AppiumDriver)} constructor of the class, which every driver of
     * this repository has, so {@code new UiAutomator2Driver(driver)} does the same. The platform driver
     * module has to be on your classpath. The returned driver shares the command executor of this driver,
     * so it uses the same HTTP client and configuration. It does not own the session: its {@code quit()}
     * throws, quit this driver instead. A new instance is created on every call.</p>
     *
     * @param driverClass the class of the platform driver
     * @param <D> the type of the platform driver
     * @return the platform driver bound to the session of this driver
     * @throws IllegalArgumentException if the class has no public {@code (AppiumDriver)} constructor
     */
    public <D extends AppiumDriver> D makeNativeDriver(Class<D> driverClass) {
        try {
            return driverClass.getConstructor(AppiumDriver.class).newInstance(this);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(String.format(
                    "%s has no public constructor that takes an AppiumDriver", driverClass.getName()), e);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw new WebDriverException(e.getCause());
        } catch (InstantiationException | IllegalAccessException e) {
            throw new WebDriverException(e);
        }
    }
}
