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

import org.junit.Test;
import org.staccato.StaccatoParser;

public class MidiToolsTest {

    @Test
    public void testSortMessagesByTick() {
        StaccatoParser parser = new StaccatoParser();
        MidiParserListener listener = new MidiParserListener();
        parser.addParserListener(listener);
        parser.parse("T120 I[Piano] C5q D5q");

        MidiSequence sequence = listener.getSequence();
        assertNotNull(sequence);
        assertTrue(sequence.getTracks().length >= 1);

        Map<Long, List<MidiTrackEvent>> sorted = MidiTools.sortMessagesByTick(sequence);
        Long largestTick = MidiTools.getLargestKey(sorted);
        assertNotNull(largestTick);
        assertEquals(256L, largestTick.longValue());
    }

    @Test
    public void testGetLsbAndMsb() {
        assertEquals((byte) 0x00, MidiTools.getLSB(8192));
        assertEquals((byte) 0x40, MidiTools.getMSB(8192));
    }
}
