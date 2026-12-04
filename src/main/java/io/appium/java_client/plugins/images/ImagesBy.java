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

package io.appium.java_client.plugins.images;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.util.Base64;

/**
 * The locator strategies of the Appium images plugin. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public class ImagesBy extends AppiumBy implements Serializable {
    /** The name of the strategy as the server knows it. */
    public static final String IMAGE = "-image";

    /**
     * Creates a new instance for the given template.
     *
     * @param b64Template the base64-encoded template image
     */
    protected ImagesBy(String b64Template) {
        super(IMAGE, b64Template, "image");
    }

    /**
     * Locates elements by an image template. It is available only if the images plugin is enabled on the
     * server, which needs OpenCV and its Node.js bindings.
     *
     * @param b64Template base64-encoded template image string. Supported image formats are the same
     *                    as for OpenCV library.
     * @return an instance of {@link ImagesBy}
     * @see <a href="https://github.com/appium/appium/tree/master/packages/images-plugin">The images plugin</a>
     */
    public static By image(final String b64Template) {
        return new ImagesBy(b64Template);
    }

    /**
     * Locates elements by an image template that is read from a file.
     *
     * @param template the template image file
     * @return an instance of {@link ImagesBy}
     * @throws IOException if the file cannot be read
     */
    public static By image(final File template) throws IOException {
        return image(Base64.getEncoder().encodeToString(Files.readAllBytes(template.toPath())));
    }
}
