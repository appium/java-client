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
 * The conditions of {@link ExecutesFlutterScripts#checkCondition(WaitCondition, FlutterFinder)}.
 */
public enum WaitCondition {
    /**
     * The widget is on the screen. Script {@code flutter:waitFor}.
     */
    VISIBLE("waitFor"),
    /**
     * The widget is not on the screen. Script {@code flutter:waitForAbsent}.
     */
    ABSENT("waitForAbsent"),
    /**
     * The widget can receive a tap. Script {@code flutter:waitForTappable}.
     */
    TAPPABLE("waitForTappable");

    private final String script;

    WaitCondition(String script) {
        this.script = script;
    }

    /**
     * Returns the name of the script that waits for the condition.
     *
     * @return the name without the {@code flutter:} prefix
     */
    public String getScript() {
        return script;
    }
}
