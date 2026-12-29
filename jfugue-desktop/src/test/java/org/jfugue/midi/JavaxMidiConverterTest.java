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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;

import org.jfugue.player.Player;
import org.junit.Test;

public class JavaxMidiConverterTest {

    @Test
    public void testPlayerBuildsJavaxSequence() {
        Player player = new Player();
        Sequence sequence = player.getSequence("T120 V0 I[Flute] C5q D5q Rq V1 I[Cello] C3h.");
        assertNotNull(sequence);
        assertEquals(2, sequence.getTracks().length);
        assertTrue(sequence.getTickLength() >= 384L);

        Map<Long, List<MidiMessage>> sorted = JavaxMidiTools.sortMessagesByTick(sequence);
        assertTrue(sorted.containsKey(0L));

        MidiSequence roundTripped = JavaxMidiConverter.fromJavax(sequence);
        assertEquals(sequence.getDivisionType(), roundTripped.getDivisionType(), 0.0f);
        assertEquals(sequence.getResolution(), roundTripped.getResolution());
        assertEquals(sequence.getTracks().length, roundTripped.getTracks().length);

        boolean sawNoteOn = false;
        for (MidiMessage msg : sorted.get(0L)) {
            if (msg instanceof ShortMessage && ((ShortMessage) msg).getCommand() == ShortMessage.NOTE_ON) {
                sawNoteOn = true;
            }
        }
        assertTrue(sawNoteOn);
    }
}
