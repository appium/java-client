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

package io.appium.java_client.drivers.flutterintegration;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

/**
 * The base class of the Flutter locators that combine two other Flutter locators.
 */
public abstract class FlutterByHierarchy extends FlutterBy {
    private static final Gson GSON = new Gson();

    /**
     * Creates a new hierarchical Flutter locator.
     *
     * @param selector the name of the locator strategy
     * @param of the base widget locator
     * @param matching the related widget locator to match
     * @param properties the additional locator parameters
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected FlutterByHierarchy(
            String selector,
            FlutterBy of,
            FlutterBy matching,
            Map<String, Object> properties,
            String locatorName) {
        super(selector, formatLocator(of, matching, properties), locatorName);
    }

    static Map<String, Object> parseFlutterLocator(FlutterBy by) {
        Parameters params = by.getRemoteParameters();
        return Map.of("using", params.using(), "value", params.value());
    }

    static String formatLocator(FlutterBy of, FlutterBy matching, Map<String, Object> properties) {
        Map<String, Object> locator = new HashMap<>();
        locator.put("of", parseFlutterLocator(of));
        locator.put("matching", parseFlutterLocator(matching));
        locator.put("parameters", properties);
        return GSON.toJson(locator);
    }
}
