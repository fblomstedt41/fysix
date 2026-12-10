package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.internal.MusicSynth;
import net.force2dev.fysix2.clientcore.internal.SoundFiles;
import net.force2dev.fysix2.clientcore.internal.SoundSynth;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every sound file the game ships with passes the sound check (the plan's W9 proof; docs/adr/0101),
 * and the check finds each fault planted in a sound.
 */
class SoundCheckTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  @Test
  @Krav({"FX_R15.10", "FX_R15.11"})
  void everySoundFileAndEveryLayerOfMusicPassesTheCheck() throws IOException {
    List<String> problems = new ArrayList<>();
    for (Sound sound : Sound.values()) {
      byte[] wav = Files.readAllBytes(ASSETS.resolve("sounds/" + sound.id() + ".wav"));
      SoundDef def = SoundFiles.read(ASSETS, sound);
      problems.addAll(SoundCheck.problems(sound.id(), wav, def.duration(), def.loop()));
    }
    assertEquals(List.of(), problems);
  }

  @Test
  @Krav({"FX_R15.06", "FX_R15.11"})
  void eachPieceOfMusicIsThreeLayersOfOneLengthMadeFromItsParameterFile() throws IOException {
    for (String piece : LevelDef.MUSIC) {
      if (piece.equals(LevelDef.MUSIC_NONE)) {
        continue;
      }
      MusicDef music = SoundFiles.music(ASSETS, piece);
      assertEquals(piece, music.id());
      for (String layer : MusicDef.LAYERS) {
        Sound sound = MusicSynth.sound(piece, layer);
        assertNotNull(sound, "the game has no sound for " + piece + "'s layer " + layer);
        assertTrue(MusicSynth.isMusic(sound));
        assertEquals(piece, MusicSynth.piece(sound));
        assertEquals(layer, MusicSynth.layer(sound));
        assertEquals(
            MusicSynth.length(music),
            MusicSynth.samples(music, layer).length,
            piece + " " + layer + ": every layer as long as the loop, so that they stay together");
        SoundDef def = SoundFiles.read(ASSETS, sound);
        assertEquals("music", def.category(), "its volume is the music's");
        assertTrue(def.loop());
      }
    }
    // Every layer of music the game has belongs to a piece a level can choose.
    for (Sound sound : Sound.values()) {
      if (MusicSynth.isMusic(sound)) {
        assertTrue(LevelDef.MUSIC.contains(MusicSynth.piece(sound)), sound.id());
        assertTrue(MusicDef.LAYERS.contains(MusicSynth.layer(sound)), sound.id());
      }
    }
  }

  /** A sound with its parameters, for planting faults. */
  private static SoundDef tone(
      String wave, double frequency, double attack, double release, double volume, boolean loop) {
    return new SoundDef(
        1, "planted", "effect", 5, wave, frequency, frequency, 0, attack, 0, 1, release, 1.0,
        volume, loop);
  }

  private static void assertCaught(List<String> problems, String expected) {
    assertTrue(
        problems.stream().anyMatch(p -> p.contains(expected)),
        "expected '" + expected + "' among " + problems);
  }

  @Test
  void theCheckFindsEachFaultPlantedInASound() {
    // A sound that passes, to show the faults below are what the check finds.
    SoundDef good = tone("sine", 440, 0.01, 0.1, 0.5, false);
    assertEquals(List.of(), SoundCheck.problems("good", SoundSynth.wav(good), 1.0, false));
    SoundDef goodLoop = tone("sine", 110, 0, 0, 0.5, true);
    assertEquals(List.of(), SoundCheck.problems("loop", SoundSynth.wav(goodLoop), 1.0, true));

    // Too loud: the synthesis clips it at full scale.
    assertCaught(
        SoundCheck.problems(
            "loud", SoundSynth.wav(tone("sine", 440, 0.01, 0.1, 1.5, false)), 1, false),
        "loud: peak");
    // Off zero: every sample raised.
    short[] raised = SoundSynth.samples(good);
    for (int i = 0; i < raised.length; i++) {
      raised[i] = (short) (raised[i] + 2000);
    }
    assertCaught(SoundCheck.problems("raised", SoundSynth.wav(raised), 1, false), "offset");
    // A loop that does not end where it starts: 110.25 cycles in its second.
    assertCaught(
        SoundCheck.problems("seam", SoundSynth.wav(tone("sine", 110.25, 0, 0, 0.5, true)), 1, true),
        "clicks where the loop starts again");
    // A sound that plays once and starts or ends at full strength.
    assertCaught(
        SoundCheck.problems(
            "sharp", SoundSynth.wav(tone("saw", 440, 0, 0.1, 0.5, false)), 1, false),
        "clicks at its start");
    assertCaught(
        SoundCheck.problems(
            "cut", SoundSynth.wav(tone("square", 440, 0.01, 0, 0.5, false)), 1, false),
        "clicks at its end");
    // Not the length its parameters give.
    assertCaught(SoundCheck.problems("long", SoundSynth.wav(good), 0.5, false), "samples");
    // Another rate, two channels, other bits.
    byte[] rate = SoundSynth.wav(good);
    rate[24] = 0x44;
    rate[25] = (byte) 0xac;
    assertCaught(SoundCheck.problems("rate", rate, 1, false), "samples a second");
    byte[] stereo = SoundSynth.wav(good);
    stereo[22] = 2;
    assertCaught(SoundCheck.problems("stereo", stereo, 1, false), "not mono");
    byte[] bits = SoundSynth.wav(good);
    bits[34] = 8;
    assertCaught(SoundCheck.problems("bits", bits, 1, false), "not 16");
    byte[] notWav = SoundSynth.wav(good);
    notWav[8] = 'X';
    assertCaught(SoundCheck.problems("text", notWav, 1, false), "not a WAV file");
  }
}
