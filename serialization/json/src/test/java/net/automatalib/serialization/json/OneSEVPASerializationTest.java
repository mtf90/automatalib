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
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.common.util.io.FailingInputStream;
import net.automatalib.common.util.io.FailingOutputStream;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.random.RandomAutomata;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OneSEVPASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'b');
        var callAlphabet = Alphabets.closedCharStringRange('A', 'B');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Y');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var writer = OneSEVPASerializationFactory.<String>getWriter();
        var reader = OneSEVPASerializationFactory.getReader();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, vpa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var internalAlphabet = Alphabets.integers('a', 'c');
        var callAlphabet = Alphabets.integers('A', 'C');
        var returnAlphabet = Alphabets.integers('X', 'Z');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var parser = new CountingIntegerParser();
        var writer = OneSEVPASerializationFactory.<Integer>getWriter();
        var reader = OneSEVPASerializationFactory.getReader(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, vpa, alphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }

    @Test
    public void testNondeterministicModelInternal() throws IOException {
        var reader = OneSEVPASerializationFactory.getReader();

        try (InputStream is = OneSEVPASerializationTest.class.getResourceAsStream("/nondet_onesevpa_internal.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testNondeterministicModelReturn() throws IOException {
        var reader = OneSEVPASerializationFactory.getReader();

        try (InputStream is = OneSEVPASerializationTest.class.getResourceAsStream("/nondet_onesevpa_return.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testRestrictedInputs() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('A', 'C');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Z');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var writer = OneSEVPASerializationFactory.<String>getWriter();
        var reader = OneSEVPASerializationFactory.getReader();
        var restrictedAlphabet = new DefaultVPAlphabet<>(Alphabets.closedCharStringRange('b', 'c'),
                                                         Alphabets.closedCharStringRange('A', 'B'),
                                                         Alphabets.fromArray("X", "Z"));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            writer.writeModel(baos, vpa, restrictedAlphabet);
            var readModel = reader.readModel(baos.toByteArray());

            Assert.assertNotEquals(readModel.alphabet, alphabet);
            Assert.assertEquals(readModel.alphabet, restrictedAlphabet);
            Assert.assertThrows(IllegalArgumentException.class,
                                () -> OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, restrictedAlphabet));
        }
    }

    @Test
    public void testErrorHandlingFormat() throws IOException {
        var reader = OneSEVPASerializationFactory.getReader();

        try (InputStream is = OneSEVPASerializationTest.class.getResourceAsStream("/dfa.dot")) {
            Assert.assertThrows(FormatException.class, () -> reader.readModel(is));
        }
    }

    @Test
    public void testErrorHandlingIO() throws IOException {
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'b');
        var callAlphabet = Alphabets.closedCharStringRange('A', 'B');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Y');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var writer = OneSEVPASerializationFactory.<String>getWriter();
        var reader = OneSEVPASerializationFactory.getReader();

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Assert.assertThrows(IOException.class,
                                () -> writer.writeModel(new FailingOutputStream(os, 10), vpa, alphabet));
        }

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            writer.writeModel(os, vpa, alphabet);
            try (ByteArrayInputStream is = new ByteArrayInputStream(os.toByteArray())) {
                Assert.assertThrows(IOException.class, () -> reader.readModel(new FailingInputStream(is, 10)));
            }
        }
    }
}
