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

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * Streams the screen in {@code appium:mediaStream.*} BiDi events, see
 * <a href="https://appium.github.io/appium-linux-driver/latest/guides/screencast/">the screen stream guide</a>.
 * The session needs the {@code webSocketUrl} capability, and the events must be subscribed to before the start.
 */
public interface CanStreamScreen extends ExecutesMethod {
    /**
     * Starts the stream. Only one stream runs per session.
     *
     * @param options the options of the stream
     * @return the running stream
     */
    default ScreenStream startScreenStream(ScreenStreamOptions options) {
        return new ScreenStream(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: startMediaStream", options.toArguments())));
    }

    /**
     * Stops the stream. Stopping one that has ended does nothing.
     *
     * @param streamId the id of the stream
     */
    default void stopScreenStream(String streamId) {
        CommandExecutionHelper.executeScript(this, "linux: stopMediaStream",
                Map.of("streamId", requireNonNull(streamId)));
    }

    /**
     * Tells what can be streamed.
     *
     * @return the capabilities
     */
    default ScreenStreamCapabilities getScreenStreamCapabilities() {
        return new ScreenStreamCapabilities(requireNonNull(
                CommandExecutionHelper.executeScript(this, "linux: getMediaStreamCapabilities")));
    }
}
