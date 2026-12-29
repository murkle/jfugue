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

import org.jfugue.midi.MidiParserListener;
import org.jfugue.midi.MidiSequence;
import org.jfugue.midi.MidiTrack;
import org.jfugue.midi.MidiTrackEvent;
import org.jfugue.pattern.Pattern;
import org.staccato.StaccatoParser;

/**
 * Renders a music string with JFugue 5's StaccatoParser + MidiParserListener
 * and serializes the resulting MIDI events for JFugue v4 compatibility tests.
 */
final class GoldenFormat {

	private GoldenFormat() {
		// utility
	}

	static String render(String musicString) {
		StringBuilder sb = new StringBuilder();
		try {
			StaccatoParser parser = new StaccatoParser();
			MidiParserListener listener = new MidiParserListener();
			parser.addParserListener(listener);
			parser.parse(new Pattern(musicString));
			sb.append(serialize(listener.getSequence()));
		} catch (Throwable e) {
			sb.append("EXCEPTION ").append(e.getClass().getSimpleName()).append("\n");
		}
		return sb.toString();
	}

	static String serialize(MidiSequence seq) {
		StringBuilder sb = new StringBuilder();
		sb.append("DIV ")
				.append(seq.getDivisionType())
				.append(" RES ")
				.append(seq.getResolution())
				.append("\n");
		MidiTrack[] tracks = seq.getTracks();
		for (int t = 0; t < tracks.length; t++) {
			MidiTrack track = tracks[t];
			StringBuilder tb = new StringBuilder();
			for (int i = 0; i < track.size(); i++) {
				MidiTrackEvent ev = track.get(i);
				if (ev.isMeta()) {
					tb.append("M ")
							.append(ev.getTick())
							.append(' ')
							.append(ev.getMetaType())
							.append(' ')
							.append(hex(ev.getData()))
							.append("\n");
				} else if (ev.isShortMessage()) {
					tb.append("S ")
							.append(ev.getTick())
							.append(' ')
							.append(ev.getStatus())
							.append(' ')
							.append(ev.getData1())
							.append(' ')
							.append(ev.getData2())
							.append("\n");
				}
			}
			if (tb.length() > 0) {
				sb.append("TRACK ").append(t).append("\n").append(tb);
			}
		}
		return sb.toString();
	}

	private static String hex(byte[] data) {
		StringBuilder sb = new StringBuilder();
		for (byte b : data) {
			String h = Integer.toHexString(b & 0xff);
			if (h.length() < 2) {
				sb.append('0');
			}
			sb.append(h);
		}
		return sb.length() == 0 ? "-" : sb.toString();
	}
}
