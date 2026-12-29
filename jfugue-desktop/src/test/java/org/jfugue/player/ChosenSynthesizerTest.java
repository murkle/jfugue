package org.jfugue.player;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Synthesizer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Plays on synthesizers that only write down their notes, so no sound device is needed. */
public class ChosenSynthesizerTest {
    private Synthesizer original;

    @Before
    public void setUp() throws MidiUnavailableException {
        original = SynthesizerManager.getInstance().getSynthesizer();
    }

    @After
    public void tearDown() throws MidiUnavailableException {
        SynthesizerManager.getInstance().setSynthesizer(original);
    }

    @Test(timeout = 20000)
    public void testEachNoteIsPlayedOnceOnTheChosenSynthesizer() throws MidiUnavailableException {
        NoteTaker taker = new NoteTaker();
        SynthesizerManager.getInstance().setSynthesizer(taker.synthesizer);
        new Player().play("T240 60s 64s 67s");
        assertEquals(Arrays.asList(60, 64, 67), taker.notes);
    }

    @Test(timeout = 20000)
    public void testPlayingAgainAndChangingTheSynthesizer() throws MidiUnavailableException {
        NoteTaker first = new NoteTaker(), second = new NoteTaker();
        Player player = new Player();
        SynthesizerManager.getInstance().setSynthesizer(first.synthesizer);
        player.play("T240 60s");
        player.play("T240 62s");
        SynthesizerManager.getInstance().setSynthesizer(second.synthesizer);
        player.play("T240 64s");
        assertEquals(Arrays.asList(60, 62), first.notes);
        assertEquals(Collections.singletonList(64), second.notes);
    }

    @Test(timeout = 20000)
    public void testFinishedIsReportedOnceForEachPlay() throws MidiUnavailableException, InterruptedException {
        SynthesizerManager.getInstance().setSynthesizer(new NoteTaker().synthesizer);
        Player player = new Player(), other = new Player();
        AtomicInteger finished = new AtomicInteger(), otherFinished = new AtomicInteger();
        player.getManagedPlayer().addManagedPlayerListener(countFinishes(finished));
        other.getManagedPlayer().addManagedPlayerListener(countFinishes(otherFinished));
        other.play("T240 60s");
        player.play("T240 60s");
        player.play("T240 60s");
        Thread.sleep(200); // play() may return just before the last report, and a second report would come after it
        assertEquals(2, finished.get());
        assertEquals(1, otherFinished.get());
    }

    @Test
    public void testListenersCanBeRemoved() {
        ManagedPlayer player = new ManagedPlayer();
        ManagedPlayerListener listener = countFinishes(new AtomicInteger());
        player.addManagedPlayerListener(listener);
        player.removeManagedPlayerListener(listener);
        assertEquals(0, player.getManagedPlayerListeners().size());
    }

    private static ManagedPlayerListener countFinishes(final AtomicInteger count) {
        return new ManagedPlayerListener() {
            @Override public void onStarted(Sequence sequence) { }
            @Override public void onFinished() { count.incrementAndGet(); }
            @Override public void onPaused() { }
            @Override public void onResumed() { }
            @Override public void onSeek(long tick) { }
            @Override public void onReset() { }
        };
    }

    /** A silent synthesizer that remembers the notes it was asked to play. */
    private static class NoteTaker implements Receiver, InvocationHandler {
        final List<Integer> notes = new CopyOnWriteArrayList<Integer>();
        final Synthesizer synthesizer = (Synthesizer) Proxy.newProxyInstance(
                NoteTaker.class.getClassLoader(), new Class<?>[] { Synthesizer.class }, this);
        private boolean open;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (name.equals("open") || name.equals("close")) {
                open = name.equals("open");
                return null;
            }
            if (name.equals("isOpen")) {
                return open;
            }
            if (name.equals("getReceiver")) {
                return this;
            }
            throw new UnsupportedOperationException(name);
        }

        @Override
        public void send(MidiMessage message, long timeStamp) {
            if (message instanceof ShortMessage) {
                ShortMessage note = (ShortMessage) message;
                if (note.getCommand() == ShortMessage.NOTE_ON && note.getData2() > 0) {
                    notes.add(note.getData1());
                }
            }
        }

        @Override
        public void close() { }
    }
}
