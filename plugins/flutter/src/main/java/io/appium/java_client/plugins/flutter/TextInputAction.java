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
 * The actions of the Flutter {@code TextInputAction}, for
 * {@link ExecutesFlutterScripts#sendTextInputAction(TextInputAction)}. It needs Flutter 3.19 or later.
 */
public enum TextInputAction {
    /** No action. */
    NONE("none"),
    /** The default action of the platform. */
    UNSPECIFIED("unspecified"),
    /** Closes the input. */
    DONE("done"),
    /** Goes to the target of the input. */
    GO("go"),
    /** Starts a search. */
    SEARCH("search"),
    /** Sends the text. */
    SEND("send"),
    /** Moves to the next field. */
    NEXT("next"),
    /** Moves to the previous field. */
    PREVIOUS("previous"),
    /** Continues, e.g. in a multi-step form. */
    CONTINUE_ACTION("continueAction"),
    /** Joins a service or a group. */
    JOIN("join"),
    /** Shows a route. */
    ROUTE("route"),
    /** Starts an emergency call. */
    EMERGENCY_CALL("emergencyCall"),
    /** Inserts a new line. */
    NEWLINE("newline");

    private final String value;

    TextInputAction(String value) {
        this.value = value;
    }

    /**
     * Returns the name of the action as the plugin expects it.
     *
     * @return the name
     */
    public String getValue() {
        return value;
    }
}
