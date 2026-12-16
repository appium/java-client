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

package io.appium.java_client.plugins.flutter;

import io.appium.java_client.remote.AppiumRemoteWebDriver;
import io.appium.java_client.remote.AppiumWebElement;

import static java.util.Objects.requireNonNull;

/**
 * The element of a {@link FlutterFinder} in the {@link FlutterContext#FLUTTER} context. The plugin serves
 * {@code click}, {@code getText}, {@code sendKeys} (one string) and {@code clear} on it, and the Flutter screenshot.
 * Create it with {@link FlutterPlugin#element(FlutterFinder)}.
 */
public final class FlutterElement extends AppiumWebElement {
    private final FlutterFinder finder;

    FlutterElement(AppiumRemoteWebDriver driver, FlutterFinder finder) {
        this.finder = requireNonNull(finder, "Finder");
        setParent(driver);
        setId(finder.getId());
    }

    /**
     * Returns the finder the element was created from.
     *
     * @return the finder
     */
    public FlutterFinder getFinder() {
        return finder;
    }

    @Override
    public String toString() {
        return "[FlutterElement] " + finder;
    }
}
