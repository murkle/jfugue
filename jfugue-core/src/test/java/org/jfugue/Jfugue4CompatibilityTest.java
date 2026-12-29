/*
 * JFugue, an Application Programming Interface (API) for Music Programming
 * http://www.jfugue.org
 *
 * Copyright (C) 2003-2014 David Koelle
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

package org.jfugue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.jfugue.midi.MidiConstants;
import org.jfugue.midi.MidiParserListener;
import org.jfugue.midi.MidiSequence;
import org.jfugue.midi.MidiTrack;
import org.jfugue.midi.MidiTrackEvent;
import org.jfugue.parser.ParserException;
import org.jfugue.theory.Chord;
import org.jfugue.theory.Note;
import org.jfugue.theory.Scale;
import org.junit.Test;
import org.staccato.DefaultNoteSettingsManager;
import org.staccato.SignatureSubparser;
import org.staccato.StaccatoParser;

/**
 * Regression tests for JFugue v4 compatibility extensions on top of JFugue 5.
 */
public class Jfugue4CompatibilityTest {

	private static MidiSequence parse(String pattern) {
		StaccatoParser parser = new StaccatoParser();
		MidiParserListener listener = new MidiParserListener();
		parser.addParserListener(listener);
		parser.parse(pattern);
		return listener.getSequence();
	}

	private static void assertParseThrows(String pattern) {
		try {
			parse(pattern);
			fail("Expected ParserException for: " + pattern);
		} catch (ParserException expected) {
			// expected
		}
	}

	@Test
	public void testLegacyDictionaryAssignmentsAndLookups() {
		MidiSequence seq = parse("$ukele=72 Iukele $number1=1 $quarter=0.25 [Number1]/[Quarter]");
		String rendered =
				GoldenFormat.render("$ukele=72 Iukele $number1=1 $quarter=0.25 [Number1]/[Quarter]");
		assertTrue(rendered, rendered.contains("S 0 192 72 0"));
		assertTrue(rendered, rendered.contains("S 0 144 1 64"));
		assertTrue(rendered, rendered.contains("S 128 128 1 64"));
		assertFalse(seq.getTracks().length == 0);
	}

	@Test
	public void testLegacyInstrumentAliases() {
		String rendered = GoldenFormat.render("I[ACOUSTIC_GRAND] C I[HARP] D I[ACCORDION] E");
		assertTrue(rendered, rendered.contains("S 0 192 0 0"));
		assertTrue(rendered, rendered.contains("S 128 192 46 0"));
		assertTrue(rendered, rendered.contains("S 256 192 21 0"));
	}

	@Test
	public void testLegacyControllersAndBankSelect() {
		String bank = GoldenFormat.render("X[BANK_SELECT]=5");
		assertTrue(bank, bank.contains("S 0 176 0 0\nS 0 176 32 5\n"));

		String volOn = GoldenFormat.render("XVolume=ON");
		assertTrue(volOn, volOn.contains("S 0 176 7 0\nS 0 176 39 127\n"));

		String customCtrl = GoldenFormat.render("$Volume=43 X[Volume]=10");
		assertTrue(customCtrl, customCtrl.contains("S 0 176 43 10\n"));
	}

	@Test
	public void testLegacyPitchWheelChannelPressureAndPolyPressure() {
		String pw1 = GoldenFormat.render("&512");
		assertTrue(pw1, pw1.contains("S 0 224 0 4\n"));

		String pw2 = GoldenFormat.render("&100,50");
		assertTrue(pw2, pw2.contains("S 0 224 100 50\n"));

		String pwDict = GoldenFormat.render("$p=1010 &[p]");
		assertTrue(pwDict, pwDict.contains("S 0 224 114 7\n"));

		String cp = GoldenFormat.render("V3 +100");
		assertTrue(cp, cp.contains("S 0 211 100 0\n"));

		String pp = GoldenFormat.render("*100,20");
		assertTrue(pp, pp.contains("S 0 160 100 20\n"));

		String atom = GoldenFormat.render("&V1,I[Flute],C5q");
		assertTrue(atom, atom.contains("TRACK 1") && atom.contains("S 0 193 73 0"));
	}

	@Test
	public void testLegacyKeySignaturesAndEnharmonics() {
		String csMaj = GoldenFormat.render("KC#maj C D E F");
		assertTrue(csMaj, csMaj.contains("M 0 89 0700\n"));
		assertTrue(csMaj, csMaj.contains("S 0 144 61 64\n"));

		String abMin = GoldenFormat.render("KAbmin A B C");
		assertTrue(abMin, abMin.contains("M 0 89 f901\n"));
		assertTrue(abMin, abMin.contains("S 0 144 68 64\n") && abMin.contains("S 384 128 59 64\n"));

		SignatureSubparser sig = SignatureSubparser.getInstance();
		assertEquals(7, sig.convertAccidentalCountToKeyRootPositionInOctave(1, Scale.MAJOR_INDICATOR));
		assertEquals(1, sig.convertAccidentalCountToKeyRootPositionInOctave(7, Scale.MAJOR_INDICATOR));
		assertEquals(8, sig.convertAccidentalCountToKeyRootPositionInOctave(-7, Scale.MINOR_INDICATOR));
	}

	@Test
	public void testChordsInversionsAndHarmonicConnections() {
		assertEquals(3, DefaultNoteSettingsManager.getInstance().getDefaultBassOctave());

		Chord chord = new Chord("C7maj^");
		Note[] notes = chord.getNotes();
		assertEquals(3, notes.length);
		assertTrue(notes[0].isFirstNote() && !notes[0].isHarmonicNote());
		assertFalse(notes[1].isFirstNote());
		assertTrue(notes[1].isHarmonicNote());

		Chord altered = new Chord("C4dom7<5>9");
		Note[] alteredNotes = altered.getNotes();
		assertEquals(5, alteredNotes.length);
		assertEquals(48, alteredNotes[0].getValue());
		assertEquals(52, alteredNotes[1].getValue());
		assertEquals(54, alteredNotes[2].getValue());
		assertEquals(58, alteredNotes[3].getValue());
		assertEquals(63, alteredNotes[4].getValue());

		String inv = GoldenFormat.render("[60]maj^[67]");
		assertTrue(
				inv,
				inv.contains("S 0 144 67 64")
						&& inv.contains("S 0 144 72 64")
						&& inv.contains("S 0 144 76 64"));

		String mixedHarmonic = GoldenFormat.render("AW+[18]X+[cabasa]Q+Dmin");
		assertTrue(
				mixedHarmonic,
				mixedHarmonic.contains("S 0 144 38 64")
						&& mixedHarmonic.contains("S 0 144 41 64")
						&& mixedHarmonic.contains("S 0 144 45 64"));
	}

	@Test
	public void testValidationThrowsParserException() {
		assertParseThrows("T0 C");
		assertParseThrows("V16 C");
		assertParseThrows("K[Gmaj] F G A");
		assertParseThrows("Ca200");
		assertParseThrows("[200]");
		assertParseThrows("I[999] C");
		assertParseThrows("B4qa[Volume]");
		assertParseThrows("&20000");
		assertParseThrows("+200");
		assertParseThrows("*60,200");
		assertParseThrows("X7=200");
	}

	@Test
	public void testPPQ120Timing() {
		StaccatoParser parser = new StaccatoParser();
		MidiParserListener listener = new MidiParserListener(MidiSequence.PPQ, 120);
		parser.addParserListener(listener);
		parser.parse("T120 I[Piano] C5q D5h");
		MidiSequence seq = listener.getSequence();
		assertEquals(120, seq.getResolution());
		MidiTrack track = seq.getTracks()[0];
		long lastNoteOff = 0;
		for (int i = 0; i < track.size(); i++) {
			MidiTrackEvent ev = track.get(i);
			if (ev.getStatus() == (MidiConstants.NOTE_OFF & 0xFF)) {
				lastNoteOff = Math.max(lastNoteOff, ev.getTick());
			}
		}
		// Quarter (120 ticks) + Half (240 ticks) = 360 ticks
		assertEquals(360L, lastNoteOff);
	}

	@Test
	public void testMusicOnSeveralLines() {
		assertEquals(GoldenFormat.render("V0 C5q D5q V1 E4h"),
				GoldenFormat.render("V0 C5q\n\tD5q\r\nV1 E4h\n"));
	}

	@Test
	public void testDefaultsEndWithTheMusic() {
		String before = GoldenFormat.render("C D7 Emaj");
		String changed = GoldenFormat.render(":DEFAULT(octave=6,bass_octave=4,duration=0.5,attack=90,decay=10) C D7 Emaj");
		assertTrue(changed, changed.contains("S 0 144 72 90"));
		assertEquals(before, GoldenFormat.render("C D7 Emaj"));
		assertParseThrows(":DEFAULT(octave=6) [200]");
		assertEquals(before, GoldenFormat.render("C D7 Emaj"));
	}

	@Test
	public void testUnknownReplacementIsLeftOut() {
		assertEquals(GoldenFormat.render("C5q"), GoldenFormat.render("<sa> C5q"));
	}
}
