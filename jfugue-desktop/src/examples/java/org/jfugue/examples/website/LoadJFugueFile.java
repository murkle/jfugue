package org.jfugue.examples.website;

import java.io.File;
import java.io.IOException;

import org.jfugue.pattern.Pattern;
import org.jfugue.pattern.PatternIO;
import org.jfugue.player.Player;

public class LoadJFugueFile {
    public static void main(String[] args) throws IOException {
        Pattern pattern = PatternIO.load(new File("beethoven.jfugue"));
        Player player = new Player();
        player.play(pattern);
    }
}
