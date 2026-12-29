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
import org.jfugue.midi.MidiDictionary;
import org.jfugue.parser.ParserException;
import org.jfugue.pattern.Token.TokenType;

/**
 * Parses Instrument, Voice, and Layer tokens. Each has values that are parsed as bytes. 
 * 
 * @author David Koelle (dkoelle@gmail.com)
 */
public class IVLSubparser implements Subparser 
{
	public static final char INSTRUMENT = 'I';
	public static final char LAYER = 'L';
	public static final char VOICE = 'V';
	
	private static IVLSubparser instance;
	
	public static IVLSubparser getInstance() {
		if (instance == null) {
			instance = new IVLSubparser();
		}
		return instance;
	}
	
	@Override
	public boolean matches(String music) {
		return ((music.charAt(0) == VOICE) || 
				(music.charAt(0) == INSTRUMENT) ||
				(music.charAt(0) == LAYER));
	}

    @Override
    public TokenType getTokenType(String tokenString) {
        if (tokenString.charAt(0) == VOICE) {
            return TokenType.VOICE;
        }
        if (tokenString.charAt(0) == INSTRUMENT) {
            return TokenType.INSTRUMENT;
        }
        if (tokenString.charAt(0) == LAYER) {
            return TokenType.LAYER;
        }
        
        return TokenType.UNKNOWN_TOKEN;
    }
    
	@Override
	public int parse(String music, StaccatoParserContext context) {
		if (matches(music)) {
			int posNextSpace = StaccatoUtil.findNextOrEnd(music, ' ', 0);
			byte value = -1;
			if (posNextSpace > 1) {
				value = getValue(music.substring(0, posNextSpace), context);
			}
			char type = music.charAt(0);
			if (type == INSTRUMENT) {
				if (value < 0 || value > 127) {
					throw new ParserException("Instrument value out of range (0..127)", music.substring(0, posNextSpace));
				}
				context.getParser().fireInstrumentParsed(value);
			} else if (type == LAYER) {
				if (value < 0 || value >= MidiDefaults.LAYERS) {
					throw new ParserException("Layer value out of range (0..15)", music.substring(0, posNextSpace));
				}
				context.getParser().fireLayerChanged(value);
			} else if (type == VOICE) {
				if (value < 0 || value >= MidiDefaults.TRACKS) {
					throw new ParserException("Voice value out of range (0..15)", music.substring(0, posNextSpace));
				}
				context.getParser().fireTrackChanged(value);
			}
			return posNextSpace + 1;
		}
		return 0;
	}
	
	/** Given a string like "V0" or "I[Piano]", this method will return the value of the token */
	public byte getValue(String ivl, StaccatoParserContext context) {
		String instrumentId = ivl.substring(1, ivl.length());
		if (instrumentId.length() >= 2 && instrumentId.charAt(0) == '[' && instrumentId.charAt(instrumentId.length() - 1) == ']') {
			instrumentId = instrumentId.substring(1, instrumentId.length() - 1);
		}
		int intVal;
		if (StaccatoUtil.isDigits(instrumentId)) {
			try {
				intVal = Integer.parseInt(instrumentId);
			} catch (NumberFormatException e) {
				throw new ParserException("IVL value out of range", ivl);
			}
		} else {
			Object lookup = (context == null) ? null : context.getDictionary().get(instrumentId);
			if (lookup == null) {
				lookup = MidiDictionary.INSTRUMENT_STRING_TO_BYTE.get(instrumentId);
			}
			if (lookup == null) {
				throw new ParserException("Unknown IVL dictionary key", ivl);
			}
			if (lookup instanceof Number) {
				intVal = ((Number) lookup).intValue();
			} else {
				try {
					intVal = Integer.parseInt(lookup.toString().trim());
				} catch (NumberFormatException e) {
					throw new ParserException("Invalid numeric IVL dictionary value", ivl);
				}
			}
		}
		if (intVal < 0 || intVal > 127) {
			throw new ParserException("IVL value out of range", ivl);
		}
		return (byte) intVal;
	}
	
    public static void populateContext(StaccatoParserContext context) {
        // Voices
        context.getDictionary().put("PERCUSSION", (byte)9);
        
        // Instruments
        context.getDictionary().putAll(MidiDictionary.INSTRUMENT_STRING_TO_BYTE);
    }
}
