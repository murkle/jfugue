package org.jfugue.midi;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;

public class MidiTrackEventTest {

    @Test
    public void testShortMetaMessageBytes() {
        byte[] bytes = MidiTrackEvent.meta(0, 0x05, new byte[] { 1, 2, 3 }).getMessageBytes();
        assertArrayEquals(new byte[] { (byte) 0xFF, 0x05, 3, 1, 2, 3 }, bytes);
    }

    @Test
    public void testLengthOfLongMetaMessageTakesTwoBytes() {
        byte[] data = new byte[200];
        Arrays.fill(data, (byte) 7);
        byte[] bytes = MidiTrackEvent.meta(0, 0x05, data).getMessageBytes();
        assertEquals(4 + 200, bytes.length);
        assertEquals((byte) 0x81, bytes[2]); // 200 = 1 * 128 + 72
        assertEquals((byte) 72, bytes[3]);
        assertArrayEquals(data, Arrays.copyOfRange(bytes, 4, bytes.length));
    }
}
