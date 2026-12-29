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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MidiTools {
    /** 
     * Returns a Map where the keys are MIDI ticks and the values are Lists of MidiTrackEvents
     * that are declared for that tick.
     */
    public static Map<Long, List<MidiTrackEvent>> sortMessagesByTick(MidiSequence sequence) {
        Map<Long, List<MidiTrackEvent>> sortedMessages = new HashMap<Long, List<MidiTrackEvent>>();
        
        for (MidiTrack track : sequence.getTracks()) {
            for (int i = 0; i < track.size(); i++) { 
                MidiTrackEvent event = track.get(i);
                List<MidiTrackEvent> messagesAtTick = sortedMessages.get(event.getTick());
                if (messagesAtTick == null) {
                    messagesAtTick = new ArrayList<MidiTrackEvent>();
                    sortedMessages.put(event.getTick(), messagesAtTick);
                }
                messagesAtTick.add(event);
            }
        }
        
        return sortedMessages;
    }
    
    /**
     * Returns the largest key for the given Map. While this can be used for any Map,
     * it is included here specifically to find the greatest tick in a Map<Long, List<MidiTrackEvent>>
     */
    public static <K extends Comparable<K>, V> K getLargestKey(Map<K, V> map) {
        K currentLargestKey = null;
        for (K key : map.keySet()) {
            if ((currentLargestKey == null) || (key.compareTo(currentLargestKey) > 0)) {
                currentLargestKey = key;
            }
        }
        return currentLargestKey;
    }

    public static byte getLSB(int value) {
    	return (byte)(value & 0x7F);
    }
    
    public static byte getMSB(int value) {
    	return (byte)((value >> 7) & 0x7F);    	
    }
}

