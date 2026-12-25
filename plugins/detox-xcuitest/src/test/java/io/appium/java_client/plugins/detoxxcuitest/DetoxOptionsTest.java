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

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DetoxOptionsTest {
    @Test
    void enablesWithoutOptions() {
        assertEquals(Boolean.TRUE, DetoxOptions.enabled().toCapabilityValue());
        assertEquals(Boolean.TRUE, DetoxOptions.builder().build().toCapabilityValue());
    }

    @Test
    void sendsOnlyTheSetOptions() {
        var options = DetoxOptions.builder()
                .connectTimeout(Duration.ofSeconds(60))
                .port(8099)
                .maxTimerWait(Duration.ofMillis(1500))
                .blacklistUrls(List.of(".*analytics.*"))
                .synchronizationDisabled(false)
                .build();

        assertEquals(Map.of(
                "connectTimeout", 60_000L,
                "port", 8099,
                "syncSettings", Map.of(
                        "maxTimerWait", 1500L,
                        "blacklistURLs", List.of(".*analytics.*"),
                        "disabled", false)),
                options.toCapabilityValue());
    }

    @Test
    void rejectsWhatThePluginRejects() {
        var builder = DetoxOptions.builder();
        assertThrows(IllegalArgumentException.class, () -> builder.connectTimeout(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> builder.port(65_536));
        assertThrows(IllegalArgumentException.class, () -> builder.maxTimerWait(Duration.ofSeconds(-1)));
    }
}
