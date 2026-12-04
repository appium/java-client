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

package io.appium.java_client;

import lombok.EqualsAndHashCode;

import static io.appium.java_client.internal.Strings.isNullOrEmpty;

/**
 * A setting that is only known by its name, see {@link Setting#of(String)}.
 */
@EqualsAndHashCode
final class NamedSetting implements Setting {
    private final String name;

    NamedSetting(String name) {
        if (isNullOrEmpty(name)) {
            throw new IllegalArgumentException("Must supply a not empty setting name.");
        }
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
