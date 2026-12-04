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

import io.appium.java_client.CanAddCommands;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.HasSettings;
import io.appium.java_client.remote.Response;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The client of the Appium images plugin. It wraps a driver and adds the image comparison commands, the settings
 * of the plugin and the {@link ComparesImages} methods to it, without changing the driver class:
 *
 * <pre>
 * var images = new ImagesPlugin&lt;&gt;(driver);
 * images.getImagesSimilarity(first, second);
 * images.driver().findElement(ImagesBy.image(template)); // still the exact driver type
 * </pre>
 *
 * <p>The plugin must be enabled on the server. Several plugins can wrap the same driver independently.
 *
 * @param <D> the driver type
 */
public class ImagesPlugin<D extends HasSettings & CanAddCommands> implements ComparesImages {
    private final D driver;

    /**
     * Creates the plugin client and registers its commands in the driver.
     *
     * @param driver the driver of the session
     * @throws IllegalArgumentException if the driver already knows a command of the plugin with another route
     */
    public ImagesPlugin(D driver) {
        this.driver = register(driver);
    }

    /**
     * Creates the plugin client, registers its commands in the driver and applies the settings.
     *
     * @param driver the driver of the session
     * @param options the image settings to set for the session
     */
    public ImagesPlugin(D driver, ImagesOptions options) {
        requireNonNull(options, "Options");
        this.driver = register(driver);
        applySettings(options);
    }

    private static <T extends HasSettings & CanAddCommands> T register(T driver) {
        requireNonNull(driver, "Driver");
        driver.addCommands(ImagesCommands.COMMANDS, CommandClashPolicy.FAIL);
        return driver;
    }

    private void applySettings(ImagesOptions options) {
        Map<ImagesSetting, Object> settings = options.toSettings();
        if (!settings.isEmpty()) {
            driver.applySettings(settings);
        }
    }

    /**
     * Returns the wrapped driver.
     *
     * @return the driver, as the exact type it was given
     */
    public D driver() {
        return driver;
    }

    /**
     * Sets an image setting for the session.
     *
     * @param setting the setting
     * @param value the value of the setting
     * @return this plugin client
     */
    public final ImagesPlugin<D> setSetting(ImagesSetting setting, Object value) {
        driver.setSetting(setting, value);
        return this;
    }

    /**
     * Sets the image settings that are set in the options for the session.
     *
     * @param options the options
     * @return this plugin client
     */
    public final ImagesPlugin<D> setSettings(ImagesOptions options) {
        applySettings(requireNonNull(options, "Options"));
        return this;
    }

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return driver.execute(driverCommand, parameters);
    }

    @Override
    public Response execute(String driverCommand) {
        return driver.execute(driverCommand);
    }
}
