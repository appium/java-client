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

package io.appium.java_client.service.local;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

class ListOutputStream extends OutputStream {

    // The streams can be changed while the server output is being written to them from another thread
    private final List<OutputStream> streams = new CopyOnWriteArrayList<>();

    ListOutputStream add(OutputStream stream) {
        streams.add(stream);
        return this;
    }

    Optional<OutputStream> remove(OutputStream stream) {
        return streams.remove(stream) ? Optional.of(stream) : Optional.empty();
    }

    @Override public void write(int i) throws IOException {
        forEachStream(stream -> stream.write(i));
    }

    @Override public void write(byte[] var1) throws IOException {
        write(var1, 0, var1.length);
    }

    @Override public void write(byte[] var1, int var2, int var3) throws IOException {
        forEachStream(stream -> stream.write(var1, var2, var3));
    }

    @Override
    public void flush() throws IOException {
        forEachStream(OutputStream::flush);
    }

    @Override
    public void close() throws IOException {
        forEachStream(OutputStream::close);
    }

    /**
     * Clears all the existing output streams.
     *
     * @return true if at least one output stream has been cleared
     */
    public boolean clear() {
        if (streams.isEmpty()) {
            return false;
        }
        streams.clear();
        return true;
    }

    /**
     * Applies the action to every stream, even if it fails for some of them.
     * An interrupt ends it early, otherwise the next stream could block again.
     * The first failure is thrown, the other ones are suppressed.
     */
    private void forEachStream(StreamAction action) throws IOException {
        Exception first = null;
        for (OutputStream stream : streams) {
            try {
                action.accept(stream);
            } catch (IOException | RuntimeException e) {
                if (first == null) {
                    first = e;
                } else if (first != e) {
                    first.addSuppressed(e);
                }
                if (e instanceof InterruptedIOException) {
                    break;
                }
            }
        }
        if (first instanceof IOException) {
            throw (IOException) first;
        }
        if (first != null) {
            throw (RuntimeException) first;
        }
    }

    @FunctionalInterface
    private interface StreamAction {
        void accept(OutputStream stream) throws IOException;
    }
}
