# Intentional deviations from JFugue 4.0.3 (JFugue 5.0.9 portable core)

`golden-jfugue403.txt` is the output of the original `javax.sound.midi` based
JFugue 4.0.3.
`golden.txt` is the expected output of the portable JFugue 5.0.9 core (with
JFugue 4 compatibility extensions in `StaccatoParser`, `LegacyV4Subparser`,
`AtomSubparser`, `SignatureSubparser`, `NoteSubparser`, `ControllerFunction`,
`TempoSubparser`, and `MidiDictionary`).
`DeviationsTest` verifies that every corpus entry whose semantic output differs
from `golden-jfugue403.txt` corresponds to a documented JFugue 5 difference or
upstream fix below.

| # | Change | Origin |
|---|--------|--------|
| 1 | Standard MIDI PPQ resolution (`128` ticks/beat, `512` ticks/whole) and standard `60,000,000 / BPM` tempo events; omit redundant default `120` BPM header | JFugue 5 |
| 2 | Exact short-note ticks (`'O'` 1/128 = `4` ticks, `'X'` 1/64 = `8` ticks) and tuplet tick precision | JFugue 5 (`128` PPQ) |
| 3 | `@` marker expresses beats (`beat * 512` ticks) rather than raw ticks | JFugue 5 |
| 4 | Invalid `T0` (non-positive tempo) and `V16` (out-of-range channel) throw `ParserException`; other error cases throw `ParserException` instead of `JFugueException` | JFugue 5 + validation |
| 5 | Chord inversions emit notes in ascending octave order; `MIN11` uses standard `b3` (`1 b3 5 b7 9 11`) instead of `b10` | JFugue 5 |
| 6 | Connected notes (`+`, `_`) are independent and do not leak rest, tie, numeric, octave, or velocity state | JFugue 5 |
| 7 | Default octave only applied when no octave is specified (`C0` is MIDI 0) | JFugue 5 |
| 8 | Default duration (quarter) applied before connectors and velocities (`A+B+C`, `Ca100`) | JFugue 5 |
| 9 | Tuplet ratio `*5:4` means 5 notes in the time of 4 | JFugue 5 |
| 10 | `BANK_SELECT` emits CC 0 (MSB) followed by CC 32 (LSB) | JFugue 5 + fix |
| 11 | Numeric notes are not altered by key signatures | JFugue 5 |
| 12 | Channel pressure uses the value on the active channel track | JFugue 5 |
| 13 | Trailing rests advance sequence tick length (`C Rw`) | JFugue 5 |

## 1. Resolution & Tempo

JFugue 4.0.3 used 120 ticks per whole note and encoded tempo as microseconds per
whole note (`4 * 60,000,000 / BPM`, scrambled into 7-bit chunks for `T120`).
JFugue 5 uses `128` ticks per quarter note (`MidiDefaults.DEFAULT_RESOLUTION_TICKS_PER_BEAT = 128`,
`512` ticks per whole note) and standard MIDI `META_TEMPO` (`60,000,000 / BPM`).
When no explicit `T...` token is parsed, Track 0 no longer emits a synthetic
default `T120` meta message.

## 2. Short durations (`'O'`, `'X'`) & tuplets

At `120` ticks/whole, 1/128th notes (`O`) truncated to `0` ticks (`[Cowbell]O`,
`[70]o`, `Cwhqistxo`) and 1/64th (`X`) truncated to `1` tick (`[105]X`). At `512`
ticks/whole they resolve cleanly to `4` and `8` ticks respectively, and tuplet
ratios (`Cq*`, `Ci*5:4`, `Cs.*7:8`, `Chx.*10:11`) map to `512`-scaled ticks.

## 3. `@` Beat Timing (`@100002 C`)

`BeatTimeSubparser` treats `@<number>` as beat position (`* 512` ticks per beat
in `MidiEventManager`) rather than raw sequence ticks (`100002` -> `51201024`).

## 4. Validation & `ParserException`

- `T0 C` throws `ParserException` instead of writing an invalid `000000` tempo.
- `V16 C` throws `ParserException` instead of wrapping MIDI channel 0.
- All v4 error cases (`[Ukele]q`, `B4qa[Volume]d[Number1]`, `K[Gmaj] F G A`,
  `Ca200`, `[200]`, `I[999] C`) throw `ParserException` instead of `JFugueException`.

## 5. Chord Inversions & `MIN11`

- Rotated chord inversions (`C7maj^`, `[60]maj^`, `[60]maj^[67]`, `Bb6min13^^^^^^`)
  produce the exact same pitch set sorted in ascending pitch order.
- `Cmin11` uses the standard minor 3rd (`39` = Eb3) from `1 b3 5 b7 9 11` rather
  than JFugue 4's octave-displaced `b10` (`51` = Eb4).

## 6–13. Parser bug fixes carried forward in JFugue 5

- Connected notes (`+`, `_`) no longer inherit prior rest/tie/numeric/octave/velocity state
  (`Rq+C5q`, `Rq_C5q`, `C5h-+E5q`, `C6q+E`, `[60]q+C`, `Cmajq+E`, `C5qa100+E5`, `AW+[18]X+[cabasa]Q+Dmin`).
- Octave 0 (`C0q C1q B0q`) stays at octave 0 (`MIDI 0`).
- Default duration applies before `+`/`_`/velocities (`A+B+C`, `A_B_C`, `C+Eh`, `Ca100`).
- Tuplets `*5:4` play 5 notes in the time of 4.
- `X[BANK_SELECT]=5` emits CC 0 MSB then CC 32 LSB.
- Numeric notes are unaffected by key signatures (`KGmaj [5]q [65]q Fq Fnq`).
- Channel pressure applies the pressure value on the active voice channel (`+100`, `V3 +100`).
- Trailing rests extend the sequence length (`C Rw` -> tick `512` at 128 PPQ).
