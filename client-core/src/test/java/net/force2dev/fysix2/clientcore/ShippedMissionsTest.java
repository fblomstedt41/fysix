package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The walks over the missions the game ships with (docs/adr/0073): every file under {@code
 * assets/missions} is offered by the game and has a scripted pilot that plays it through, so that
 * no mission ships unplayed; and every one is what the game's own editor makes: it opens there with
 * its level, the editor's check finds nothing wrong, and saving it gives its files back.
 */
class ShippedMissionsTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static List<String> files(String folder) {
    try (Stream<Path> files = Files.list(ASSETS.resolve(folder))) {
      return files
          .map(path -> folder + "/" + path.getFileName())
          .filter(name -> name.endsWith(".json"))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R09.16")
  void everyShippedMissionHasAScriptThatPlaysItThrough() {
    List<String> shipped = files("missions");
    assertTrue(shipped.contains("missions/ovningen.json"), "the tutorial ships: " + shipped);
    // The game offers the missions its campaigns list (docs/adr/0073).
    List<String> offered =
        ShippedMatches.files(GameSessionTest.data(GameSessionTest.shipped())).stream()
            .sorted()
            .toList();
    for (String file : shipped) {
      assertTrue(
          MissionScripts.SCRIPTS.containsKey(file),
          file
              + " has no scripted pilot: give it one in MissionScripts and a test class of its"
              + " own with a playthrough, beside SlunganTest, before it ships (docs/adr/0073)");
      assertTrue(
          offered.contains(file),
          file + " lies among the game's files, and no campaign of the game lists it");
    }
    // Each is won by its script, from its start to its end.
    for (String file : shipped) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), file);
      match.fly(MissionRun.script(file), 600, () -> match.mission().over());
      assertTrue(
          match.mission().won(),
          file + " is not won by its script; its goals: " + match.mission().goals());
      // With every star, every optional goal, and about a third to spare on the limits of the
      // third star (at the least a quarter), so that three stars are within reach of a pilot
      // who holds only player 1's keys (docs/adr/0077 has the runs' numbers).
      MissionDef mission = MissionRun.mission(file);
      MissionStatus end = match.mission();
      String told =
          String.format(
              Locale.ROOT,
              "%s: %d stars in %.1f s, fuel %.1f, damage %.0f",
              file,
              end.stars(),
              end.seconds(),
              end.fuel(),
              end.damage());
      assertEquals(MissionDef.MOST_STARS, end.stars(), told);
      for (GoalStatus goal : end.goals()) {
        assertEquals(GoalStatus.State.DONE, goal.state(), told + ", the goal " + goal.id());
      }
      MissionDef.Star third = mission.stars().get(MissionDef.MOST_STARS - 1);
      assertTrue(third.seconds() > 0, file + " limits the third star's time");
      assertTrue(end.seconds() * 1.25 <= third.seconds(), told + ", of " + third);
      assertTrue(end.seconds() * 1.75 >= third.seconds(), told + ", of a loose " + third);
      assertTrue(third.fuel() == 0 || end.fuel() * 1.25 <= third.fuel(), told + ", of " + third);
      assertTrue(end.damage() <= third.damage() / 2, told + ", of " + third);
    }
    // And nothing is played that does not ship.
    assertEquals(shipped, MissionScripts.SCRIPTS.keySet().stream().sorted().toList());
    assertEquals(shipped, offered);
    assertEquals(files("campaigns"), GameData.CAMPAIGNS.stream().sorted().toList());
  }

  /** Every word a player of a mission is shown: its briefing, texts, goals and summaries. */
  private static List<String> words(MissionDef mission) {
    List<String> words = new ArrayList<>();
    words.add(mission.briefing());
    words.add(mission.summaryWon());
    words.add(mission.summaryLost());
    mission.texts().forEach(text -> words.add(text.text()));
    mission.goals().forEach(goal -> words.add(goal.text()));
    return words;
  }

  @Test
  @Krav("FX_R09.16")
  void everyShippedMissionsTextFitsTheBoardAndWritesItsDecimalsAsTheDisplayDoes() {
    // The display shows a mission's text on one line and writes a number with decimals with a
    // point (Texts.number); Snålskjuts' goal wrote 2,5 (the playtest leader's P22).
    List<String> wrong = new ArrayList<>();
    for (String file : files("missions")) {
      MissionDef mission = MissionRun.mission(file);
      for (MissionDef.Text text : mission.texts()) {
        if (text.text().length() > 125) {
          wrong.add(file + " " + text.id() + ": " + text.text().length() + " characters");
        }
      }
      for (String said : words(mission)) {
        if (said.matches("(?s).*\\d,\\d.*")) {
          wrong.add(file + ": a decimal comma in \"" + said + "\"");
        }
      }
    }
    assertEquals(List.of(), wrong);
  }

  @Test
  @Krav("FX_R09.16")
  void everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked() {
    // The mission review's M9 (docs/adr/0077, addendum): the tether's key was named in the
    // briefings only, and starting a mission again skips its briefing. Each mission with cargo is
    // flown by its script until its ship first holds a cargo on its tether; the last text the
    // board was given before that names the key, as the briefings do.
    List<String> cargoMissions = new ArrayList<>();
    for (String file : files("missions")) {
      if (MissionRun.level(file).cargo().isEmpty()) {
        continue;
      }
      cargoMissions.add(file);
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), file);
      assertTrue(
          match.fly(
              MissionRun.script(file),
              120,
              () -> match.view().tethers().stream().anyMatch(held -> held.slot() == 0)),
          file + ": the script hooked a cargo");
      List<SimEvent.MissionText> told = match.told(SimEvent.MissionText.class);
      assertTrue(!told.isEmpty(), file + ": a text was told");
      String last = told.getLast().text();
      assertTrue(
          last.contains("Enter") && last.contains("om tangenterna inte är ändrade"),
          file + ": the board's text when the cargo was hooked: " + last);
    }
    assertEquals(4, cargoMissions.size(), "the four cargo missions: " + cargoMissions);
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.14"})
  void everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles() {
    GameData data = GameSessionTest.data(GameSessionTest.shipped());
    for (String file : files("missions")) {
      MissionDef mission = MissionRun.mission(file);
      String levelFile = mission.level();
      LevelDocument document =
          LevelDocument.open(
              MissionRun.bytes(file),
              file,
              MissionRun.bytes(levelFile),
              levelFile,
              ShippedMatches.editorDefaults(data));
      List<String> problems = new ArrayList<>();
      for (Problem problem :
          LevelCheck.check(document.level(), document.mission(), ShippedMatches.play(data))) {
        problems.add(problem.severity() + " " + problem.message());
      }
      assertEquals(List.of(), problems, "the editor's check of " + file);
      // What the editor saves is the file, byte for byte: nothing in a shipped mission or its
      // level is beyond what the editor writes.
      assertEquals(
          new String(MissionRun.bytes(file), StandardCharsets.UTF_8),
          new String(document.missionFile(file), StandardCharsets.UTF_8),
          file + " as the editor saves it");
      assertEquals(
          new String(MissionRun.bytes(levelFile), StandardCharsets.UTF_8),
          new String(document.file(levelFile), StandardCharsets.UTF_8),
          levelFile + " as the editor saves it");
      // The level is made for missions, and the game offers it for nothing else.
      LevelDef level = document.level();
      assertEquals(List.of(LevelDef.MODE_MISSION), level.modes(), levelFile);
    }
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.11"})
  void theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt() {
    assertEquals(1, GameData.CAMPAIGNS.size());
    String file = GameData.CAMPAIGNS.get(0);
    CampaignDef campaign =
        Formats.readCampaign(new ByteArrayInputStream(MissionRun.bytes(file)), file);
    List<CampaignDef.Entry> missions = campaign.missions();
    assertEquals("missions/ovningen.json", missions.get(0).mission(), "the tutorial comes first");
    assertEquals(List.of(), missions.get(0).after(), "and is open from the start");
    // The tutorial and a campaign of at least ten missions after it (FX_R09.16).
    assertTrue(missions.size() - 1 >= 10, "ten missions after the tutorial: " + missions.size());
    // Every other mission is opened by exactly one mission, listed before it: so every mission is
    // reached from the tutorial, and no mission stands between a player and all the rest. The
    // campaign branches (docs/adr/0077).
    List<String> order = new ArrayList<>();
    List<String> opensMore = new ArrayList<>();
    for (CampaignDef.Entry entry : missions) {
      if (!order.isEmpty()) {
        assertEquals(1, entry.after().size(), entry.mission() + " is opened by one mission");
        String opener = entry.after().get(0);
        assertTrue(
            order.contains(opener),
            entry.mission() + " is opened by " + opener + ", which is not listed before it");
        if (!opener.equals(order.getLast())) {
          opensMore.add(opener);
        }
      }
      order.add(entry.mission());
    }
    assertEquals(
        List.of("missions/budet.json"), opensMore, "the mission after which the campaign branches");
    // Every shipped mission is in the campaign, which is the order the menu offers them in.
    assertEquals(ShippedMatches.files(GameSessionTest.data(GameSessionTest.shipped())), order);
    assertEquals(files("missions"), order.stream().sorted().toList());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.11"})
  void theGameKeepsEachBranchOfTheShippedCampaignShutUntilItsOwnOpenerIsWon() {
    // With the first three won and Budet not: both branches are shut.
    List<String> won =
        new ArrayList<>(
            List.of("missions/ovningen.json", "missions/slungan.json", "missions/snalskjuts.json"));
    assertEquals(List.of("Budet"), startable(won, "Budet", "Bogseringen", "Rivningen"));
    // Budet won opens the first mission of each branch, and no more of either.
    won.add("missions/budet.json");
    assertEquals(
        List.of("Bogseringen", "Rivningen"),
        startable(won, "Bogseringen", "Kometen", "Rivningen", "Krökta skott"));
    // A mission of the one branch opens the next of that branch, and nothing of the other.
    won.add("missions/rivningen.json");
    assertEquals(
        List.of("Bogseringen", "Krökta skott"),
        startable(won, "Bogseringen", "Kometen", "Krökta skott", "Tjuven"));
  }

  @Test
  @Krav("FX_R09.16")
  void theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere() {
    GameData data = MissionRun.shipped();
    double burst = ShippedMatches.tuning(data).value("afterburner.factor");
    double shipRadius = ShippedMatches.fighter(data).radius();
    List<String> held = new ArrayList<>();
    for (String file : files("missions")) {
      MissionDef mission = MissionRun.mission(file);
      LevelDef level = MissionRun.level(file);
      MissionRun.Match match = new MissionRun.Match(data, file);
      boolean afterburner = mission.start().ability().equals("afterburner");
      double lift = match.view().status(0).acceleration() * (afterburner ? burst : 1);
      for (int b = 0; b < level.bodies().size(); b++) {
        BodyDef body = level.bodies().get(b);
        BodyState now = match.view().body(b);
        double pull = match.view().pullFrom(b, now.x() + body.radius() + shipRadius, now.y());
        if (pull <= lift) {
          // The mission's ship lifts from it; with the afterburner, only while there is fuel,
          // so a body that needs the burst stands on a level whose fuel does not run out.
          boolean needsBurst = pull > match.view().status(0).acceleration();
          assertTrue(
              !needsBurst || level.fuel().equals(LevelDef.FUEL_UNLIMITED),
              file
                  + ": only the afterburner lifts a ship from "
                  + body.id()
                  + ", and it can run dry");
          continue;
        }
        held.add(file + " " + body.id());
        // The mission review's defect B1 (docs/adr/0077): a ship that came to rest there stood
        // until the clock ran out. A star's heat takes it; any other such body has a zone on its
        // ground that does, all the way round, and a zone does not move, so neither does the body.
        if (body.star() != null) {
          assertTrue(body.star().heat() >= 20, file + ": the heat of " + body.id());
          continue;
        }
        assertTrue(body.orbit() == null, file + ": " + body.id() + " moves, and holds a ship down");
        for (int k = 0; k < 360; k++) {
          double x = body.x() + Math.cos(Math.toRadians(k)) * (body.radius() + shipRadius);
          double y = body.y() + Math.sin(Math.toRadians(k)) * (body.radius() + shipRadius);
          double damage = 0;
          for (ZoneDef zone : level.zones()) {
            damage += zone.damage() > 0 && MissionScripts.within(zone, x, y) ? zone.damage() : 0;
          }
          assertTrue(
              damage >= 30,
              file
                  + ": a ship landed on "
                  + body.id()
                  + ", "
                  + k
                  + "° round it, cannot lift ("
                  + pull
                  + " e/s² against "
                  + lift
                  + ") and the ground there takes "
                  + damage
                  + " points a second");
        }
      }
    }
    // The bodies this holds for, so that a level changed is seen here.
    assertEquals(
        List.of(
            "missions/bargning.json Härden",
            "missions/flykten.json Novan",
            "missions/krokta-skott.json Svartklotet",
            "missions/samlaren.json Dimjätten",
            "missions/snalskjuts.json Jätten",
            "missions/tjuven.json Smygklotet"),
        held);
  }

  /** Which of some missions the game lets a player start who has won some missions. */
  private static List<String> startable(List<String> won, String... names) {
    MemoryHome home = new MemoryHome();
    List<ProgressDef.Entry> entries = new ArrayList<>();
    for (String file : won) {
      entries.add(new ProgressDef.Entry("", file, 1));
    }
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, entries), progress);
    home.files.put("framsteg.json", progress.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"), home);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 8 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    List<String> open = new ArrayList<>();
    for (String name : names) {
      game.select("Uppdrag");
      for (int i = 0; i < 40 && !game.value("Uppdrag").startsWith(name); i++) {
        game.press("Right");
      }
      assertTrue(game.value("Uppdrag").startsWith(name), "the menu offers " + name);
      boolean enabled =
          game.menu().rows().stream()
              .filter(row -> row.label().equals("Starta"))
              .findFirst()
              .orElseThrow()
              .enabled();
      assertEquals(!enabled, game.value("Uppdrag").contains("låst"), name + " is told as locked");
      if (enabled) {
        open.add(name);
      }
    }
    return open;
  }
}
