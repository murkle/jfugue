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

package org.jfugue.midi;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.SysexMessage;
import javax.sound.midi.Track;

/**
 * Converts between the portable {@link MidiSequence} model in {@code jfugue-core}
 * and {@link javax.sound.midi.Sequence} on desktop JVM targets.
 */
public final class JavaxMidiConverter {

    private JavaxMidiConverter() {
    }

    /**
     * Converts a portable {@link MidiSequence} to a {@link javax.sound.midi.Sequence}.
     */
    public static Sequence toJavax(MidiSequence sequence) {
        if (sequence == null) {
            return null;
        }
        try {
            Sequence javaxSequence = new Sequence(sequence.getDivisionType(), sequence.getResolution());
            for (MidiTrack sourceTrack : sequence.getTracks()) {
                Track targetTrack = javaxSequence.createTrack();
                for (int i = 0; i < sourceTrack.size(); i++) {
                    MidiTrackEvent event = sourceTrack.get(i);
                    MidiMessage message = toJavaxMessage(event);
                    if (message != null) {
                        targetTrack.add(new MidiEvent(message, event.getTick()));
                    }
                }
                if (sourceTrack.ticks() > targetTrack.ticks()) {
                    MetaMessage endOfTrack = new MetaMessage();
                    endOfTrack.setMessage(MidiConstants.META_END_OF_TRACK, null, 0);
                    targetTrack.add(new MidiEvent(endOfTrack, sourceTrack.ticks()));
                }
            }
            return javaxSequence;
        } catch (InvalidMidiDataException e) {
            throw new IllegalStateException("Failed to convert MidiSequence to javax.sound.midi.Sequence", e);
        }
    }

    /**
     * Converts a {@link javax.sound.midi.Sequence} into a portable {@link MidiSequence}.
     */
    public static MidiSequence fromJavax(Sequence sequence) {
        if (sequence == null) {
            return null;
        }
        MidiSequence portableSequence = new MidiSequence(sequence.getDivisionType(), sequence.getResolution());
        for (Track sourceTrack : sequence.getTracks()) {
            MidiTrack targetTrack = portableSequence.createTrack();
            for (int i = 0; i < sourceTrack.size(); i++) {
                MidiEvent event = sourceTrack.get(i);
                MidiMessage msg = event.getMessage();
                long tick = event.getTick();
                if (msg instanceof ShortMessage) {
                    ShortMessage sm = (ShortMessage) msg;
                    targetTrack.add(MidiTrackEvent.shortMessage(tick, sm.getStatus(), sm.getData1(), sm.getData2()));
                } else if (msg instanceof MetaMessage) {
                    MetaMessage mm = (MetaMessage) msg;
                    targetTrack.add(MidiTrackEvent.meta(tick, mm.getType(), mm.getData()));
                } else if (msg instanceof SysexMessage) {
                    SysexMessage sx = (SysexMessage) msg;
                    targetTrack.add(MidiTrackEvent.sysex(tick, sx.getStatus(), sx.getData()));
                }
            }
            targetTrack.extendEndTick(sourceTrack.ticks());
        }
        return portableSequence;
    }

    private static MidiMessage toJavaxMessage(MidiTrackEvent event) throws InvalidMidiDataException {
        if (event.isMeta()) {
            MetaMessage meta = new MetaMessage();
            byte[] data = event.getData();
            meta.setMessage(event.getMetaType(), data, data.length);
            return meta;
        }
        if (event.isSysex()) {
            SysexMessage sysex = new SysexMessage();
            byte[] payload = event.getData();
            byte[] raw = new byte[payload.length + 1];
            raw[0] = (byte) event.getStatus();
            System.arraycopy(payload, 0, raw, 1, payload.length);
            sysex.setMessage(raw, raw.length);
            return sysex;
        }
        ShortMessage msg = new ShortMessage();
        int dataLen = MidiConstants.getDataLength(event.getStatus());
        if (dataLen <= 1) {
            msg.setMessage(event.getCommand(), event.getChannel(), event.getData1(), 0);
        } else {
            msg.setMessage(event.getCommand(), event.getChannel(), event.getData1(), event.getData2());
        }
        return msg;
    }
}
