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

package io.appium.java_client.testkit;

import org.jspecify.annotations.Nullable;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.function.Supplier;

/**
 * Helpers and well-known test applications for the end-to-end tests of the modules.
 */
public class TestUtils {
    /** The simulator build of the VodQA React Native application. */
    public static final String IOS_SIM_VODQA_RELEASE_URL =
            "https://github.com/appium/VodQAReactNative/releases/download/v1.2.3/VodQAReactNative-simulator-release.zip";
    /** The ApiDemos application for Android. */
    public static final String ANDROID_APIDEMOS_APK_URL =
            "https://github.com/appium/appium-android/releases/download/android-apidemos@6.1.2/ApiDemos-debug.apk";

    private TestUtils() {
    }

    /**
     * Returns the IPv4 address of this machine in the local network.
     *
     * @return the address
     * @throws SocketException if the network cannot be queried
     * @throws UnknownHostException if the probe address cannot be resolved
     */
    public static String getLocalIp4Address() throws SocketException, UnknownHostException {
        // https://stackoverflow.com/questions/9481865/getting-the-ip-address-of-the-current-machine-using-java
        try (final DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        }
    }

    /**
     * Resolves a classpath resource to a file.
     *
     * @param resourcePath the name of the resource
     * @return the absolute path of the resource
     */
    public static Path resourcePathToAbsolutePath(String resourcePath) {
        URL url = ClassLoader.getSystemResource(resourcePath);
        if (url == null) {
            throw new IllegalArgumentException(String.format("Cannot find the '%s' resource", resourcePath));
        }
        try {
            return Paths.get(url.toURI()).toAbsolutePath();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Polls the condition until it is true.
     *
     * @param func the condition
     * @param timeout how long to wait
     * @param interval the pause between the attempts
     */
    public static void waitUntilTrue(Supplier<Boolean> func, Duration timeout, Duration interval) {
        long started = System.currentTimeMillis();
        RuntimeException lastError = null;
        while (System.currentTimeMillis() - started < timeout.toMillis()) {
            lastError = null;
            try {
                Boolean result = func.get();
                if (result != null && result) {
                    return;
                }
                //noinspection BusyWait
                Thread.sleep(interval.toMillis());
            } catch (RuntimeException | InterruptedException e) {
                if (e instanceof InterruptedException) {
                    throw new RuntimeException(e);
                } else {
                    lastError = (RuntimeException) e;
                }
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        throw new TimeoutException(String.format("Condition unmet after %sms timeout", timeout.toMillis()));
    }

    /**
     * Returns the center of the element.
     *
     * @param webElement the element
     * @return the point in the middle of the element
     */
    public static Point getCenter(WebElement webElement) {
        return getCenter(webElement, null);
    }

    /**
     * Returns the center of the element.
     *
     * @param webElement the element
     * @param location the top left corner of the element, taken from the element if null
     * @return the point in the middle of the element
     */
    public static Point getCenter(WebElement webElement, @Nullable Point location) {
        Dimension dim = webElement.getSize();
        if (location == null) {
            location = webElement.getLocation();
        }
        return new Point(location.x + dim.width / 2, location.y + dim.height / 2);
    }

    /**
     * Tells whether the tests run in CI.
     *
     * @return true if the {@code CI} environment variable is set
     */
    public static boolean isCiEnv() {
        return System.getenv("CI") != null;
    }
}
