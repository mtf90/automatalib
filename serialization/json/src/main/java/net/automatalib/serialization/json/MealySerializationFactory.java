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
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy.Creator;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * Provides {@link InputModelSerializer}s and {@link InputModelDeserializer}s for JSON-based representations of
 * {@link MealyMachine}s.
 */
public final class MealySerializationFactory {

    private static final Serializer<?, ?> SERIALIZER = new Serializer<>();
    private static final Deserializer<String, String> DESERIALIZER =
            new Deserializer<>(Function.identity(), Function.identity(), new Creator<>());
    private static final JsonType<MealySpecification> TRANSFORMER = Util.JSONB.type(MealySpecification.class);

    private MealySerializationFactory() {
        // prevent instantiation
    }

    @SuppressWarnings("unchecked") // the returned class does not mutate anything
    public static <I, O> InputModelSerializer<I, MealyMachine<?, I, ?, O>> getWriter() {
        return (Serializer<I, O>) SERIALIZER;
    }

    public static InputModelDeserializer<String, MealyMachine<?, String, ?, String>> getReader() {
        return DESERIALIZER;
    }

    public static <I, O> InputModelDeserializer<I, MealyMachine<?, I, ?, O>> getReader(Function<String, I> inputParser,
                                                                                       Function<String, O> outputParser) {
        return getReader(inputParser, outputParser, new Creator<>());
    }

    public static <I, O> InputModelDeserializer<I, MealyMachine<?, I, ?, O>> getReader(Function<String, I> inputParser,
                                                                                       Function<String, O> outputParser,
                                                                                       AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator) {
        return new Deserializer<>(inputParser, outputParser, creator);
    }

    private static final class Serializer<I, O> implements InputModelSerializer<I, MealyMachine<?, I, ?, O>> {

        @Override
        public void writeModel(OutputStream os, MealyMachine<?, I, ?, O> model, Alphabet<I> alphabet) {
            TRANSFORMER.toJson(MealySpecification.fromMealy(model, alphabet), os);
        }
    }

    private static final class Deserializer<I, O> implements InputModelDeserializer<I, MealyMachine<?, I, ?, O>> {

        private final Function<String, I> inputParser;
        private final Function<String, O> outputParser;
        private final AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator;

        private Deserializer(Function<String, I> inputParser,
                             Function<String, O> outputParser,
                             AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator) {
            this.inputParser = inputParser;
            this.outputParser = outputParser;
            this.creator = creator;
        }

        @Override
        public InputModelData<I, MealyMachine<?, I, ?, O>> readModel(InputStream is) {
            return TRANSFORMER.fromJson(is).toMealy(inputParser, outputParser, creator);
        }
    }
}
