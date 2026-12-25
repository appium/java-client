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
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * What can be streamed.
 */
public final class ScreenStreamCapabilities {
    private final Map<String, Object> data;

    ScreenStreamCapabilities(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * Whether the screen can be streamed.
     *
     * @return true if it can
     */
    public boolean isSupported() {
        return Boolean.TRUE.equals(data.get("supported"));
    }

    /**
     * The kinds of streams that work.
     *
     * @return the kinds
     */
    public List<StreamKind> getKinds() {
        //noinspection unchecked
        return ((List<String>) data.get("kinds")).stream()
                .map(kind -> StreamKind.valueOf(kind.toUpperCase(Locale.ROOT)))
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Whether video can have an audio track.
     *
     * @return true if it can
     */
    public boolean isAudioSupported() {
        return Boolean.TRUE.equals(data.get("audio"));
    }

    /**
     * Why video is not available.
     *
     * @return the reason, or empty if it is available
     */
    public Optional<String> getVideoUnavailableReason() {
        return Optional.ofNullable((String) data.get("videoUnavailable"));
    }

    /**
     * Why audio is not available.
     *
     * @return the reason, or empty if it is available
     */
    public Optional<String> getAudioUnavailableReason() {
        return Optional.ofNullable((String) data.get("audioUnavailable"));
    }

    /**
     * The raw result, which also lists the encoders in {@code codecs}.
     *
     * @return all values
     */
    public Map<String, Object> asMap() {
        return Map.copyOf(data);
    }
}
