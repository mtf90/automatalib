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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FailingOutputStreamTest {

    @Test
    public void testOutputStream() throws IOException {

        try (ByteArrayOutputStream os = new ByteArrayOutputStream();
             OutputStream fos = new FailingOutputStream(os, 4)) {

            fos.write("Hell".getBytes());

            Assert.assertEquals(os.toString(StandardCharsets.UTF_8), "Hell");
            Assert.assertThrows(IOException.class, () -> fos.write('o'));
        }
    }
}
