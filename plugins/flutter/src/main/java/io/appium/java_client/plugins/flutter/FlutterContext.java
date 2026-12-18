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

/**
 * The contexts of a session that has the Flutter plugin: the Flutter view of the app and the native commands of
 * the host driver. Switch with {@code driver.context(FlutterContext.NATIVE_APP.getName())}.
 */
public enum FlutterContext {
    /**
     * The Flutter view: {@code flutter:} scripts and Flutter finders are served by the app.
     */
    FLUTTER("FLUTTER"),
    /** The native commands of UiAutomator2 or XCUITest. */
    NATIVE_APP("NATIVE_APP");

    private final String name;

    FlutterContext(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the context as the server reports it.
     *
     * @return the context name
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
