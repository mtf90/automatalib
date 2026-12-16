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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.common.util.io.FailingInputStream;
import net.automatalib.common.util.io.FailingOutputStream;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingCharacterParser;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MealySerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var writer = MealySerializationFactory.<String, String>getWriter();
        var reader = MealySerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, mealy, inputs);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, inputs);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, mealy, inputs));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var inputs = Alphabets.integers(0, 10);
        var outputs = Alphabets.characters('a', 'k');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var inputParser = new CountingIntegerParser();
        var outputParser = new CountingCharacterParser();
        var writer = MealySerializationFactory.<Integer, Character>getWriter();
        var reader = MealySerializationFactory.getReader(inputParser, outputParser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, mealy, inputs);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, inputs);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, mealy, inputs));
        }

        Assert.assertEquals(inputParser.getInvocations(), inputs.size());
        Assert.assertEquals(outputParser.getInvocations(), outputs.size());
    }

    @Test
    public void testOnlyInitialState() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var mealy = new CompactMealy<String, String>(alphabet);
        mealy.addInitialState();
        var writer = MealySerializationFactory.<String, String>getWriter();
        var reader = MealySerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, mealy, alphabet);
            var readModel = reader.readModel(baos.toByteArray());
            var readMealy = readModel.model;

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertNotNull(readMealy.getInitialState());
            Assert.assertTrue(Automata.testEquivalence(readMealy, mealy, alphabet));
        }
    }

    @Test
    public void testNoInitialState() throws IOException, FormatException {
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        mealy.setInitial(mealy.getInitialState(), false);
        var writer = MealySerializationFactory.<String, String>getWriter();
        var reader = MealySerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, mealy, inputs);
            var readModel = reader.readModel(baos.toByteArray());
            var readMealy = readModel.model;

            Assert.assertEquals(readModel.alphabet, inputs);
            Assert.assertNull(readMealy.getInitialState());
            Assert.assertTrue(Automata.testEquivalence(readMealy, new CompactMealy<>(inputs), inputs));
        }
    }

    @Test
    public void testNondeterministicModel() throws IOException {
        var reader = MealySerializationFactory.getReader();

        try (InputStream is = MealySerializationTest.class.getResourceAsStream("/nondet_mealy.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingFormat() throws IOException {
        var reader = MealySerializationFactory.getReader();

        try (InputStream is = MealySerializationTest.class.getResourceAsStream("/dfa.dot")) {
            Assert.assertThrows(FormatException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingIO() throws IOException {
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var writer = MealySerializationFactory.<String, String>getWriter();
        var reader = MealySerializationFactory.getReader();

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Assert.assertThrows(IOException.class,
                                () -> writer.writeModel(new FailingOutputStream(os, 10), mealy, inputs));
        }

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            writer.writeModel(os, mealy, inputs);
            try (ByteArrayInputStream is = new ByteArrayInputStream(os.toByteArray())) {
                Assert.assertThrows(IOException.class, () -> reader.readModel(new FailingInputStream(is, 10)));
            }
        }
    }
}
