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

package io.appium.java_client.drivers.linux.appmanagement;

import java.util.Arrays;

/**
 * The state of an application.
 */
public enum ApplicationState {
    /** The application is not running. */
    NOT_RUNNING(1),
    /** The application is running, and none of its windows is active. */
    RUNNING_IN_BACKGROUND(3),
    /** The application is running with an active window. */
    RUNNING_IN_FOREGROUND(4);

    private final int code;

    ApplicationState(int code) {
        this.code = code;
    }

    static ApplicationState ofCode(long code) {
        return Arrays.stream(values())
                .filter(x -> x.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("Application state %s is unknown", code)));
    }
}
