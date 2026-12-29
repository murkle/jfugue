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

/**
 * Portable MIDI status, meta-event, and division constants mirroring the values in
 * {@code javax.sound.midi} for environments where {@code javax.sound.midi} is unavailable.
 */
public final class MidiConstants {

    public static final int NOTE_OFF = 0x80;
    public static final int NOTE_ON = 0x90;
    public static final int POLY_PRESSURE = 0xA0;
    public static final int CONTROL_CHANGE = 0xB0;
    public static final int PROGRAM_CHANGE = 0xC0;
    public static final int CHANNEL_PRESSURE = 0xD0;
    public static final int PITCH_BEND = 0xE0;

    public static final int SYSTEM_EXCLUSIVE = 0xF0;
    public static final int SPECIAL_SYSTEM_EXCLUSIVE = 0xF7;
    public static final int META = 0xFF;

    public static final int META_TEMPO = 0x51;
    public static final int META_KEY_SIGNATURE = 0x59;
    public static final int META_END_OF_TRACK = 0x2F;

    public static final float PPQ = 0.0f;
    public static final float SMPTE_24 = 24.0f;
    public static final float SMPTE_25 = 25.0f;
    public static final float SMPTE_30DROP = 29.97f;
    public static final float SMPTE_30 = 30.0f;

    private MidiConstants() {
    }

    /**
     * Returns the number of data bytes expected for a channel voice MIDI status byte.
     */
    public static int getDataLength(int status) {
        int command = status & 0xF0;
        switch (command) {
            case NOTE_OFF:
            case NOTE_ON:
            case POLY_PRESSURE:
            case CONTROL_CHANGE:
            case PITCH_BEND:
                return 2;
            case PROGRAM_CHANGE:
            case CHANNEL_PRESSURE:
                return 1;
            default:
                return 0;
        }
    }
}
