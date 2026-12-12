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

import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Function;

import io.avaje.jsonb.JsonType;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.fsa.MutableDFA;
import net.automatalib.automaton.fsa.impl.CompactDFA.Creator;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * Provides {@link InputModelSerializer}s and {@link InputModelDeserializer}s for JSON-based representations of
 * {@link SBA}s.
 */
public final class SBASerializationFactory {

    private static final Serializer<?> SERIALIZER = new Serializer<>();
    private static final Deserializer<String> DESERIALIZER = new Deserializer<>(Function.identity(), new Creator<>());
    private static final JsonType<SBASpecification> TRANSFORMER = Util.JSONB.type(SBASpecification.class);

    private SBASerializationFactory() {
        // prevent instantiation
    }

    @SuppressWarnings("unchecked") // the returned class does not mutate anything
    public static <I> InputModelSerializer<I, SBA<?, I>> getWriter() {
        return (Serializer<I>) SERIALIZER;
    }

    public static InputModelDeserializer<String, SBA<?, String>> getReader() {
        return DESERIALIZER;
    }

    public static <I> InputModelDeserializer<I, SBA<?, I>> getReader(Function<String, I> inputParser) {
        return getReader(inputParser, new Creator<>());
    }

    public static <I> InputModelDeserializer<I, SBA<?, I>> getReader(Function<String, I> inputParser,
                                                                     AutomatonCreator<? extends MutableDFA<?, I>, I> procCreator) {
        return new Deserializer<>(inputParser, procCreator);
    }

    private static final class Serializer<I> implements InputModelSerializer<I, SBA<?, I>> {

        @Override
        public void writeModel(OutputStream os, SBA<?, I> model, Alphabet<I> alphabet) {
            TRANSFORMER.toJson(SBASpecification.fromSBA(model, alphabet), os);
        }
    }

    private static final class Deserializer<I> implements InputModelDeserializer<I, SBA<?, I>> {

        private final Function<String, I> inputParser;
        private final AutomatonCreator<? extends MutableDFA<?, I>, I> creator;

        private Deserializer(Function<String, I> inputParser, AutomatonCreator<? extends MutableDFA<?, I>, I> creator) {
            this.inputParser = inputParser;
            this.creator = creator;
        }

        @Override
        public InputModelData<I, SBA<?, I>> readModel(InputStream is) {
            return TRANSFORMER.fromJson(is).toSBA(inputParser, creator);
        }
    }
}
