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

import org.staccato.functions.FunctionManager;

public class FunctionPreprocessor implements Preprocessor 
{
	private static FunctionPreprocessor instance;
	
	private FunctionPreprocessor() { } 
	
	public static FunctionPreprocessor getInstance() {
		if (instance == null) {
			instance = new FunctionPreprocessor();
		}
		return instance;
	}

	@Override
	public String preprocess(String s, StaccatoParserContext context) {
		StringBuilder buddy = new StringBuilder();
		int posPrev = 0;

		int i = 0;
		while (i < s.length()) {
			int colon = s.indexOf(':', i);
			if (colon < 0) {
				break;
			}
			int nameEnd = colon + 1;
			while (nameEnd < s.length() && !StaccatoUtil.isWhitespace(s.charAt(nameEnd)) && s.charAt(nameEnd) != '(') {
				nameEnd++;
			}
			if (nameEnd == colon + 1 || nameEnd >= s.length() || s.charAt(nameEnd) != '(') {
				i = colon + 1;
				continue;
			}
			int closeParen = s.indexOf(')', nameEnd + 1);
			if (closeParen < 0) {
				break;
			}
			String functionName = s.substring(colon + 1, nameEnd);
			PreprocessorFunction function = FunctionManager.getInstance().getPreprocessorFunction(functionName);
			if (function == null) {
				return s; // We don't recognize the function. No problem, it could be a subparser function
			}
			String parameters = s.substring(nameEnd + 1, closeParen);

			buddy.append(s.substring(posPrev, colon));
			buddy.append(function.apply(parameters, context));
			posPrev = closeParen + 1;
			i = posPrev;
		}

		buddy.append(s.substring(posPrev, s.length()));
		return buddy.toString();
	}
}
