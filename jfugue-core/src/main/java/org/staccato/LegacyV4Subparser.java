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

import org.jfugue.parser.ParserException;
import org.jfugue.pattern.Token.TokenType;
import org.staccato.functions.ControllerFunction;

/**
 * Supports legacy JFugue v4 Staccato tokens:
 * <ul>
 *   <li><code>$KEY=VAL</code> dictionary assignments</li>
 *   <li><code>X&lt;ctrl&gt;=&lt;val&gt;</code> MIDI controller changes</li>
 *   <li><code>+&lt;pressure&gt;</code> channel pressure (aftertouch)</li>
 *   <li><code>*&lt;key&gt;,&lt;pressure&gt;</code> polyphonic key pressure</li>
 * </ul>
 */
public class LegacyV4Subparser implements Subparser {
	private static LegacyV4Subparser instance;

	public static LegacyV4Subparser getInstance() {
		if (instance == null) {
			instance = new LegacyV4Subparser();
		}
		return instance;
	}

	@Override
	public boolean matches(String music) {
		if (music == null || music.length() == 0) {
			return false;
		}
		char ch = music.charAt(0);
		return ch == '$' || ch == 'X' || ch == 'x' || ch == '+' || ch == '*';
	}

	@Override
	public TokenType getTokenType(String tokenString) {
		return TokenType.UNKNOWN_TOKEN;
	}

	@Override
	public int parse(String music, StaccatoParserContext context) {
		if (!matches(music)) {
			return 0;
		}
		int posNextSpace = StaccatoUtil.findNextOrEnd(music, ' ', 0);
		String token = music.substring(0, posNextSpace);
		char ch = token.charAt(0);
		if (ch == '$') {
			parseDictionaryAssignment(token, context);
		} else if (ch == 'X' || ch == 'x') {
			parseControllerToken(token, context);
		} else if (ch == '+') {
			parseChannelPressure(token, context);
		} else if (ch == '*') {
			parsePolyphonicPressure(token, context);
		}
		return posNextSpace + 1;
	}

	private void parseDictionaryAssignment(String token, StaccatoParserContext context) {
		int eq = token.indexOf('=');
		if (eq <= 1 || eq >= token.length() - 1) {
			throw new ParserException("Invalid dictionary assignment", token);
		}
		String key = token.substring(1, eq).trim().toUpperCase();
		String rawVal = token.substring(eq + 1).trim();
		if (key.length() == 0 || rawVal.length() == 0) {
			throw new ParserException("Invalid dictionary assignment", token);
		}
		String unbracketed = rawVal;
		if (unbracketed.length() >= 2
				&& unbracketed.charAt(0) == '['
				&& unbracketed.charAt(unbracketed.length() - 1) == ']') {
			unbracketed = unbracketed.substring(1, unbracketed.length() - 1).trim();
		}
		Object storedValue;
		if (StaccatoUtil.isSignedDigits(unbracketed)) {
			try {
				storedValue = Integer.valueOf(Integer.parseInt(unbracketed));
			} catch (NumberFormatException e) {
				throw new ParserException("Dictionary integer out of range: " + unbracketed, token);
			}
		} else if (StaccatoUtil.isSignedDecimal(unbracketed)) {
			try {
				storedValue = Double.valueOf(Double.parseDouble(unbracketed));
			} catch (NumberFormatException e) {
				throw new ParserException("Dictionary decimal out of range: " + unbracketed, token);
			}
		} else {
			Object existing = StaccatoUtil.resolveDictionaryObject(context, unbracketed);
			storedValue = existing != null ? existing : unbracketed;
		}
		context.getDictionary().put(key, storedValue);
	}

	private void parseControllerToken(String token, StaccatoParserContext context) {
		int eq = token.indexOf('=');
		if (eq <= 1 || eq >= token.length() - 1) {
			throw new ParserException("Invalid controller token", token);
		}
		String ctrlToken = token.substring(1, eq);
		String valToken = token.substring(eq + 1);
		ControllerFunction.applyController(ctrlToken, valToken, context, token);
	}

	private void parseChannelPressure(String token, StaccatoParserContext context) {
		if (token.length() <= 1) {
			throw new ParserException("Invalid channel pressure token", token);
		}
		String arg = token.substring(1);
		int pressure = StaccatoUtil.resolveInt(context, arg, token);
		if (pressure < 0 || pressure > Byte.MAX_VALUE) {
			throw new ParserException("Channel pressure out of range: " + pressure, token);
		}
		context.getParser().fireChannelPressureParsed((byte) pressure);
	}

	private void parsePolyphonicPressure(String token, StaccatoParserContext context) {
		int comma = token.indexOf(',');
		if (comma <= 1 || comma >= token.length() - 1) {
			throw new ParserException("Invalid polyphonic pressure token", token);
		}
		String keyToken = token.substring(1, comma);
		String pressureToken = token.substring(comma + 1);
		int key = StaccatoUtil.resolveInt(context, keyToken, token);
		int pressure = StaccatoUtil.resolveInt(context, pressureToken, token);
		if (key < 0 || key > Byte.MAX_VALUE || pressure < 0 || pressure > Byte.MAX_VALUE) {
			throw new ParserException("Polyphonic pressure out of range: " + key + "," + pressure, token);
		}
		context.getParser().firePolyphonicPressureParsed((byte) key, (byte) pressure);
	}
}
