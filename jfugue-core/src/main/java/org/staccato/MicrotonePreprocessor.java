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

/**
 *  The MicrotonePreprocess lets a user express a microtone
 *  using 'm' followed by the frequency - e.g., m440. The MicrotonePreprocessor takes this String,
 *  parses the frequency value, figures out what Pitch Wheel and Note events need to be called to
 *  generate this frequency in MIDI, and returns the full set of Staccato Pitch Wheel and Note 
 *  events.
 */
public class MicrotonePreprocessor implements Preprocessor
{
	private static MicrotonePreprocessor instance;
	
	public static MicrotonePreprocessor getInstance() {
		if (instance == null) {
			instance = new MicrotonePreprocessor();
		}
		return instance;
	}

	@Override
	public String preprocess(String s, StaccatoParserContext context) {
		StringBuilder buddy = new StringBuilder();
		int posPrev = 0;
	
		int i = 0;
		while (i < s.length()) {
			while (i < s.length() && StaccatoUtil.isWhitespace(s.charAt(i))) {
				i++;
			}
			if (i >= s.length()) {
				break;
			}
			int tokenStart = i;
			int matchStart = (i > 0 && StaccatoUtil.isWhitespace(s.charAt(i - 1))) ? i - 1 : i;
			while (i < s.length() && !StaccatoUtil.isWhitespace(s.charAt(i))) {
				i++;
			}
			int tokenEnd = i;
			String token = s.substring(tokenStart, tokenEnd);
			if (token.length() > 1 && (token.charAt(0) == 'm' || token.charAt(0) == 'M')) {
				buddy.append(s, posPrev, matchStart);
				double frequency = extractFrequency(token);
				String qualifier = extractQualifier(token);
				if (qualifier == null) {
					qualifier = "/" + DefaultNoteSettingsManager.getInstance().getDefaultDuration();
				}
				buddy.append(" ");
				buddy.append(convertFrequencyToStaccato(frequency, qualifier));
				posPrev = tokenEnd;
			}
		}
		buddy.append(s.substring(posPrev, s.length()));
		return buddy.toString().trim();
	}

	private static double extractFrequency(String token) {
		int start = -1;
		int end = -1;
		for (int i = 0; i < token.length(); i++) {
			char c = token.charAt(i);
			if ((c >= '0' && c <= '9') || c == '.') {
				if (start == -1) {
					start = i;
				}
				end = i + 1;
			} else if (start != -1) {
				break;
			}
		}
		if (start == -1) {
			throw new IllegalStateException("No microtone frequency found in: " + token);
		}
		return Double.parseDouble(token.substring(start, end));
	}

	private static String extractQualifier(String token) {
		int start = -1;
		for (int i = 0; i < token.length(); i++) {
			if (isDurationChar(token.charAt(i))) {
				start = i;
				break;
			}
		}
		if (start == -1) {
			return null;
		}
		int end = start + 1;
		while (end < token.length() && isDurationChar(token.charAt(end))) {
			end++;
		}
		while (end < token.length() && ((token.charAt(end) >= '0' && token.charAt(end) <= '9') || token.charAt(end) == '.')) {
			end++;
		}
		while (end < token.length() && !StaccatoUtil.isWhitespace(token.charAt(end))) {
			end++;
		}
		return token.substring(start, end);
	}

	private static boolean isDurationChar(char c) {
		switch (c) {
			case 'W': case 'H': case 'Q': case 'I': case 'S':
			case 'T': case 'X': case 'O': case 'A': case 'D':
			case 'w': case 'h': case 'q': case 'i': case 's':
			case 't': case 'x': case 'o': case 'a': case 'd':
			case '/':
				return true;
			default:
				return false;
		}
	}
	
    /**
     * Converts the given frequency to a music string that involves
     * the Pitch Wheel and notes to create the frequency
     * @param freq the frequency
     * @return a MusicString that represents the frequency
     */
    public static String convertFrequencyToStaccato(double frequency, String qualifier)
    {
        double totalCents = 1200.0 * Math.log(frequency / 16.3515978312876) / Math.log(2);
        int octave = (int)(totalCents / 1200.0);
        double semitoneCents = totalCents - (octave * 1200.0);
        int semitone = (int)(semitoneCents / 100.0);
        double microtonalAdjustment = semitoneCents - (semitone * 100.0);
        int pitches = (int)(8192 + (microtonalAdjustment * 8192.0 / 100.0));
        
        // If we're close enough to the next note, just use the next note. 
        if (pitches >= 16380) {
        	pitches = 0;
        	semitone += 1;
        	if (semitone == 12) {
        		octave += 1;
        		semitone = 0;
        	}
        }

        int note = (octave*12)+semitone; // This gives a MIDI value, 0 - 128
        if (note > 127) note = 127;

        StringBuilder buddy = new StringBuilder();
        if (pitches > 0) {
	        buddy.append(":PitchWheel(");
	        buddy.append((int)pitches);
	        buddy.append(") ");
        }
        buddy.append((int)note);
        buddy.append(qualifier);
        if (pitches > 0) {
            buddy.append(" :PitchWheel(8192)"); // Reset the pitch wheel.  8192 = original pitch wheel position
        }
        return buddy.toString();
    }
}
