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
 * Immutable representation of a timestamped MIDI event inside a {@link MidiTrack}.
 * Replaces {@code javax.sound.midi.MidiEvent} and {@code MidiMessage} in {@code jfugue-core}.
 */
public final class MidiTrackEvent {

    private static final byte[] EMPTY_DATA = new byte[0];

    private final long tick;
    private final int status;
    private final int data1;
    private final int data2;
    private final int metaType;
    private final byte[] data;

    private MidiTrackEvent(long tick, int status, int data1, int data2, int metaType, byte[] data) {
        this.tick = tick;
        this.status = status;
        this.data1 = data1;
        this.data2 = data2;
        this.metaType = metaType;
        this.data = data;
    }

    public static MidiTrackEvent shortMessage(long tick, int status, int data1, int data2) {
        return new MidiTrackEvent(tick, status & 0xFF, data1 & 0x7F, data2 & 0x7F, -1, EMPTY_DATA);
    }

    public static MidiTrackEvent meta(long tick, int metaType, byte[] data) {
        return new MidiTrackEvent(tick, MidiConstants.META, 0, 0, metaType & 0xFF, copyBytes(data));
    }

    public static MidiTrackEvent sysex(long tick, int status, byte[] data) {
        return new MidiTrackEvent(tick, status & 0xFF, 0, 0, -1, copyBytes(data));
    }

    private static byte[] copyBytes(byte[] src) {
        if (src == null || src.length == 0) {
            return EMPTY_DATA;
        }
        byte[] copy = new byte[src.length];
        System.arraycopy(src, 0, copy, 0, src.length);
        return copy;
    }

    public long getTick() {
        return tick;
    }

    public int getStatus() {
        return status;
    }

    public int getCommand() {
        return (status < 0xF0) ? (status & 0xF0) : status;
    }

    public int getChannel() {
        return (status < 0xF0) ? (status & 0x0F) : 0;
    }

    public int getData1() {
        return data1;
    }

    public int getData2() {
        return data2;
    }

    public int getMetaType() {
        return metaType;
    }

    public byte[] getData() {
        return copyBytes(data);
    }

    public boolean isShortMessage() {
        return status < 0xF0;
    }

    public boolean isMeta() {
        return status == MidiConstants.META;
    }

    public boolean isSysex() {
        return status == MidiConstants.SYSTEM_EXCLUSIVE || status == MidiConstants.SPECIAL_SYSTEM_EXCLUSIVE;
    }

    public byte[] getMessageBytes() {
        if (isShortMessage()) {
            int dataLen = MidiConstants.getDataLength(status);
            if (dataLen == 2) {
                return new byte[] { (byte) status, (byte) data1, (byte) data2 };
            }
            if (dataLen == 1) {
                return new byte[] { (byte) status, (byte) data1 };
            }
            return new byte[] { (byte) status };
        }
        if (isMeta()) {
            // The length is written in groups of 7 bits, the highest first; all but the last have the top bit set
            int lengthBytes = 1;
            for (int rest = data.length >> 7; rest > 0; rest >>= 7) {
                lengthBytes++;
            }
            byte[] out = new byte[2 + lengthBytes + data.length];
            out[0] = (byte) MidiConstants.META;
            out[1] = (byte) metaType;
            for (int i = 0; i < lengthBytes; i++) {
                int group = (data.length >> (7 * (lengthBytes - 1 - i))) & 0x7F;
                out[2 + i] = (byte) (i < lengthBytes - 1 ? group | 0x80 : group);
            }
            System.arraycopy(data, 0, out, 2 + lengthBytes, data.length);
            return out;
        }
        byte[] out = new byte[1 + data.length];
        out[0] = (byte) status;
        System.arraycopy(data, 0, out, 1, data.length);
        return out;
    }
}
