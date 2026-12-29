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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * Compares the MIDI output of the portable JFugue core with golden.txt.
 *
 * <p>
 * The output of the original javax.sound.midi based JFugue 4.0.3 is kept in golden-jfugue403.txt; intentional changes (upstream
 * bug fixes) are listed in golden/DEVIATIONS.md and checked by
 * DeviationsTest. To regenerate golden.txt after an intentional change run
 * the tests with {@code -Djfugue.golden.update=/path/to/golden.txt} and
 * review the diff.
 * </p>
 */
public class GoldenOutputTest {

	private static final String HEADER = "# Expected MIDI output of the portable JFugue core."
			+ " Regenerate after intentional changes, see GoldenOutputTest.";

	@Test
	public void outputMatchesGolden() throws IOException {
		List<String> corpus = readLines("golden/corpus.txt");
		Map<String, String> golden = parseGolden(readLines("golden/golden.txt"));
		StringBuilder actualFile = new StringBuilder(HEADER).append("\n");
		List<String> failures = new ArrayList<>();
		for (String line : corpus) {
			if (line.trim().isEmpty() || line.startsWith("#")) {
				continue;
			}
			String actual = GoldenFormat.render(line);
			actualFile.append("### ").append(line).append("\n").append(actual).append("END\n");
			String expected = golden.get(line);
			if (!actual.equals(expected)) {
				failures.add("### " + line + "\n--- expected\n" + expected + "--- actual\n" + actual);
			}
		}
		String update = System.getProperty("jfugue.golden.update");
		if (update != null) {
			try (Writer w = new OutputStreamWriter(
					Files.newOutputStream(Paths.get(update)), StandardCharsets.UTF_8)) {
				w.write(actualFile.toString());
			}
			return;
		}
		assertEquals(failures.size() + " mismatches", "", String.join("\n", failures));
	}

	private static Map<String, String> parseGolden(List<String> lines) {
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
				body.append(line).append("\n");
			}
		}
		return result;
	}

	static List<String> readLines(String resource) throws IOException {
		List<String> lines = new ArrayList<>();
		try (InputStream in = GoldenOutputTest.class.getResourceAsStream(resource);
				BufferedReader reader =
						new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				lines.add(line);
			}
		}
		return lines;
	}
}
