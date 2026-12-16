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
import net.automatalib.automaton.fsa.impl.CompactNFA;
import net.automatalib.common.util.io.FailingInputStream;
import net.automatalib.common.util.io.FailingOutputStream;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;
import net.automatalib.util.automaton.random.TabakovVardiRandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NFASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var writer = NFASerializationFactory.<String>getWriter();
        var reader = NFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, nfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readModel.model, alphabet),
                                                       NFAs.determinize(nfa, alphabet),
                                                       alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.integers(0, 10);
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var parser = new CountingIntegerParser();
        var writer = NFASerializationFactory.<Integer>getWriter();
        var reader = NFASerializationFactory.getReader(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, nfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readModel.model, alphabet),
                                                       NFAs.determinize(nfa, alphabet),
                                                       alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }

    @Test
    public void testOnlyInitialStates() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = new CompactNFA<>(alphabet);
        nfa.addInitialState(true);
        nfa.addInitialState(false);
        var writer = NFASerializationFactory.<String>getWriter();
        var reader = NFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, nfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());
            var readNFA = readModel.model;

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertEquals(readNFA.getInitialStates().size(), 2);
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readNFA, alphabet),
                                                       NFAs.determinize(nfa, alphabet),
                                                       alphabet));
        }
    }

    @Test
    public void testNoInitialStates() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        nfa.getInitialStates().forEach(s -> nfa.setInitial(s, false));
        var writer = NFASerializationFactory.<String>getWriter();
        var reader = NFASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, nfa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());
            var readNFA = readModel.model;

            // the powerset view of an empty NFA is a single state (representing {}) with self-loops
            var expectedDFA = new CompactDFA<>(alphabet);
            var init = expectedDFA.addInitialState(false);
            alphabet.forEach(i -> expectedDFA.setTransition(init, i, init));

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(readNFA.getInitialStates().isEmpty());
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readNFA, alphabet), expectedDFA, alphabet));
        }
    }

    @Test
    public void testErrorHandlingFormat() throws IOException {
        var reader = NFASerializationFactory.getReader();

        try (InputStream is = NFASerializationTest.class.getResourceAsStream("/dfa.dot")) {
            Assert.assertThrows(FormatException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingIO() throws IOException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var writer = NFASerializationFactory.<String>getWriter();
        var reader = NFASerializationFactory.getReader();

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Assert.assertThrows(IOException.class,
                                () -> writer.writeModel(new FailingOutputStream(os, 10), nfa, alphabet));
        }

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            writer.writeModel(os, nfa, alphabet);
            try (ByteArrayInputStream is = new ByteArrayInputStream(os.toByteArray())) {
                Assert.assertThrows(IOException.class, () -> reader.readModel(new FailingInputStream(is, 10)));
            }
        }
    }
}
