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

package io.appium.java_client.plugins.detoxxcuitest;

/**
 * The direction of a swipe or a scroll.
 */
public enum DetoxDirection {
    /** Up. */
    UP("up"),
    /** Down. */
    DOWN("down"),
    /** Left. */
    LEFT("left"),
    /** Right. */
    RIGHT("right");

    private final String name;

    DetoxDirection(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the value as the plugin knows it.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
