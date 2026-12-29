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

import java.util.ArrayList;
import java.util.List;

/**
 * Portable MIDI sequence containing {@link MidiTrack} instances and timing metadata.
 * Replaces {@code javax.sound.midi.Sequence} in {@code jfugue-core}.
 */
public final class MidiSequence {

    public static final float PPQ = MidiConstants.PPQ;
    public static final float SMPTE_24 = MidiConstants.SMPTE_24;
    public static final float SMPTE_25 = MidiConstants.SMPTE_25;
    public static final float SMPTE_30DROP = MidiConstants.SMPTE_30DROP;
    public static final float SMPTE_30 = MidiConstants.SMPTE_30;

    private final float divisionType;
    private final int resolution;
    private final List<MidiTrack> tracks = new ArrayList<MidiTrack>();

    public MidiSequence(float divisionType, int resolution) {
        this(divisionType, resolution, 0);
    }

    public MidiSequence(float divisionType, int resolution, int numTracks) {
        this.divisionType = divisionType;
        this.resolution = resolution;
        for (int i = 0; i < numTracks; i++) {
            tracks.add(new MidiTrack());
        }
    }

    public MidiTrack createTrack() {
        MidiTrack track = new MidiTrack();
        tracks.add(track);
        return track;
    }

    public boolean deleteTrack(MidiTrack track) {
        return tracks.remove(track);
    }

    public MidiTrack[] getTracks() {
        return tracks.toArray(new MidiTrack[tracks.size()]);
    }

    public float getDivisionType() {
        return divisionType;
    }

    public int getResolution() {
        return resolution;
    }

    public long getTickLength() {
        long max = 0L;
        for (MidiTrack track : tracks) {
            if (track.ticks() > max) {
                max = track.ticks();
            }
        }
        return max;
    }
}
