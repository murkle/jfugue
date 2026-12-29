# JFugue 5.0.9 (Core / Desktop Split)

JFugue (http://www.jfugue.org/) split into two Gradle modules so the core music parser, theory model, and MIDI sequence builder work cleanly on web/GWT targets as well as desktop JVMs:

- `jfugue-core`: Pure-Java portable core (`org.jfugue.midi`, `org.jfugue.parser`, `org.jfugue.pattern`, `org.jfugue.provider`, `org.jfugue.rhythm`, `org.jfugue.theory`, `org.staccato`), free of `javax.sound.midi`, `java.io`, `java.util.regex`, `java.util.concurrent`, and `java.util.logging`. Includes GWT module descriptors (`org/jfugue/JFugue.gwt.xml` and `org/staccato/Staccato.gwt.xml`) and source JAR artifacts (`withSourcesJar()`).
- `jfugue-desktop`: Desktop JVM module depending on `jfugue-core`, containing `javax.sound.midi` playback/devices (`Player`, `ManagedPlayer`, `JavaxMidiConverter`, `JavaxMidiTools`, `MidiFileManager`, `MidiParser`), file I/O helpers (`PatternIO`, `StaccatoDictionaryIO`), realtime/temporal players, tools, and MusicXML/LilyPond integrations.

## Chords and drums in music text

This version adds two functions to Staccato:

- `:chords(C, I vi IV V7)` plays a chord progression, one chord per bar. Capital numerals are major chords, small ones minor. Chord names and durations may follow (`Imaj7`, `viio`, `V7h`), the key may have an octave and a mode (`G3`, `Am`), and `R` is a rest. A pattern as third parameter breaks the chords up: `:chords(C, I IV, $0i $1i $2i $1i)`, where `$0` is the lowest note and `$!` the whole chord.
- `:rhythm(4, O...O..., ....S...)` plays drums on the percussion track, one character for each eighth note, one parameter for each layer: `O` bass drum, `S` snare, `^` pedal hi-hat, `*` crash cymbal, `X` hand clap, `.` rest. `o`, `s` and `x` come a sixteenth note late.

A number as first parameter repeats either of them.

## Building

```bash
./gradlew build
./gradlew :jfugue-core:check
```

## Gradle Usage

Add `jfugue-core` (plus its sources artifact for GWT) or `jfugue-desktop` via JitPack, composite `includeBuild`, or local Maven publication (`./gradlew publishToMavenLocal`):

```groovy
dependencies {
    // Portable core (web/GWT & shared libraries)
    implementation 'org.jfugue:jfugue-core:5.0.9'

    // Full desktop JVM API (includes javax.sound.midi Player, file I/O, MusicXML)
    implementation 'org.jfugue:jfugue-desktop:5.0.9'
}
```
