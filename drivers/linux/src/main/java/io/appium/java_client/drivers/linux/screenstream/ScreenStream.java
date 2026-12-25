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

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A running screen stream. Its pictures arrive in the {@code appium:mediaStream.units} BiDi events.
 */
public final class ScreenStream {
    private final Map<String, Object> data;

    ScreenStream(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * The id that stops the stream.
     *
     * @return the id
     */
    public String getStreamId() {
        return (String) data.get("streamId");
    }

    /**
     * What the stream carries.
     *
     * @return the kind
     */
    public StreamKind getKind() {
        return StreamKind.valueOf(((String) data.get("kind")).toUpperCase(Locale.ROOT));
    }

    /**
     * The tracks of the stream: {@code jpeg}, {@code video} and {@code audio}.
     *
     * @return the tracks
     */
    public List<String> getTracks() {
        //noinspection unchecked
        return List.copyOf((List<String>) data.get("tracks"));
    }

    /**
     * The codec of the pictures.
     *
     * @return the codec
     */
    public String getCodec() {
        return (String) data.get("codec");
    }

    /**
     * How the pictures are taken: {@code pipewire} or {@code screenshots}.
     *
     * @return the capture method
     */
    public String getCapture() {
        return (String) data.get("capture");
    }

    /**
     * The width of the first picture.
     *
     * @return the width in pixels
     */
    public int getWidth() {
        return ((Number) data.get("width")).intValue();
    }

    /**
     * The height of the first picture.
     *
     * @return the height in pixels
     */
    public int getHeight() {
        return ((Number) data.get("height")).intValue();
    }

    /**
     * The raw result of the start command.
     *
     * @return all values
     */
    public Map<String, Object> asMap() {
        return Map.copyOf(data);
    }
}
