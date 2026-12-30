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

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListOutputStreamTest {
    private static OutputStream failingWith(IOException error) {
        return new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw error;
            }

            @Override
            public void flush() throws IOException {
                throw error;
            }
        };
    }

    @Test
    void writesToTheRemainingStreamsWhenOneFails() {
        var error = new IOException("Stream Closed");
        var healthy = new ByteArrayOutputStream();
        var stream = new ListOutputStream().add(failingWith(error)).add(healthy);

        assertSame(error, assertThrows(IOException.class, () -> stream.write('a')));
        assertSame(error, assertThrows(IOException.class, () -> stream.write("bc".getBytes())));
        assertSame(error, assertThrows(IOException.class, () -> stream.write("xdex".getBytes(), 1, 2)));
        assertSame(error, assertThrows(IOException.class, stream::flush));

        assertEquals("abcde", healthy.toString());
    }

    @Test
    void canBeChangedWhileItIsBeingWritten() throws IOException {
        var stream = new ListOutputStream();
        var added = new ByteArrayOutputStream();
        stream.add(new OutputStream() {
            @Override
            public void write(int b) {
                stream.add(added);
            }
        }).add(new ByteArrayOutputStream());

        stream.write('a');
        stream.write('b');

        assertEquals("b", added.toString());
    }
}
