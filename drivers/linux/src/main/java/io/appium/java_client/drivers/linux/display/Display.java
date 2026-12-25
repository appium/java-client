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

package io.appium.java_client.drivers.linux.display;

import org.openqa.selenium.Rectangle;

import java.util.Map;

/**
 * A monitor of the session.
 */
public final class Display {
    private final Map<String, Object> data;

    Display(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * The connector name, e.g. {@code DP-1}.
     *
     * @return the id
     */
    public String getId() {
        return (String) data.get("id");
    }

    /**
     * What the compositor says about the monitor; the id if it says nothing.
     *
     * @return the name
     */
    public String getName() {
        return (String) data.get("name");
    }

    /**
     * The position and size in logical pixels, which pointer, window and screenshot coordinates use.
     *
     * @return the rectangle
     */
    public Rectangle getRect() {
        //noinspection unchecked
        var rect = (Map<String, Number>) data.get("rect");
        return new Rectangle(rect.get("x").intValue(), rect.get("y").intValue(),
                rect.get("height").intValue(), rect.get("width").intValue());
    }

    /**
     * The width of the current mode in pixels.
     *
     * @return the width
     */
    public int getPixelWidth() {
        return ((Number) data.get("pixelWidth")).intValue();
    }

    /**
     * The height of the current mode in pixels.
     *
     * @return the height
     */
    public int getPixelHeight() {
        return ((Number) data.get("pixelHeight")).intValue();
    }

    /**
     * Pixels per logical pixel.
     *
     * @return the scale
     */
    public double getScale() {
        return ((Number) data.get("scale")).doubleValue();
    }

    /**
     * Whether this is the main monitor.
     *
     * @return true for the main monitor
     */
    public boolean isPrimary() {
        return Boolean.TRUE.equals(data.get("primary"));
    }

    @Override
    public String toString() {
        return "Display" + data;
    }
}
