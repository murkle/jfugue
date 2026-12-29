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

package org.staccato.functions;

import org.jfugue.midi.MidiTools;
import org.staccato.StaccatoParserContext;
import org.staccato.StaccatoUtil;
import org.staccato.SubparserFunction;

public class PitchWheelFunction implements SubparserFunction
{
	private static PitchWheelFunction instance;
	
	public static PitchWheelFunction getInstance() {
		if (instance == null) {
			instance = new PitchWheelFunction();
		}
		return instance;
	}
	
	private PitchWheelFunction() { }
	
	@Override
	public String[] getNames() {
		return NAMES;
	}

	public static void applyPitchWheel(String parameters, StaccatoParserContext context, String errantToken) {
		String[] params = StaccatoUtil.split(parameters, ',');
		if (params.length == 2) {
			int lsb = StaccatoUtil.resolveInt(context, params[0], errantToken);
			int msb = StaccatoUtil.resolveInt(context, params[1], errantToken);
			if (lsb < 0 || lsb > Byte.MAX_VALUE || msb < 0 || msb > Byte.MAX_VALUE) {
				throw new org.jfugue.parser.ParserException("Pitch wheel byte out of range: " + lsb + "," + msb, errantToken);
			}
			context.getParser().firePitchWheelParsed((byte) lsb, (byte) msb);
		} else if (params.length == 1) {
			int pitch = StaccatoUtil.resolveInt(context, params[0], errantToken);
			if (pitch < 0 || pitch > 16383) {
				throw new org.jfugue.parser.ParserException("Pitch wheel value out of range: " + pitch, errantToken);
			}
			context.getParser().firePitchWheelParsed(MidiTools.getLSB(pitch), MidiTools.getMSB(pitch));
		} else {
			throw new org.jfugue.parser.ParserException("Invalid pitch wheel parameters", errantToken);
		}
	}

	@Override
	public void apply(String parameters, StaccatoParserContext context) {
		applyPitchWheel(parameters, context, parameters);
	}
	
	public static String[] NAMES = { "PW", "PITCHWHEEL", "PB", "PITCHBEND" };
}
