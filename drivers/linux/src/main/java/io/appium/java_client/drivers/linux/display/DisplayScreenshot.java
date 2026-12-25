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

import org.openqa.selenium.OutputType;

import java.util.Map;

/**
 * The screenshot of one display.
 */
public final class DisplayScreenshot {
    private final Map<String, Object> data;

    DisplayScreenshot(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * The id of the display.
     *
     * @return the id
     */
    public String getId() {
        return (String) data.get("id");
    }

    /**
     * Whether this is the main display.
     *
     * @return true for the main display
     */
    public boolean isPrimary() {
        return Boolean.TRUE.equals(data.get("primary"));
    }

    /**
     * The PNG picture in the requested form.
     *
     * @param <X> the result type
     * @param outputType the form, e.g. {@link OutputType#FILE}
     * @return the picture
     */
    public <X> X getScreenshot(OutputType<X> outputType) {
        return outputType.convertFromBase64Png((String) data.get("payload"));
    }
}
