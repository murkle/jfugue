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

import org.jfugue.midi.MidiDefaults;
import org.jfugue.provider.KeyProviderFactory;
import org.jfugue.theory.Chord;
import org.jfugue.theory.Note;
import org.staccato.functions.ChannelPressureFunction;
import org.staccato.functions.ControllerFunction;
import org.staccato.functions.PitchWheelFunction;
import org.staccato.functions.PolyPressureFunction;
import org.staccato.functions.SysexFunction;

public class StaccatoUtil 
{
   /**
	 * Returns the index of the first instance of the charToFind
	 * @param s
	 * @param charToFind
	 * @param startIndex
	 * @return
	 */
	public static int findNextOrEnd(String s, char charToFind, int startIndex) {
		return findNextOrEnd(s, new char[] { charToFind }, startIndex);
	}

   /**
	 * Returns the index of the first instance of any of the charsToFind
	 * @param s
	 * @param charsToFind
	 * @param startIndex
	 * @return
	 */
	public static int findNextOrEnd(String s, char[] charsToFind, int startIndex) {
		int position = Integer.MAX_VALUE;
		for (char ch : charsToFind) {
			int x = s.indexOf(ch, startIndex);
			if ((x != -1) && (x < position)) {
				position = x;
			}
		}
		
		// Wah wahhhh... didn't find what we were looking for
		if (position == Integer.MAX_VALUE) {
			position = s.length();
		}
		
		return position;
	}
	
	/*
	 * Element Generators
	 */

    public static String createTrackElement(byte track) {
        return Character.toString(IVLSubparser.VOICE) + track;
    }

    public static String createLayerElement(byte layer) {
        return Character.toString(IVLSubparser.LAYER) + layer;
    }

    public static String createInstrumentElement(byte instrument) {
        return Character.toString(IVLSubparser.INSTRUMENT) + instrument;
    }

    public static String createTempoElement(int tempoBPM) {
        return Character.toString(TempoSubparser.TEMPO) +tempoBPM;
    }

    public static String createKeySignatureElement(byte notePositionInOctave, byte scale) {
    	return SignatureSubparser.KEY_SIGNATURE + KeyProviderFactory.getKeyProvider().createKeyString(notePositionInOctave, scale);
    }

    public static String createTimeSignatureElement(byte numerator, byte powerOfTwo) {
        return SignatureSubparser.TIME_SIGNATURE + numerator + SignatureSubparser.SEPARATOR + (int)Math.pow(2, powerOfTwo); 
    }

    public static String createBarLineElement(long time) {
        return Character.toString(BarLineSubparser.BARLINE);
    }

    public static String createTrackBeatTimeBookmarkElement(String timeBookmarkId) {
        return Character.toString(LyricMarkerSubparser.MARKER) + timeBookmarkId;
    }

    public static String createTrackBeatTimeBookmarkRequestElement(String timeBookmarkId) {
        return Character.toString(BeatTimeSubparser.BEATTIME) + Character.toString(BeatTimeSubparser.BEATTIME_USE_MARKER) + timeBookmarkId;
    }

    public static String createTrackBeatTimeRequestElement(double time) {
        return Character.toString(BeatTimeSubparser.BEATTIME) + time;
    }

    public static String createPitchWheelElement(byte lsb, byte msb) {
        return FunctionSubparser.generateFunctionCall(PitchWheelFunction.getInstance().getNames()[0], lsb, msb);
    }

    public static String createChannelPressureElement(byte pressure) {
        return FunctionSubparser.generateFunctionCall(ChannelPressureFunction.getInstance().getNames()[0], pressure);
    }

    public static String createPolyphonicPressureElement(byte key, byte pressure) {
        return FunctionSubparser.generateFunctionCall(PolyPressureFunction.getInstance().getNames()[0], key, pressure);
    }

    public static String createSystemExclusiveElement(byte... bytes) {
        return FunctionSubparser.generateFunctionCall(SysexFunction.getInstance().getNames()[0], bytes);
    }

    public static String createControllerEventElement(byte controller, byte value) {
        return FunctionSubparser.generateFunctionCall(ControllerFunction.getInstance().getNames()[0], controller, value);
    }

    public static String createLyricElement(String lyric) {
    	return FunctionSubparser.generateParenParamIfNecessary(Character.toString(LyricMarkerSubparser.LYRIC), lyric);
    }

    public static String createMarkerElement(String marker) {
    	return FunctionSubparser.generateParenParamIfNecessary(Character.toString(LyricMarkerSubparser.MARKER), marker);
    }

    public static String createFunctionElement(String id, Object message) {
    	return FunctionSubparser.generateFunctionCall(id, message);
    }

    public static String createNoteElement(Note note) {
        return note.getPattern().toString();
    }
    
    public static String createNoteElement(Note note, byte track) {
        return (track == MidiDefaults.PERCUSSION_TRACK) ? note.getPercussionPattern().toString() : createNoteElement(note);
    }
    
    public static String createChordElement(Chord chord) {
    	return chord.getPattern().toString();
    }

    public static boolean isWhitespace(char ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' || ch == '\f';
    }

    public static boolean isDigits(String s) {
        if (s == null || s.length() == 0) {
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

    /** Matches pattern ([0-9]+(\.[0-9]+)*) without java.util.regex. */
    public static boolean isDecimalNumber(String s) {
        if (s == null || s.length() == 0) {
            return false;
        }
        boolean expectDigit = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                expectDigit = false;
            } else if (c == '.' && !expectDigit) {
                expectDigit = true;
            } else {
                return false;
            }
        }
        return !expectDigit;
    }

    /** Matches String.split(String.valueOf(sep)) (limit = 0) without java.util.regex. */
    public static String[] split(String s, char sep) {
        java.util.List<String> parts = new java.util.ArrayList<String>();
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == sep) {
                parts.add(s.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(s.substring(start));
        int end = parts.size();
        while (end > 0 && parts.get(end - 1).length() == 0) {
            end--;
        }
        if (end == 0 && s.length() == 0) {
            return new String[] { "" };
        }
        String[] result = new String[end];
        for (int i = 0; i < end; i++) {
            result[i] = parts.get(i);
        }
        return result;
    }

    /** Matches String.split(" +") (limit = 0) without java.util.regex. */
    public static String[] splitMultipleSpaces(String s) {
        java.util.List<String> parts = new java.util.ArrayList<String>();
        int start = 0;
        int i = 0;
        while (i < s.length()) {
            if (s.charAt(i) == ' ') {
                parts.add(s.substring(start, i));
                while (i < s.length() && s.charAt(i) == ' ') {
                    i++;
                }
                start = i;
            } else {
                i++;
            }
        }
        if (start <= s.length()) {
            parts.add(s.substring(start));
        }
        int end = parts.size();
        while (end > 0 && parts.get(end - 1).length() == 0) {
            end--;
        }
        if (end == 0 && s.length() == 0) {
            return new String[] { "" };
        }
        String[] result = new String[end];
        for (int k = 0; k < end; k++) {
            result[k] = parts.get(k);
        }
        return result;
    }

    /** Matches String.split("[- ]") (limit = 0) without java.util.regex. */
    public static String[] splitSpaceOrDash(String s) {
        java.util.List<String> parts = new java.util.ArrayList<String>();
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ' || c == '-') {
                parts.add(s.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(s.substring(start));
        int end = parts.size();
        while (end > 0 && parts.get(end - 1).length() == 0) {
            end--;
        }
        if (end == 0 && s.length() == 0) {
            return new String[] { "" };
        }
        String[] result = new String[end];
        for (int i = 0; i < end; i++) {
            result[i] = parts.get(i);
        }
        return result;
    }

    public static String[] sortStringsByLengthDesc(Iterable<String> keys) {
        java.util.List<String> list = new java.util.ArrayList<String>();
        for (String key : keys) {
            list.add(key);
        }
        for (int i = 1; i < list.size(); i++) {
            String cur = list.get(i);
            int j = i - 1;
            while (j >= 0 && compareLengthDesc(list.get(j), cur) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, cur);
        }
        return list.toArray(new String[list.size()]);
    }

    private static int compareLengthDesc(String a, String b) {
        if (a.length() != b.length()) {
            return a.length() > b.length() ? -1 : 1;
        }
        return a.compareTo(b);
    }

    public static byte[] toUtf8Bytes(String s) {
        if (s == null) {
            return new byte[0];
        }
        int len = s.length();
        byte[] tmp = new byte[len * 3];
        int pos = 0;
        for (int i = 0; i < len; i++) {
            int ch = s.charAt(i);
            if (ch < 0x80) {
                tmp[pos++] = (byte) ch;
            } else if (ch < 0x800) {
                tmp[pos++] = (byte) (0xC0 | (ch >> 6));
                tmp[pos++] = (byte) (0x80 | (ch & 0x3F));
            } else {
                tmp[pos++] = (byte) (0xE0 | (ch >> 12));
                tmp[pos++] = (byte) (0x80 | ((ch >> 6) & 0x3F));
                tmp[pos++] = (byte) (0x80 | (ch & 0x3F));
            }
        }
        byte[] out = new byte[pos];
        for (int i = 0; i < pos; i++) {
            out[i] = tmp[i];
        }
        return out;
    }

    public static boolean isSignedDigits(String s) {
        if (s == null || s.length() == 0) {
            return false;
        }
        int start = 0;
        char first = s.charAt(0);
        if (first == '-' || first == '+') {
            start = 1;
        }
        if (start >= s.length()) {
            return false;
        }
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static boolean isSignedDecimal(String s) {
        if (s == null || s.length() == 0) {
            return false;
        }
        int start = 0;
        char first = s.charAt(0);
        if (first == '-' || first == '+') {
            start = 1;
        }
        if (start >= s.length()) {
            return false;
        }
        boolean seenDot = false;
        boolean seenDigit = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                seenDigit = true;
            } else if (c == '.' && !seenDot) {
                seenDot = true;
            } else {
                return false;
            }
        }
        return seenDigit;
    }

    public static Object resolveDictionaryObject(StaccatoParserContext context, String key) {
        if (context == null || key == null) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.length() >= 2 && trimmed.charAt(0) == '[' && trimmed.charAt(trimmed.length() - 1) == ']') {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        java.util.Map<String, Object> dict = context.getDictionary();
        Object val = dict.get(trimmed);
        if (val == null) {
            val = dict.get(trimmed.toUpperCase());
        }
        if (val == null) {
            for (java.util.Map.Entry<String, Object> entry : dict.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(trimmed)) {
                    val = entry.getValue();
                    break;
                }
            }
        }
        return val;
    }

    public static int resolveInt(StaccatoParserContext context, String token, String errantToken) {
        return resolveInt(context, token, errantToken, 0);
    }

    private static int resolveInt(StaccatoParserContext context, String token, String errantToken, int depth) {
        if (token == null) {
            throw new org.jfugue.parser.ParserException("Missing integer value", errantToken);
        }
        String s = token.trim();
        if (s.length() >= 2 && s.charAt(0) == '[' && s.charAt(s.length() - 1) == ']') {
            s = s.substring(1, s.length() - 1).trim();
        }
        if (isSignedDigits(s)) {
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                throw new org.jfugue.parser.ParserException("Integer value out of range: " + s, errantToken);
            }
        }
        if (depth >= 4) {
            throw new org.jfugue.parser.ParserException("Circular dictionary reference: " + s, errantToken);
        }
        Object dictVal = resolveDictionaryObject(context, s);
        if (dictVal instanceof Number) {
            return ((Number) dictVal).intValue();
        }
        if (dictVal instanceof String) {
            return resolveInt(context, (String) dictVal, errantToken, depth + 1);
        }
        throw new org.jfugue.parser.ParserException("Unknown symbol or invalid integer: " + s, errantToken);
    }

    public static double resolveDouble(StaccatoParserContext context, String token, String errantToken) {
        return resolveDouble(context, token, errantToken, 0);
    }

    private static double resolveDouble(StaccatoParserContext context, String token, String errantToken, int depth) {
        if (token == null) {
            throw new org.jfugue.parser.ParserException("Missing numeric value", errantToken);
        }
        String s = token.trim();
        if (s.length() >= 2 && s.charAt(0) == '[' && s.charAt(s.length() - 1) == ']') {
            s = s.substring(1, s.length() - 1).trim();
        }
        if (isSignedDecimal(s)) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                throw new org.jfugue.parser.ParserException("Numeric value out of range: " + s, errantToken);
            }
        }
        if (depth >= 4) {
            throw new org.jfugue.parser.ParserException("Circular dictionary reference: " + s, errantToken);
        }
        Object dictVal = resolveDictionaryObject(context, s);
        if (dictVal instanceof Number) {
            return ((Number) dictVal).doubleValue();
        }
        if (dictVal instanceof String) {
            return resolveDouble(context, (String) dictVal, errantToken, depth + 1);
        }
        throw new org.jfugue.parser.ParserException("Unknown symbol or invalid decimal: " + s, errantToken);
    }
}
