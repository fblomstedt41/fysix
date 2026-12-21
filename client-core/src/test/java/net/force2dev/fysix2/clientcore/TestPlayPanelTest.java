package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The panel of a test play from the editor (docs/adr/0071): the events set off in order, the
 * counters, flags, timers and goals, an event set off by hand (FX_R11.21); and the time, fuel, top
 * speed and damage of the play (FX_R11.16).
 */
class TestPlayPanelTest {

  private static MissionDef.Goal goal(
      String id, String type, boolean required, boolean hidden, String place, double seconds) {
    return new MissionDef.Goal(
        id, type, "", required, hidden, 0, 0, place, List.of(), "", 0, 0, 0, false, 0, seconds, "",
        "", 0, 0, 0);
  }

  private static MissionDef.Trigger when(String type, String name, double value) {
    return new MissionDef.Trigger(type, "", "", name, value, "");
  }

  private static MissionDef.Action act(
      String type, String name, String option, double x, double y, double value, double reach) {
    return new MissionDef.Action(type, name, "", option, x, y, value, reach);
  }

  /**
   * A mission on the test level for missions: a counter counted every second and one set to 40, a
   * flag cleared and one set, two timers started with different times and one not, a goal to
   * survive, a hidden one, one reached after a second and one an event fails; and an event that
   * never comes by itself, which sets off a blast where the player starts, sets the first flag,
   * shows the hidden goal and fails the last.
   */
  static byte[] panelMission() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Panelen",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("n", "m"),
            List.of("f", "g"),
            List.of("t", "u", "v"),
            List.of(new MissionDef.Text("hej", "Hej!")),
            List.of(
                goal("överlev", MissionDef.Goal.SURVIVE, true, false, "", 600),
                goal("porten", MissionDef.Goal.REACH, false, true, "porten", 0),
                goal("klar", MissionDef.Goal.SURVIVE, false, false, "", 1),
                goal("miste", MissionDef.Goal.SURVIVE, false, false, "", 300)),
            List.of(
                new MissionDef.Event(
                    "början",
                    when(MissionDef.Trigger.START, "", 0),
                    List.of(),
                    List.of(
                        act(MissionDef.Action.TEXT, "hej", "", 0, 0, 0, 0),
                        act(MissionDef.Action.TIMER, "t", "", 0, 0, 30, 0),
                        act(MissionDef.Action.TIMER, "v", "", 0, 0, 10, 0),
                        act(MissionDef.Action.COUNTER, "m", "set", 0, 0, 40, 0),
                        act(MissionDef.Action.FLAG, "g", "set", 0, 0, 0, 0)),
                    false,
                    0),
                new MissionDef.Event(
                    "sekund",
                    when(MissionDef.Trigger.TIME, "", 1),
                    List.of(),
                    List.of(act(MissionDef.Action.COUNTER, "n", "add", 0, 0, 1, 0)),
                    true,
                    0),
                new MissionDef.Event(
                    "smäll",
                    when(MissionDef.Trigger.COUNTER, "n", 999),
                    List.of(),
                    List.of(
                        act(MissionDef.Action.EXPLODE, "", "explosion", 300, 90, 4000, 200),
                        act(MissionDef.Action.FLAG, "f", "set", 0, 0, 0, 0),
                        act(MissionDef.Action.SHOW_GOAL, "porten", "show", 0, 0, 0, 0),
                        act(MissionDef.Action.SET_GOAL, "miste", "failed", 0, 0, 0, 0),
                        act(MissionDef.Action.CHECKPOINT, "", "", 300, 300, 90, 0)),
                    false,
                    0)),
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  /** The test play's panel, in the pane's upper right corner. */
  static List<String> panel(GameSessionTest.Game game) {
    for (HudBlock block : game.session.panes(1280, 720).get(0).hud()) {
      if (block.corner() == 1 && block.lines().get(0).equals("Provspel")) {
        return block.lines();
      }
    }
    throw new AssertionError("no panel in " + game.session.panes(1280, 720).get(0).hud());
  }

  /** Opens an own mission in the editor and test plays it from its start point. */
  static GameSessionTest.Game testPlayed(String file, byte[] mission) {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    game.home.files.put(file, mission);
    EditorSession editor = game.session.editor();
    int at = editor.levels().indexOf(file + " (eget uppdrag)");
    assertTrue(at >= 0, editor.levels().toString());
    editor.open(at);
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    return game;
  }

  private static void play(GameSessionTest.Game game, double seconds) {
    for (int f = 0; f < Math.round(seconds * 60); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  @Test
  @Krav("FX_R11.21")
  void thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand() {
    GameSessionTest.Game game = testPlayed("uppdrag/panelen.json", panelMission());
    play(game, 2.2);
    List<String> lines = panel(game);
    int goals = lines.indexOf("Mål:");
    assertEquals("  överlev: pågår (2 av 600)", lines.get(goals + 1));
    assertEquals("  porten: pågår, dolt", lines.get(goals + 2));
    assertEquals("  klar: nått (1 av 1)", lines.get(goals + 3));
    assertEquals("  miste: pågår (2 av 300)", lines.get(goals + 4));
    // Each counter, flag and timer with its own value, by its name.
    assertEquals(List.of("Räknare:", "  n = 2", "  m = 40"), lines.subList(goals + 5, goals + 8));
    assertEquals(
        List.of("Flaggor:", "  f: nollställd", "  g: satt"), lines.subList(goals + 8, goals + 11));
    assertEquals("Tidräknare:", lines.get(goals + 11));
    assertTrue(lines.get(goals + 12).matches("  t: 27\\.\\d s kvar"), lines.get(goals + 12));
    assertEquals("  u: stoppad", lines.get(goals + 13));
    assertTrue(lines.get(goals + 14).matches("  v: 7\\.\\d s kvar"), lines.get(goals + 14));
    int events = lines.indexOf("Utlösta händelser:");
    assertEquals(goals + 15, events, "nothing more of them: " + lines);
    assertEquals(
        List.of("  0.0 s  början", "  1.0 s  sekund", "  2.0 s  sekund"),
        lines.subList(events + 1, events + 4),
        "set off in order, each with its time");
    assertEquals("F6 F7 väljer, F8 utlöser: början", lines.get(lines.size() - 1));
    // The third event, chosen and set off by hand: told as such, and its actions done.
    game.press("F7");
    game.press("F7");
    play(game, 0.1);
    assertEquals("F6 F7 väljer, F8 utlöser: smäll", panel(game).get(panel(game).size() - 1));
    game.press("F8");
    play(game, 0.2);
    lines = panel(game);
    events = lines.indexOf("Utlösta händelser:");
    assertTrue(
        lines.get(events + 4).matches("  2\\.[2-4] s  smäll \\(för hand\\)"), lines.toString());
    assertTrue(lines.contains("  f: satt"), lines.toString());
    assertTrue(lines.contains("  porten: pågår"), "shown by the event: " + lines);
    assertTrue(
        lines.stream().anyMatch(line -> line.startsWith("  miste: misslyckat")),
        "failed by it: " + lines);
    // Back a step chooses the one before.
    game.press("F6");
    play(game, 0.1);
    assertEquals("F6 F7 väljer, F8 utlöser: sekund", panel(game).get(panel(game).size() - 1));
  }

  /**
   * A mission with three goals that stay hidden: a second in, an event sets the first reached and
   * the second failed, and shows neither.
   */
  private static byte[] hiddenGoalsSettled() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Dolda",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(
                goal("överlev", MissionDef.Goal.SURVIVE, true, false, "", 600),
                goal("nådd", MissionDef.Goal.REACH, false, true, "porten", 0),
                goal("missad", MissionDef.Goal.REACH, false, true, "porten", 0),
                goal("väntar", MissionDef.Goal.REACH, false, true, "porten", 0)),
            List.of(
                new MissionDef.Event(
                    "avgör",
                    when(MissionDef.Trigger.TIME, "", 1),
                    List.of(),
                    List.of(
                        act(MissionDef.Action.SET_GOAL, "nådd", "done", 0, 0, 0, 0),
                        act(MissionDef.Action.SET_GOAL, "missad", "failed", 0, 0, 0, 0)),
                    false,
                    0)),
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  @Test
  @Krav("FX_R11.21")
  void aHiddenGoalIsListedWithTheStateItHasReachedFailedOrPending() {
    GameSessionTest.Game game = testPlayed("uppdrag/dolda.json", hiddenGoalsSettled());
    play(game, 0.5);
    List<String> lines = panel(game);
    int goals = lines.indexOf("Mål:");
    assertEquals(
        List.of("  nådd: pågår, dolt", "  missad: pågår, dolt", "  väntar: pågår, dolt"),
        lines.subList(goals + 2, goals + 5));
    play(game, 1.0);
    lines = panel(game);
    assertEquals(
        List.of("  nådd: nått, dolt", "  missad: misslyckat, dolt", "  väntar: pågår, dolt"),
        lines.subList(goals + 2, goals + 5),
        "each still hidden, with its own state");
  }

  /**
   * Three events set off in the same step, a second in, listed in the mission in an order that is
   * neither their names' nor its reverse; and a fourth half a second later.
   */
  private static byte[] oneStepsEvents() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Samtidigt",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(goal("överlev", MissionDef.Goal.SURVIVE, true, false, "", 600)),
            List.of(
                new MissionDef.Event(
                    "mitten", when(MissionDef.Trigger.TIME, "", 1), List.of(), List.of(), false, 0),
                new MissionDef.Event(
                    "sist", when(MissionDef.Trigger.TIME, "", 1.5), List.of(), List.of(), false, 0),
                new MissionDef.Event(
                    "början", when(MissionDef.Trigger.TIME, "", 1), List.of(), List.of(), false, 0),
                new MissionDef.Event(
                    "slutet",
                    when(MissionDef.Trigger.TIME, "", 1),
                    List.of(),
                    List.of(),
                    false,
                    0)),
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  @Test
  @Krav("FX_R11.21")
  void theEventsSetOffInOneStepAreListedInTheOrderTheyHappenedThatOfTheMission() {
    GameSessionTest.Game game = testPlayed("uppdrag/samtidigt.json", oneStepsEvents());
    play(game, 1.7);
    List<String> lines = panel(game);
    int events = lines.indexOf("Utlösta händelser:");
    assertEquals(
        List.of("  1.0 s  mitten", "  1.0 s  början", "  1.0 s  slutet", "  1.5 s  sist"),
        lines.subList(events + 1, events + 5),
        "the three of one step in the mission's order, then the next: " + lines);
  }

  @Test
  @Krav("FX_R11.21")
  void thePanelListsTheLatestEightEventsSetOff() {
    // The start and nine seconds counted are ten events: the two first are no longer listed.
    GameSessionTest.Game game = testPlayed("uppdrag/panelen.json", panelMission());
    play(game, 9.2);
    List<String> lines = panel(game);
    int events = lines.indexOf("Utlösta händelser:");
    assertEquals(
        List.of(
            "  2.0 s  sekund",
            "  3.0 s  sekund",
            "  4.0 s  sekund",
            "  5.0 s  sekund",
            "  6.0 s  sekund",
            "  7.0 s  sekund",
            "  8.0 s  sekund",
            "  9.0 s  sekund"),
        lines.subList(events + 1, lines.size() - 1));
  }

  /**
   * What the player's ship did in a test play, read from the world after every frame: the highest
   * speed it had, what its shield and its hull lost, and the fuel gone from its tank. The panel's
   * numbers are compared with these.
   */
  private static final class Watched {
    private final GameSessionTest.Game game;
    private final double fuelAtStart;
    private double hull;
    private double shield;
    double topSpeed;
    double hullLost;
    double shieldLost;

    Watched(GameSessionTest.Game game) {
      this.game = game;
      net.force2dev.fysix2.sim.api.ShipStatus status = game.session.view().status(0);
      fuelAtStart = status.fuel();
      hull = status.hull();
      shield = status.shield();
    }

    void play(double seconds) {
      for (int f = 0; f < Math.round(seconds * 60); f++) {
        frame();
      }
    }

    void press(String key) {
      game.session.input().keyDown(key);
      frame();
      game.session.input().keyUp(key);
      frame();
    }

    private void frame() {
      game.session.frame(GameSessionTest.FRAME);
      net.force2dev.fysix2.sim.api.ShipStatus status = game.session.view().status(0);
      net.force2dev.fysix2.sim.api.ShipState ship = game.session.view().ship(0);
      topSpeed = Math.max(topSpeed, Math.hypot(ship.velocityX(), ship.velocityY()));
      // What is lost in a frame; what the shield gains back between hits is not taken off.
      hullLost += Math.max(0, hull - status.hull());
      shieldLost += Math.max(0, shield - status.shield());
      hull = status.hull();
      shield = status.shield();
    }

    double speedNow() {
      net.force2dev.fysix2.sim.api.ShipState ship = game.session.view().ship(0);
      return Math.hypot(ship.velocityX(), ship.velocityY());
    }

    double fuelBurnt() {
      return fuelAtStart - game.session.view().status(0).fuel();
    }
  }

  /** The numbers of the panel's two first lines: the time, the fuel, the top speed, the damage. */
  private static double[] numbers(List<String> lines) {
    java.util.regex.Matcher first =
        java.util.regex.Pattern.compile("Tid (\\d+\\.\\d) s   Bränsle (\\d+)")
            .matcher(lines.get(1));
    java.util.regex.Matcher second =
        java.util.regex.Pattern.compile("Toppfart (\\d+) e/s   Skada (\\d+)").matcher(lines.get(2));
    assertTrue(first.matches() && second.matches(), lines.subList(1, 3).toString());
    return new double[] {
      Double.parseDouble(first.group(1)),
      Double.parseDouble(first.group(2)),
      Double.parseDouble(second.group(1)),
      Double.parseDouble(second.group(2))
    };
  }

  /**
   * Compares the panel with a flight that is known: so long played, the engine at full for so long
   * (the Fighter burns a unit of fuel a second, {@code fuel.engineRate}), the highest speed the
   * ship had, and what its shield and its hull lost to a blast that went through the shield.
   */
  private static void assertPanelShows(
      List<String> lines, double seconds, double thrustSeconds, Watched watched) {
    double[] shown = numbers(lines);
    String panel =
        lines.subList(1, 3)
            + " for "
            + watched.topSpeed
            + " e/s at most, hull "
            + watched.hullLost
            + " and shield "
            + watched.shieldLost
            + " lost";
    assertEquals(seconds, shown[0], 0.11, "the time played: " + panel);
    assertEquals(thrustSeconds, watched.fuelBurnt(), 0.05, "a unit a second is gone from the tank");
    assertEquals(thrustSeconds, shown[1], 1e-9, "the fuel burnt: " + panel);
    assertTrue(watched.topSpeed > 100, "the ship flew: " + panel);
    assertEquals(watched.topSpeed, shown[2], 1.0, "the highest speed the ship had: " + panel);
    assertTrue(
        watched.hullLost > 5 && watched.shieldLost > 5,
        "the blast went through the shield to the hull: " + panel);
    assertEquals(
        watched.hullLost + watched.shieldLost,
        shown[3],
        1.0,
        "the shield's loss and the hull's together: " + panel);
  }

  @Test
  @Krav("FX_R11.16")
  void theTestPlayShowsItsTimeFuelTopSpeedAndDamage() {
    GameSessionTest.Game game = testPlayed("uppdrag/panelen.json", panelMission());
    Watched watched = new Watched(game);
    watched.play(0.5);
    // Nothing burnt and whole; the ship has sunk the little way down onto its pad.
    double[] start = numbers(panel(game));
    assertEquals(List.of("Provspel", "Tid 0.5 s   Bränsle 0"), panel(game).subList(0, 2));
    assertEquals(watched.topSpeed, start[2], 1.0, "the speed it came down at");
    assertEquals(0, start[3], "no damage");
    // The blast set off by hand where the ship stands hurts it and throws it.
    watched.press("F7");
    watched.press("F7");
    watched.press("F8");
    watched.play(0.4);
    // Three seconds at full thrust, then two with the engine off: the level's pull slows the ship,
    // and the top speed is still the highest it had.
    game.session.input().keyDown("Up");
    watched.play(3.0);
    game.session.input().keyUp("Up");
    watched.play(2.0);
    assertTrue(
        watched.speedNow() < watched.topSpeed - 20,
        "slower now, " + watched.speedNow() + ", than at most, " + watched.topSpeed);
    // 0.5 s, six frames of keys, 0.4 s, 3 s and 2 s: six seconds in all.
    assertPanelShows(panel(game), 6.0, 3.0, watched);
    assertEquals(
        game.session.view().mission().seconds(), numbers(panel(game))[0], 0.05, "the mission's");
  }

  /**
   * A mission won once the player has lasted a second, with one star for winning, and two events
   * that never come by themselves: a blast where the player starts, and a blast 1250 e above it,
   * whose front takes more than a second to come to the ship.
   */
  private static byte[] wonAtOneSecond() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Sekunden",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("n"),
            List.of(),
            List.of(),
            List.of(),
            List.of(goal("sekunden", MissionDef.Goal.SURVIVE, true, false, "", 1)),
            List.of(
                new MissionDef.Event(
                    "smäll",
                    when(MissionDef.Trigger.COUNTER, "n", 999),
                    List.of(),
                    List.of(act(MissionDef.Action.EXPLODE, "", "explosion", 300, 90, 4000, 200)),
                    false,
                    0),
                new MissionDef.Event(
                    "sent",
                    when(MissionDef.Trigger.COUNTER, "n", 998),
                    List.of(),
                    List.of(act(MissionDef.Action.EXPLODE, "", "explosion", 300, 1300, 1200, 8000)),
                    false,
                    0)),
            List.of(new MissionDef.Star(0, 0, 0)),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  @Test
  @Krav("FX_R11.16")
  void aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy() {
    // The panel's numbers are a basis for star limits (FX_R11.16): of a mission they are the
    // mission's own time, fuel and damage, which its stars judge (docs/adr/0070, 0071).
    // The mission is won at one second; the player goes on burning fuel in the end's two seconds,
    // which the stars do not judge and the panel does not count.
    // The far blast is set off before the end and comes to the ship after it. Before the W9 gate
    // it hurt the ship there, and neither the mission nor the panel counted it; since then a ship
    // that has won is not hurt (docs/adr/0104, addendum 2026-12-11), and the panel shows the
    // damage the mission judges.
    GameSessionTest.Game game = testPlayed("uppdrag/sekunden.json", wonAtOneSecond());
    game.press("F8");
    game.press("F7");
    game.press("F8");
    game.session.input().keyDown("Up");
    for (int f = 0; f < 120 && !game.session.view().mission().over(); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    net.force2dev.fysix2.sim.api.ShipStatus atTheEnd = game.session.view().status(0);
    double countedAtTheEnd = game.session.view().mission().damage();
    play(game, 0.8);
    game.session.input().keyUp("Up");
    net.force2dev.fysix2.sim.api.MissionStatus status = game.session.view().mission();
    assertTrue(status.over() && status.won() && status.stars() == 1, status.toString());
    net.force2dev.fysix2.sim.api.ShipStatus later = game.session.view().status(0);
    double after = atTheEnd.hull() + atTheEnd.shield() - later.hull() - later.shield();
    assertTrue(after <= 1e-9, "the far blast hurt the ship after the mission's end: " + after);
    assertEquals(countedAtTheEnd, status.damage(), 1e-9, "which the mission does not count");
    List<String> lines = panel(game);
    double seconds = Double.parseDouble(lines.get(1).split(" ", -1)[1]);
    double fuel = Double.parseDouble(lines.get(1).substring(lines.get(1).lastIndexOf(' ') + 1));
    double damage = Double.parseDouble(lines.get(2).substring(lines.get(2).indexOf("Skada") + 6));
    assertTrue(
        status.fuel() > 0.5 && status.damage() > 1, "fuel burnt and damage taken: " + status);
    assertEquals(status.seconds(), seconds, 0.05, "the mission's time, not the match's: " + lines);
    assertEquals(1.0, seconds, 0.05, "won at a second: " + lines);
    assertEquals(status.fuel(), fuel, 0.5, "the fuel the stars judge: " + lines);
    assertEquals(status.damage(), damage, 0.5, "the damage the stars judge: " + lines);
  }

  @Test
  @Krav("FX_R11.16")
  void aLevelTestPlayedWithoutAMissionShowsTheSameNumbersAndNothingOfAMission() {
    // A new level, which has no pull: the ship starts at (1000, 2000) pointing at a mine 50 e
    // away, made strong enough to go through the shield.
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.MINE);
    hand.click(1050, 2000);
    editor.enter("strength", "6000");
    assertEquals(6000, editor.level().mines().get(0).strength());
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    Watched watched = new Watched(game);
    watched.play(1.0);
    List<String> lines = panel(game);
    assertEquals(
        List.of("Provspel", "Tid 1.0 s   Bränsle 0", "Toppfart 0 e/s   Skada 0"),
        lines,
        "a second standing still, and nothing of a mission");
    watched.press("F8");
    assertEquals(3, panel(game).size(), "no mission, no event to set off");
    // Two seconds at full thrust, into the mine, and half a second on.
    game.session.input().keyDown("Up");
    watched.play(2.0);
    game.session.input().keyUp("Up");
    watched.play(0.5);
    // A second, two frames of a key, two seconds and a half.
    assertPanelShows(panel(game), 3.5, 2.0, watched);
    assertEquals(3, panel(game).size());
  }

  // ---- From the second requirements audit (krav-runda-2, note 1)

  @Test
  @Krav("FX_R11.16")
  void aHitTheShieldTakesWholeIsDamageInTheLevelsPanel() {
    // A new level, and a mine as the editor places it, 50 e in front of the ship: its blast is
    // weaker than the shield.
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.MINE);
    hand.click(1050, 2000);
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    Watched watched = new Watched(game);
    game.session.input().keyDown("Up");
    watched.play(1.5);
    game.session.input().keyUp("Up");
    watched.play(0.5);
    assertEquals(0, watched.hullLost, "the hull is whole");
    assertTrue(watched.shieldLost > 5, "the shield took the blast: " + watched.shieldLost);
    assertEquals(watched.shieldLost, numbers(panel(game))[3], 1.0, panel(game).toString());
  }

  @Test
  @Krav("FX_R11.16")
  void theDamageInTheLevelsPanelIsThePlayersAndNotAComputerShips() {
    // A new level with a computer ship 150 e in front of the player, who fires at it.
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.ENEMY);
    hand.click(1150, 2000);
    assertEquals(1, editor.level().enemies().size());
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    assertEquals(2, game.session.view().shipCount(), "the player and the computer's ship");
    Watched watched = new Watched(game);
    net.force2dev.fysix2.sim.api.ShipStatus other = game.session.view().status(1);
    double whole = other.hull() + other.shield();
    double otherLost = 0;
    game.session.input().keyDown(".");
    for (int f = 0; f < 90 && otherLost < 20; f++) {
      watched.play(1.0 / 60);
      other = game.session.view().status(1);
      otherLost =
          Math.max(otherLost, other.destroyed() ? whole : whole - other.hull() - other.shield());
    }
    game.session.input().keyUp(".");
    assertTrue(otherLost >= 20, "the computer's ship is hurt: " + otherLost);
    assertEquals(
        watched.hullLost + watched.shieldLost,
        numbers(panel(game))[3],
        1.0,
        "what the player's own ship lost, and no more: " + panel(game));
  }
}
