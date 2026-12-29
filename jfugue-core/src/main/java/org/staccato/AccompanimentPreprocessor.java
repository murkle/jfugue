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

package org.staccato;

import java.util.ArrayList;
import java.util.List;

import org.jfugue.midi.MidiDefaults;
import org.jfugue.parser.ParserException;
import org.jfugue.rhythm.Rhythm;
import org.jfugue.theory.Chord;
import org.jfugue.theory.Note;

/**
 * Writes out chord progressions and drum rhythms:
 *
 * <pre>
 * :chords(C, I vi IV V7)                        one chord per bar in C major
 * :chords(2, Am4, i iv V7h ih, $0i $1i $2i $1i) two times, each chord played like the pattern
 * :rhythm(4, O...O..., ....S...)                four times two layers of drums, eight eighth notes long
 * </pre>
 *
 * In a pattern, $0 is the lowest note of the chord, $1 the next, and $! the whole chord. The characters of a rhythm are
 * those of {@link Rhythm#DEFAULT_RHYTHM_KIT}. Rhythms play on the percussion track from the start of the music, or after
 * the last rhythm; the music around them continues in its own voice.
 *
 * <p>This is no {@link PreprocessorFunction} because capital and small letters matter here: II is a major chord and ii a
 * minor one. It has to run before the {@link UppercasePreprocessor}.
 */
public class AccompanimentPreprocessor implements Preprocessor {
	private static final String CHORDS = ":CHORDS(";
	private static final String RHYTHM = ":RHYTHM(";
	private static final String[] NUMERALS = { "vii", "iii", "vi", "iv", "ii", "v", "i" };
	private static final int[] DEGREES = { 6, 2, 5, 3, 1, 4, 0 };
	private static final int[] MAJOR_SCALE = { 0, 2, 4, 5, 7, 9, 11 };
	private static final int[] MINOR_SCALE = { 0, 2, 3, 5, 7, 8, 10 };
	private static final String NOTES = "C D EF G A B";
	private static final int DEFAULT_OCTAVE = 4;
	private static final int MAX_REPEATS = 1000;

	private static AccompanimentPreprocessor instance;

	private AccompanimentPreprocessor() { }

	public static AccompanimentPreprocessor getInstance() {
		if (instance == null) {
			instance = new AccompanimentPreprocessor();
		}
		return instance;
	}

	@Override
	public String preprocess(String s, StaccatoParserContext context) {
		String upper = s.toUpperCase();
		StringBuilder buddy = new StringBuilder();
		List<Integer> layerLengths = new ArrayList<Integer>();
		int posPrev = 0;
		int colon = s.indexOf(':');
		while (colon >= 0) {
			boolean chords = upper.startsWith(CHORDS, colon);
			if ((chords || upper.startsWith(RHYTHM, colon)) && (colon == 0 || s.charAt(colon - 1) == ' ')) {
				int start = colon + CHORDS.length(); // both names have the same length
				int end = s.indexOf(')', start);
				if (end < 0) {
					throw new ParserException("Closing parenthesis is missing", s.substring(colon));
				}
				buddy.append(s.substring(posPrev, colon));
				String[] parameters = StaccatoUtil.split(s.substring(start, end), ',');
				for (int i = 0; i < parameters.length; i++) {
					parameters[i] = parameters[i].trim();
				}
				int repeats = getRepeats(parameters);
				if (chords) {
					appendChords(buddy, parameters, repeats);
				} else {
					String voice = findLastVoice(buddy);
					appendRhythm(buddy, parameters, repeats, layerLengths);
					buddy.append(voice);
				}
				posPrev = end + 1;
				colon = end;
			}
			colon = s.indexOf(':', colon + 1);
		}
		return posPrev == 0 ? s : buddy.append(s.substring(posPrev)).toString();
	}

	/** Returns 0 if the first parameter is not a number. */
	private static int getRepeats(String[] parameters) {
		int repeats = 0;
		for (int i = 0; i < parameters[0].length(); i++) {
			char c = parameters[0].charAt(i);
			if (c < '0' || c > '9') {
				return 0;
			}
			repeats = Math.min(MAX_REPEATS + 1, 10 * repeats + c - '0');
		}
		if (parameters[0].isEmpty()) {
			return 0;
		}
		if (repeats == 0 || repeats > MAX_REPEATS) {
			throw new ParserException("Expected a number of repeats from 1 to " + MAX_REPEATS, parameters[0]);
		}
		return repeats;
	}

	//
	// Rhythm
	//

	private static void appendRhythm(StringBuilder buddy, String[] parameters, int repeats, List<Integer> layerLengths) {
		int first = repeats == 0 ? 0 : 1;
		int length = 0;
		for (int i = first; i < parameters.length; i++) {
			length = Math.max(length, parameters[i].length());
		}
		int layers = parameters.length - first;
		if (length == 0 || layers > MidiDefaults.LAYERS) {
			throw new ParserException("Expected 1 to " + MidiDefaults.LAYERS + " layers of a rhythm",
					String.valueOf(layers));
		}
		int start = 0;
		for (int layerLength : layerLengths) {
			start = Math.max(start, layerLength);
		}
		Rhythm rhythm = new Rhythm();
		buddy.append("V9 ");
		for (int i = 0; i < layers; i++) {
			// Short layers end with rests, so that all layers start together again
			StringBuilder once = new StringBuilder(parameters[first + i]);
			appendRests(once, length - once.length());
			if (i == layerLengths.size()) {
				layerLengths.add(0);
			}
			StringBuilder layer = new StringBuilder();
			appendRests(layer, start - layerLengths.get(i));
			for (int k = 0; k < Math.max(1, repeats); k++) {
				layer.append(once);
			}
			layerLengths.set(i, layerLengths.get(i) + layer.length());
			buddy.append('L').append(i).append(' ');
			try {
				buddy.append(rhythm.getStaccatoStringForRhythm(layer.toString())).append(' ');
			} catch (RuntimeException e) {
				throw new ParserException("Character without a drum in rhythm", parameters[first + i]);
			}
		}
	}

	private static void appendRests(StringBuilder layer, int count) {
		for (int i = 0; i < count; i++) {
			layer.append('.');
		}
	}

	private static String findLastVoice(StringBuilder music) {
		String voice = "V0";
		for (String token : StaccatoUtil.split(music.toString(), ' ')) {
			if (token.length() > 1 && (token.charAt(0) == 'V' || token.charAt(0) == 'v')) {
				voice = token;
			}
		}
		return voice;
	}

	//
	// Chords
	//

	private static void appendChords(StringBuilder buddy, String[] parameters, int repeats) {
		int first = repeats == 0 ? 0 : 1;
		int count = parameters.length - first;
		if (count < 2 || count > 3) {
			throw new ParserException("Expected a key, chords and possibly a pattern", String.valueOf(count));
		}
		String key = parameters[first];
		String pattern = count == 3 ? parameters[first + 2] : null;
		int pos = 1;
		int tonic = key.isEmpty() ? -1 : NOTES.indexOf(Character.toUpperCase(key.charAt(0)));
		if (tonic < 0 || key.charAt(0) == ' ') {
			throw new ParserException("Unknown key", key);
		}
		while (pos < key.length() && (key.charAt(pos) == '#' || key.charAt(pos) == 'b')) {
			tonic += key.charAt(pos) == '#' ? 1 : -1;
			pos++;
		}
		String mode = key.substring(pos);
		int octave = DEFAULT_OCTAVE;
		// The octave may stand before or after the mode: A4min, Am4
		for (int i = 0; i < mode.length(); i++) {
			if (mode.charAt(i) >= '0' && mode.charAt(i) <= '9') {
				octave = mode.charAt(i) - '0';
				mode = mode.substring(0, i) + mode.substring(i + 1);
				break;
			}
		}
		int[] scale;
		if (mode.equals("m") || mode.equalsIgnoreCase("min")) {
			scale = MINOR_SCALE;
		} else if (mode.isEmpty() || mode.equalsIgnoreCase("maj")) {
			scale = MAJOR_SCALE;
		} else {
			throw new ParserException("Unknown key", key);
		}
		StringBuilder once = new StringBuilder();
		for (String element : StaccatoUtil.splitSpaceOrDash(parameters[first + 1])) {
			if (element.isEmpty()) {
				continue;
			}
			if (element.charAt(0) == '|' || element.charAt(0) == 'R') {
				once.append(element);
			} else {
				appendChord(once, element, 12 * octave + tonic, scale, pattern);
			}
			once.append(' ');
		}
		for (int k = 0; k < Math.max(1, repeats); k++) {
			buddy.append(once);
		}
	}

	private static void appendChord(StringBuilder buddy, String element, int tonic, int[] scale, String pattern) {
		int pos = 0;
		int root = tonic;
		while (pos < element.length() && (element.charAt(pos) == '#' || element.charAt(pos) == 'b')) {
			root += element.charAt(pos) == '#' ? 1 : -1;
			pos++;
		}
		int numeral = -1;
		for (int i = 0; i < NUMERALS.length && numeral < 0; i++) {
			if (element.startsWith(NUMERALS[i], pos) || element.startsWith(NUMERALS[i].toUpperCase(), pos)) {
				numeral = i;
			}
		}
		if (numeral < 0) {
			throw new ParserException("Expected a Roman numeral from I to VII", element);
		}
		root += scale[DEGREES[numeral]];
		boolean minor = element.startsWith(NUMERALS[numeral], pos);
		pos += NUMERALS[numeral].length();

		// The longest chord name that fits
		String chord = getChordName("", minor);
		int chordEnd = pos;
		for (int end = pos + 1; end <= element.length(); end++) {
			String name = getChordName(element.substring(pos, end).toUpperCase(), minor);
			if (name != null) {
				chord = name;
				chordEnd = end;
			}
		}
		pos = chordEnd;
		int inversionStart = pos;
		while (pos < element.length() && element.charAt(pos) == '^') {
			pos++;
		}
		String inversion = element.substring(inversionStart, pos);
		String duration = element.substring(pos);
		if (!isDuration(duration) || (pattern != null && !duration.isEmpty())) {
			throw new ParserException(pattern == null ? "Unknown chord" : "The pattern sets the durations", element);
		}
		if (root < 0 || root > 127) {
			throw new ParserException(StaccatoMessages.CALCULATED_NOTE_OUT_OF_RANGE, element);
		}
		if (pattern == null) {
			appendWholeChord(buddy, root, chord, inversion, duration.isEmpty() ? "w" : duration);
		} else {
			appendPattern(buddy, root, chord, inversion, pattern);
		}
	}

	private static void appendWholeChord(StringBuilder buddy, int root, String chord, String inversion, String rest) {
		buddy.append('[').append(root).append(']').append(chord).append(inversion).append(rest);
	}

	private static void appendPattern(StringBuilder buddy, int root, String chord, String inversion, String pattern) {
		Chord notes = new Chord(new Note(root), Chord.getIntervals(chord));
		if (!inversion.isEmpty()) {
			notes.setInversion(inversion.length());
		}
		Note[] all = notes.getNotes();
		int[] values = new int[all.length];
		for (int i = 0; i < all.length; i++) { // in ascending order
			int j = i;
			for (; j > 0 && values[j - 1] > all[i].getValue(); j--) {
				values[j] = values[j - 1];
			}
			values[j] = all[i].getValue();
		}
		int pos = 0;
		while (pos < pattern.length()) {
			char c = pattern.charAt(pos++);
			if (c != '$') {
				buddy.append(c);
				continue;
			}
			char which = pos < pattern.length() ? pattern.charAt(pos++) : ' ';
			if (which == '!') {
				appendWholeChord(buddy, root, chord, inversion, "");
			} else if (which >= '0' && which <= '9') {
				int i = which - '0';
				// After the highest note it goes on an octave higher
				buddy.append('[').append(values[i % values.length] + 12 * (i / values.length)).append(']');
			} else {
				throw new ParserException("Expected $0 to $9 or $! in the pattern", pattern);
			}
		}
	}

	/** What JFugue calls the chord that is written after a capital or small numeral, or null. */
	private static String getChordName(String written, boolean minor) {
		String name = written;
		if (written.isEmpty()) {
			name = minor ? "MIN" : "MAJ";
		} else if (written.equals("O") || written.equals("O7")) {
			name = "DIM" + written.substring(1);
		} else if (written.equals("+") || written.equals("+7")) {
			name = "AUG" + written.substring(1);
		} else if (written.charAt(0) >= '0' && written.charAt(0) <= '9') {
			name = (minor ? "MIN" : written.equals("6") ? "MAJ" : "DOM") + written;
		} else if (minor && (written.startsWith("MAJ") || written.startsWith("ADD"))) {
			name = "MIN" + written;
		}
		return Chord.getIntervals(name) == null ? null : name;
	}

	/** Letters such as h, q. and is, or a slash with a number. */
	private static boolean isDuration(String s) {
		boolean number = s.startsWith("/");
		for (int i = number ? 1 : 0; i < s.length(); i++) {
			if ((number ? "0123456789." : "WHQISTXwhqistx.").indexOf(s.charAt(i)) < 0) {
				return false;
			}
		}
		return !number && !s.startsWith(".") || number && s.length() > 1;
	}
}
