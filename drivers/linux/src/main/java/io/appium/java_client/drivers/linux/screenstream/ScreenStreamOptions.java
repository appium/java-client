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

package io.appium.java_client.drivers.linux.screenstream;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The options of a screen stream. An option that is not set keeps the default of the driver.
 */
public final class ScreenStreamOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options with the defaults of the driver. */
    public ScreenStreamOptions() {
    }

    /**
     * JPEG by default.
     *
     * @param value what to stream
     * @return self instance for chaining
     */
    public ScreenStreamOptions setKind(StreamKind value) {
        arguments.put("kind", value.name().toLowerCase(Locale.ROOT));
        return this;
    }

    /**
     * The most pictures per second: 15 by default, 30 for video, at most 60.
     *
     * @param value pictures per second
     * @return self instance for chaining
     */
    public ScreenStreamOptions setFps(int value) {
        arguments.put("fps", value);
        return this;
    }

    /**
     * JPEG only: the quality, 80 by default.
     *
     * @param value 1 to 100
     * @return self instance for chaining
     */
    public ScreenStreamOptions setQuality(int value) {
        arguments.put("quality", value);
        return this;
    }

    /**
     * The size of the pictures relative to the display, 100 by default.
     *
     * @param value percent, 1 to 100
     * @return self instance for chaining
     */
    public ScreenStreamOptions setScale(int value) {
        arguments.put("scale", value);
        return this;
    }

    /**
     * The display to stream; the whole screen by default.
     *
     * @param value the display id
     * @return self instance for chaining
     */
    public ScreenStreamOptions setDisplayId(String value) {
        arguments.put("displayId", value);
        return this;
    }

    /**
     * JPEG only: when to send an unchanged picture again, 1 s by default.
     *
     * @param value zero to never, else 100 ms to 60 s
     * @return self instance for chaining
     */
    public ScreenStreamOptions setIdleHeartbeat(Duration value) {
        arguments.put("idleHeartbeatMs", value.toMillis());
        return this;
    }

    /**
     * Video only: the target bitrate.
     *
     * @param value bits per second
     * @return self instance for chaining
     */
    public ScreenStreamOptions setBitrate(int value) {
        arguments.put("bitrate", value);
        return this;
    }

    /**
     * Video only: units of this interval are sent in one event, 40 ms by default.
     *
     * @param value zero to 1 s
     * @return self instance for chaining
     */
    public ScreenStreamOptions setBatchInterval(Duration value) {
        arguments.put("batchMs", value.toMillis());
        return this;
    }

    /**
     * Video only: whether to add a track of the default audio output. Off by default.
     *
     * @param value true to add it
     * @return self instance for chaining
     */
    public ScreenStreamOptions setAudio(boolean value) {
        arguments.put("audio", value);
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
