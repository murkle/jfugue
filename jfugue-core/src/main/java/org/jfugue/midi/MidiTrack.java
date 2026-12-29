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
import java.util.Collections;
import java.util.List;

/**
 * Portable MIDI track containing tick-ordered {@link MidiTrackEvent} instances.
 * Replaces {@code javax.sound.midi.Track} in {@code jfugue-core}.
 */
public final class MidiTrack {

    private final List<MidiTrackEvent> events = new ArrayList<MidiTrackEvent>();
    private long endTick = 0L;

    public boolean add(MidiTrackEvent event) {
        if (event == null) {
            return false;
        }
        long tick = event.getTick();
        if (tick > endTick) {
            endTick = tick;
        }
        int insertIndex = events.size();
        while (insertIndex > 0 && events.get(insertIndex - 1).getTick() > tick) {
            insertIndex--;
        }
        events.add(insertIndex, event);
        return true;
    }

    public boolean remove(MidiTrackEvent event) {
        return events.remove(event);
    }

    public MidiTrackEvent get(int index) {
        return events.get(index);
    }

    public int size() {
        return events.size();
    }

    public List<MidiTrackEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public void extendEndTick(long tick) {
        if (tick > endTick) {
            endTick = tick;
        }
    }

    public long ticks() {
        return endTick;
    }
}
