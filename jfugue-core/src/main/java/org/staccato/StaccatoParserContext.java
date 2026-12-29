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

import java.util.HashMap;
import java.util.Map;

import org.jfugue.parser.Parser;
import org.jfugue.theory.Key;
import org.jfugue.theory.TimeSignature;


public class StaccatoParserContext {
	private Parser parser;
	private Map<String, Object> dictionary;
	private Key currentKey = Key.DEFAULT_KEY;
	private TimeSignature currentTimeSignature = TimeSignature.DEFAULT_TIMESIG;

	public StaccatoParserContext(Parser parser) {
		this.parser = parser;
		this.dictionary = new HashMap<String, Object>();	
	}
	
	public Map<String, Object> getDictionary() {
		return this.dictionary;
	}

	public Parser getParser() {
		return this.parser;
	}
	
	public StaccatoParserContext setKey(Key key) {
		this.currentKey = key;
		return this;
	}
	
	public Key getKey() {
		return this.currentKey;
	}

	public StaccatoParserContext setTimeSignature(TimeSignature timeSignature) {
		this.currentTimeSignature = timeSignature;
		return this;
	}
	
	public TimeSignature getTimeSignature() {
		return this.currentTimeSignature;
	}


}
