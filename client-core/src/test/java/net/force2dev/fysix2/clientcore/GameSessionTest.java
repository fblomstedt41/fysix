package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The game's menus and flow, played by script without a window (W3). */
class GameSessionTest {

  static final double FRAME = 1.0 / 60;

  /** The menus in the game's first language. */
  private static final net.force2dev.fysix2.clientcore.internal.Texts SWEDISH =
      ClientFixtures.texts("sv");

  /**
   * A game opened on the shipped files, with keys pressed as a player would press them. Its
   * campaign is the test campaign unless the test asks for the shipped one ({@link #file}, {@link
   * #shipped}).
   */
  static final class Game {
    final List<net.force2dev.fysix2.session.api.Replay> recordings = new ArrayList<>();
    final MemoryHome home;
    final GameSession session;

    /** The settings saved each time they were saved, read back from the player's files. */
    final List<SettingsDef> saved = new ArrayList<>();

    Game(String missing) {
      this(
          java.util.Map.of(missing, new byte[0]),
          InputMapperTest.shipped(),
          System.getLogger("test"));
    }

    /** A game whose files are the shipped ones, but for those replaced; an empty one is missing. */
    Game(java.util.Map<String, byte[]> replaced, SettingsDef settings, System.Logger logger) {
      this(replaced, settings, logger, new MemoryHome());
    }

    /**
     * A game with the player's own files given; the settings, when given, are put among them as if
     * saved by an earlier run.
     */
    Game(
        java.util.Map<String, byte[]> replaced,
        SettingsDef settings,
        System.Logger logger,
        MemoryHome home) {
      this(replaced, settings, logger, home, AudioPort.SILENT);
    }

    /** The same, with the game's sounds played on a port of the test's. */
    Game(
        java.util.Map<String, byte[]> replaced,
        SettingsDef settings,
        System.Logger logger,
        MemoryHome home,
        AudioPort audio) {
      this.home = home;
      if (settings != null && !home.files.containsKey("settings.json")) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        net.force2dev.fysix2.format.api.Formats.writeSettings(settings, out);
        home.files.put("settings.json", out.toByteArray());
      }
      session =
          GameSession.open(
              path -> {
                byte[] file = file(replaced, path);
                return file != null && file.length == 0 ? null : file;
              },
              new GameSession.Environment(logger, audio, "test-build", recordings::add, home));
    }

    Game() {
      this("");
    }

    void press(String key) {
      session.input().keyDown(key);
      session.frame(FRAME);
      session.input().keyUp(key);
      session.frame(FRAME);
      for (; seen < home.written.size(); seen++) {
        if (home.written.get(seen).equals("settings.json")) {
          saved.add(
              net.force2dev.fysix2.format.api.Formats.readSettings(
                  new java.io.ByteArrayInputStream(home.files.get("settings.json")),
                  "settings.json"));
        }
      }
    }

    private int seen;

    MenuScreen menu() {
      return session.menu();
    }

    String selected() {
      MenuScreen menu = menu();
      return menu.rows().get(menu.selected()).label();
    }

    String value(String label) {
      for (MenuRow row : menu().rows()) {
        if (row.label().equals(label)) {
          return row.value();
        }
      }
      throw new AssertionError("no row " + label + " in " + menu().rows());
    }

    void select(String label) {
      for (int i = 0; i < 120 && !selected().equals(label); i++) {
        press("Down");
      }
      assertEquals(label, selected());
    }

    /** Selects the n-th row with this label, counting from 1. */
    void selectNth(String label, int n) {
      MenuScreen menu = menu();
      int seen = 0;
      int target = -1;
      for (int i = 0; i < menu.rows().size(); i++) {
        if (menu.rows().get(i).label().equals(label) && ++seen == n) {
          target = i;
        }
      }
      for (int i = 0; i < 40 && menu().selected() != target; i++) {
        press("Down");
      }
      assertEquals(target, menu().selected());
    }

    /** Runs the match until the results are shown, at most a number of seconds. */
    void playUntilResults(double seconds) {
      for (int f = 0; f < seconds * 60 && session.menu() == null; f++) {
        session.frame(FRAME);
      }
      assertNotNull(session.menu(), "the match ended within " + seconds + " s");
      // The results take no keys for their first moment.
      for (int f = 0; f < 100; f++) {
        session.frame(FRAME);
      }
    }
  }

  /** Sets up a duel against the bot, where player 1 has one life, and starts it. */
  private static void duelAgainstTheBot(Game game, String series) {
    game.press("Enter");
    assertEquals("Duell", game.menu().title());
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("bot Bruno, lätt", game.value("Spelare 2"));
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    assertEquals("1", game.menu().rows().get(game.menu().selected()).value());
    while (!game.value("Serie").equals(series)) {
      game.select("Serie");
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertNull(game.menu());
  }

  @Test
  @Krav({"FX_R16.04", "FX_R13.02", "FX_R12.13", "FX_R09.04", "FX_R09.01.01", "FX_R01.09"})
  void theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd() {
    Game game = new Game();
    MenuScreen main = game.menu();
    assertEquals("Fysix 2", main.title());
    assertEquals(
        List.of(
            "Spela",
            "Turnering",
            "Flyglabb",
            "Editor",
            "Inställningar",
            "Profiler",
            "Eftertexter",
            "Avsluta"),
        main.rows().stream().map(MenuRow::label).toList());
    assertTrue(main.rows().get(3).enabled(), "the editor is there (FX_R11.01)");
    duelAgainstTheBot(game, "en match");
    // Player 1 keeps its hands off; the bot hunts it down, and it has one life.
    game.playUntilResults(300);
    MenuScreen results = game.menu();
    assertEquals("Bruno (bot) vann", results.title());

    assertTrue(results.lines().get(1).startsWith("Spelare 1"), results.lines().toString());
    assertTrue(results.lines().get(2).startsWith("Bruno (bot)"), results.lines().toString());
    ResultsTableTest.assertColumns(results, "Spelare 1");
    ResultsTableTest.assertColumns(results, "Bruno (bot)");
    assertEquals(List.of("Till menyn"), results.rows().stream().map(MenuRow::label).toList());
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title());
    assertFalse(game.session.matchVisible());
    game.select("Avsluta");
    assertFalse(game.session.quitRequested());
    game.press("Enter");
    assertTrue(game.session.quitRequested());
  }

  @Test
  @Krav({"FX_R02.13", "FX_R16.05", "FX_R18.09"})
  void escapePausesAndWhilePausedNoGameTimePasses() {
    Game game = new Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 60; f++) {
      game.session.frame(FRAME);
    }
    long before = game.session.view().tick();
    assertTrue(before >= 110, "running: " + before);
    assertEquals(
        2,
        game.session.panes(1280, 720).get(0).hud().size()
            + game.session.panes(1280, 720).size()
            - 1);
    game.press("Escape");
    assertEquals("Paus", game.menu().title());
    for (var pane : game.session.panes(1280, 720)) {
      assertEquals(List.of(), pane.hud(), "the pause menu takes the displays' place");
      assertEquals(List.of(), pane.overlay().shapes(), "and the radar's");
    }
    long paused = game.session.view().tick();
    for (int f = 0; f < 300; f++) {
      game.session.frame(FRAME);
    }
    assertEquals(paused, game.session.view().tick(), "five seconds of pause, not a step");
    game.press("Escape");
    assertNull(game.menu(), "Escape again resumes");
    game.session.frame(FRAME);
    assertTrue(game.session.view().tick() > paused);
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title());
    assertFalse(game.session.matchVisible());
    assertEquals(1, game.recordings.size(), "a duel left before its end is recorded too");
  }

  @Test
  @Krav("FX_R13.03")
  void aSeriesGoesOnUntilSomeoneHasTheWinsNeeded() {
    Game game = new Game();
    duelAgainstTheBot(game, "först till 2");
    game.playUntilResults(300);
    assertEquals("Bruno (bot) vann", game.menu().title());
    assertEquals(
        List.of("Nästa match", "Till menyn"),
        game.menu().rows().stream().map(MenuRow::label).toList());
    assertTrue(
        game.menu().lines().get(game.menu().lines().size() - 1).contains("spelare 2 1"),
        game.menu().lines().toString());
    game.press("Enter");
    assertNull(game.menu(), "the next match is on");
    game.playUntilResults(300);
    assertEquals("Bruno (bot) vann serien", game.menu().title());
    assertEquals(List.of("Till menyn"), game.menu().rows().stream().map(MenuRow::label).toList());
  }

  @Test
  @Krav({"FX_R16.06", "FX_R02.05", "FX_R02.07"})
  void theSettingsChangeAtOnceShowTheKeysInForceAndAreSavedOnTheWayOut() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    assertEquals("Inställningar", game.menu().title());
    assertEquals("80 %", game.value("Ljud: allt"));
    game.press("Left");
    assertEquals("70 %", game.value("Ljud: allt"));
    game.select("Styrning, spelare 1");
    game.press("Enter");
    assertEquals("Styrning, spelare 1", game.menu().title());
    assertEquals(".", game.value("Skjut"));
    game.select("Skjut");
    game.press("Enter");
    game.press("Space");
    assertEquals("Space", game.value("Skjut"));
    assertEquals(
        "Space", game.session.input().keyFor(0, net.force2dev.fysix2.clientcore.api.Action.FIRE));
    // A key another action has is refused.
    game.select("Gas");
    game.press("Enter");
    game.press("Space");
    assertEquals("Up", game.value("Gas"));
    assertTrue(
        game.menu().lines().get(0).contains("används redan"), game.menu().lines().toString());
    game.press("Escape");
    assertEquals("Inställningar", game.menu().title());
    game.press("Escape");
    assertEquals("Fysix 2", game.menu().title());
    assertEquals(1, game.saved.size());
    assertEquals(0.7, game.saved.get(0).volumeAll(), 1e-9);
    assertEquals("Space", game.saved.get(0).players().get(0).keys().get("FIRE"));
  }

  @Test
  @Krav("FX_R14.16")
  void eachEffectHasItsOwnRowAndTurningOneDownLeavesTheOthers() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    List<String> rows = List.of("Förvrängning", "Skärmskak", "Blixtar", "Partiklar");
    for (int i = 0; i < rows.size(); i++) {
      game.select(rows.get(i));
      for (int press = 0; press <= i; press++) {
        game.press("Left");
      }
    }
    // Each row has gone down by as many steps as its place in the list, and no further.
    assertEquals("75 %", game.value("Förvrängning"));
    assertEquals("50 %", game.value("Skärmskak"));
    assertEquals("25 %", game.value("Blixtar"));
    assertEquals("0 %", game.value("Partiklar"));
    game.press("Escape");
    SettingsDef saved = game.saved.get(game.saved.size() - 1);
    assertEquals(0.75, saved.distortion(), 1e-9);
    assertEquals(0.5, saved.shake(), 1e-9);
    assertEquals(0.25, saved.flashes(), 1e-9);
    assertEquals(0.0, saved.particles(), 1e-9);
  }

  /** One of the game's files with a piece of its text replaced, as a map for {@link #data}. */
  private static java.util.Map<String, byte[]> changed(String path, String from, String to) {
    try {
      String text = Files.readString(Path.of(System.getProperty("fysix.assets")).resolve(path));
      assertTrue(text.contains(from), path + " has " + from);
      return java.util.Map.of(
          path, text.replace(from, to).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The game's files, with some replaced. */
  static net.force2dev.fysix2.clientcore.internal.GameData data(
      java.util.Map<String, byte[]> replaced) {
    return net.force2dev.fysix2.clientcore.internal.GameData.read(path -> file(replaced, path));
  }

  /** The campaign the game ships with, which the tests' game has the test campaign in place of. */
  static final String SHIPPED_CAMPAIGN =
      net.force2dev.fysix2.clientcore.internal.GameData.CAMPAIGNS.get(0);

  /**
   * A file of the tests' game (docs/adr/0073): one replaced by the test; else, for the shipped
   * campaign, the test campaign ({@code TestFiles.CAMPAIGN}), itself perhaps replaced, so that the
   * tests of the mission system, the campaign and the editor play the test missions they were
   * written for; else the game's own file; else a test file of that path, which is where the test
   * campaign's missions and their level lie.
   *
   * @return the bytes, or null when there is no such file
   */
  static byte[] file(java.util.Map<String, byte[]> replaced, String path) {
    if (replaced.containsKey(path)) {
      return replaced.get(path);
    }
    if (path.equals(SHIPPED_CAMPAIGN)) {
      String test = net.force2dev.fysix2.testkit.TestFiles.CAMPAIGN;
      return replaced.containsKey(test)
          ? replaced.get(test)
          : net.force2dev.fysix2.testkit.TestFiles.bytes(test);
    }
    try {
      return Files.readAllBytes(Path.of(System.getProperty("fysix.assets")).resolve(path));
    } catch (IOException e) {
      return net.force2dev.fysix2.testkit.TestFiles.bytes(path);
    }
  }

  /** The missions of the tests' game, in order: those the test campaign lists. */
  static final java.util.List<String> MISSIONS =
      net.force2dev.fysix2.format.api.Formats.readCampaign(
              new java.io.ByteArrayInputStream(
                  net.force2dev.fysix2.testkit.TestFiles.bytes(
                      net.force2dev.fysix2.testkit.TestFiles.CAMPAIGN)),
              net.force2dev.fysix2.testkit.TestFiles.CAMPAIGN)
          .missions()
          .stream()
          .map(m -> m.mission())
          .toList();

  /** What a test replaces to play the game as it ships: the shipped campaign as itself. */
  static java.util.Map<String, byte[]> shipped() {
    try {
      return java.util.Map.of(
          SHIPPED_CAMPAIGN,
          Files.readAllBytes(
              Path.of(System.getProperty("fysix.assets")).resolve(SHIPPED_CAMPAIGN)));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  @Krav({"FX_R03.07", "FX_R03.06", "FX_R03.05", "FX_R18.09"})
  void theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded() {
    Game game = new Game();
    game.press("Enter");
    game.selectNth("skepp", 1);
    game.press("Right");
    assertEquals("jagare, broms", game.menu().rows().get(game.menu().selected()).value());
    game.selectNth("bomber", 1);
    assertEquals("4", game.menu().rows().get(game.menu().selected()).value(), "a full magazine");
    game.press("Left");
    game.press("Left");
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.selectNth("skepp", 2);
    // Through the brake, the jump and the shield pulse to none, still in the fighter (0080).
    for (int press = 0; press < 4; press++) {
      game.press("Right");
    }
    assertEquals(
        "jagare, ingen utrustning", game.menu().rows().get(game.menu().selected()).value());
    game.select("Starta");
    game.press("Enter");
    // The display shows the load, and what it makes of the engine (FX_R03.05).
    List<String> shown = new ArrayList<>();
    for (var pane : game.session.panes(1280, 720)) {
      for (var block : pane.hud()) {
        shown.addAll(block.lines());
      }
    }
    assertTrue(shown.contains("Massa 12.3   Acceleration 179"), shown.toString());
    assertTrue(shown.contains("Broms   Bomber 2"), shown.toString());
    assertTrue(shown.contains("Massa 13.0   Acceleration 169"), "the bot's: " + shown);
    assertTrue(shown.contains("Ingen utrustning   Bomber 4"), shown.toString());
    var status = game.session.view().status(0);
    assertEquals(net.force2dev.fysix2.sim.api.Ability.BRAKE, status.ability());
    assertEquals(List.of(0, 2), status.rounds());
    assertEquals(10 + 1 + 0.3 + 2 * 0.5, status.mass(), 1e-9, "hull, fuel, brake and two bombs");
    assertEquals(List.of(0, 4), game.session.view().status(1).rounds(), "the bot: a full load");
    // A bomb thrown is one fewer.
    String bomb =
        game.session.input().keyFor(0, net.force2dev.fysix2.clientcore.api.Action.SECONDARY);
    game.session.input().keyDown(bomb);
    game.session.frame(FRAME);
    game.session.input().keyUp(bomb);
    assertEquals(List.of(0, 1), game.session.view().status(0).rounds());
    game.playUntilResults(300);
    net.force2dev.fysix2.session.api.Replay recorded = game.recordings.get(0);
    assertTrue(
        recorded.header().setup().contains(":BRAKE:0,2:person:fighter "),
        recorded.header().setup());
    assertEquals(
        recorded.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            data(java.util.Map.of()), "test-build", recorded),
        "it plays back with the same load");
  }

  @Test
  @Krav("FX_R09.01.02")
  void fourRacersRaceFromTheMenuAndAllFourAreInTheResults() {
    Game game = new Game();
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    List<String> named = List.of("Ada", "Bruno", "Cleo", "Dag");
    for (int p = 1; p <= 4; p++) {
      game.selectNth("Spelare " + p, 1);
      String bot = "bot " + named.get(p - 1);
      for (int i = 0; i < 10 && !game.value("Spelare " + p).equals(bot); i++) {
        game.press("Right");
      }
      assertEquals(bot, game.value("Spelare " + p), "seat " + p);
    }
    game.select("Starta");
    game.press("Enter");
    assertEquals(4, game.session.view().shipCount(), "four racers start");
    game.playUntilResults(240);
    assertTrue(game.menu().title().contains("vann loppet på"), game.menu().title());
    for (int slot = 0; slot < 4; slot++) {
      assertTrue(game.session.view().race(slot).finished(), "racer " + (slot + 1) + " finished");
      double seconds = game.session.view().race(slot).seconds();
      assertTrue(seconds > 20 && seconds < 60, "racer " + (slot + 1) + " flew " + seconds + " s");
    }
    String results = String.join("\n", game.menu().lines());
    for (int p = 1; p <= 4; p++) {
      String racer = named.get(p - 1) + " (bot)";
      assertTrue(results.contains(racer), "racer " + p + " in the results: " + results);
    }
  }

  @Test
  @Krav("FX_R09.01.02")
  void aRaceFirstToTheFinishEndsWhenTheFirstRacerIsThrough() {
    Game game = new Game();
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.press("Right");
    assertEquals("Lopp, först i mål", game.value("Läge"));
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("bot Bruno", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(300);
    assertTrue(game.menu().title().contains("vann loppet"), game.menu().title());
    boolean first = game.session.view().race(0).finished();
    boolean second = game.session.view().race(1).finished();
    assertTrue(
        first != second,
        "one through, and the other still racing: "
            + game.recordings.get(0).header().setup()
            + " "
            + game.session.view().race(0)
            + " "
            + game.session.view().race(1));
  }

  @Test
  @Krav({"FX_R18.09", "FX_R18.23"})
  void aDuelIsRecordedAndPlaysBackToTheSameEndWithTheSameProgramAndFilesOnly() throws IOException {
    Game game = new Game();
    duelAgainstTheBot(game, "en match");
    // Player 1 flies about for a while with a burst of its afterburner, then keeps its hands off
    // until the bot wins.
    game.session.input().keyDown("Up");
    game.session.input().keyDown("Left");
    for (int f = 0; f < 90; f++) {
      if (f == 30) {
        game.session.input().keyDown(",");
      }
      if (f == 33) {
        game.session.input().keyUp(",");
      }
      game.session.frame(FRAME);
    }
    game.session.input().keyUp("Left");
    game.session.input().keyUp("Up");
    game.playUntilResults(300);
    assertEquals(1, game.recordings.size(), "the duel that ended is recorded");
    net.force2dev.fysix2.session.api.Replay recorded = game.recordings.get(0);
    assertEquals("test-build", recorded.header().build());
    assertTrue(recorded.header().setup().startsWith("duel levels/"), recorded.header().setup());
    assertTrue(
        recorded.steps().stream()
            .anyMatch(
                step ->
                    (step.players().get(0).buttons()
                            & net.force2dev.fysix2.sim.api.PlayerInput.BUTTON_ABILITY)
                        != 0),
        "the afterburner was fired");
    assertEquals(game.session.view().tick(), recorded.steps().size(), "every step");
    assertTrue(
        recorded.steps().stream().anyMatch(step -> step.players().get(0).thrust() > 0),
        "the person's own input is in it");
    // Written as text and read back, it plays to the same end as the duel.
    net.force2dev.fysix2.session.api.Replay read =
        net.force2dev.fysix2.session.api.Replay.read(recorded.write());
    java.util.Map<String, byte[]> none = java.util.Map.of();
    assertEquals(
        recorded.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            data(none), "test-build", read));
    // Another program version, level or tuning is refused.
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String level = recorded.header().setup().split(" ", -1)[1];
    String levelText = Files.readString(assets.resolve(level));
    String renamed = levelText.replaceFirst("\"name\"\\s*:\\s*\"", "\"name\": \"Ny ");
    assertFalse(renamed.equals(levelText), "the level has a name to change");
    byte[] otherLevel = renamed.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    String rules = recorded.header().setup().split(" ", -1)[2];
    String rulesText = Files.readString(assets.resolve(rules));
    assertTrue(rulesText.contains("\"timeLimit\" : 0"), rules);
    byte[] otherRules =
        rulesText
            .replace("\"timeLimit\" : 0", "\"timeLimit\" : 600")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    String tuning = Files.readString(assets.resolve("data/tuning.json"));
    byte[] otherTuning =
        tuning
            .replace("\"exhaust.rate\" : 240", "\"exhaust.rate\" : 241")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    assertTrue(tuning.contains("\"exhaust.rate\" : 240"));
    for (Object[] c :
        new Object[][] {
          {none, "newer-build", "program version"},
          {java.util.Map.of("data/tuning.json", otherTuning), "test-build", "tuning data"},
          {java.util.Map.of(level, otherLevel), "test-build", "level"},
          {java.util.Map.of(rules, otherRules), "test-build", "tuning data"},
          {
            changed("data/ships/fighter.json", "\"hull\" : 100", "\"hull\" : 101"),
            "test-build",
            "tuning data"
          },
          {
            changed("data/weapons/cannon.json", "\"fireRate\" : 6", "\"fireRate\" : 7"),
            "test-build",
            "tuning data"
          },
          {
            changed("data/weapons/bomb.json", "\"fireRate\" : 1", "\"fireRate\" : 2"),
            "test-build",
            "tuning data"
          },
          {
            changed("data/weapons/shrapnel.json", "\"fireRate\" : 1", "\"fireRate\" : 2"),
            "test-build",
            "tuning data"
          },
        }) {
      @SuppressWarnings("unchecked")
      java.util.Map<String, byte[]> files = (java.util.Map<String, byte[]>) c[0];
      net.force2dev.fysix2.session.api.ReplayException error =
          org.junit.jupiter.api.Assertions.assertThrows(
              net.force2dev.fysix2.session.api.ReplayException.class,
              () ->
                  net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
                      data(files), (String) c[1], read));
      assertTrue(error.getMessage().contains((String) c[2]), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R12.04", "FX_R18.09"})
  void eachBotSeatOffersThreeLevelsAndARecordingOfThemPlaysBackToTheSameEnd() {
    Game game = new Game();
    game.press("Enter");
    // A bot's seat goes easy, medium, hard after the guest, and hard, medium, easy before no one.
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("bot Ada, lätt", game.value("Spelare 1"));
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.press("Right");
    assertEquals("bot Bruno, medel", game.value("Spelare 2"));
    game.selectNth("Spelare 3", 1);
    game.press("Left");
    assertEquals("bot Cleo, svår", game.value("Spelare 3"));
    game.press("Left");
    game.press("Left");
    game.press("Left");
    assertEquals("människa", game.value("Spelare 3"), "and round to the guest");
    game.press("Right");
    game.press("Right");
    game.press("Right");
    assertEquals("bot Cleo, svår", game.value("Spelare 3"));
    // In a race a bot's seat is the one racing bot; back in the duel it has its level again.
    game.select("Läge");
    game.press("Right");
    assertEquals("bot Cleo", game.value("Spelare 3"));
    game.press("Left");
    assertEquals("bot Cleo, svår", game.value("Spelare 3"));
    for (int player = 1; player <= 3; player++) {
      game.selectNth("liv", player);
      game.press("Left");
      game.press("Left");
    }
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(600);
    assertEquals(1, game.recordings.size(), "the match that ended is recorded");
    net.force2dev.fysix2.session.api.Replay recorded = game.recordings.get(0);
    String[] words = recorded.header().setup().split(" ", -1);
    assertEquals(
        List.of("easy", "medium", "hard"),
        List.of(words[3], words[4], words[5]).stream()
            // Who flew is the fourth field; since W8 the class follows it (0080).
            .map(w -> w.split(":", -1)[3])
            .toList(),
        "the setup line names each slot's level: " + recorded.header().setup());
    net.force2dev.fysix2.session.api.Replay read =
        net.force2dev.fysix2.session.api.Replay.read(recorded.write());
    assertEquals(
        recorded.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            data(java.util.Map.of()), "test-build", read),
        "it plays back, without the bots, to the same end");
  }

  @Test
  @Krav("FX_R02.07")
  void aPlayerWithAGamepadIsShownTheControlOfItsGamepadForEveryAction() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Styrning, spelare 3");
    game.press("Enter");
    assertEquals("Styrning, spelare 3", game.menu().title());
    assertEquals("handkontroll 1", game.value("Enhet"));
    assertEquals("vänster spak", game.value("Sväng vänster"));
    assertEquals("vänster spak", game.value("Sväng höger"));
    assertEquals("RT", game.value("Gas"));
    assertEquals("tryck vänster spak", game.value("Vänd mot färden"));
    assertEquals("A / RB", game.value("Skjut"));
    assertEquals("B / LB", game.value("Förmåga"));
    assertEquals("X", game.value("Andra vapnet"));
    assertEquals("LT", game.value("Vajer"));
    assertEquals("Y", game.value("Zooma ut helt"));
    assertEquals("styrkors upp", game.value("Zooma in"));
    assertEquals("styrkors ned", game.value("Zooma ut"));
    assertEquals("Back", game.value("Karta"));
  }

  @Test
  void theKeyTesterListsTheControlsHeldOnEachGamepad() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Tangenttestare");
    game.press("Enter");
    game.session
        .input()
        .gamepad(
            2,
            new net.force2dev.fysix2.clientcore.api.GamepadState(
                0f,
                1f,
                1f,
                0f,
                java.util.EnumSet.of(
                    net.force2dev.fysix2.clientcore.api.PadControl.X,
                    net.force2dev.fysix2.clientcore.api.PadControl.LEFT_BUMPER)));
    game.session.frame(FRAME);
    assertEquals("Tangenttestare", game.menu().title());
    assertEquals(
        List.of(
            "Nere just nu (0): ",
            "Handkontroll 2: vänster spak  LT  X  LB",
            "Saknas en tangent ni håller, klarar tangentbordet inte just den kombinationen."),
        game.menu().lines());
  }

  @Test
  @Krav("FX_R02.05")
  void aSettingsFileFromBeforeTheBombGetsTheBombsShippedKey() {
    SettingsDef shipped = InputMapperTest.shipped();
    java.util.List<SettingsDef.PlayerControlsDef> players = new ArrayList<>(shipped.players());
    for (int p = 0; p < 2; p++) {
      java.util.Map<String, String> keys = new java.util.LinkedHashMap<>(players.get(p).keys());
      keys.remove("SECONDARY");
      players.set(
          p,
          new SettingsDef.PlayerControlsDef(
              players.get(p).device(), players.get(p).steering(), keys));
    }
    SettingsDef old =
        new SettingsDef(
            shipped.formatVersion(),
            players,
            shipped.volumeAll(),
            shipped.volumeEffects(),
            shipped.volumeMusic(),
            shipped.volumeInterface(),
            shipped.fullscreen(),
            shipped.vsync(),
            shipped.distortion(),
            shipped.shake(),
            shipped.flashes(),
            shipped.particles(),
            shipped.predictedPath(),
            shipped.autoZoom(),
            shipped.zoom(),
            shipped.splitScreen(),
            shipped.language(),
            shipped.textScale(),
            shipped.colourVision(),
            shipped.fewerFlashes());
    Game game = new Game(java.util.Map.of(), old, System.getLogger("test"));
    assertEquals(
        shipped.players().get(0).keys().get("SECONDARY"),
        game.session.input().keyFor(0, net.force2dev.fysix2.clientcore.api.Action.SECONDARY));
    assertEquals(
        shipped.players().get(1).keys().get("SECONDARY"),
        game.session.input().keyFor(1, net.force2dev.fysix2.clientcore.api.Action.SECONDARY));
  }

  @Test
  @Krav("FX_R09.02")
  void aLevelThatIsNotForDuelsIsNotOfferedForADuel() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String cave = Files.readString(assets.resolve("levels/grottan.json"));
    String raceOnly =
        cave.replaceFirst("\"modes\"\\s*:\\s*\\[\\s*\"duel\"\\s*\\]", "\"modes\": [\"race\"]")
            .replaceFirst(
                "\"gates\"\\s*:\\s*\\[\\s*\\]",
                "\"gates\": [{\"id\": \"port\", \"number\": 1, \"x\": 3500, \"y\": 2000,"
                    + " \"directionDegrees\": 0, \"width\": 200}]");
    assertFalse(raceOnly.equals(cave), "the cave names its modes");
    Game game =
        new Game(
            java.util.Map.of(
                "levels/grottan.json", raceOnly.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    game.press("Enter");
    assertEquals("Duell", game.menu().title());
    assertEquals(
        java.util.Set.of("Tvillingarna", "Månringen", "Gruvan", "Bastionerna"), offered(game));
  }

  /** The levels the "Bana" row offers, going round it once. */
  private static java.util.Set<String> offered(Game game) {
    game.select("Bana");
    java.util.Set<String> offered = new java.util.LinkedHashSet<>();
    for (int i = 0; i < 20 && offered.add(game.value("Bana")); i++) {
      game.press("Right");
    }
    return offered;
  }

  @Test
  @Krav("FX_R09.11")
  void theGameOffersFiveDuelLevelsTwoOfThemCavesAndFiveRaceLevels() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    java.util.Map<String, net.force2dev.fysix2.format.api.LevelDef> byName =
        new java.util.LinkedHashMap<>();
    for (String path : net.force2dev.fysix2.clientcore.internal.GameData.LEVELS) {
      try (java.io.InputStream in = Files.newInputStream(assets.resolve(path))) {
        net.force2dev.fysix2.format.api.LevelDef level =
            net.force2dev.fysix2.format.api.Formats.readLevel(in, path);
        byName.put(level.name(), level);
      }
    }
    Game game = new Game();
    game.press("Enter");
    java.util.Set<String> duels = offered(game);
    game.select("Läge");
    game.press("Right");
    assertEquals("Lopp", game.value("Läge"));
    java.util.Set<String> races = offered(game);
    assertTrue(duels.size() >= 5, "five duel levels: " + duels);
    assertTrue(races.size() >= 5, "five race levels: " + races);
    // A cave: walls all round and one pull in a fixed direction over the whole field (FX_R04.10).
    List<String> caves = new ArrayList<>();
    for (String name : duels) {
      net.force2dev.fysix2.format.api.LevelDef level = byName.get(name);
      boolean uniform = level.uniformGravity().x() != 0 || level.uniformGravity().y() != 0;
      if (uniform && !level.walls().isEmpty() && level.edge().equals("wall")) {
        caves.add(name);
      }
    }
    assertTrue(caves.size() >= 2, "two caves with uniform gravity: " + caves);
  }

  @Test
  @Krav({"FX_R09.01.02", "FX_R09.02", "FX_R09.05", "FX_R08.14", "FX_R01.09"})
  void aRaceIsChosenInTheMenuPlayedAloneAndShownGateByGate() {
    Game game = new Game();
    game.press("Enter");
    assertEquals("Duell", game.menu().title());
    game.select("Läge");
    game.press("Right");
    assertEquals("Lopp", game.value("Läge"));
    assertEquals("Lopp", game.menu().title(), "the setup is named by its mode");
    assertEquals("Runt planeten", game.value("Bana"), "only the levels made for races");
    // One person is enough for a race.
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.press("Right");
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    List<String> hud = game.session.panes(1280, 720).get(0).hud().get(0).lines();
    assertTrue(
        hud.contains("Port 1 av 5   Tid 0.0 s")
            || hud.stream().anyMatch(l -> l.startsWith("Port 1 av 5")),
        hud.toString());
    // The goal: the next gate is marked on the radar and pointed out at the edge.
    var overlay = game.session.panes(1280, 720).get(0).overlay().shapes();
    assertTrue(
        overlay.stream()
            .anyMatch(
                s ->
                    s instanceof net.force2dev.fysix2.clientcore.api.DrawList.Polyline line
                        && line.closed()
                        && line.size() == 3
                        && line.colour() == net.force2dev.fysix2.clientcore.api.Palette.WHITE),
        "an arrow toward gate 1");
  }

  @Test
  @Krav("FX_R08.14")
  void theRadarMarksEveryGateTheNextLargestAndTheArrowPointsTowardIt() {
    Game game = new Game();
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.press("Right");
    game.select("Starta");
    game.press("Enter");
    var view = game.session.view();
    List<net.force2dev.fysix2.format.api.GateDef> gates = view.gates();
    assertEquals(5, gates.size(), "Runt planeten has five gates");
    net.force2dev.fysix2.clientcore.api.GamePane pane = game.session.panes(1280, 720).get(0);
    List<net.force2dev.fysix2.clientcore.api.DrawList.Shape> overlay = pane.overlay().shapes();
    // The gates' marks: one light dot each, drawn as the radar maps the field (x0 + x·k).
    List<net.force2dev.fysix2.clientcore.api.DrawList.Dot> marks = new ArrayList<>();
    for (var shape : overlay) {
      if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Dot dot
          && dot.colour() == net.force2dev.fysix2.clientcore.api.Palette.WHITE) {
        marks.add(dot);
      }
    }
    assertEquals(gates.size(), marks.size(), "a mark per gate: " + marks);
    double k = (marks.get(1).x() - marks.get(0).x()) / (gates.get(1).x() - gates.get(0).x());
    assertTrue(k > 0, "the radar is a small map of the field");
    for (int i = 0; i < gates.size(); i++) {
      String gate = "gate " + gates.get(i).number();
      assertEquals(
          marks.get(0).x() + (gates.get(i).x() - gates.get(0).x()) * k,
          marks.get(i).x(),
          0.01,
          gate);
      assertEquals(
          marks.get(0).y() + (gates.get(i).y() - gates.get(0).y()) * k,
          marks.get(i).y(),
          0.01,
          gate);
      boolean next = gates.get(i).number() == 1;
      assertTrue(
          next
              ? marks.get(i).size() > marks.get((i + 1) % gates.size()).size()
              : marks.get(i).size() < marks.get(gates.indexOf(gate(gates, 1))).size(),
          gate + (next ? " is the goal, marked larger" : " is marked smaller than the goal"));
    }
    // The arrow at the edge: its tip lies on the line from the pane's middle toward gate 1, as
    // seen from the ship the camera follows.
    net.force2dev.fysix2.clientcore.api.DrawList.Polyline arrow = null;
    for (var shape : overlay) {
      if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Polyline line
          && line.closed()
          && line.size() == 3
          && line.colour() == net.force2dev.fysix2.clientcore.api.Palette.WHITE) {
        arrow = line;
      }
    }
    assertNotNull(arrow, "an arrow toward gate 1");
    var ship = view.ship(0);
    var goal = gate(gates, 1);
    double towardX = goal.x() - ship.x();
    double towardY = goal.y() - ship.y();
    double tipX = arrow.x(0) - pane.width() / 2.0;
    double tipY = arrow.y(0) - pane.height() / 2.0;
    double degrees =
        Math.toDegrees(
            Math.acos(
                (towardX * tipX + towardY * tipY)
                    / (Math.hypot(towardX, towardY) * Math.hypot(tipX, tipY))));
    assertTrue(degrees < 3, "the arrow points " + degrees + "° off the way to gate 1");
  }

  private static net.force2dev.fysix2.format.api.GateDef gate(
      List<net.force2dev.fysix2.format.api.GateDef> gates, int number) {
    return gates.stream().filter(g -> g.number() == number).findFirst().orElseThrow();
  }

  @Test
  @Krav({"FX_R09.01.02", "FX_R09.05", "FX_R13.04"})
  void theRacingBotFliesARaceFromTheMenuAndTheResultsShowTheBestTimeItCannotBeat() {
    MemoryHome home = new MemoryHome();
    String saved =
        "{ \"formatVersion\": 1, \"records\": [ { \"level\": \"levels/runt-planeten.json\","
            + " \"mode\": \"race\", \"rules\": \"modern\", \"changedRules\": false,"
            + " \"seconds\": 999.5 } ] }";
    home.files.put("rekord.json", saved.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    Game game =
        new Game(java.util.Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home);
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("bot Ada", game.value("Spelare 1"));
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.press("Right");
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(240);
    assertTrue(game.menu().title().startsWith("Ada (bot) vann loppet på"), game.menu().title());
    assertEquals(
        "Bästa tid på banan med Modern: 999.5 s", game.menu().lines().get(0), "a bot sets none");
    assertEquals(
        saved, new String(home.files.get("rekord.json"), java.nio.charset.StandardCharsets.UTF_8));
  }

  /** Chooses the race on the widest level in the setup menu, alone, with player 1 a bot or not. */
  private static void raceTheWidestLevel(Game game, boolean bot) {
    game.press("Enter");
    game.select("Läge");
    game.press("Right");
    game.select("Bana");
    for (int i = 0; i < 10 && !game.value("Bana").equals("Solvinden"); i++) {
      game.press("Right");
    }
    assertEquals("Solvinden", game.value("Bana"), "the level 100,000 e wide");
    if (bot) {
      game.selectNth("Spelare 1", 1);
      game.press("Right");
      assertEquals("bot Ada", game.value("Spelare 1"));
    }
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.press("Right");
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
  }

  @Test
  @Krav("FX_R07.02")
  void theWidestLevelIsRacedFromTheMenuAsOneAScreenWide() {
    // A player at the start: the first gate is far out of the picture, and an arrow points to it.
    Game player = new Game();
    raceTheWidestLevel(player, false);
    player.session.frame(FRAME);
    GamePaneProbe start = new GamePaneProbe(player.session.panes(1280, 720).get(0));
    assertTrue(start.hud().contains("Port 1 av 6"), start.hud());
    assertTrue(start.arrowToTheNextGate(), "an arrow toward gate 1");
    // The racing bot: once a second the display names the next of the six gates, and the race
    // ends with its time.
    Game game = new Game();
    raceTheWidestLevel(game, true);
    List<Integer> gates = new ArrayList<>();
    for (int f = 0; f < 200 * 60 && game.session.menu() == null; f++) {
      game.session.frame(FRAME);
      if (f % 60 != 59 || game.session.menu() != null) {
        continue;
      }
      String hud = new GamePaneProbe(game.session.panes(1280, 720).get(0)).hud();
      java.util.regex.Matcher gate =
          java.util.regex.Pattern.compile("Port (\\d) av 6").matcher(hud);
      if (gate.find()) {
        int next = Integer.parseInt(gate.group(1));
        if (gates.isEmpty() || gates.get(gates.size() - 1).intValue() != next) {
          gates.add(next);
        }
      }
    }
    assertEquals(List.of(1, 2, 3, 4, 5, 6), gates, "every gate in turn");
    game.playUntilResults(60);
    assertTrue(game.menu().title().startsWith("Ada (bot) vann loppet på"), game.menu().title());
  }

  /** What a pane shows that the race on the widest level is checked by. */
  private record GamePaneProbe(net.force2dev.fysix2.clientcore.api.GamePane pane) {

    String hud() {
      List<String> lines = new ArrayList<>();
      for (var block : pane.hud()) {
        lines.addAll(block.lines());
      }
      return String.join("\n", lines);
    }

    boolean arrowToTheNextGate() {
      return pane.overlay().shapes().stream()
          .anyMatch(
              s ->
                  s instanceof DrawList.Polyline line
                      && line.closed()
                      && line.size() == 3
                      && line.colour() == net.force2dev.fysix2.clientcore.api.Palette.WHITE);
    }
  }

  /** The shipped Tvillingarna under another name, as a player's own level. */
  static byte[] ownLevel(String name) throws IOException {
    String text =
        Files.readString(
            Path.of(System.getProperty("fysix.assets")).resolve("levels/tvillingarna.json"));
    return text.replaceFirst("\"name\"\\s*:\\s*\"[^\"]*\"", "\"name\": \"" + name + "\"")
        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R01.08")
  void theSetupShowsTheChosenLevelsDescriptionWhichSaysWhatGravityIsFor() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    Game game = new Game();
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 5; i++) {
      String name = game.value("Bana");
      String file =
          switch (name) {
            case "Tvillingarna" -> "tvillingarna";
            case "Grottan" -> "grottan";
            case "Månringen" -> "manringen";
            case "Gruvan" -> "gruvan";
            default -> "bastionerna";
          };
      String description =
          net.force2dev.fysix2.format.api.Formats.readLevel(
                  Files.newInputStream(assets.resolve("levels/" + file + ".json")), file)
              .description();
      List<String> lines = game.menu().lines();
      assertEquals(description, String.join(" ", lines).trim(), name + ": " + lines);
      // That each says what gravity is for: ShippedLevelsTest.
      for (String line : lines) {
        assertTrue(line.length() <= 80, name + ": a line of " + line.length());
      }
      game.press("Right");
    }
  }

  @Test
  @Krav({"FX_R18.14", "FX_R19.09"})
  void aPlayersOwnLevelIsOfferedAfterTheShippedOnesAndPlayed() throws IOException {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/min.json", ownLevel("Min bana"));
    Game game = new Game(java.util.Map.of(), null, System.getLogger("test"), home);
    assertEquals(List.of(), game.menu().lines(), "nothing wrong");
    game.press("Enter");
    game.select("Bana");
    List<String> offered = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      offered.add(game.value("Bana"));
      game.press("Right");
    }
    assertEquals("Min bana (egen)", offered.get(5), "after the five shipped: " + offered);
    game.press("Left");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertTrue(
        game.recordings.get(0).header().setup().startsWith("duel banor/min.json "),
        game.recordings.get(0).header().setup());
  }

  @Test
  @Krav({"FX_R18.14", "FX_R19.10", "FX_R07.10"})
  void anOwnLevelThatCannotBeReadIsNamedAndTheGameOpensWithoutIt() throws IOException {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/a-trasig.json", "{".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    home.files.put("banor/b-hel.json", ownLevel("Hel"));
    home.files.put("banor/c-anteckning.txt", new byte[] {1});
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game opens");
    // One notice, wrapped whole to the window (docs/adr/0103, addendum 2026-12-11).
    String notice = String.join(" ", game.menu().lines());
    assertTrue(
        notice.startsWith("En egen bana gick inte att läsa: banor/a-trasig.json"),
        game.menu().lines().toString());
    assertEquals(1, notice.split("gick inte att läsa", -1).length - 1, notice);
    assertEquals(1, log.count("WARNING en egen bana gick inte att läsa"), log.lines.toString());
    assertTrue(home.files.containsKey("banor/a-trasig.json"), "the player's file is left alone");
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 5; i++) {
      game.press("Right");
    }
    assertEquals("Hel (egen)", game.value("Bana"), "the whole one is offered");
    game.press("Right");
    assertEquals("Tvillingarna", game.value("Bana"), "and no other");
  }

  @Test
  @Krav({"FX_R18.14", "FX_R19.05"})
  void anOwnLevelTooLargeForTheGameIsNamedAndTheGameOpensWithoutIt() throws IOException {
    MemoryHome home = new MemoryHome();
    String whole = new String(ownLevel("Stor"), java.nio.charset.StandardCharsets.UTF_8);
    // No double holds the first; the second is a number, but a field no world can hold.
    for (String width : List.of("1e999", "1e9")) {
      home.files.put(
          "banor/bred-" + width + ".json",
          whole
              .replaceFirst("\"width\"\\s*:\\s*[0-9.]+", "\"width\": " + width)
              .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game opens");
    List<String> lines = game.menu().lines();
    assertEquals(2, lines.size(), lines.toString());
    assertTrue(lines.get(0).contains("banor/bred-1e9.json"), lines.toString());
    assertTrue(lines.get(0).contains("width"), "the field is named: " + lines);
    assertTrue(lines.get(1).contains("banor/bred-1e999.json"), lines.toString());
    assertTrue(lines.get(1).contains("width"), "the field is named: " + lines);
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 5; i++) {
      game.press("Right");
    }
    assertEquals("Tvillingarna", game.value("Bana"), "neither is offered");
  }

  @Test
  @Krav({"FX_R18.14", "FX_R19.05"})
  void anOwnLevelWhoseReadingFailsIsNamedAndTheGameOpensWithoutIt() throws IOException {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/a-disk.json", ownLevel("Disk"));
    home.unreadable.add("banor/a-disk.json");
    home.files.put("banor/b-hel.json", ownLevel("Hel"));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game opens");
    List<String> lines = game.menu().lines();
    assertEquals(1, lines.size(), lines.toString());
    assertTrue(
        lines.get(0).startsWith("En egen bana gick inte att läsa: banor/a-disk.json"),
        lines.toString());
    assertEquals(1, log.count("WARNING en egen bana gick inte att läsa"), log.lines.toString());
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 5; i++) {
      game.press("Right");
    }
    assertEquals("Hel (egen)", game.value("Bana"), "the whole one is offered");
  }

  @Test
  @Krav("FX_R19.09")
  void settingsSavedInOneRunAreInForceInTheNext() {
    MemoryHome home = new MemoryHome();
    Game first = new Game(java.util.Map.of(), null, System.getLogger("test"), home);
    assertFalse(home.files.containsKey("settings.json"), "the shipped settings until changed");
    first.select("Inställningar");
    first.press("Enter");
    first.press("Left");
    first.press("Escape");
    assertEquals(0.7, first.saved.get(0).volumeAll(), 1e-9);
    Game next = new Game(java.util.Map.of(), null, System.getLogger("test"), home);
    assertEquals(0.7, next.session.settings().volumeAll(), 1e-9);
    next.select("Inställningar");
    next.press("Enter");
    assertEquals("70 %", next.value("Ljud: allt"));
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenSettingsFileIsSetAsideAndTheGameStartsWithTheShippedSettings() {
    MemoryHome home = new MemoryHome();
    byte[] broken =
        "{ \"formatVersion\": 2, \"players\": [".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    home.files.put("settings.json", broken);
    home.files.put("rekord.json", "[]".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game starts");
    assertEquals(
        List.of(
            "Inställningarna gick inte att läsa och är sparade som settings.json.trasig;"
                + " spelet börjar med förvalen.",
            "Rekorden gick inte att läsa och är sparade som rekord.json.trasig."),
        game.menu().lines(),
        "both broken files are named");
    assertTrue(java.util.Arrays.equals(broken, home.files.get("settings.json.trasig")));
    assertEquals(InputMapperTest.shipped(), game.session.settings(), "the shipped settings");
    assertEquals(1, log.count("WARNING Inställningarna gick inte att läsa"), log.lines.toString());
    // Changed and saved, the settings are a good file again.
    game.select("Inställningar");
    game.press("Enter");
    game.press("Escape");
    assertEquals(game.session.settings(), game.saved.get(0));
  }

  @Test
  @Krav("FX_R19.10")
  void aPlayersFileWithANullWhereItsFormatTakesNoneIsSetAsideAndTheGameStarts() throws IOException {
    // A settings file with "language": null stopped the game from starting (architecture review
    // W6, round 2, D3).
    MemoryHome home = new MemoryHome();
    String settings =
        Files.readString(Path.of(System.getProperty("fysix.assets"), "data", "settings.json"));
    home.files.put(
        "settings.json",
        settings
            .replace("\"language\" : \"sv\"", "\"language\" : null")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    home.files.put(
        "profiler.json",
        ("{ \"formatVersion\" : 1, \"profiles\" : [ { \"name\" : \"Ada\", \"colour\" : null,"
                + " \"controls\" : { \"device\" : \"keyboard\", \"steering\" : \"turn\","
                + " \"keys\" : { } }, \"stats\" : { \"matches\" : 0, \"wins\" : 0,"
                + " \"shotsFired\" : 0, \"hits\" : 0, \"kills\" : 0, \"losses\" : 0,"
                + " \"ownCrashes\" : 0, \"flightSeconds\" : 0 } } ] }")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game starts");
    assertEquals(
        List.of(
            "Inställningarna gick inte att läsa och är sparade som settings.json.trasig;"
                + " spelet börjar med förvalen.",
            "Profilerna gick inte att läsa och är sparade som profiler.json.trasig."),
        game.menu().lines());
    assertEquals(InputMapperTest.shipped(), game.session.settings(), "the shipped settings");
    assertEquals(1, log.count("WARNING Inställningarna gick inte att läsa"), log.lines.toString());
    assertEquals(1, log.count("WARNING profilerna gick inte att läsa"), log.lines.toString());
  }

  @Test
  @Krav("FX_R19.10")
  void aPlayersFileThatCannotBeReadAtAllIsSetAsideAndTheGameStartsWithTheDefaults() {
    // Whatever goes wrong with reading one of the player's files, the game starts without it.
    MemoryHome home = new MemoryHome();
    for (String file : List.of("settings.json", "profiler.json", "rekord.json")) {
      home.files.put(file, "{ }".getBytes(java.nio.charset.StandardCharsets.UTF_8));
      home.unreadable.add(file);
    }
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game starts");
    assertEquals(
        List.of(
            "Inställningarna gick inte att läsa och är sparade som settings.json.trasig;"
                + " spelet börjar med förvalen.",
            "Rekorden gick inte att läsa och är sparade som rekord.json.trasig.",
            "Profilerna gick inte att läsa och är sparade som profiler.json.trasig."),
        game.menu().lines());
    assertEquals(InputMapperTest.shipped(), game.session.settings(), "the shipped settings");
    assertEquals(1, log.count("WARNING Inställningarna gick inte att läsa"), log.lines.toString());
    assertEquals(1, log.count("WARNING Rekorden gick inte att läsa"), log.lines.toString());
    assertEquals(1, log.count("WARNING profilerna gick inte att läsa"), log.lines.toString());
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenRecordsFileIsSetAsideAndTheMainMenuSaysSo() {
    MemoryHome home = new MemoryHome();
    home.files.put("rekord.json", "inte json".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Game game = new Game(java.util.Map.of(), InputMapperTest.shipped(), log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game starts");
    assertEquals(
        List.of("Rekorden gick inte att läsa och är sparade som rekord.json.trasig."),
        game.menu().lines());
    assertTrue(home.files.containsKey("rekord.json.trasig"));
    assertEquals(1, log.count("WARNING Rekorden gick inte att läsa"), log.lines.toString());
  }

  @Test
  @Krav("FX_R16.14")
  void theKeyTesterListsTheKeysHeldTogether() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Tangenttestare");
    game.press("Enter");
    assertEquals("Tangenttestare", game.menu().title());
    for (String key : List.of("W", "D", "L-Shift", "Up")) {
      game.session.input().keyDown(key);
    }
    game.session.frame(FRAME);
    assertEquals("Nere just nu (4): W  D  L-Shift  Up", game.menu().lines().get(0));
  }

  @Test
  @Krav("FX_R07.10")
  void aMissingLevelIsNamedAndTheGameCanOnlyBeLeft() {
    Game game = new Game("levels/grottan.json");
    assertEquals("Spelet kan inte startas", game.menu().title());
    assertTrue(
        game.menu().lines().get(0).contains("levels/grottan.json"), game.menu().lines().toString());
    game.press("Enter");
    assertTrue(game.session.quitRequested());
  }

  @Test
  @Krav({"FX_R09.10", "FX_R09.04"})
  void choosingARuleSetGivesEveryPlayerItsLivesAndAHandicapIsSetAfter() {
    net.force2dev.fysix2.clientcore.internal.DuelSetup setup =
        new net.force2dev.fysix2.clientcore.internal.DuelSetup(
            List.of("Bana"), List.of("Modern", "Lång"), List.of(3, 5));
    assertEquals("3", setup.rows(SWEDISH).get(5).value());
    setup.change(2, 1);
    assertEquals("Lång", setup.rows(SWEDISH).get(2).value());
    assertEquals("5", setup.rows(SWEDISH).get(5).value());
    assertEquals("5", setup.rows(SWEDISH).get(9).value());
    setup.change(5, -1);
    assertEquals("4", setup.rows(SWEDISH).get(5).value(), "player 1 with a handicap");
    assertEquals("5", setup.rows(SWEDISH).get(9).value());
  }

  @Test
  @Krav({"FX_R13.02", "FX_R02.14"})
  void aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults() {
    Game game = new Game();
    duelAgainstTheBot(game, "en match");
    for (int f = 0; f < 300 * 60 && game.session.menu() == null; f++) {
      game.session.frame(FRAME);
    }
    assertEquals("Bruno (bot) vann", game.menu().title());
    game.press(".");
    game.press("Enter");
    assertEquals("Bruno (bot) vann", game.menu().title(), "the results stay");
    for (int f = 0; f < 100; f++) {
      game.session.frame(FRAME);
    }
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title(), "and take keys after a moment");
  }

  @Test
  @Krav("FX_R09.04")
  void theLivesSetPerPlayerAreTheLivesInTheMatch() {
    Game game = new Game();
    duelAgainstTheBot(game, "en match");
    assertEquals(1, game.session.view().status(0).lives(), "player 1 was given one life");
    assertEquals(3, game.session.view().status(1).lives());
  }

  @Test
  @Krav({"FX_R09.15", "FX_R09.10"})
  void theRuleSetsGameSpeedIsTheMatchsSpeed() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String modern = Files.readString(assets.resolve("data/rules/modern.json"));
    assertTrue(modern.contains("\"gameSpeed\" : 1,"));
    byte[] slow =
        modern
            .replace("\"gameSpeed\" : 1,", "\"gameSpeed\" : 0.5,")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    Game game =
        new Game(
            java.util.Map.of("data/rules/modern.json", slow),
            InputMapperTest.shipped(),
            System.getLogger("t"));
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    long start = game.session.view().tick();
    for (int f = 0; f < 120; f++) {
      game.session.frame(FRAME);
    }
    assertEquals(
        120, game.session.view().tick() - start, "two seconds at half speed: one second of steps");
  }

  @Test
  @Krav("FX_R09.10")
  void theRuleSetChosenInTheSetupIsTheMatchsRuleSet() throws IOException {
    // The requirements auditor's P17: Klassisk is given a time limit of a minute, and chosen in
    // the setup; the simulation's own clock must show it, where Modern has none.
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String classic = Files.readString(assets.resolve("data/rules/klassisk.json"));
    assertTrue(classic.contains("\"timeLimit\" : 0,"));
    byte[] timed =
        classic
            .replace("\"timeLimit\" : 0,", "\"timeLimit\" : 60,")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    Game game =
        new Game(
            java.util.Map.of("data/rules/klassisk.json", timed),
            InputMapperTest.shipped(),
            System.getLogger("t"));
    game.press("Enter");
    game.select("Regler");
    while (!game.value("Regler").equals("Klassisk")) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    double left = game.session.view().match().secondsLeft();
    assertTrue(left > 55 && left <= 60, "a minute's limit in the match: " + left);
  }

  @Test
  @Krav("FX_R19.05")
  void aShipClassWithAWeaponTheGameHasNotIsFoundWhenTheGameOpens() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    // Since W8 the game has a laser (0080): the class names a weapon no file holds.
    byte[] railgun =
        Files.readString(assets.resolve("data/ships/fighter.json"))
            .replace("\"cannon\"", "\"railgun\"")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    Game game =
        new Game(
            java.util.Map.of("data/ships/fighter.json", railgun),
            InputMapperTest.shipped(),
            System.getLogger("t"));
    assertEquals("Spelet kan inte startas", game.menu().title());
    assertTrue(game.menu().lines().get(0).contains("railgun"), game.menu().lines().toString());
  }

  @Test
  @Krav("FX_R19.05")
  void aTuningFileWithoutOneOfTheClientsValuesIsNamedWhenTheGameOpens() throws IOException {
    // The audit of 2026-12-01: the game opened, and then stopped on the error when a duel started.
    Game game = withTuning(tuning -> tuning.replaceFirst("\\s*\"exhaust\\.life\" : [^,]+,", ""));
    assertEquals("Spelet kan inte startas", game.menu().title());
    String line = game.menu().lines().get(0);
    assertTrue(line.contains("data/tuning.json") && line.contains("exhaust.life"), line);
  }

  @Test
  @Krav("FX_R19.05")
  void aClientValueTheGameCannotUseIsNamedWhenTheGameOpens() throws IOException {
    Game game =
        withTuning(tuning -> tuning.replace("\"exhaust.life\" : 0.6", "\"exhaust.life\" : 0"));
    assertEquals("Spelet kan inte startas", game.menu().title());
    String line = game.menu().lines().get(0);
    assertTrue(line.contains("data/tuning.json") && line.contains("exhaust.life"), line);
  }

  @Test
  @Krav("FX_R19.05")
  void aTuningValueNoPartOfTheGameUsesIsNamedWhenTheGameOpens() throws IOException {
    Game game = withTuning(tuning -> tuning.replace("\"exhaust.life\"", "\"exhaust.lfie\""));
    assertEquals("Spelet kan inte startas", game.menu().title());
    String line = game.menu().lines().get(0);
    assertTrue(line.contains("data/tuning.json") && line.contains("exhaust.lfie"), line);
  }

  @Test
  @Krav("FX_R19.05")
  void aTuningValueThatMakesALevelUnplayableIsNamedWithItsFile() throws IOException {
    // The auditor's probe: a pull three times as strong on ships makes a start point unflyable.
    // The level file is not wrong on its own; the message must name the tuning file and value too.
    Game game =
        withTuning(t -> t.replace("\"gravity.shipFactor\" : 1,", "\"gravity.shipFactor\" : 3,"));
    assertEquals("Spelet kan inte startas", game.menu().title());
    String line = String.join(" ", game.menu().lines());
    assertTrue(line.contains("data/tuning.json") && line.contains("gravity.shipFactor"), line);
  }

  /** The game opened with the shipped tuning file changed. */
  private static Game withTuning(java.util.function.UnaryOperator<String> change)
      throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String shipped = Files.readString(assets.resolve("data/tuning.json"));
    String changed = change.apply(shipped);
    assertFalse(shipped.equals(changed), "the change must find its text in the shipped file");
    return new Game(
        java.util.Map.of(
            "data/tuning.json", changed.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
        InputMapperTest.shipped(),
        System.getLogger("t"));
  }

  @Test
  @Krav({"FX_R16.06", "FX_R19.05"})
  void settingsThatNameAnActionTheGameHasNotStillOpenTheGame() {
    SettingsDef s = InputMapperTest.shipped();
    java.util.Map<String, String> keys = new java.util.LinkedHashMap<>(s.players().get(0).keys());
    keys.put("JUMP", "J");
    SettingsDef odd =
        InputMapperTest.with(s, 0, new SettingsDef.PlayerControlsDef("keyboard", "turn", keys));
    AudioTest.Log log = new AudioTest.Log();
    Game game = new Game(java.util.Map.of(), odd, log);
    assertEquals("Fysix 2", game.menu().title());
    assertTrue(log.lines.stream().anyMatch(line -> line.contains("JUMP")), log.lines.toString());
    assertEquals(
        ".", game.session.input().keyFor(0, net.force2dev.fysix2.clientcore.api.Action.FIRE));
  }

  @Test
  @Krav({"FX_R02.07", "FX_R02.05"})
  void eachPlayersControlsMenuShowsAndChangesThatPlayersOwnKeys() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Styrning, spelare 2");
    game.press("Enter");
    assertEquals("Styrning, spelare 2", game.menu().title());
    String fire = InputMapperTest.shipped().players().get(1).keys().get("FIRE");
    assertFalse(fire.equals("."), "player 2 fires with another key than player 1");
    assertEquals(fire, game.value("Skjut"), "player 2's own key, not player 1's");
    game.select("Skjut");
    game.press("Enter");
    game.press("Space");
    assertEquals("Space", game.value("Skjut"));
    var input = game.session.input();
    assertEquals("Space", input.keyFor(1, net.force2dev.fysix2.clientcore.api.Action.FIRE));
    assertEquals(".", input.keyFor(0, net.force2dev.fysix2.clientcore.api.Action.FIRE));
  }

  @Test
  @Krav("FX_R16.05")
  void escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu() {
    Game game = new Game();
    game.press("Enter");
    assertEquals("Duell", game.menu().title());
    game.press("Escape");
    assertEquals("Fysix 2", game.menu().title(), "from the setup");
    game.select("Inställningar");
    game.press("Enter");
    game.press("Escape");
    assertEquals("Fysix 2", game.menu().title(), "from the settings");
    game.select("Inställningar");
    game.press("Enter");
    game.select("Tangenttestare");
    game.press("Enter");
    assertEquals("Tangenttestare", game.menu().title());
    game.press("Escape");
    assertEquals("Inställningar", game.menu().title(), "from the key tester");
    game.press("Escape");
    assertFalse(game.session.quitRequested());
    game.select("Avsluta");
    game.press("Enter");
    assertTrue(game.session.quitRequested());
  }

  @Test
  @Krav("FX_R16.05")
  void escapeOnTheResultsKeepsThemAndTheyAreLeftByTheirChoice() {
    Game game = new Game();
    duelAgainstTheBot(game, "en match");
    game.playUntilResults(300);
    assertEquals("Bruno (bot) vann", game.menu().title());
    game.press("Escape");
    assertEquals("Bruno (bot) vann", game.menu().title(), "Escape leaves the results standing");
    assertTrue(game.session.matchVisible(), "over the match that ended");
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title(), "their choice leads on");
  }

  @Test
  @Krav({"FX_R08.11", "FX_R08.12"})
  void theAutomaticZoomAndASplitScreenFromTheStartAreChosenInTheSettings() {
    Game game = new Game();
    game.select("Inställningar");
    game.press("Enter");
    assertEquals("på", game.value("Automatisk zoom"));
    game.select("Automatisk zoom");
    game.press("Right");
    assertEquals("av", game.value("Automatisk zoom"));
    assertEquals("av", game.value("Delad skärm från början"));
    game.select("Delad skärm från början");
    game.press("Right");
    assertEquals("på", game.value("Delad skärm från början"));
    game.press("Escape");
    assertFalse(game.saved.get(0).autoZoom());
    assertTrue(game.saved.get(0).splitScreen());
    // And they have effect: two ships far apart or not, the duel starts in two panes.
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    game.session.frame(FRAME);
    assertEquals(2, game.session.panes(1280, 720).size());
  }

  @Test
  @Krav("FX_R09.04")
  void livesAndBotsFollowTheirPlayerWhenASeatBeforeThemIsEmpty() {
    Game game = new Game();
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    assertEquals("ingen", game.value("Spelare 2"));
    game.selectNth("Spelare 3", 1);
    game.press("Left");
    assertEquals("bot Cleo, svår", game.value("Spelare 3"));
    game.selectNth("liv", 3);
    game.press("Right");
    game.press("Right");
    assertEquals("5", game.menu().rows().get(game.menu().selected()).value());
    game.select("Starta");
    game.press("Enter");
    game.session.frame(FRAME);
    assertEquals(3, game.session.view().status(0).lives());
    assertEquals(5, game.session.view().status(1).lives(), "player 3's lives in the second slot");
    String hud = game.session.panes(1280, 720).toString();
    assertTrue(hud.contains("Cleo (bot)"), hud);
  }

  @Test
  @Krav("FX_R09.10")
  void aRuleSetsLivesAreEveryPlayersLivesInTheSetupAndInTheMatch() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    java.util.Map<String, byte[]> files = new java.util.LinkedHashMap<>();
    for (String[] set : new String[][] {{"modern", "4"}, {"klassisk", "5"}}) {
      String path = "data/rules/" + set[0] + ".json";
      String text = Files.readString(assets.resolve(path));
      assertTrue(text.contains("\"lives\" : 3"), path);
      files.put(
          path,
          text.replace("\"lives\" : 3", "\"lives\" : " + set[1])
              .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    Game game = new Game(files, InputMapperTest.shipped(), System.getLogger("t"));
    game.press("Enter");
    assertEquals("4", game.value("liv"), "the standard rule set's lives from the start");
    game.select("Regler");
    while (!game.value("Regler").equals("Klassisk")) {
      game.press("Right");
    }
    assertEquals("5", game.value("liv"));
    game.select("Starta");
    game.press("Enter");
    game.session.frame(FRAME);
    assertEquals(5, game.session.view().status(0).lives());
    assertEquals(5, game.session.view().status(1).lives());
  }

  @Test
  @Krav("FX_R19.05")
  void aBotsFileWithoutALevelTheSetupOffersIsNamedWhenTheGameOpens() {
    // The file is well formed with three levels, but names the hardest "expert", which the setup
    // does not offer, and lacks "hard", which it does.
    Game game =
        new Game(
            changed("data/bots.json", "\"id\" : \"hard\"", "\"id\" : \"expert\""),
            InputMapperTest.shipped(),
            System.getLogger("t"));
    assertEquals("Spelet kan inte startas", game.menu().title());
    String lines = String.join(" ", game.menu().lines());
    assertTrue(lines.contains("data/bots.json") && lines.contains("hard"), lines);
  }

  @Test
  @Krav("FX_R19.05")
  void everyBrokenDataFileIsNamedWhenTheGameOpens() {
    for (String path :
        List.of(
            "data/weapons/cannon.json",
            "data/weapons/bomb.json",
            "data/weapons/shrapnel.json",
            "data/rules/modern.json",
            "data/rules/klassisk.json",
            "data/bots.json",
            "sounds/shot.json",
            "levels/grottan.json")) {
      Game game =
          new Game(
              java.util.Map.of(path, "{ broken".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
              InputMapperTest.shipped(),
              System.getLogger("t"));
      assertEquals("Spelet kan inte startas", game.menu().title(), path);
      String lines = String.join(" ", game.menu().lines());
      assertTrue(lines.contains(path), path + " named: " + lines);
    }
  }

  @Test
  @Krav({"FX_R06.09", "FX_R13.01"})
  void theResultsNameEachPlayerByTheirNumberAndCountTheirFlight() {
    // Seat 2 is empty, player 3 is a bot, and player 1, with one life, flies idle until it is shot.
    Game game = new Game();
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    game.selectNth("Spelare 3", 1);
    game.press("Left");
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(180);
    List<String> lines = game.menu().lines();
    assertTrue(lines.get(2).startsWith("Cleo (bot)"), "player 3's bot, not slot 2's: " + lines);
    // Player 1 was in flight from the start until it was destroyed: some seconds.
    String one = lines.get(1);
    java.util.regex.Matcher seconds = java.util.regex.Pattern.compile("\t(\\d+) s\t").matcher(one);
    assertTrue(seconds.find(), one);
    assertTrue(Integer.parseInt(seconds.group(1)) > 0, "flight time counted in the game: " + one);
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheGameDrawsTheShipsFurtherAlong() {
    // A small empty level, under Classic and its fixed scale, so that the zoom does not change:
    // the picture can only move between steps if the ships are drawn further along.
    String small =
        "{ \"formatVersion\" : 4, \"name\" : \"Lilla\", \"width\" : 4000, \"height\" : 4000,"
            + " \"walls\" : [], \"bodies\" : [], \"freeBodies\" : [], \"spawns\" : ["
            + " { \"x\" : 1000, \"y\" : 2000, \"headingDegrees\" : 0 },"
            + " { \"x\" : 1300, \"y\" : 2000, \"headingDegrees\" : 180 },"
            + " { \"x\" : 1000, \"y\" : 2600, \"headingDegrees\" : 0 },"
            + " { \"x\" : 1300, \"y\" : 2600, \"headingDegrees\" : 180 } ],"
            + " \"uniformGravity\" : { \"x\" : 0, \"y\" : 0 }, \"deadlyWalls\" : false }";
    Game game =
        new Game(
            java.util.Map.of(
                "levels/tvillingarna.json",
                small.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            InputMapperTest.shipped(),
            System.getLogger("t"));
    game.press("Enter");
    game.select("Regler");
    while (!game.value("Regler").equals("Klassisk")) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.session.input().keyDown("Up");
    for (int f = 0; f < 12; f++) {
      game.session.frame(FRAME);
    }
    // Frames of half a step: every second one has no step of its own.
    float last = Float.NaN;
    for (int f = 0; f < 8; f++) {
      game.session.frame(1.0 / 240);
      float x = Float.NaN;
      for (DrawList.Shape shape : game.session.panes(1280, 720).get(0).scene().shapes()) {
        if (shape instanceof DrawList.Polyline line && line.closed() && line.size() > 3) {
          x = line.x(0);
          break;
        }
      }
      if (!Float.isNaN(last)) {
        assertTrue(x != last, "the picture moves on every half step, frame " + f);
      }
      last = x;
    }
  }

  /**
   * Every query the screen's painter makes each frame (ScreenPainter in client-gdx), at the
   * window's two sizes: none may fail on the screen that says the game cannot start.
   */
  private static void paintedEveryFrame(Game game) {
    for (int[] window : ScreenFit.WINDOWS) {
      game.session.settings();
      game.session.colours();
      if (game.session.matchVisible()) {
        game.session.panes(window[0], window[1]);
      }
      MenuScreen menu = game.session.menu(window[0], window[1]);
      if (menu != null) {
        game.session.menuArt(window[0], window[1]);
        game.session.menuFrame(window[0], window[1]);
      }
    }
  }

  @Test
  @Krav({"FX_R19.05", "FX_R07.10"})
  void theScreenThatSaysTheGameCannotStartIsPaintedWithBrokenDataOrTextsAndAGamepad() {
    String english =
        new String(ClientFixtures.asset("text/en.json"), java.nio.charset.StandardCharsets.UTF_8);
    List<Game> games =
        List.of(
            new Game("levels/grottan.json"),
            new Game(
                java.util.Map.of(
                    "text/en.json",
                    english
                        .replace("    \"hud.out\" : \"Out\",\n", "")
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                InputMapperTest.shipped(),
                System.getLogger("test")));
    for (Game game : games) {
      assertEquals("Spelet kan inte startas", game.menu().title());
      paintedEveryFrame(game);
      // A gamepad's help on the same screen, in the game's own words when the texts are broken.
      game.session.input().gamepad(1, InputMapperTest.pad(0f, -1f, 0f));
      game.session.frame(FRAME);
      assertTrue(game.menu().help().contains("A"), game.menu().help());
      paintedEveryFrame(game);
    }
  }

  @Test
  @Krav("FX_R19.05")
  void aBrokenFileOfEnglishNamesIsNamedOnTheScreenThatSaysTheGameCannotStart() {
    Game game =
        new Game(
            java.util.Map.of(
                "text/names/en.json", "{".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    assertEquals("Spelet kan inte startas", game.menu().title());
    assertTrue(
        String.join(" ", game.menu().lines()).contains("text/names/en.json"),
        game.menu().lines().toString());
    paintedEveryFrame(game);
  }
}
