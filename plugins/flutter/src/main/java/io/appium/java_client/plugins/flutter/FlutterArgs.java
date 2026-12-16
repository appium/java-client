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

import java.time.Duration;

import static java.util.Objects.requireNonNull;

/**
 * The checks of the arguments that the plugin would reject, so that a mistake fails before the request.
 */
final class FlutterArgs {
    /** The longest timer of Node.js, which the plugin refuses to exceed. */
    static final long MAX_TIMER_MILLIS = 2_147_483_647L;

    private FlutterArgs() {
    }

    static long millis(Duration duration, String what) {
        if (requireNonNull(duration, what).isNegative()) {
            throw new IllegalArgumentException(what + " must not be negative");
        }
        try {
            return duration.toMillis();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(what + " is too large", e);
        }
    }

    static double finite(double value, String what) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " must be a finite number");
        }
        return value;
    }

    static String notBlank(String value, String what) {
        if (requireNonNull(value, what).strip().isEmpty()) {
            throw new IllegalArgumentException(what + " must not be blank");
        }
        return value;
    }
}
