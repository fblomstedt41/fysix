package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.clientcore.internal.AudioValues;
import net.force2dev.fysix2.clientcore.internal.MusicMood;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The music (FX_R15.06, docs/adr/0101): three layers of a piece that follow the situation, calm,
 * tension and battle; the piece the level chooses; a mission that changes it; and the music's own
 * volume.
 */
class MusicTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static final double FRAME = 1.0 / 60;

  private static final MusicMood.Situation QUIET = new MusicMood.Situation(false, false);

  private static final MusicMood.Situation NEAR = new MusicMood.Situation(true, false);

  private static final MusicMood.Situation FIGHT = new MusicMood.Situation(true, true);

  /** Lets time pass in frames, in the same situation. */
  private static void pass(MusicMood mood, MusicMood.Situation situation, double seconds) {
    for (int f = 0; f < Math.round(seconds / FRAME); f++) {
      mood.update(situation, FRAME);
    }
  }

  @Test
  @Krav("FX_R15.06")
  void theLayersFollowTheSituationCalmTensionBattleAndBackWithTheClockOfTheCaller() {
    AudioValues values = AudioTest.values();
    MusicMood mood = new MusicMood(values);
    assertEquals(MusicDef.CALM, mood.layer());
    assertEquals(1, mood.volume(MusicDef.CALM), "the calm layer is always heard");
    assertEquals(0, mood.volume(MusicDef.TENSION));
    assertEquals(0, mood.volume(MusicDef.BATTLE));
    // An enemy comes near: the tension comes in, over the fade.
    mood.update(NEAR, FRAME);
    assertEquals(MusicDef.TENSION, mood.layer());
    assertTrue(mood.volume(MusicDef.TENSION) > 0 && mood.volume(MusicDef.TENSION) < 0.1);
    pass(mood, NEAR, values.musicFade());
    assertEquals(1, mood.volume(MusicDef.TENSION), 1e-9);
    assertEquals(0, mood.volume(MusicDef.BATTLE));
    // Shots fly: the battle comes in over the other two.
    pass(mood, FIGHT, values.musicFade());
    assertEquals(MusicDef.BATTLE, mood.layer());
    assertEquals(1, mood.volume(MusicDef.BATTLE), 1e-9);
    assertEquals(1, mood.volume(MusicDef.TENSION), 1e-9);
    assertEquals(1, mood.volume(MusicDef.CALM), 1e-9);
    // The fight stops, the enemy stays near: the battle holds a while, then goes.
    pass(mood, NEAR, values.battleHold() - 0.1);
    assertEquals(MusicDef.BATTLE, mood.layer(), "held");
    assertEquals(1, mood.volume(MusicDef.BATTLE), 1e-9, "heard in full while held");
    pass(mood, NEAR, 0.2 + values.musicFade());
    assertEquals(MusicDef.TENSION, mood.layer());
    assertEquals(0, mood.volume(MusicDef.BATTLE), 1e-9);
    // The enemy goes: the tension holds a while, then goes too.
    pass(mood, QUIET, values.tensionHold() - 0.1);
    assertEquals(MusicDef.TENSION, mood.layer());
    assertEquals(1, mood.volume(MusicDef.TENSION), 1e-9);
    pass(mood, QUIET, 0.2 + values.musicFade());
    assertEquals(MusicDef.CALM, mood.layer());
    assertEquals(0, mood.volume(MusicDef.TENSION), 1e-9);
    // No time, no change: the mood reads no clock of its own.
    MusicMood still = new MusicMood(values);
    for (int i = 0; i < 1000; i++) {
      still.update(FIGHT, 0);
    }
    assertEquals(0, still.volume(MusicDef.BATTLE), "the layer comes in with the caller's time");
  }

  @Test
  @Krav("FX_R15.06")
  void aFightBringsTheTensionToo() {
    AudioValues values = AudioTest.values();
    MusicMood mood = new MusicMood(values);
    MusicMood.Situation fightAlone = new MusicMood.Situation(false, true);
    mood.update(fightAlone, FRAME);
    assertEquals(MusicDef.BATTLE, mood.layer());
    assertTrue(mood.volume(MusicDef.TENSION) > 0, "the tension comes in with the battle");
    pass(mood, fightAlone, values.musicFade());
    assertEquals(1, mood.volume(MusicDef.TENSION), 1e-9);
    assertEquals(1, mood.volume(MusicDef.BATTLE), 1e-9);
  }

  /** A ship at a point, at rest. */
  private static ShipState at(double x, double y) {
    return new ShipState(x, y, 0, 0, 0, 0, 0, 10, false);
  }

  /** A ship's status with another team, or destroyed. */
  static ShipStatus status(ShipStatus base, int team, boolean destroyed) {
    return new ShipStatus(
        base.hull(),
        base.shield(),
        base.energy(),
        base.fuel(),
        destroyed,
        team,
        base.lives(),
        base.respawnIn(),
        base.invulnerable(),
        base.afterburner(),
        base.braking(),
        base.ability(),
        base.rounds(),
        base.mass(),
        base.acceleration(),
        base.massChange(),
        base.sizeChange(),
        base.changeLeft(),
        base.abilityCharge());
  }

  /** A duel's world with player 1 at the origin and the other ship at a distance to the right. */
  private static WorldView pair(
      GameViewTest.Duel duel, double distance, int otherTeam, boolean otherDestroyed) {
    WorldView base = duel.sim.view();
    return new AlteredWorld(base)
        .answer("ship", a -> (int) a[0] == 0 ? at(1000, 1000) : at(1000 + distance, 1000))
        .answer(
            "status",
            a ->
                (int) a[0] == 0
                    ? status(base.status(0), 0, false)
                    : status(base.status(1), otherTeam, otherDestroyed))
        .view();
  }

  @Test
  @Krav("FX_R15.06")
  void theSituationIsReadFromTheWorldEnemiesNearShotsAndDamage() {
    AudioValues values = AudioTest.values();
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 2);
    double near = values.enemyNear() * 0.8;
    double far = values.enemyNear() * 1.2;
    assertEquals(
        NEAR.enemyNear(),
        MusicMood.situation(pair(duel, near, 1, false), List.of(), 1, values).enemyNear());
    assertFalse(MusicMood.situation(pair(duel, far, 1, false), List.of(), 1, values).enemyNear());
    assertFalse(
        MusicMood.situation(pair(duel, near, 0, false), List.of(), 1, values).enemyNear(),
        "a ship of the player's own team is no enemy");
    assertFalse(
        MusicMood.situation(pair(duel, near, 1, true), List.of(), 1, values).enemyNear(),
        "nor a destroyed one");
    // Two players of other teams on one screen: each is the other's enemy.
    assertTrue(MusicMood.situation(pair(duel, near, 1, false), List.of(), 2, values).enemyNear());
    WorldView alone = pair(duel, far, 1, false);
    double close = values.fightNear() * 0.5;
    assertTrue(
        MusicMood.situation(
                alone, List.of(new SimEvent.Fired(1, 1, "cannon", 1000 + close, 1000)), 1, values)
            .fight(),
        "a shot near a player");
    assertFalse(
        MusicMood.situation(
                alone,
                List.of(new SimEvent.Fired(1, 1, "cannon", 1000 + values.fightNear() * 2, 1000)),
                1,
                values)
            .fight(),
        "not a shot far away");
    assertTrue(
        MusicMood.situation(
                alone,
                List.of(new SimEvent.Damaged(1, 0, 1, SimEvent.DamageCause.SHOT, 5, 0, 1000, 1000)),
                1,
                values)
            .fight(),
        "a player hit");
    assertFalse(
        MusicMood.situation(
                alone,
                List.of(new SimEvent.Damaged(1, 1, 0, SimEvent.DamageCause.SHOT, 5, 0, 1000, 1000)),
                1,
                values)
            .fight(),
        "the computer's ship hit is no fight of the player's");
    assertTrue(
        MusicMood.situation(
                alone,
                List.of(new SimEvent.Exploded(1, 1000 + close, 1000, 2000, 800, 60, 1000)),
                1,
                values)
            .fight(),
        "an explosion near");
  }

  private static AudioDirector director(AudioTest.Recorder port, SettingsDef settings) {
    return new AudioDirector(
        port,
        AudioTest.sounds(),
        AudioTest.tuning(),
        AudioTest.values(),
        settings,
        System.getLogger("t"));
  }

  private static AudioTest.Recorder.Call last(AudioTest.Recorder port, Sound sound) {
    AudioTest.Recorder.Call last = null;
    for (AudioTest.Recorder.Call call : port.calls) {
      if (call.sound() == sound) {
        last = call;
      }
    }
    return last;
  }

  @Test
  @Krav("FX_R15.06")
  void theLevelsPiecePlaysItsThreeLayersTogetherAndTheFightBringsThemIn() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 2);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port, AudioTest.volumes(1, 1));
    audio.match(1, "drift", Double.POSITIVE_INFINITY);
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(1000, 1000, 1000));
    WorldView apart = pair(duel, 5000, 1, false);
    audio.update(apart, List.of(), camera, FRAME);
    List<Sound> layers =
        List.of(Sound.MUSIC_DRIFT_CALM, Sound.MUSIC_DRIFT_TENSION, Sound.MUSIC_DRIFT_BATTLE);
    for (Sound layer : layers) {
      AudioTest.Recorder.Call start = last(port, layer);
      assertEquals("play", start.what(), layer + " started with the match");
      assertTrue(start.loop(), "and loops");
      assertEquals(0f, start.pan(), "from no side");
    }
    // All three start in the same frame, so that they loop together; only the calm one is heard.
    List<Integer> starts = layers.stream().map(l -> port.calls.indexOf(last(port, l))).toList();
    assertEquals(2, starts.get(2) - starts.get(0), "one after the other: " + starts);
    double music = AudioTest.volumes(1, 1).volumeAll() * AudioTest.volumes(1, 1).volumeMusic();
    assertEquals(music, last(port, Sound.MUSIC_DRIFT_CALM).volume(), 1e-6);
    assertEquals(0f, last(port, Sound.MUSIC_DRIFT_TENSION).volume());
    assertEquals(0f, last(port, Sound.MUSIC_DRIFT_BATTLE).volume());
    // The enemy comes close and fires: tension and battle come in.
    WorldView close = pair(duel, 300, 1, false);
    for (int f = 0; f < 3 * 60; f++) {
      audio.update(close, List.of(new SimEvent.Fired(1, 1, "cannon", 1300, 1000)), camera, FRAME);
    }
    assertEquals(music, last(port, Sound.MUSIC_DRIFT_TENSION).volume(), 1e-6);
    assertEquals(music, last(port, Sound.MUSIC_DRIFT_BATTLE).volume(), 1e-6);
    assertEquals(
        1,
        port.played().stream().filter(s -> s == Sound.MUSIC_DRIFT_BATTLE).count(),
        "the layers were never started again: they keep their place in the loop");
    // The music is outside the 32 voices of the effects (FX_R15.08).
    assertTrue(audio.playing() <= AudioDirector.VOICES);
  }

  @Test
  @Krav({"FX_R15.07", "FX_R16.06"})
  void theVolumeOfTheMusicSetsTheMusicAndOnlyTheMusic() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    SettingsDef s = InputMapperTest.shipped();
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(1000, 1000, 1000));
    float[][] heard = new float[2][];
    double[] music = {1.0, 0.25};
    for (int i = 0; i < 2; i++) {
      SettingsDef settings =
          new SettingsDef(
              s.formatVersion(),
              s.players(),
              1.0,
              1.0,
              music[i],
              1.0,
              s.fullscreen(),
              s.vsync(),
              s.effects(),
              s.predictedPath(),
              s.autoZoom(),
              s.zoom(),
              s.splitScreen(),
              s.language(),
              s.textScale());
      AudioTest.Recorder port = new AudioTest.Recorder();
      AudioDirector audio = director(port, settings);
      audio.match(1, "orbit", Double.POSITIVE_INFINITY);
      audio.update(duel.sim.view(), List.of(), camera, FRAME);
      heard[i] =
          new float[] {
            last(port, Sound.MUSIC_ORBIT_CALM).volume(), last(port, Sound.ENGINE).volume()
          };
    }
    assertEquals(heard[0][0] * 0.25, heard[1][0], 1e-6, "the music a quarter as loud");
    assertEquals(heard[0][1], heard[1][1], 1e-6, "the engine as loud as before");
    // And a change of the setting is heard at once, in the music that plays.
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port, AudioTest.volumes(1, 1));
    audio.match(1, "orbit", Double.POSITIVE_INFINITY);
    audio.update(duel.sim.view(), List.of(), camera, FRAME);
    float before = last(port, Sound.MUSIC_ORBIT_CALM).volume();
    SettingsDef quieter =
        new SettingsDef(
            s.formatVersion(),
            s.players(),
            1.0,
            1.0,
            0.5,
            1.0,
            s.fullscreen(),
            s.vsync(),
            s.effects(),
            s.predictedPath(),
            s.autoZoom(),
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale());
    audio.settings(quieter);
    audio.update(duel.sim.view(), List.of(), camera, FRAME);
    assertEquals(
        before * 0.5 / AudioTest.volumes(1, 1).volumeMusic(),
        last(port, Sound.MUSIC_ORBIT_CALM).volume(),
        1e-6);
  }

  @Test
  @Krav({"FX_R10.04.32", "FX_R10.04", "FX_R15.06"})
  void aMissionChangesTheMusicOrSilencesItAndPlaysASoundOnce() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port, AudioTest.volumes(1, 1));
    audio.match(1, "drift", Double.POSITIVE_INFINITY);
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(1000, 1000, 1000));
    WorldView view = duel.sim.view();
    audio.update(view, List.of(), camera, FRAME);
    assertEquals("drift", audio.music());
    audio.update(view, List.of(new SimEvent.MissionSound(2, "pursuit", true)), camera, FRAME);
    assertEquals("pursuit", audio.music());
    assertTrue(port.played().contains(Sound.MUSIC_PURSUIT_CALM), port.played().toString());
    // The old piece fades out over the fade and then stops; the new one is heard at once.
    for (int f = 0; f < Math.round(AudioTest.values().musicFade() / FRAME) + 2; f++) {
      audio.update(view, List.of(), camera, FRAME);
    }
    for (Sound layer :
        List.of(Sound.MUSIC_DRIFT_CALM, Sound.MUSIC_DRIFT_TENSION, Sound.MUSIC_DRIFT_BATTLE)) {
      assertEquals("stop", last(port, layer).what(), layer.id());
    }
    assertEquals("change", last(port, Sound.MUSIC_PURSUIT_CALM).what());
    // A piece the game lacks changes nothing; "none" silences the music.
    audio.update(view, List.of(new SimEvent.MissionSound(3, "waltz", true)), camera, FRAME);
    assertEquals("pursuit", audio.music());
    audio.update(view, List.of(new SimEvent.MissionSound(4, "none", true)), camera, FRAME);
    for (int f = 0; f < Math.round(AudioTest.values().musicFade() / FRAME) + 2; f++) {
      audio.update(view, List.of(), camera, FRAME);
    }
    assertEquals("stop", last(port, Sound.MUSIC_PURSUIT_CALM).what());
    assertEquals(LevelDef.MUSIC_NONE, audio.music());
    // A sound is played once; a loop, such as the gravity tone, is none a mission plays.
    port.calls.clear();
    audio.update(
        view,
        List.of(
            new SimEvent.MissionSound(5, "thump", false),
            new SimEvent.MissionSound(5, "gravity", false),
            new SimEvent.MissionSound(5, "music-drift-calm", false)),
        camera,
        FRAME);
    assertEquals(List.of(Sound.THUMP), port.played());
  }

  /** A level as the game ships it, saved again in the current version naming its music. */
  private static byte[] withMusic(String path, String music) throws IOException {
    LevelDef level;
    try (var in = Files.newInputStream(ASSETS.resolve(path))) {
      level = Formats.readLevel(in, path);
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level, out);
    String json = out.toString(java.nio.charset.StandardCharsets.UTF_8);
    assertTrue(json.contains("\"music\" : \"orbit\""), "an older level is played to orbit");
    return json.replace("\"music\" : \"orbit\"", "\"music\" : \"" + music + "\"")
        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R15.06")
  void theLevelChoosesTheMusicTheGamePlays() throws IOException {
    for (String music : List.of("pursuit", "none", "drift")) {
      AudioTest.Recorder port = new AudioTest.Recorder();
      GameSessionTest.Game game =
          new GameSessionTest.Game(
              Map.of("levels/tvillingarna.json", withMusic("levels/tvillingarna.json", music)),
              InputMapperTest.shipped(),
              System.getLogger("test"),
              new MemoryHome(),
              port);
      game.press("Enter");
      game.select("Starta");
      game.press("Enter");
      assertTrue(game.session.matchVisible());
      for (int f = 0; f < 10; f++) {
        game.session.frame(GameSessionTest.FRAME);
      }
      List<String> heard =
          port.played().stream()
              .filter(s -> s.id().startsWith("music-"))
              .map(Sound::id)
              .distinct()
              .toList();
      if (music.equals("none")) {
        assertEquals(List.of(), heard);
      } else {
        assertEquals(
            List.of(
                "music-" + music + "-calm",
                "music-" + music + "-tension",
                "music-" + music + "-battle"),
            heard);
      }
    }
    // A level the game ships in an older version is played to the standard piece.
    assertEquals(LevelDef.MUSIC_DEFAULT, "orbit");
    SoundDef calm = AudioTest.sounds().get(Sound.MUSIC_ORBIT_CALM);
    assertEquals("music", calm.category());
  }
}
