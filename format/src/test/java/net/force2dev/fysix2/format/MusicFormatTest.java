package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The music a level is played to (level format 9), the parameters of a piece of music (music format
 * 1) and the values of the sound (audio format 1) (FX_R15.06, docs/adr/0101).
 */
class MusicFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = MusicFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static LevelDef level(String json) {
    return Formats.readLevel(text(json), "test.json");
  }

  private static void assertRejected(
      Function<String, Object> read, String json, String... expectedInMessage) {
    FormatException error = assertThrows(FormatException.class, () -> read.apply(json));
    for (String expected : expectedInMessage) {
      assertTrue(
          error.getMessage().contains(expected),
          "expected '" + expected + "' in: " + error.getMessage());
    }
  }

  /**
   * A version 8 sample made a version 9 level that names its music, and has no decor and the
   * standard star dust (docs/adr/0105).
   */
  private static String version9(String v8, String music) {
    String json = v8.replace("\"formatVersion\" : 8", "\"formatVersion\" : 9");
    int end = json.lastIndexOf('}');
    return json.substring(0, end)
        + ", \"music\" : \""
        + music
        + "\", \"decor\" : [ ], \"dust\" : 30\n}\n";
  }

  @Test
  @Krav("FX_R15.06")
  void aLevelNamesItsMusicAndIsWrittenAndReadBackWithIt() throws IOException {
    String v8 = fixture("/levels/v8/minimal.json");
    for (String music : LevelDef.MUSIC) {
      LevelDef level = level(version9(v8, music));
      assertEquals(music, level.music());
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      Formats.writeLevel(level, out);
      String written = out.toString(StandardCharsets.UTF_8);
      assertTrue(written.contains("\"music\""), written);
      assertEquals(level, level(written));
    }
    assertEquals(10, FormatVersion.LEVEL);
    assertTrue(LevelDef.MUSIC.contains(LevelDef.MUSIC_NONE));
    assertTrue(LevelDef.MUSIC.contains(LevelDef.MUSIC_DEFAULT));
  }

  @Test
  @Krav({"FX_R15.06", "FX_R11.14"})
  void aLevelOfVersionEightIsPlayedToTheStandardMusicAndOneThatNamesMusicIsRefused()
      throws IOException {
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = level(fixture("/levels/v8/" + sample));
      assertEquals(LevelDef.MUSIC_DEFAULT, old.music(), sample);
      assertEquals(FormatVersion.LEVEL, old.formatVersion(), sample);
    }
    String v8 = fixture("/levels/v8/minimal.json");
    String named = v8.replace("\"name\" :", "\"music\" : \"drift\", \"name\" :");
    assertRejected(MusicFormatTest::level, named, "music", "version 8");
  }

  @Test
  @Krav({"FX_R15.06", "FX_R19.05"})
  void musicTheGameDoesNotHaveIsRefusedAndNamed() throws IOException {
    String v8 = fixture("/levels/v8/minimal.json");
    assertRejected(MusicFormatTest::level, version9(v8, "waltz"), "music", "must be one of");
  }

  private static final String PIECE =
      """
      {
        "formatVersion" : 1,
        "id" : "orbit",
        "tempo" : 120,
        "beats" : 8,
        "steps" : 2,
        "root" : 110,
        "volume" : 0.5,
        "layers" : [
          { "name" : "calm", "voices" : [ { "wave" : "sine", "notes" : "0 - 7 - . . 5 -", "octave" : 0, "volume" : 0.5, "attack" : 0.01, "release" : 0.1, "sweep" : 0, "noise" : 0 } ] },
          { "name" : "tension", "voices" : [ { "wave" : "saw", "notes" : "0 . 0 .", "octave" : 0, "volume" : 0.4, "attack" : 0.01, "release" : 0.05, "sweep" : 0, "noise" : 0 } ] },
          { "name" : "battle", "voices" : [ { "wave" : "noise", "notes" : "12 .", "octave" : 1, "volume" : 0.3, "attack" : 0.002, "release" : 0.05, "sweep" : 12, "noise" : 1 } ] }
        ]
      }
      """;

  private static MusicDef music(String json) {
    return Formats.readMusic(text(json), "music/orbit.json");
  }

  @Test
  @Krav({"FX_R15.06", "FX_R15.11"})
  void aPieceOfMusicIsReadFromItsParametersInThreeLayers() {
    MusicDef piece = music(PIECE);
    assertEquals("orbit", piece.id());
    assertEquals(MusicDef.LAYERS, piece.layers().stream().map(MusicDef.Layer::name).toList());
    assertEquals(4.0, piece.seconds(), 1e-12);
    assertEquals("0 - 7 - . . 5 -", piece.layers().get(0).voices().get(0).notes());
  }

  @Test
  @Krav({"FX_R15.11", "FX_R19.05"})
  void aPieceWithAValueTheGameHasNoMeaningForIsRefusedAndTheValueNamed() {
    Function<String, Object> read = MusicFormatTest::music;
    assertRejected(read, PIECE.replace("\"tempo\" : 120", "\"tempo\" : 0"), "tempo");
    assertRejected(read, PIECE.replace("\"beats\" : 8", "\"beats\" : 200"), "beats");
    // Sixty beats at 120 a minute is a loop of 30 s; at 60 a minute it is too long.
    assertRejected(
        read,
        PIECE
            .replace("\"beats\" : 8", "\"beats\" : 64")
            .replace("\"tempo\" : 120", "\"tempo\" : 60"),
        "at most 30 s");
    assertRejected(read, PIECE.replace("\"root\" : 110", "\"root\" : 5"), "root");
    assertRejected(read, PIECE.replace("\"name\" : \"tension\"", "\"name\" : \"calm\""), "layers");
    assertRejected(
        read, PIECE.replace("\"wave\" : \"saw\"", "\"wave\" : \"harp\""), "tension", "wave");
    assertRejected(read, PIECE.replace("0 - 7 - . . 5 -", "0 - x -"), "calm", "'x'");
    assertRejected(read, PIECE.replace("0 - 7 - . . 5 -", "- 0 7 -"), "hold");
    assertRejected(read, PIECE.replace("0 - 7 - . . 5 -", "0 - 7"), "do not divide");
    assertRejected(read, PIECE.replace("\"attack\" : 0.01", "\"attack\" : 0"), "attack", "click");
    assertRejected(read, PIECE.replace("\"release\" : 0.1", "\"release\" : 0"), "release");
    assertRejected(read, PIECE.replace("\"sweep\" : 12", "\"sweep\" : 30"), "sweep");
    assertRejected(read, PIECE.replace("\"octave\" : 1", "\"octave\" : 5"), "octave");
    assertRejected(
        read, PIECE.replace("\"formatVersion\" : 1", "\"formatVersion\" : 2"), "version");
  }

  @Test
  @Krav("FX_R01.07")
  void theValuesOfTheSoundAreNamedNumbersInAFileOfTheirOwn() {
    TuningSet values =
        Formats.readAudio(
            text("{ \"formatVersion\" : 1, \"values\" : { \"gravity.fullPull\" : 120 } }"),
            "data/audio.json");
    assertEquals(120, values.value("gravity.fullPull"));
    assertRejected(
        json -> Formats.readAudio(text(json), "data/audio.json"),
        "{ \"formatVersion\" : 1, \"values\" : { } }",
        "values");
    assertRejected(
        json -> Formats.readAudio(text(json), "data/audio.json"),
        "{ \"formatVersion\" : 2, \"values\" : { \"a\" : 1 } }",
        "version");
  }
}
