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

public class ControllerFunction implements SubparserFunction
{
	private static ControllerFunction instance;
	
	public static ControllerFunction getInstance() {
		if (instance == null) {
			instance = new ControllerFunction();
		}
		return instance;
	}
	
	private ControllerFunction() { }
	
	@Override
	public String[] getNames() {
		return NAMES;
	}

	public static void populateContext(StaccatoParserContext context) {
		context.getDictionary().putAll(org.jfugue.midi.MidiDictionary.CONTROLLER_STRING_TO_INT);
	}

	public static void applyController(String controllerToken, String valueToken, StaccatoParserContext context, String errantToken) {
		String controllerId = controllerToken.trim();
		if (controllerId.length() >= 2 && controllerId.charAt(0) == '[' && controllerId.charAt(controllerId.length() - 1) == ']') {
			controllerId = controllerId.substring(1, controllerId.length() - 1).trim();
		}
		int value = StaccatoUtil.resolveInt(context, valueToken, errantToken);
		if ("BANK_SELECT".equalsIgnoreCase(controllerId)) {
			if (value < 0 || value > 16383) {
				throw new org.jfugue.parser.ParserException("Controller value out of range: " + value, errantToken);
			}
			context.getParser().fireControllerEventParsed((byte) 0, MidiTools.getMSB(value));
			context.getParser().fireControllerEventParsed((byte) 32, MidiTools.getLSB(value));
			return;
		}
		int controllerNumber = StaccatoUtil.resolveInt(context, controllerId, errantToken);
		if (controllerNumber > Byte.MAX_VALUE) {
			if (controllerNumber > 16383 || value < 0 || value > 16383) {
				throw new org.jfugue.parser.ParserException("Controller number or 14-bit value out of range", errantToken);
			}
			context.getParser().fireControllerEventParsed(MidiTools.getMSB(controllerNumber), MidiTools.getMSB(value));
			context.getParser().fireControllerEventParsed(MidiTools.getLSB(controllerNumber), MidiTools.getLSB(value));
		} else {
			if (controllerNumber < 0 || value < 0 || value > Byte.MAX_VALUE) {
				throw new org.jfugue.parser.ParserException("Controller number or value out of range", errantToken);
			}
			context.getParser().fireControllerEventParsed((byte) controllerNumber, (byte) value);
		}
	}

	@Override
	public void apply(String parameters, StaccatoParserContext context) {
		String[] params = StaccatoUtil.split(parameters, ',');
		if (params.length != 2) {
			throw new org.jfugue.parser.ParserException("Invalid controller parameters", parameters);
		}
		applyController(params[0], params[1], context, parameters);
	}
	
	public static String[] NAMES = { "CE", "CON", "CONTROLLER", "CONTROLLEREVENT" };
}
