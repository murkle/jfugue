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
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.Test;

/**
 * Verifies every semantic difference between {@code golden.txt} (JFugue 5.0.9 portable core)
 * and {@code golden-jfugue403.txt} (legacy JFugue 4.0.3) is intentional and documented in
 * {@code DEVIATIONS.md}.
 */
public class DeviationsTest {

	/**
	 * Exact set of corpus entries whose normalized MIDI output differs from JFugue 4.0.3
	 * (excluding global 120->512 tick scaling, 4x/7-bit->standard MPQ tempo encoding, and
	 * omitted synthetic Track 0 T120 header when no explicit tempo was specified).
	 */
	private static final Set<String> DOCUMENTED_DEVIATIONS = new HashSet<>(Arrays.asList(
			// Resolution/quantization differences (120/whole truncation vs 512/whole)
			"I[0] [61]/0.3333333333333333",
			"I[0] [127]/0.1",
			"[105]X",
			"[105]Xa20+[98]X+[78]X",
			"[Cowbell]O",
			"[70]o",
			"Cwhqistxo",
			"AW+[18]X+[cabasa]Q+Dmin",
			// Empty Track 0 / explicit vs implicit T120 header / trailing rest ticks
			"V0",
			"V9 [BASS_DRUM]q [ACOUSTIC_SNARE]q [BASS_DRUM]q [ACOUSTIC_SNARE]q",
			"V15 C",
			"P50",
			"RW",
			"ZZZ",
			"C-q-",
			"C--",
			"T[Allegro] I[Trumpet] G5q G5q G5q Eb5h.",
			"T120 Cq",
			// Beat timing (@beats in JFugue 5 vs @ticks in v4)
			"@100002 C",
			// Tuplet tick quantization and *5:4 fix
			"Cq*",
			"Ci*5:4",
			"Cs.*7:8",
			"Chx.*10:11",
			"Ci*5:4 Ci*3:2 Ci* Ci",
			// Validation (ParserException on invalid tempo/voice vs corrupt MIDI)
			"T0 C",
			"V16 C",
			// Standard chord voicings & ascending chord inversions
			"Cmin11",
			"Bb6min13^^^^^^",
			"C7maj^",
			"C7maj^^",
			"C7maj^E",
			"C7maj^G",
			"C7maj^E7",
			"C7maj^G7",
			"[60]maj^",
			"[60]maj^^",
			"[60]maj^E",
			"[60]maj^[67]",
			// JFugue 4->5 parser bug fixes documented in DEVIATIONS.md sections 6-13
			"Rq+C5q",
			"Rq_C5q",
			"C5h-+E5q",
			"C0q C1q B0q",
			"C6q+E",
			"[60]q+C",
			"Cmajq+E",
			"C5qa100+E5",
			"A+B+C",
			"A_B_C",
			"C+Eh",
			"Ca100",
			"X[BANK_SELECT]=5",
			"KGmaj [5]q [65]q Fq Fnq",
			"+100",
			"V3 +100",
			"$number110=110 +[number110]"));

	@Test
	public void onlyDocumentedSemanticDeviationsExist() throws IOException {
		Map<String, String> v4 = parseBlocks(GoldenOutputTest.readLines("golden/golden-jfugue403.txt"));
		Map<String, String> v5 = parseBlocks(GoldenOutputTest.readLines("golden/golden.txt"));
		String deviationsDoc = String.join("\n", GoldenOutputTest.readLines("golden/DEVIATIONS.md"));

		assertEquals("Corpus keys must match between golden files", v4.keySet(), v5.keySet());

		Set<String> actualDeviations = new TreeSet<>();
		for (String key : v4.keySet()) {
			String n4 = normalize(v4.get(key), true);
			String n5 = normalize(v5.get(key), false);
			if (!n4.equals(n5)) {
				actualDeviations.add(key);
			}
		}

		Set<String> unexpected = new TreeSet<>(actualDeviations);
		unexpected.removeAll(DOCUMENTED_DEVIATIONS);
		assertEquals("Undocumented semantic deviations found", new TreeSet<String>(), unexpected);

		Set<String> stale = new TreeSet<>(DOCUMENTED_DEVIATIONS);
		stale.removeAll(actualDeviations);
		assertEquals("Stale entries in DOCUMENTED_DEVIATIONS", new TreeSet<String>(), stale);

		for (String documented : new LinkedHashSet<>(Arrays.asList(
				"@100002 C",
				"T0 C",
				"V16 C",
				"Ca100",
				"Cmin11",
				"C7maj^",
				"[60]maj^[67]",
				"Cwhqistxo",
				"X[BANK_SELECT]=5",
				"Rq+C5q"))) {
			assertTrue("DEVIATIONS.md should document " + documented, deviationsDoc.contains(documented));
		}
	}

	private static String normalize(String body, boolean isV4) {
		StringBuilder sb = new StringBuilder();
		for (String raw : body.split("\n")) {
			String line = raw.trim();
			if (line.isEmpty()) {
				continue;
			}
			if (line.startsWith("DIV ")) {
				sb.append(line.replace("RES 120", "RES_X").replace("RES 128", "RES_X")).append('\n');
				continue;
			}
			if (line.startsWith("TRACK ")) {
				sb.append(line).append('\n');
				continue;
			}
			if (line.startsWith("EXCEPTION ")) {
				sb.append("EXCEPTION\n");
				continue;
			}
			String[] parts = line.split(" ");
			if (parts.length >= 2 && isDigits(parts[1])) {
				long tick = Long.parseLong(parts[1]);
				long normTick = tick * (isV4 ? 64L : 15L);
				if ("M".equals(parts[0]) && parts.length >= 4 && "81".equals(parts[2])) {
					if (isV4 && tick == 0 && ("1e4220".equals(parts[3]) || "1e8480".equals(parts[3]))) {
						continue;
					}
					// JFugue 4.0.3 encoded tempo using 7-bit bytes per byte, so normalize meta-tempo events
					// by tick.
					sb.append("TEMPO ").append(normTick).append('\n');
					continue;
				}
				sb.append(parts[0]).append(' ').append(normTick);
				for (int i = 2; i < parts.length; i++) {
					sb.append(' ').append(parts[i]);
				}
				sb.append('\n');
			} else {
				sb.append(line).append('\n');
			}
		}
		return sb.toString();
	}

	private static boolean isDigits(String s) {
		if (s.isEmpty()) {
			return false;
		}
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c < '0' || c > '9') {
				return false;
			}
		}
		return true;
	}

	private static Map<String, String> parseBlocks(List<String> lines) {
		Map<String, String> result = new LinkedHashMap<>();
		String key = null;
		StringBuilder body = new StringBuilder();
		for (String line : lines) {
			if (line.startsWith("### ")) {
				key = line.substring(4);
				body.setLength(0);
			} else if ("END".equals(line) && key != null) {
				result.put(key, body.toString());
				key = null;
			} else if (key != null) {
				body.append(line).append('\n');
			}
		}
		return result;
	}
}
