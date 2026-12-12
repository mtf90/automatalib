/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of AutomataLib <https://automatalib.net>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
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
package net.automatalib.common.util.io;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FailingInputStreamTest {

    @Test
    public void testInputStream() throws IOException {

        try (ByteArrayInputStream is = new ByteArrayInputStream("Hello".getBytes());
             InputStream fis = new FailingInputStream(is, 4)) {

            final byte[] bytes = fis.readNBytes(4);
            Assert.assertEquals(new String(bytes, StandardCharsets.UTF_8), "Hell");
            Assert.assertThrows(IOException.class, fis::read);
        }

    }
}
