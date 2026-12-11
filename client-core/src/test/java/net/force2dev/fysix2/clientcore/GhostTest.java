package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.Ghost;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ghost of the best lap in a race (FX_R09.06, docs/adr/0106): the lap kept as it is flown, the
 * best time's ghost shown where its ship was at the same moment, faint and in the player's colour,
 * and the setting that shows it. The simulation never sees a ghost.
 */
class GhostTest {

  private static final int W = 1280;
  private static final int H = 720;

  /** A race on the level round the planet, flown by one player with full thrust and a turn. */
  private static GameViewTest.Duel race() {
    LevelDef level = GameViewTest.read("levels/runt-planeten.json", Formats::readLevel);
    TuningSet tuning = GameViewTest.read("data/tuning.json", Formats::readTuning);
    ShipDef fighter = GameViewTest.read("data/ships/fighter.json", Formats::readShip);
    WeaponDef cannon = GameViewTest.read("data/weapons/cannon.json", Formats::readWeapon);
    RuleSet modern = GameViewTest.read("data/rules/modern.json", Formats::readRules);
    GameViewTest.Duel duel =
        new GameViewTest.Duel(
            new MatchSetup(
                level,
                tuning,
                modern,
                List.of(
                    cannon,
                    GameViewTest.read("data/weapons/bomb.json", Formats::readWeapon),
                    GameViewTest.read("data/weapons/shrapnel.json", Formats::readWeapon)),
                List.of(new Pilot(fighter, 0, 3, Ability.AFTERBURNER)),
                0L,
                MatchSetup.RACE,
                List.of()));
    duel.controls.set(0, new PlayerInput(0.3f, 1f, 0, Float.NaN));
    return duel;
  }

  /** The middle of the first closed outline in a colour at a strength, or null. */
  private static float[] outline(GamePane pane, Palette colour, float strength) {
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.colour() == colour
          && line.strength() == strength) {
        float x = 0;
        float y = 0;
        for (int i = 0; i < line.size(); i++) {
          x += line.x(i) / line.size();
          y += line.y(i) / line.size();
        }
        return new float[] {x, y};
      }
    }
    return null;
  }

  @Test
  @Krav("FX_R09.06")
  void theLapIsKeptAsItIsFlownTenTimesASecondWhereTheShipWas() {
    GameViewTest.Duel duel = race();
    List<double[]> flown = new ArrayList<>();
    for (int f = 0; f < 120; f++) {
      duel.frames(1);
      var ship = duel.sim.view().ship(0);
      flown.add(new double[] {duel.sim.tick() * SimConstants.TICK_SECONDS, ship.x(), ship.y()});
    }
    List<RecordsDef.Sample> lap = duel.view.ghost().lap(0);
    // Two seconds, a moment each tenth of a second, the last within a frame of the end.
    assertTrue(lap.size() >= 19 && lap.size() <= 21, "moments: " + lap.size());
    for (int i = 1; i < lap.size(); i++) {
      double gap = lap.get(i).t() - lap.get(i - 1).t();
      assertTrue(gap >= 0.1 - 1e-9 && gap < 0.1 + 2 * SimConstants.TICK_SECONDS + 1e-9, "" + gap);
    }
    // Each moment is where the ship was then.
    for (RecordsDef.Sample sample : lap) {
      double[] then =
          flown.stream().filter(p -> Math.abs(p[0] - sample.t()) < 1e-9).findFirst().orElseThrow();
      assertEquals(then[1], sample.x(), 1e-9);
      assertEquals(then[2], sample.y(), 1e-9);
    }
  }

  @Test
  @Krav("FX_R09.06")
  void theGhostIsWhereTheBestLapsShipWasAtTheSameMomentFaintInThePlayersColour() {
    GameViewTest.Duel first = race();
    first.frames(150);
    List<RecordsDef.Sample> lap = first.view.ghost().lap(0);
    // The same race flown again, the same way, with the first one's ghost: the ghost is on the
    // ship all the way.
    GameViewTest.Duel again = race();
    again.view.ghost().show(0, lap);
    for (int f = 0; f < 140; f++) {
      again.frames(1);
      GamePane pane = again.view.panes(again.sim.view(), 0, W, H).get(0);
      float[] ghost = outline(pane, Palette.MINT, 0.3f);
      float[] ship = outline(pane, Palette.MINT, 1f);
      assertTrue(ghost != null && ship != null, "frame " + f);
      assertEquals(ship[0], ghost[0], 3, "frame " + f);
      assertEquals(ship[1], ghost[1], 3, "frame " + f);
    }
    // Past the lap's end it is gone.
    again.frames(30);
    assertNull(outline(again.view.panes(again.sim.view(), 0, W, H).get(0), Palette.MINT, 0.3f));
    // Without a ghost shown, none is drawn.
    GameViewTest.Duel none = race();
    none.frames(10);
    assertNull(outline(none.view.panes(none.sim.view(), 0, W, H).get(0), Palette.MINT, 0.3f));
  }

  @Test
  @Krav("FX_R09.06")
  void betweenTwoMomentsTheGhostGoesStraightAndTurnsTheShorterWay() {
    List<RecordsDef.Sample> lap =
        List.of(
            new RecordsDef.Sample(1, 0, 0, 3.0),
            new RecordsDef.Sample(2, 10, 20, -3.0),
            new RecordsDef.Sample(3, 10, 20, -3.0));
    assertArrayEquals(new double[] {0, 0, 3.0}, Ghost.at(lap, 0.5), 1e-12, "waits at the start");
    double[] half = Ghost.at(lap, 1.5);
    assertEquals(5, half[0], 1e-12);
    assertEquals(10, half[1], 1e-12);
    // From 3 to -3 radians the shorter way is through π, not through 0.
    assertEquals(Math.PI, Math.IEEEremainder(half[2], 2 * Math.PI), 0.3);
    assertNull(Ghost.at(lap, 3.01), "finished");
    assertNull(Ghost.at(List.of(), 0));
  }

  @Test
  @Krav({"FX_R09.06", "FX_R19.09"})
  void aRaceShowsTheBestTimesGhostWhenTheSettingSaysSoAndTheSettingIsKept() {
    String saved =
        "{ \"formatVersion\": 2, \"records\": [ { \"level\": \"levels/runt-planeten.json\","
            + " \"mode\": \"race\", \"rules\": \"modern\", \"changedRules\": false,"
            + " \"seconds\": 99.5 } ], \"ghosts\": [ { \"profile\": \"\", \"level\":"
            + " \"levels/runt-planeten.json\", \"mode\": \"race\", \"rules\": \"modern\","
            + " \"seconds\": 99.5, \"lap\": [ { \"t\": 0, \"x\": 1100, \"y\": 2700, \"heading\":"
            + " 0 }, { \"t\": 100, \"x\": 1100, \"y\": 2700, \"heading\": 0 } ] } ] }";
    for (boolean shown : List.of(true, false)) {
      MemoryHome home = new MemoryHome();
      home.files.put("rekord.json", saved.getBytes(StandardCharsets.UTF_8));
      SettingsDef settings = withGhost(InputMapperTest.shipped(), shown);
      GameSessionTest.Game game =
          new GameSessionTest.Game(java.util.Map.of(), settings, System.getLogger("test"), home);
      game.press("Enter");
      game.select("Läge");
      game.press("Right");
      game.select("Starta");
      game.press("Enter");
      for (int f = 0; f < 10; f++) {
        game.session.frame(1.0 / 60);
      }
      boolean drawn = false;
      for (GamePane pane : game.session.panes(W, H)) {
        drawn |= outline(pane, Palette.MINT, 0.3f) != null;
      }
      assertEquals(shown, drawn, "ghost shown: " + shown);
    }
    // The settings' row turns it off, and the file keeps it.
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Skugga i lopp");
    assertEquals("på", game.value("Skugga i lopp"));
    game.press("Right");
    assertEquals("av", game.value("Skugga i lopp"));
    assertEquals(false, game.session.settings().ghost());
    game.press("Escape");
    SettingsDef kept = game.saved.get(game.saved.size() - 1);
    assertEquals(false, kept.ghost(), "read back from the player's files");
    assertEquals(FormatVersion.SETTINGS, kept.formatVersion());
  }

  /**
   * A race level of one gate straight ahead of the start, in place of Runt planeten: a person who
   * holds the engine on finishes it.
   */
  private static byte[] straightRace() {
    List<net.force2dev.fysix2.format.api.SpawnDef> spawns = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      spawns.add(new net.force2dev.fysix2.format.api.SpawnDef(1000, 800 + 200 * i, 0));
    }
    LevelDef straight =
        new LevelDef(
            FormatVersion.LEVEL,
            "Rakt fram",
            4000,
            2000,
            List.of(),
            List.of(),
            List.of(),
            spawns,
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_PLENTY,
            List.of("race"),
            "none",
            LevelDef.DEFAULT_MIN_VIEW,
            LevelDef.DEFAULT_MAX_VIEW,
            List.of(),
            List.of(),
            List.of(),
            List.of(new net.force2dev.fysix2.format.api.GateDef("mål", 1, 1700, 1000, 0, 1200)));
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    Formats.writeLevel(straight, out);
    return out.toByteArray();
  }

  /** Starts a race on the straight level from the menu, player 1 alone, a person. */
  private static GameSessionTest.Game raceAlone(MemoryHome home) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("levels/runt-planeten.json", straightRace()),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            home);
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.selectNth("Spelare 2", 1);
    for (int i = 0; i < 4 && !game.value("Spelare 2").equals("ingen"); i++) {
      game.press("Right");
    }
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    return game;
  }

  /** Starts a race on the straight level from the menu, player 1 alone, seated as a profile. */
  private static GameSessionTest.Game raceAs(MemoryHome home, String profile) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("levels/runt-planeten.json", straightRace()),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            home);
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.selectNth("Spelare 1", 1);
    for (int i = 0; i < 6 && !game.value("Spelare 1").equals(profile); i++) {
      game.press("Right");
    }
    assertEquals(profile, game.value("Spelare 1"));
    game.selectNth("Spelare 2", 1);
    for (int i = 0; i < 4 && !game.value("Spelare 2").equals("ingen"); i++) {
      game.press("Right");
    }
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    return game;
  }

  /** How far ahead of the ship, along x on the screen, the ghost is drawn; NaN when none is. */
  private static float ghostAhead(GameSessionTest.Game game) {
    for (GamePane pane : game.session.panes(W, H)) {
      float[] ghost = outline(pane, Palette.MINT, 0.3f);
      float[] ship = outline(pane, Palette.MINT, 1f);
      if (ghost != null && ship != null) {
        return ghost[0] - ship[0];
      }
    }
    return Float.NaN;
  }

  @Test
  @Krav("FX_R09.06")
  void eachProfileRacesTheGhostOfItsOwnBestLap() {
    // The customer's answer of 2026-12-11 (docs/adr/0107, answer 3): one ghost per profile.
    MemoryHome home = new MemoryHome();
    List<net.force2dev.fysix2.format.api.ProfilesDef.Profile> profiles = new ArrayList<>();
    for (String name : List.of("Ada", "Bo")) {
      profiles.add(
          new net.force2dev.fysix2.format.api.ProfilesDef.Profile(
              name,
              "green",
              InputMapperTest.shipped().players().get(0),
              net.force2dev.fysix2.format.api.ProfilesDef.Stats.NONE));
    }
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    Formats.writeProfiles(
        new net.force2dev.fysix2.format.api.ProfilesDef(FormatVersion.PROFILES, profiles), out);
    home.files.put("profiler.json", out.toByteArray());
    // Ada flies at once; Bo waits two seconds at the start, then flies the same way, slower.
    for (String name : List.of("Ada", "Bo")) {
      GameSessionTest.Game game = raceAs(home, name);
      for (int f = 0; f < (name.equals("Bo") ? 120 : 0); f++) {
        game.session.frame(1.0 / 60);
      }
      game.session.input().keyDown("Up");
      game.playUntilResults(30);
      game.session.input().keyUp("Up");
    }
    // The best time is still the computer's: Ada's.
    RecordsDef records =
        Formats.readRecords(
            new java.io.ByteArrayInputStream(home.files.get("rekord.json")), "rekord.json");
    assertEquals(1, records.records().size());
    // Each next race, standing still at the start for a second and a half, shows its profile's
    // own lap: Bo's ghost still waits where he does, Ada's has left.
    for (String name : List.of("Bo", "Ada")) {
      GameSessionTest.Game game = raceAs(home, name);
      for (int f = 0; f < 90; f++) {
        game.session.frame(1.0 / 60);
      }
      float ahead = ghostAhead(game);
      assertTrue(!Float.isNaN(ahead), name + "'s race shows a ghost");
      if (name.equals("Bo")) {
        assertEquals(0, ahead, 3, "Bo races his own lap, which waited");
      } else {
        assertTrue(ahead > 10, "Ada races her own lap, which left at once: " + ahead);
      }
    }
  }

  @Test
  @Krav("FX_R09.06")
  void aPersonsFinishedLapIsKeptAsTheBestTimesGhostAndShownInTheNextRace() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game first = raceAlone(home);
    assertTrue(first.session.view().race(0).gates() > 0, "a race");
    first.session.input().keyDown("Up");
    first.playUntilResults(30);
    first.session.input().keyUp("Up");
    byte[] records = home.files.get("rekord.json");
    assertTrue(records != null, "the best time is written");
    RecordsDef.Ghost best =
        Formats.readRecords(new java.io.ByteArrayInputStream(records), "rekord.json")
            .ghosts()
            .get(0);
    assertEquals("", best.profile(), "a person without a profile");
    assertTrue(best.lap().size() >= 5, "the lap is kept: " + best.lap().size());
    RecordsDef.Sample start = best.lap().get(0);
    assertEquals(1000, start.x(), 5, "from the start point");
    // The next race shows it, faint in player 1's colour.
    GameSessionTest.Game next = raceAlone(home);
    boolean drawn = false;
    for (int f = 0; f < 10; f++) {
      next.session.frame(1.0 / 60);
    }
    for (GamePane pane : next.session.panes(W, H)) {
      drawn |= outline(pane, Palette.MINT, 0.3f) != null;
    }
    assertTrue(drawn, "the ghost of the lap just flown");
  }

  private static SettingsDef withGhost(SettingsDef s, boolean ghost) {
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        s.distortion(),
        s.shake(),
        s.flashes(),
        s.particles(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale(),
        s.colourVision(),
        s.fewerFlashes(),
        ghost,
        s.grid(),
        s.toggleThrust(),
        s.toggleAbility());
  }
}
