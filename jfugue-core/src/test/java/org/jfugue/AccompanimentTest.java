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
import static org.junit.Assert.fail;

import org.jfugue.parser.ParserException;
import org.junit.Test;
import org.staccato.StaccatoParser;

public class AccompanimentTest {

	private static void assertSame(String expected, String music) {
		assertEquals(GoldenFormat.render(expected), GoldenFormat.render(music));
	}

	private static void assertNotUnderstood(String music) {
		try {
			new StaccatoParser().parse(music);
		} catch (ParserException e) {
			return;
		}
		fail(music);
	}

	@Test
	public void testChordsOfAMajorKey() {
		assertSame("C4majw D4minw E4minw F4majw G4majw A4minw B4dimw", ":chords(C, I ii iii IV V vi viio)");
		assertSame("G3majw C4majw D4majw", ":CHORDS(G3, I-IV-V)");
	}

	@Test
	public void testChordsOfAMinorKey() {
		assertSame("A4minw D5minw F5majw E5majw", ":chords(Am, i iv VI V)");
		assertSame("C#3minw F#3minw", ":chords(C#3min, i iv)");
	}

	@Test
	public void testCapitalAndSmallNumerals() {
		assertSame("D4majw D4minw", ":chords(C, II ii)");
	}

	@Test
	public void testKindsOfChords() {
		assertSame("G4dom7w D4min7w C4maj7w B4dim7w C4augw C4sus4w C4maj6w A4min9w C4minmaj7w",
				":chords(C, V7 ii7 Imaj7 viio7 I+ Isus4 I6 vi9 imaj7)");
		assertSame("Bb4majw", ":chords(C, bVII)");
		assertSame("G4maj^w C4maj^^w", ":chords(C, V^ I^^)");
	}

	@Test
	public void testDurationsRestsAndRepeats() {
		assertSame("C4majh D4minh G4majq. Rq G4maj/0.375", ":chords(C, Ih iih Vq. Rq V/0.375)");
		assertSame("C4majw G4majw C4majw G4majw", ":chords(2, C, I V)");
	}

	@Test
	public void testPattern() {
		assertSame("C4i E4i G4i C5i F4i A4i C5i F5i", ":chords(C, I IV, $0i $1i $2i $3i)");
		assertSame("C4q E4q+G4q C4majh", ":chords(C, I, $0q $1q+$2q $!h)");
		assertSame("E4i G4i C5i", ":chords(C, I^, $0i $1i $2i)");
	}

	@Test
	public void testRhythm() {
		assertSame("V9 L0 [BASS_DRUM]i Ri [BASS_DRUM]i Ri L1 Ri [ACOUSTIC_SNARE]i Ri [ACOUSTIC_SNARE]i",
				":rhythm(2, O., .S)");
		assertSame("V9 L0 Rs [BASS_DRUM]s Rs [HAND_CLAP]s", ":Rhythm(ox)");
	}

	@Test
	public void testShortLayersEndWithRests() {
		assertSame(":rhythm(O...O...O...O..., S.......S.......)", ":rhythm(2, O...O..., S)");
	}

	@Test
	public void testRhythmsFollowEachOther() {
		assertSame(":rhythm(O.O.O.O., ....S.S.)", ":rhythm(2, O.) :rhythm(2, O., S.)");
	}

	@Test
	public void testMelodyContinuesInItsVoice() {
		assertSame("V1 C5q D5q V9 [BASS_DRUM]i", "V1 C5q :rhythm(O) D5q");
		assertSame("C5q D5q V9 [BASS_DRUM]i", ":rhythm(O) C5q D5q");
	}

	@Test
	public void testMistakes() {
		assertNotUnderstood(":chords(C)");
		assertNotUnderstood(":chords(H, I)");
		assertNotUnderstood(":chords(C, X)");
		assertNotUnderstood(":chords(C, Izz)");
		assertNotUnderstood(":chords(C, Ih, $0q)");
		assertNotUnderstood(":chords(C, I, $q)");
		assertNotUnderstood(":chords(0, C, I)");
		assertNotUnderstood(":chords(C, I");
		assertNotUnderstood(":rhythm()");
		assertNotUnderstood(":rhythm(O?)");
	}
}
