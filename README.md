# JFugue 5.0.9 (Core / Desktop Split)

JFugue (http://www.jfugue.org/) split into two Gradle modules so the core music parser, theory model, and MIDI sequence builder work cleanly on web/GWT targets as well as desktop JVMs:

- `jfugue-core`: Pure-Java portable core (`org.jfugue.midi`, `org.jfugue.parser`, `org.jfugue.pattern`, `org.jfugue.provider`, `org.jfugue.rhythm`, `org.jfugue.theory`, `org.staccato`), free of `javax.sound.midi`, `java.io`, `java.util.regex`, `java.util.concurrent`, and `java.util.logging`. Includes GWT module descriptors (`org/jfugue/JFugue.gwt.xml` and `org/staccato/Staccato.gwt.xml`) and source JAR artifacts (`withSourcesJar()`).
- `jfugue-desktop`: Desktop JVM module depending on `jfugue-core`, containing `javax.sound.midi` playback/devices (`Player`, `ManagedPlayer`, `JavaxMidiConverter`, `JavaxMidiTools`, `MidiFileManager`, `MidiParser`), file I/O helpers (`PatternIO`, `StaccatoDictionaryIO`), realtime/temporal players, tools, and MusicXML/LilyPond integrations.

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
