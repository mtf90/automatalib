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
package net.automatalib.serialization.json;

import java.io.IOException;
import java.io.OutputStream;

import io.avaje.json.JsonException;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.ts.simple.SimpleTS;

/**
 * Abstract utility class that maps avaje's exception behavior to AutomataLib's exception behavior.
 *
 * @param <I>
 *         input symbol type
 * @param <M>
 *         model type
 */
abstract class AbstractSerializer<I, M extends SimpleTS<?, I>> implements InputModelSerializer<I, M> {

    @Override
    public void writeModel(OutputStream os, M model, Alphabet<I> alphabet) throws IOException {
        try {
            toJson(os, model, alphabet);
        } catch (JsonException e) {
            throw new IOException(e);
        }
    }

    protected abstract void toJson(OutputStream os, M model, Alphabet<I> alphabet);
}
