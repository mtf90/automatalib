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
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.common.util.io.FailingInputStream;
import net.automatalib.common.util.io.FailingOutputStream;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DFASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var writer = DFASerializationFactory.<String>getWriter();
        var reader = DFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, dfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, dfa, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.integers(0, 10);
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var parser = new CountingIntegerParser();
        var writer = DFASerializationFactory.<Integer>getWriter();
        var reader = DFASerializationFactory.getReader(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, dfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, dfa, alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }

    @Test
    public void testOnlyInitialState() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = new CompactDFA<>(alphabet);
        dfa.addInitialState(true);
        var writer = DFASerializationFactory.<String>getWriter();
        var reader = DFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, dfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());
            var readDFA = readModel.model;

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertNotNull(readDFA.getInitialState());
            Assert.assertTrue(Automata.testEquivalence(readDFA, dfa, alphabet));
        }
    }

    @Test
    public void testNoInitialState() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        dfa.setInitial(dfa.getInitialState(), false);
        var writer = DFASerializationFactory.<String>getWriter();
        var reader = DFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, dfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());
            var readDFA = readModel.model;

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertNull(readDFA.getInitialState());
            Assert.assertTrue(Automata.testEquivalence(readDFA, new CompactDFA<>(alphabet), alphabet));
        }
    }

    @Test
    public void testNondeterministicModel() throws IOException {
        var reader = DFASerializationFactory.getReader();

        try (InputStream is = DFASerializationTest.class.getResourceAsStream("/nondet_dfa.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingFormat() throws IOException {
        var reader = DFASerializationFactory.getReader();

        try (InputStream is = DFASerializationTest.class.getResourceAsStream("/dfa.dot")) {
            Assert.assertThrows(FormatException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingIO() throws IOException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var writer = DFASerializationFactory.<String>getWriter();
        var reader = DFASerializationFactory.getReader();

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Assert.assertThrows(IOException.class,
                                () -> writer.writeModel(new FailingOutputStream(os, 10), dfa, alphabet));
        }

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            writer.writeModel(os, dfa, alphabet);
            try (ByteArrayInputStream is = new ByteArrayInputStream(os.toByteArray())) {
                Assert.assertThrows(IOException.class, () -> reader.readModel(new FailingInputStream(is, 10)));
            }
        }
    }
}
