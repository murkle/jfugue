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

package org.jfugue.player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.sound.midi.MetaEventListener;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Synthesizer;
import javax.sound.midi.Transmitter;

/**
 * This class provides operations done on a Sequencer for any
 * method of play. This includes opening and closing the sequencer. 
 */
public class SequencerManager {
	private static SequencerManager instance;
	
	public static SequencerManager getInstance() throws MidiUnavailableException {
		if (instance == null) {
			instance = new SequencerManager();
		}
		return instance;
	}

	private Sequencer sequencer;
	/** True while the sequencer is one that Java itself connects to the default synthesizer when it opens. */
	private boolean connectedByJava;
	/** False once {@link #setSequencer(Sequencer)} was called: whoever made that sequencer also decides where it sends its notes. */
	private boolean ownSequencer = true;
	/** The connection made by {@link #connectSequencerToSynthesizer()}, or null if there is none. */
	private Transmitter synthTransmitter;
	private Synthesizer connectedSynth;
    private final CopyOnWriteArrayList<EndOfTrackListener> endOfTrackListeners;
	private final MetaEventListener endOfTrackDetector = new MetaEventListener() {
		public void meta(MetaMessage event) {
			if (event.getType() == 47) {
				fireEndOfTrack();
			}
		}
	};

	private SequencerManager() throws MidiUnavailableException { 
		try {
			this.sequencer = getDefaultSequencer();
			this.connectedByJava = true;
		} catch (MidiUnavailableException e) {
			// There is no sound device for the default synthesizer. A synthesizer that does not need one can still be used.
			this.sequencer = MidiSystem.getSequencer(false);
			this.connectedByJava = false;
		}
		endOfTrackListeners = new CopyOnWriteArrayList<EndOfTrackListener>();
	}
	
	public Sequencer getDefaultSequencer() throws MidiUnavailableException {
		return MidiSystem.getSequencer();
	}
	
	public Sequencer getSequencer() {
		return this.sequencer;
	}
	
	public void setSequencer(Sequencer sequencer) {
		this.sequencer = sequencer;
		this.ownSequencer = false;
		this.connectedByJava = false;
		this.synthTransmitter = null;
	}
	
	/**
	 * This method opens the sequencer - but if the sequencer is already open,
	 * it does nothing. 
	 * Returns the sequencer.
	 */
	public Sequencer openSequencer() throws MidiUnavailableException {
		if (!this.sequencer.isOpen()) {
			this.sequencer.open();
			// The sequencer keeps its listeners when it is closed, so make sure that this one is there only once
			this.sequencer.removeMetaEventListener(endOfTrackDetector);
			this.sequencer.addMetaEventListener(endOfTrackDetector);
		}
		return this.sequencer;
	}

	public void close() {
		if (this.sequencer == null) {
			return;
		}
		if (this.sequencer.isOpen()) {
			this.sequencer.close();
		}
	}
	
	/**
	 * Makes the sequencer play on the synthesizer chosen with {@link SynthesizerManager#setSynthesizer(Synthesizer)}, and only
	 * on that one. Does nothing if none was chosen, because Java connects its own synthesizer by itself.
	 *
	 * Java makes its connection again every time its sequencer opens, so the first time another synthesizer is used, the
	 * sequencer is replaced by an unconnected one. Choose the synthesizer before adding anything to {@link #getSequencer()}.
	 */
	public void connectSequencerToSynthesizer() throws MidiUnavailableException {
	    SynthesizerManager synthesizers = SynthesizerManager.getInstance();
	    if (synthesizers.isDefaultSynthesizer() && (connectedByJava || !ownSequencer)) {
	        return;
	    }
	    Synthesizer synth = synthesizers.getSynthesizer();
	    if (!synth.isOpen()) {
	        synth.open();
	    }
	    if (connectedByJava) {
	        this.sequencer.close();
	        this.sequencer = MidiSystem.getSequencer(false);
	        this.connectedByJava = false;
	    }
	    openSequencer();
	    // Closing a sequencer also closes its transmitters, so the connection has to be made again each time it was closed
	    if (synthTransmitter != null && synth == connectedSynth && this.sequencer.getTransmitters().contains(synthTransmitter)) {
	        return;
	    }
	    if (synthTransmitter != null) {
	        Receiver previous = synthTransmitter.getReceiver();
	        synthTransmitter.close();
	        if (previous != null) {
	            previous.close();
	        }
	    }
	    synthTransmitter = this.sequencer.getTransmitter();
	    synthTransmitter.setReceiver(synth.getReceiver());
	    connectedSynth = synth;
	}
	
	public void addEndOfTrackListener(EndOfTrackListener listener) {
		endOfTrackListeners.addIfAbsent(listener);
	}
	
	public void removeEndOfTrackListener(EndOfTrackListener listener) {
		endOfTrackListeners.remove(listener);
	}
	
	public List<EndOfTrackListener> getEndOfTrackListeners() {
	    return endOfTrackListeners;
	}
	
	protected void fireEndOfTrack() {
	    List<EndOfTrackListener> listeners = getEndOfTrackListeners();
	    for (EndOfTrackListener listener : listeners) {
	        listener.onEndOfTrack();
	    }
	}
}
