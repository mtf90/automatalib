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

import java.io.IOException;
import java.io.OutputStream;

/**
 * A delegating output stream that throws an {@link IOException} after writing the specified number of bytes. May be
 * used to test error handling.
 */
public class FailingOutputStream extends OutputStream {

    private final OutputStream delegate;
    private final int threshold;
    private int idx;

    public FailingOutputStream(OutputStream delegate, int threshold) {
        this.delegate = delegate;
        this.threshold = threshold;
        this.idx = 0;
    }

    @Override
    public void write(int b) throws IOException {
        if (idx++ < threshold) {
            this.delegate.write(b);
        } else {
            throw new IOException("Simulated Exception");
        }
    }
}
