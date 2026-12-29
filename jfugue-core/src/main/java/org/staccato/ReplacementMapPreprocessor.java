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

import java.util.Collections;
import java.util.Map;

public class ReplacementMapPreprocessor implements Preprocessor 
{
	private static ReplacementMapPreprocessor instance;
	
	private ReplacementMapPreprocessor() { } 
	
	public static ReplacementMapPreprocessor getInstance() {
		if (instance == null) {
			instance = new ReplacementMapPreprocessor();
		}
		return instance;
	}

	private Map<String, String> map = Collections.<String, String>emptyMap();
	private boolean requiresAngleBrackets = true;
	private boolean caseSensitive = true;
	private int iterations = 1;
	
	public ReplacementMapPreprocessor setRequireAngleBrackets(boolean require) {
		this.requiresAngleBrackets = require;
		return this;
	}
	
	public boolean requiresAngleBrackets() {
		return this.requiresAngleBrackets;
	}
	
	/**
	 * NOTE: This might seem a little backwards, but if your ReplacementMap is not case sensitive, then you need
	 * to use only upper-case letters as keys in your map!
	 * 
	 */
	public ReplacementMapPreprocessor setCaseSensitive(boolean caseSensitive) {
		this.caseSensitive = caseSensitive;
		return this;
	}
	
	public boolean isCaseSensitive() {
		return this.caseSensitive;
	}

	public ReplacementMapPreprocessor setReplacementMap(Map<String, String> map) {
		this.map = map == null ? Collections.<String, String>emptyMap() : map;
		return this;
	}
	
	public ReplacementMapPreprocessor setIterations(int iterations) {
		this.iterations = iterations;
		return this;
	}
	
	public int getIterations() {
		return this.iterations;
	}
	
	@Override
	public String preprocess(String s, StaccatoParserContext context) {
		String iteratingString = s;
		for (int i=0; i < iterations; i++) {
			StringBuilder buddy = new StringBuilder();
			int posPrev = 0;

			if (requiresAngleBrackets()) {
				int scan = 0;
				while (scan < iteratingString.length()) {
					int open = iteratingString.indexOf('<', scan);
					if (open < 0) {
						break;
					}
					int close = open + 1;
					while (close < iteratingString.length() && !StaccatoUtil.isWhitespace(iteratingString.charAt(close)) && iteratingString.charAt(close) != '>') {
						close++;
					}
					if (close == open + 1 || close >= iteratingString.length() || iteratingString.charAt(close) != '>') {
						scan = close;
						continue;
					}
					String foundKey = iteratingString.substring(open + 1, close);
					buddy.append(iteratingString.substring(posPrev, open));
					String lookupKey = isCaseSensitive() ? foundKey : foundKey.toUpperCase();
					String replacementValue = map.get(lookupKey);
					if (replacementValue != null) {
						buddy.append(replacementValue);
					} else {
						buddy.append(foundKey); // If the key doesn't have a value, just put the key back - it might be intended for another parser or purpose
					}
					posPrev = close + 1;
					scan = posPrev;
				}
			} else {
				int scan = 0;
				while (scan < iteratingString.length()) {
					while (scan < iteratingString.length() && StaccatoUtil.isWhitespace(iteratingString.charAt(scan))) {
						scan++;
					}
					if (scan >= iteratingString.length()) {
						break;
					}
					int start = scan;
					while (scan < iteratingString.length() && !StaccatoUtil.isWhitespace(iteratingString.charAt(scan))) {
						scan++;
					}
					String foundKey = iteratingString.substring(start, scan);
					buddy.append(iteratingString.substring(posPrev, start));
					String lookupKey = isCaseSensitive() ? foundKey : foundKey.toUpperCase();
					String replacementValue = map.get(lookupKey);
					if (replacementValue != null) {
						buddy.append(replacementValue);
					} else {
						buddy.append(foundKey);
					}
					posPrev = scan;
				}
			}
	
			buddy.append(iteratingString.substring(posPrev, iteratingString.length()));
			iteratingString = buddy.toString();
		}
		return iteratingString;
	}
}
