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
import java.io.InputStream;

import io.avaje.json.JsonDataException;
import io.avaje.json.JsonException;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.ts.simple.SimpleTS;

/**
 * Abstract utility class that maps avaje's exception behavior to AutomataLib's exception behavior.
 *
 * @param <I>
 *         input symbol type
 * @param <M>
 *         model type
 */
abstract class AbstractDeserializer<I, M extends SimpleTS<?, I>> implements InputModelDeserializer<I, M> {

    @Override
    public InputModelData<I, M> readModel(InputStream is) throws FormatException, IOException {
        try {
            return fromJson(is);
        } catch (JsonDataException e) {
            throw new FormatException(e);
        } catch (JsonException e) {
            throw new IOException(e);
        }
    }

    protected abstract InputModelData<I, M> fromJson(InputStream is);
}
