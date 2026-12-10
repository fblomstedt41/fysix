package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's mission tool (FX_R11.11, FX_R10.12, docs/adr/0071): a mission's goals and events
 * built in forms with drop-down lists whose choices are the format's, objects chosen by clicking
 * them in the level, saved through the format, and names that follow a rename.
 */
class EditorMissionTest {

  static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return EditorSessionTest.row(editor, path);
  }

  /** Chooses in the panel by the word of the choice. */
  static void choose(EditorSession editor, String path, String word) {
    List<String> choices = row(editor, path).choices();
    assertTrue(choices.contains(word), word + " among " + choices);
    editor.choose(path, choices.indexOf(word));
  }

  /** A value of a record at a path of fields and places in lists, as {@code goals.1.place}. */
  static Object read(Record root, String path) {
    Object at = root;
    for (String step : path.split("\\.", -1)) {
      if (at instanceof List<?> list) {
        at = list.get(Integer.parseInt(step));
        continue;
      }
      Object value = null;
      for (java.lang.reflect.RecordComponent component : at.getClass().getRecordComponents()) {
        if (component.getName().equals(step)) {
          try {
            value = component.getAccessor().invoke(at);
          } catch (ReflectiveOperationException e) {
            throw new LinkageError("a field cannot be read", e);
          }
        }
      }
      at = value;
    }
    return at;
  }

  /** Presses a button of the panel. */
  static void press(EditorSession editor, String path) {
    assertEquals(EditorSession.Kind.BUTTON, row(editor, path).kind(), path);
    editor.choose(path, 0);
  }

  /** A new level with a zone, a pad, a container and a computer ship, and the mission tool. */
  static EditorSession withObjects(GameSessionTest.Game game, EditorHand hand) {
    EditorSession editor = game.session.editor();
    editor.tool(Tool.ZONE);
    hand.click(1000, 1000);
    hand.click(2000, 1000);
    hand.click(2000, 1500);
    hand.click(1000, 1500);
    hand.key("Enter");
    editor.tool(Tool.PAD);
    hand.click(4500, 600);
    editor.tool(Tool.CONTAINER);
    hand.click(4000, 3000);
    editor.tool(Tool.ENEMY);
    hand.click(5000, 3500);
    return editor;
  }

  @Test
  @Krav("FX_R11.11")
  void goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withObjects(game, hand);
    hand.key("J");
    assertTrue(editor.tools().get(List.of(Tool.values()).indexOf(Tool.MISSION)).active());
    assertEquals(
        "Uppdrag", editor.tools().get(List.of(Tool.values()).indexOf(Tool.MISSION)).label());
    assertEquals("Uppdrag: Banan har inget uppdrag.", editor.propertiesTitle());
    hand.click(1500, 1200);
    assertEquals("Ge banan ett uppdrag först: Nytt uppdrag i panelen.", editor.status());
    press(editor, "mission.new");
    assertEquals("New mission", editor.mission().name());
    assertTrue(editor.level().modes().contains(LevelDef.MODE_MISSION), "the level gets the mode");

    // A goal: its type chosen among the format's nine, in the format's order.
    press(editor, "mission.addGoal");
    EditorSession.PropertyRow type = row(editor, "goals.0.type");
    assertEquals(EditorSession.Kind.CHOICE, type.kind());
    assertEquals(
        List.of(
            "nå en plats",
            "förstöra",
            "skydda",
            "leverera last",
            "samla",
            "överleva",
            "hålla en zon",
            "flygkonst",
            "osedd"),
        type.choices());
    choose(editor, "goals.0.type", "hålla en zon");
    // The zone to hold: a drop-down of the level's zones, or a click on the zone.
    assertEquals(List.of("ingen", "zone-1"), row(editor, "goals.0.place").choices());
    assertEquals("Zon", row(editor, "mission.pick").value());
    hand.click(4500, 600);
    assertEquals("pad-1 kan inte väljas för Zon.", editor.status(), "a pad is no zone to hold");
    hand.click(1500, 1200);
    assertEquals("Zon: zone-1.", editor.status());
    assertEquals("zone-1", editor.mission().goals().get(0).place());
    editor.enter("goals.0.seconds", "15");
    editor.enter("goals.0.text", "Håll zonen");
    // What is chosen is ringed in the level.
    assertEquals(1, rings(editor), "the zone held is ringed");

    // A goal to destroy: a list, each object clicked in or out.
    press(editor, "mission.addGoal");
    choose(editor, "goals.1.type", "förstöra");
    assertEquals(EditorSession.Kind.CHOICES, row(editor, "goals.1.objects").kind());
    assertEquals(List.of("enemy-1", "container-1"), row(editor, "goals.1.objects").choices());
    hand.click(4000, 3000);
    hand.click(5000, 3500);
    assertEquals(List.of("container-1", "enemy-1"), editor.mission().goals().get(1).objects());
    hand.click(4000, 3000);
    assertEquals("Föremål: container-1 är inte längre med.", editor.status());
    assertEquals(List.of("enemy-1"), editor.mission().goals().get(1).objects());
    editor.choose("goals.1.objects", 1);
    assertEquals(List.of("enemy-1", "container-1"), editor.mission().goals().get(1).objects());
    // Its group: a click on a ship of the group chooses the group.
    editor.tool(Tool.GROUP);
    hand.click(5000, 3500);
    editor.tool(Tool.MISSION);
    choose(editor, "mission.pick", "Grupp");
    hand.click(5000, 3500);
    assertEquals("Grupp: grupp-1.", editor.status());
    assertEquals("grupp-1", editor.mission().goals().get(1).group());

    // An event: when the player goes into the zone, if the mission is played hard, there is an
    // explosion at the point clicked.
    press(editor, "mission.addEvent");
    assertEquals("Uppdrag: New mission", editor.propertiesTitle());
    choose(editor, "events.0.when.type", "något går in i eller ut ur en zon");
    assertEquals(List.of("in", "ut"), row(editor, "events.0.when.option").choices());
    choose(editor, "mission.pick", "När: Zon");
    hand.click(1200, 1400);
    assertEquals("zone-1", editor.mission().events().get(0).when().zone());
    press(editor, "mission.addCondition");
    choose(editor, "events.0.conditions.0.type", "svårighetsgraden");
    choose(editor, "events.0.conditions.0.name", "svår");
    press(editor, "mission.addAction");
    choose(editor, "events.0.actions.0.type", "utlös en explosion eller tryckvåg");
    assertEquals(
        List.of("explosion", "tryckvåg", "världsvåg"),
        row(editor, "events.0.actions.0.option").choices());
    choose(editor, "mission.pick", "Gör 1: plats");
    hand.click(3510, 2490);
    MissionDef.Action blast = editor.mission().events().get(0).actions().get(0);
    assertEquals(new Point(3500, 2500), new Point(blast.x(), blast.y()), "fastened to the grid");
    assertEquals(MissionDef.Action.EXPLODE, blast.type());
    assertEquals("Gör 1: plats: 3500, 2500.", editor.status());

    // Saved as one's own: the level, and the mission beside it, naming it, through the format.
    editor.saveAsOwn("prov");
    assertEquals("Sparad som banor/prov.json med uppdraget uppdrag/prov.json.", editor.status());
    MissionDef saved =
        Formats.readMission(
            new ByteArrayInputStream(game.home.files.get("uppdrag/prov.json")),
            "uppdrag/prov.json");
    assertEquals(editor.mission(), saved, "it reads back equal");
    assertEquals("banor/prov.json", saved.level());
    assertEquals(List.of(), MissionChecks.references(saved, editor.level()));
    assertEquals("Editor: banor/prov.json, uppdrag/prov.json", editor.title());
  }

  /** The rings of the mission tool on the canvas. */
  private static long rings(EditorSession editor) {
    return editor.canvas(EditorHand.WIDTH, EditorHand.HEIGHT).shapes().stream()
        .filter(s -> s instanceof DrawList.Disc d && d.colour() == Palette.YELLOW && !d.filled())
        .count();
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withObjects(game, hand);
    editor.tool(Tool.MISSION);
    press(editor, "mission.new");
    press(editor, "mission.addGoal");
    hand.click(1500, 1200);
    press(editor, "mission.addEvent");
    choose(editor, "events.0.when.type", "något förstörs");
    hand.click(4000, 3000);
    assertEquals("container-1", editor.mission().events().get(0).when().object());
    // Renamed with the select tool, in the object's own panel.
    editor.tool(Tool.SELECT);
    hand.click(1500, 1200);
    editor.enter("id", "hemma");
    hand.click(4000, 3000);
    editor.enter("id", "tunnan");
    assertEquals("hemma", editor.mission().goals().get(0).place());
    assertEquals("tunnan", editor.mission().events().get(0).when().object());
    editor.command(EditorSession.Command.UNDO);
    assertEquals("container-1", editor.mission().events().get(0).when().object(), "undone too");
    editor.command(EditorSession.Command.REDO);
    // Removed: the status says so at once, and the check lists it; its line goes to the event.
    editor.command(EditorSession.Command.DELETE);
    assertEquals(
        "Uppdraget nämner tunnan, som inte längre finns i banan; se felen.", editor.status());
    List<String> problems = new ArrayList<>();
    editor.problems().forEach(r -> problems.add(r.text()));
    int at = -1;
    for (int i = 0; i < problems.size(); i++) {
      if (problems.get(i).contains("events[event-1].when.object: the level has no object")) {
        at = i;
      }
    }
    assertTrue(at >= 0, problems.toString());
    editor.showProblem(at);
    assertTrue(editor.tools().get(List.of(Tool.values()).indexOf(Tool.MISSION)).active());
    assertEquals("händelse: event-1", row(editor, "mission.part").value(), "the event in hand");
    EditorSession.PropertyRow object = row(editor, "events.0.when.object");
    assertEquals("tunnan", object.value(), "the name it holds shows, to be changed");
    assertEquals(List.of("ingen", "enemy-1", "tunnan"), object.choices());
  }

  /**
   * The level of {@link #withObjects} with a pickup, and a mission to survive whose one event names
   * the container in a condition only, by a click, and the pickup in an action only.
   */
  private static EditorSession withAConditionAndAnActionThatName(
      GameSessionTest.Game game, EditorHand hand) {
    EditorSession editor = withObjects(game, hand);
    editor.tool(Tool.PICKUP);
    hand.click(2500, 3000);
    editor.tool(Tool.MISSION);
    press(editor, "mission.new");
    press(editor, "mission.addGoal");
    choose(editor, "goals.0.type", "överleva");
    press(editor, "mission.addEvent");
    press(editor, "mission.addCondition");
    choose(editor, "events.0.conditions.0.type", "något finns kvar");
    hand.click(4000, 3000);
    press(editor, "mission.addAction");
    choose(editor, "events.0.actions.0.type", "ge eller ta ett plock");
    choose(editor, "events.0.actions.0.name", "pickup-1");
    return editor;
  }

  @Test
  @Krav("FX_R11.11")
  void aConditionsObjectIsChosenByAClickAndIngenClearsAName() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withAConditionAndAnActionThatName(game, hand);
    MissionDef.Event event = editor.mission().events().get(0);
    assertEquals("container-1", event.conditions().get(0).object(), "chosen by the click");
    assertEquals("pickup-1", event.actions().get(0).name());
    // The first choice of a list of names is "ingen", which leaves the field with no name.
    assertEquals("ingen", row(editor, "events.0.conditions.0.object").choices().get(0));
    choose(editor, "events.0.conditions.0.object", "ingen");
    assertEquals("", editor.mission().events().get(0).conditions().get(0).object());
    assertEquals("ingen", row(editor, "events.0.conditions.0.object").value());
    choose(editor, "events.0.actions.0.name", "ingen");
    assertEquals("", editor.mission().events().get(0).actions().get(0).name());
  }

  @Test
  @Krav("FX_R11.11")
  void aNameOfAListIsTurnedOnAndOffAgainInThePanel() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withObjects(game, hand);
    editor.tool(Tool.MISSION);
    press(editor, "mission.new");
    press(editor, "mission.addGoal");
    choose(editor, "goals.0.type", "förstöra");
    assertEquals(List.of("enemy-1", "container-1"), row(editor, "goals.0.objects").choices());
    editor.choose("goals.0.objects", 0);
    editor.choose("goals.0.objects", 1);
    assertEquals(List.of("enemy-1", "container-1"), editor.mission().goals().get(0).objects());
    assertEquals(List.of(true, true), row(editor, "goals.0.objects").chosen());
    editor.choose("goals.0.objects", 0);
    assertEquals(List.of("container-1"), editor.mission().goals().get(0).objects());
    assertEquals(List.of(false, true), row(editor, "goals.0.objects").chosen());
    editor.choose("goals.0.objects", 1);
    assertEquals(List.of(), editor.mission().goals().get(0).objects());
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectOnlyAConditionOrAnActionNamesIsWarnedOfWhenRemoved() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withAConditionAndAnActionThatName(game, hand);
    editor.tool(Tool.SELECT);
    hand.click(4000, 3000);
    editor.command(EditorSession.Command.DELETE);
    assertEquals(
        "Uppdraget nämner container-1, som inte längre finns i banan; se felen.",
        editor.status(),
        "named by a condition");
    hand.click(2500, 3000);
    editor.command(EditorSession.Command.DELETE);
    assertEquals(
        "Uppdraget nämner pickup-1, som inte längre finns i banan; se felen.",
        editor.status(),
        "named by an action");
    // One the mission does not name goes without a word of the mission.
    hand.click(4500, 600);
    editor.command(EditorSession.Command.DELETE);
    assertTrue(!editor.status().startsWith("Uppdraget nämner"), editor.status());
    // And the check lists both, each at its part of the event.
    List<String> problems = new ArrayList<>();
    editor.problems().forEach(r -> problems.add(r.text()));
    assertTrue(
        problems.stream()
            .anyMatch(p -> p.contains("events[event-1].conditions[0].object: the level has no")),
        problems.toString());
    assertTrue(
        problems.stream()
            .anyMatch(p -> p.contains("events[event-1].actions[0].name: the level has no")),
        problems.toString());
  }

  @Test
  @Krav("FX_R10.12")
  void ofSeveralObjectsRemovedTogetherTheWarningNamesEveryOneTheMissionNames() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = withAConditionAndAnActionThatName(game, hand);
    editor.tool(Tool.SELECT);
    // The pad, which the mission does not name, and with it the container and the pickup, which
    // a condition and an action name.
    hand.click(4500, 600);
    hand.shiftClick(4000, 3000);
    hand.shiftClick(2500, 3000);
    assertEquals(1, editor.level().pads().size());
    editor.command(EditorSession.Command.DELETE);
    assertEquals(0, editor.level().pads().size(), "the three are gone");
    assertEquals(0, editor.level().containers().size());
    assertEquals(0, editor.level().pickups().size());
    assertEquals(
        "Uppdraget nämner container-1, pickup-1, som inte längre finns i banan; se felen.",
        editor.status(),
        "the second and the third removed, not only the first");
  }

  @Test
  @Krav({"FX_R11.22", "FX_R11.11"})
  void aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(Tool.ENEMY);
    hand.click(1000, 3500);
    hand.click(1500, 3500);
    hand.click(2000, 3500);
    editor.tool(Tool.GROUP);
    hand.click(1000, 3500);
    hand.click(2000, 3500);
    // A mission: to survive; at three seconds an event sends the group in, chosen by a click on
    // one of its ships.
    editor.tool(Tool.MISSION);
    press(editor, "mission.new");
    press(editor, "mission.addGoal");
    choose(editor, "goals.0.type", "överleva");
    press(editor, "mission.addEvent");
    choose(editor, "events.0.when.type", "en tid har gått");
    editor.enter("events.0.when.value", "3");
    press(editor, "mission.addAction");
    choose(editor, "events.0.actions.0.type", "skicka in en grupp");
    hand.click(2000, 3500);
    assertEquals("grupp-1", editor.mission().events().get(0).actions().get(0).name());
    editor.tool(Tool.TEST);
    hand.click(5500, 500);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    net.force2dev.fysix2.sim.api.WorldView view = game.session.view();
    assertEquals(4, view.shipCount(), "the player, the ship in play, the group's two");
    assertTrue(!view.status(1).destroyed(), "enemy-2 is in play from the start");
    assertTrue(view.status(2).destroyed() && view.status(3).destroyed(), "the group waits");
    for (int f = 0; f < 60 * 3 + 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    view = game.session.view();
    assertTrue(!view.status(2).destroyed() && !view.status(3).destroyed(), "the event sent it");
    List<String> came = new ArrayList<>();
    for (int slot = 2; slot < 4; slot++) {
      came.add(view.enemy(slot).id());
    }
    assertEquals(List.of("enemy-1", "enemy-3"), came, "the ships of the group");
  }

  @Test
  @Krav("FX_R11.26")
  void aMissionTheGameShipsIsOpenedInTheEditorCheckedAndTestPlayed() {
    // The tests' game has the test campaign in place of the shipped one (docs/adr/0073); this one
    // has the shipped campaign as itself, and so the missions the game ships.
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"));
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    String path = "missions/slungan.json";
    List<String> files = editor.levels();
    int at = files.indexOf(path + " (uppdrag)");
    assertTrue(at >= 0, files.toString());
    editor.open(at);
    assertEquals("Öppnade " + path + ".", editor.status());
    MissionDef file =
        Formats.readMission(new ByteArrayInputStream(ClientFixtures.asset(path)), path);
    assertEquals(file, editor.mission(), "the mission as its file has it");
    assertEquals("Editor: " + file.level() + ", " + path, editor.title());
    List<String> problems = new ArrayList<>();
    editor.problems().forEach(r -> problems.add(r.text()));
    assertEquals(List.of("Inga fel."), problems, "the check lists nothing");
    // Test played for a second: the mission's own goals are judged and its first event set off.
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    net.force2dev.fysix2.sim.api.MissionStatus status = game.session.view().mission();
    assertEquals(1.0, status.seconds(), 0.05);
    assertEquals(
        file.goals().stream().map(MissionDef.Goal::id).toList(),
        status.goals().stream().map(net.force2dev.fysix2.sim.api.GoalStatus::id).toList());
    List<String> panel = TestPlayPanelTest.panel(game);
    assertTrue(panel.contains("  0.0 s  " + file.events().get(0).id()), panel.toString());
  }

  @Test
  @Krav("FX_R11.11")
  void theTestMissionIsOpenedWithItsLevelAndItsPartsShownOneAtATime() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    List<String> files = editor.levels();
    int at = files.indexOf("missions/prov.json (uppdrag)");
    assertTrue(at >= 0, files.toString());
    editor.open(at);
    assertEquals("Öppnade missions/prov.json.", editor.status());
    assertEquals("Editor: levels/uppdragsprov.json, missions/prov.json", editor.title());
    assertEquals("Provuppdraget", editor.mission().name());
    assertTrue(editor.tools().get(List.of(Tool.values()).indexOf(Tool.MISSION)).active());
    assertEquals(
        List.of(
            "uppdraget",
            "mål: kristallerna",
            "mål: stenblocket",
            "mål: lagret",
            "mål: porten",
            "mål: osedd",
            "händelse: början",
            "händelse: utkiken",
            "händelse: kristall",
            "händelse: alla",
            "händelse: lagret",
            "händelse: stenen",
            "texter och namn"),
        row(editor, "mission.part").choices());
    assertEquals("Provuppdraget", row(editor, "name").value());
    assertEquals("levels/uppdragsprov.json", row(editor, "level").value());
    choose(editor, "mission.part", "händelse: utkiken");
    assertEquals("När: Zon", row(editor, "events.1.when.zone").label());
    assertEquals("utkiken", row(editor, "events.1.when.zone").value());
    assertEquals("Gör 1: Mål", row(editor, "events.1.actions.0.name").label());
    choose(editor, "mission.part", "texter och namn");
    assertEquals("Text 1: Namn", row(editor, "texts.0.id").label());
    assertEquals("kristaller", row(editor, "counters.0").value());
    assertNull(
        editor.properties().stream()
            .filter(r -> r.path().equals("mission.pick"))
            .findFirst()
            .orElse(null),
        "nothing of the texts is chosen in the level");
  }

  @Test
  @Krav({"FX_R11.11", "FX_R10.10"})
  void aMissionsStarLimitsAndSummariesAreMadeOnItsOwnPageAndSaved() {
    // Part A's stars and summaries (docs/adr/0070) in part B's forms (docs/adr/0071).
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    editor.open(editor.levels().indexOf("missions/prov.json (uppdrag)"));
    assertEquals("Stjärna 3: Tid", row(editor, "stars.2.seconds").label());
    assertEquals("180", row(editor, "stars.2.seconds").value());
    assertEquals("90", row(editor, "stars.2.fuel").value());
    assertEquals("40", row(editor, "stars.2.damage").value());
    assertTrue(
        editor.properties().stream().noneMatch(r -> r.path().equals("mission.add.stars")),
        "three stars at most");
    assertEquals(
        "Kristallerna är hemma och utkiken är fri. Bra flugit!", row(editor, "summaryWon").value());
    // The third taken away; a new third starts as the second, and is made to ask more.
    press(editor, "mission.remove.stars.2");
    assertEquals(2, editor.mission().stars().size());
    press(editor, "mission.add.stars");
    assertEquals(new MissionDef.Star(300, 0, 100), editor.mission().stars().get(2));
    editor.enter("stars.2.seconds", "200");
    editor.enter("stars.2.damage", "50");
    editor.enter("summaryWon", "Bra!");
    editor.enter("summaryLost", "Igen.");
    assertEquals(new MissionDef.Star(200, 0, 50), editor.mission().stars().get(2));
    editor.saveAsOwn("stjarnor");
    MissionDef saved =
        Formats.readMission(
            new ByteArrayInputStream(game.home.files.get("uppdrag/stjarnor.json")), "saved");
    assertEquals(
        List.of(
            new MissionDef.Star(0, 0, 0),
            new MissionDef.Star(300, 0, 100),
            new MissionDef.Star(200, 0, 50)),
        saved.stars());
    assertEquals("Bra!", saved.summaryWon());
    assertEquals("Igen.", saved.summaryLost());
  }
}
