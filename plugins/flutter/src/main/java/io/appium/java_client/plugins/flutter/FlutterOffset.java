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

import java.util.Objects;

/**
 * A point on the screen in logical pixels of Flutter, which are not always the pixels of the device.
 */
public final class FlutterOffset {
    private final double dx;
    private final double dy;

    /**
     * Creates an offset.
     *
     * @param dx the horizontal coordinate
     * @param dy the vertical coordinate
     */
    public FlutterOffset(double dx, double dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Returns the horizontal coordinate.
     *
     * @return the distance from the left edge
     */
    public double getDx() {
        return dx;
    }

    /**
     * Returns the vertical coordinate.
     *
     * @return the distance from the top edge
     */
    public double getDy() {
        return dy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FlutterOffset)) {
            return false;
        }
        FlutterOffset other = (FlutterOffset) o;
        return Double.compare(dx, other.dx) == 0 && Double.compare(dy, other.dy) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dx, dy);
    }

    @Override
    public String toString() {
        return "FlutterOffset{dx=" + dx + ", dy=" + dy + '}';
    }
}
