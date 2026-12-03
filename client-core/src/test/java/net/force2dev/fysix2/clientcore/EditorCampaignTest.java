package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Command;
import net.force2dev.fysix2.clientcore.api.EditorSession.Kind;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's campaign tool (FX_R11.19, docs/adr/0074): a campaign made, named and described, its
 * missions added from those there are, moved and removed, what opens each chosen, the check's list
 * of what is wrong with it, and the campaign saved among the player's own files through the format.
 */
class EditorCampaignTest {

  private static final String EGEN_A = "uppdrag/egen-a.json";
  private static final String EGEN_B = "uppdrag/egen-b.json";

  /** A mission file: the game's first mission under another name. */
  static byte[] mission(String name) {
    String path = GameSessionTest.MISSIONS.get(0);
    MissionDef first =
        Formats.readMission(new ByteArrayInputStream(GameSessionTest.file(Map.of(), path)), path);
    MissionDef named =
        new MissionDef(
            first.formatVersion(),
            name,
            first.level(),
            first.briefing(),
            first.start(),
            first.timeLimit(),
            first.counters(),
            first.flags(),
            first.timers(),
            first.texts(),
            first.goals(),
            first.events(),
            first.stars(),
            first.summaryWon(),
            first.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(named, out);
    return out.toByteArray();
  }

  /** The player's files with two own missions, Egen A and Egen B. */
  static MemoryHome homeWithMissions() {
    MemoryHome home = new MemoryHome();
    home.files.put(EGEN_A, mission("Egen A"));
    home.files.put(EGEN_B, mission("Egen B"));
    return home;
  }

  /** The game in its editor, with the player's files given. */
  static GameSessionTest.Game inEditor(MemoryHome home) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home);
    game.select("Editor");
    game.press("Enter");
    assertNotNull(game.session.editor());
    return game;
  }

  private static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return EditorSessionTest.row(editor, path);
  }

  private static boolean has(EditorSession editor, String path) {
    return editor.properties().stream().anyMatch(row -> row.path().equals(path));
  }

  private static void press(EditorSession editor, String path) {
    EditorMissionTest.press(editor, path);
  }

  /** Adds a mission to the campaign by the path of its file. */
  private static void add(EditorSession editor, String mission) {
    List<String> choices = row(editor, "campaignPage.add").choices();
    for (int i = 0; i < choices.size(); i++) {
      if (choices.get(i).endsWith(" (" + mission + ")")) {
        editor.choose("campaignPage.add", i);
        return;
      }
    }
    throw new AssertionError(mission + " is not offered among " + choices);
  }

  /** Turns on or off one of the missions that open a mission, by the word of the choice. */
  private static void openedBy(EditorSession editor, int mission, String word) {
    String path = "missions." + mission + ".after";
    List<String> choices = row(editor, path).choices();
    assertTrue(choices.contains(word), word + " among " + choices);
    editor.choose(path, choices.indexOf(word));
  }

  private static List<String> shownMissions(EditorSession editor) {
    List<String> shown = new ArrayList<>();
    for (int m = 0; has(editor, "missions." + m); m++) {
      shown.add(row(editor, "missions." + m).value());
    }
    return shown;
  }

  private static List<String> problems(EditorSession editor) {
    List<String> lines = new ArrayList<>();
    editor.problems().forEach(line -> lines.add(line.text()));
    return lines;
  }

  private static List<String> campaignProblems(EditorSession editor) {
    return problems(editor).stream().filter(line -> line.contains("campaign: ")).toList();
  }

  private static CampaignDef saved(GameSessionTest.Game game, String path) {
    byte[] file = game.home.files.get(path);
    assertNotNull(file, path + " among " + game.home.files.keySet());
    return Formats.readCampaign(new ByteArrayInputStream(file), path);
  }

  private static EditorSession.Button tool(EditorSession editor, Tool tool) {
    return editor.tools().get(List.of(Tool.values()).indexOf(tool));
  }

  /** A campaign of the first shipped mission and the two own, made in the panel; not saved. */
  private static EditorSession threeMissions(GameSessionTest.Game game) {
    EditorSession editor = game.session.editor();
    editor.tool(Tool.CAMPAIGN);
    press(editor, "campaignPage.new");
    add(editor, EGEN_B);
    add(editor, GameSessionTest.MISSIONS.get(0));
    add(editor, EGEN_A);
    return editor;
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = game.session.editor();
    String shipped = GameSessionTest.MISSIONS.get(0);
    new EditorHand(editor).key("1");
    assertTrue(tool(editor, Tool.CAMPAIGN).active(), "the key 1 takes the campaign tool");
    assertEquals("Kampanj", tool(editor, Tool.CAMPAIGN).label());
    assertEquals("Kampanj: Ingen kampanj är öppen.", editor.propertiesTitle());

    // A new campaign: named, with no mission, not saved.
    press(editor, "campaignPage.new");
    assertEquals("Kampanj: Ny kampanj", editor.propertiesTitle());
    assertEquals("inte sparad", row(editor, "campaignPage.file").value());
    assertEquals(Kind.TEXT, row(editor, "name").kind());
    assertEquals("Ny kampanj", row(editor, "name").value());
    assertEquals("", row(editor, "description").value());
    assertEquals(List.of(), shownMissions(editor));

    // Missions are added from those there are: the game's, then the player's own.
    EditorSession.PropertyRow adding = row(editor, "campaignPage.add");
    assertEquals(Kind.CHOICE, adding.kind());
    assertEquals(1 + GameSessionTest.MISSIONS.size() + 2, adding.choices().size());
    assertEquals("välj uppdrag", adding.choices().get(0));
    for (int m = 0; m < GameSessionTest.MISSIONS.size(); m++) {
      assertTrue(
          adding.choices().get(1 + m).endsWith(" (" + GameSessionTest.MISSIONS.get(m) + ")"),
          adding.choices().toString());
    }
    assertEquals(
        List.of("Egen A (" + EGEN_A + ")", "Egen B (" + EGEN_B + ")"),
        adding.choices().subList(1 + GameSessionTest.MISSIONS.size(), adding.choices().size()));
    add(editor, EGEN_B);
    add(editor, shipped);
    add(editor, EGEN_A);
    List<String> shown = shownMissions(editor);
    assertEquals(3, shown.size());
    assertEquals("Egen B (" + EGEN_B + ")", shown.get(0));
    assertTrue(shown.get(1).endsWith(" (" + shipped + ")"), shown.get(1));
    assertEquals("Egen A (" + EGEN_A + ")", shown.get(2));
    assertFalse(
        row(editor, "campaignPage.add").choices().contains("Egen A (" + EGEN_A + ")"),
        "a mission in the campaign is not offered again");
    assertEquals(adding.choices().size() - 3, row(editor, "campaignPage.add").choices().size());

    // Its texts.
    editor.enter("name", "Egna uppdrag");
    editor.enter("description", "Tre i rad.");
    assertEquals("Kampanj: Egna uppdrag", editor.propertiesTitle());
    assertEquals("inte sparad (ändrad)", row(editor, "campaignPage.file").value());

    // What opens each: chosen among the campaign's other missions, never itself.
    EditorSession.PropertyRow second = row(editor, "missions.1.after");
    assertEquals(Kind.CHOICES, second.kind());
    assertEquals("Uppdrag 2: Öppnas av", second.label());
    assertEquals(List.of("1: Egen B", "3: Egen A"), second.choices());
    assertEquals(List.of(false, false), second.chosen());
    assertEquals("ingen", second.value(), "the row's own words: none chosen");
    openedBy(editor, 1, "1: Egen B");
    assertEquals(List.of(true, false), row(editor, "missions.1.after").chosen());
    assertEquals("1: Egen B", row(editor, "missions.1.after").value(), "the one chosen");
    assertEquals(2, row(editor, "missions.2.after").choices().size());
    openedBy(editor, 2, "1: Egen B");
    editor.choose("missions.2.after", 1);
    assertEquals(List.of(true, true), row(editor, "missions.2.after").chosen());
    EditorSession.PropertyRow third = row(editor, "missions.2.after");
    assertEquals(String.join(", ", third.choices()), third.value(), "both chosen, both named");
    // One of the two turned off leaves the other on; turned on again, it is named last.
    openedBy(editor, 2, "1: Egen B");
    assertEquals(List.of(false, true), row(editor, "missions.2.after").chosen());
    assertEquals(third.choices().get(1), row(editor, "missions.2.after").value());
    openedBy(editor, 2, "1: Egen B");
    assertEquals(List.of(true, true), row(editor, "missions.2.after").chosen());
    assertEquals(List.of("Inga fel."), problems(editor));

    // The order: the last moved up, above one that opens it, which the check lists; and back.
    assertFalse(has(editor, "missions.0.up"), "the first has nowhere up to go");
    assertFalse(has(editor, "missions.2.down"), "nor the last down");
    assertEquals("Uppdrag 3: Flytta upp", row(editor, "missions.2.up").label());
    press(editor, "missions.2.up");
    assertEquals("Egen A (" + EGEN_A + ")", shownMissions(editor).get(1));
    assertEquals(
        List.of(
            "Fel: campaign: missions[1].after: '"
                + shipped
                + "' is listed after it, and a mission is opened by missions listed before it;"
                + " move one of them"),
        campaignProblems(editor));
    press(editor, "missions.1.down");
    assertEquals(shown, shownMissions(editor));
    assertEquals(List.of("Inga fel."), problems(editor));

    // Saved among the player's own files, under the file its name makes, through the format.
    press(editor, "campaignPage.save");
    assertEquals("Kampanjen är sparad som kampanjer/egna-uppdrag.json.", editor.status());
    assertEquals("kampanjer/egna-uppdrag.json", row(editor, "campaignPage.file").value());
    assertEquals(
        new CampaignDef(
            1,
            "Egna uppdrag",
            "Tre i rad.",
            List.of(
                new CampaignDef.Entry(EGEN_B, List.of()),
                new CampaignDef.Entry(shipped, List.of(EGEN_B)),
                new CampaignDef.Entry(EGEN_A, List.of(shipped, EGEN_B)))),
        saved(game, "kampanjer/egna-uppdrag.json"));
    assertTrue(
        editor.levels().contains("kampanjer/egna-uppdrag.json (egen kampanj)"),
        editor.levels().toString());
  }

  @Test
  @Krav("FX_R11.19")
  void aShippedMissionSavedAsOnesOwnUnderItsNameHasAPathOfItsOwnAndBothGoInACampaign() {
    // Own missions have a folder of their own (docs/adr/0078): a path names one file.
    GameSessionTest.Game game = inEditor(new MemoryHome());
    EditorSession editor = game.session.editor();
    String shipped = GameSessionTest.MISSIONS.get(0);
    assertEquals("missions/prov.json", shipped);
    editor.open(editor.levels().indexOf(shipped + " (uppdrag)"));
    editor.saveAsOwn("prov");
    String own = "uppdrag/prov.json";
    assertEquals("Sparad som banor/prov.json med uppdraget " + own + ".", editor.status());
    assertFalse(
        game.home.files.containsKey(shipped), "nothing of the player's has the game's path");
    assertTrue(editor.levels().contains(shipped + " (uppdrag)"), editor.levels().toString());
    assertTrue(editor.levels().contains(own + " (eget uppdrag)"), editor.levels().toString());
    // The campaign tool offers both, each by its own path, and a campaign names both.
    editor.tool(Tool.CAMPAIGN);
    press(editor, "campaignPage.new");
    add(editor, shipped);
    add(editor, own);
    assertEquals(
        List.of("Provuppdraget (" + shipped + ")", "Provuppdraget (" + own + ")"),
        shownMissions(editor));
    assertEquals(List.of("Inga fel."), problems(editor));
    editor.enter("name", "Två prov");
    press(editor, "campaignPage.save");
    assertEquals("Kampanjen är sparad som kampanjer/två-prov.json.", editor.status());
    assertEquals(
        List.of(new CampaignDef.Entry(shipped, List.of()), new CampaignDef.Entry(own, List.of())),
        saved(game, "kampanjer/två-prov.json").missions());
  }

  @Test
  @Krav("FX_R11.19")
  void aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = threeMissions(game);
    String shipped = GameSessionTest.MISSIONS.get(0);
    openedBy(editor, 1, "1: Egen B");
    editor.enter("name", "Kedjan");
    press(editor, "campaignPage.save");
    CampaignDef first = saved(game, "kampanjer/kedjan.json");

    // Another visit to the editor: the campaign is among the files, and opens in its tool.
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor());
    game.select("Editor");
    game.press("Enter");
    editor = game.session.editor();
    int at = editor.levels().indexOf("kampanjer/kedjan.json (egen kampanj)");
    assertTrue(at > editor.levels().indexOf(EGEN_B + " (eget uppdrag)"), "after the missions");
    editor.open(at);
    assertEquals("Öppnade kampanjer/kedjan.json.", editor.status());
    assertTrue(tool(editor, Tool.CAMPAIGN).active());
    assertEquals("Kampanj: Kedjan", editor.propertiesTitle());
    assertEquals("kampanjer/kedjan.json", row(editor, "campaignPage.file").value());
    assertEquals(List.of(true, false), row(editor, "missions.1.after").chosen());
    assertFalse(EditorSessionTest.button(editor, Command.UNDO).enabled());

    // The first mission removed: the one it opened still names it, and the check lists it.
    assertEquals("Uppdrag 1: Ta bort", row(editor, "missions.0.remove").label());
    press(editor, "missions.0.remove");
    assertEquals(2, shownMissions(editor).size());
    EditorSession.PropertyRow left = row(editor, "missions.0.after");
    assertEquals(List.of("2: Egen A", EGEN_B + " (inte i kampanjen)"), left.choices());
    assertEquals(List.of(false, true), left.chosen());
    assertEquals(
        List.of(
            "Fel: campaign: missions[0].after: the campaign's first mission is locked: it waits"
                + " for '"
                + EGEN_B
                + "', and the first must be open from the start",
            "Fel: campaign: missions[0].after: '"
                + EGEN_B
                + "' is not a mission of the campaign, so it could never be won to open this"
                + " one"),
        campaignProblems(editor));
    // The format refuses it, so it is not saved, and the file is as it was.
    press(editor, "campaignPage.save");
    assertTrue(
        editor
            .status()
            .startsWith("Kampanjen kan inte sparas: kampanjer/kedjan.json: missions[0].after"),
        editor.status());
    assertEquals(first, saved(game, "kampanjer/kedjan.json"));

    // Undo and Redo are the campaign's while its tool is in hand.
    assertTrue(EditorSessionTest.button(editor, Command.UNDO).enabled());
    editor.command(Command.UNDO);
    assertEquals(3, shownMissions(editor).size());
    assertEquals(List.of("Inga fel."), problems(editor));
    assertEquals("kampanjer/kedjan.json", row(editor, "campaignPage.file").value(), "as saved");
    editor.command(Command.REDO);
    assertEquals(2, shownMissions(editor).size());
    // The name left behind is turned off, and the campaign saved again in its own file.
    editor.choose("missions.0.after", 1);
    assertEquals(List.of("2: Egen A"), row(editor, "missions.0.after").choices());
    assertEquals(List.of("Inga fel."), problems(editor));
    press(editor, "campaignPage.save");
    assertEquals("Kampanjen är sparad som kampanjer/kedjan.json.", editor.status());
    assertEquals(
        List.of(
            new CampaignDef.Entry(shipped, List.of()), new CampaignDef.Entry(EGEN_A, List.of())),
        saved(game, "kampanjer/kedjan.json").missions());
  }

  @Test
  @Krav("FX_R11.19")
  void theMissionWhoseButtonIsPressedIsTheOneRemovedAndACampaignSavedIsSavedAgainInItsFile() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = threeMissions(game);
    // The one in the middle removed: the ones round it stay, in their order.
    press(editor, "missions.1.remove");
    assertEquals(
        List.of("Egen B (" + EGEN_B + ")", "Egen A (" + EGEN_A + ")"), shownMissions(editor));
    press(editor, "missions.0.down");
    assertEquals(
        List.of("Egen A (" + EGEN_A + ")", "Egen B (" + EGEN_B + ")"), shownMissions(editor));
    // Saved, changed and saved again: the second time in the same file, which is its own now.
    editor.enter("name", "Två");
    press(editor, "campaignPage.save");
    assertEquals("Kampanjen är sparad som kampanjer/två.json.", editor.status());
    editor.enter("description", "Sparad en gång till.");
    assertEquals("kampanjer/två.json (ändrad)", row(editor, "campaignPage.file").value());
    press(editor, "campaignPage.save");
    assertEquals("Kampanjen är sparad som kampanjer/två.json.", editor.status());
    CampaignDef saved = saved(game, "kampanjer/två.json");
    assertEquals("Sparad en gång till.", saved.description());
    assertEquals(
        List.of(new CampaignDef.Entry(EGEN_A, List.of()), new CampaignDef.Entry(EGEN_B, List.of())),
        saved.missions());
    assertEquals(List.of("två.json"), game.home.list("kampanjer"));
  }

  @Test
  @Krav("FX_R11.19")
  void aWarningOfTheLevelsChangesDoesNotLetTheCampaignsGoNorTheOtherWayRound() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    String ofTheLevel = "Banan har ändringar som inte är sparade. Välj igen för att släppa dem.";
    String ofTheCampaign =
        "Kampanjen har ändringar som inte är sparade. Välj igen för att släppa dem.";
    int bodies = editor.level().bodies().size();
    editor.tool(Tool.BODY);
    hand.click(3000, 2000);
    editor = threeMissions(game);
    // Warned of the campaign; then a level opened is warned of for the level's own changes.
    press(editor, "campaignPage.new");
    assertEquals(ofTheCampaign, editor.status());
    editor.open(0);
    assertEquals(ofTheLevel, editor.status());
    assertEquals(bodies + 1, editor.level().bodies().size(), "the level is still there");
    // Both changed again. Warned of the level; then a new campaign is warned of for its own.
    editor.tool(Tool.BODY);
    hand.click(3000, 3000);
    editor.tool(Tool.CAMPAIGN);
    editor.enter("description", "En ändring.");
    editor.command(Command.NEW);
    assertEquals(ofTheLevel, editor.status());
    press(editor, "campaignPage.new");
    assertEquals(ofTheCampaign, editor.status());
    assertEquals(3, shownMissions(editor).size(), "the campaign is still there");
    // Leaving the editor with both changed and neither warned of says both, once.
    editor.tool(Tool.BODY);
    hand.click(2000, 3000);
    editor.tool(Tool.CAMPAIGN);
    editor.enter("description", "En till.");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertEquals(ofTheLevel + " " + ofTheCampaign, editor.status());
    assertNotNull(game.session.editor());
    // Warned of the level only, leaving still warns of the campaign.
    editor.enter("description", "Och en.");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertEquals(ofTheCampaign, editor.status());
    assertNotNull(game.session.editor(), "the campaign was not warned of since its change");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor());
  }

  @Test
  @Krav("FX_R11.19")
  void undoWithTheCampaignToolInHandLeavesTheLevelAsItIsAndTheOtherWayRound() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    int bodies = editor.level().bodies().size();
    editor.tool(Tool.BODY);
    hand.click(3000, 2000);
    assertEquals(bodies + 1, editor.level().bodies().size());
    editor = threeMissions(game);
    editor.command(Command.UNDO);
    assertEquals(2, shownMissions(editor).size(), "the campaign's latest change is undone");
    assertEquals(bodies + 1, editor.level().bodies().size(), "and the level is as it was");
    // With another tool in hand, Undo is the level's, and the campaign stays.
    editor.tool(Tool.SELECT);
    editor.command(Command.UNDO);
    assertEquals(bodies, editor.level().bodies().size());
    editor.tool(Tool.CAMPAIGN);
    assertEquals(2, shownMissions(editor).size());
    editor.command(Command.REDO);
    assertEquals(3, shownMissions(editor).size());
    assertEquals(bodies, editor.level().bodies().size());
    // Nothing more to do again, of the campaign.
    editor.command(Command.REDO);
    assertEquals("Det finns inget att göra om.", editor.status());
  }

  @Test
  @Krav("FX_R11.19")
  void theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = threeMissions(game);
    String shipped = GameSessionTest.MISSIONS.get(0);
    // The second and the third open each other.
    openedBy(editor, 1, "3: Egen A");
    editor.choose("missions.2.after", 1);
    assertEquals(
        List.of(
            "Fel: campaign: missions[1].after: '"
                + EGEN_A
                + "' waits for this mission in its turn, so neither could ever be opened",
            "Fel: campaign: missions[2].after: '"
                + shipped
                + "' waits for this mission in its turn, so neither could ever be opened"),
        campaignProblems(editor));
    press(editor, "campaignPage.save");
    assertTrue(editor.status().startsWith("Kampanjen kan inte sparas: "), editor.status());
    assertTrue(game.home.list("kampanjer").isEmpty(), "nothing is written");
    // One of the two turned off: the chain can be opened.
    openedBy(editor, 1, "3: Egen A");
    assertEquals(List.of(), campaignProblems(editor));
    // The last, which the second opens, moved to the top: the first mission is locked.
    press(editor, "missions.2.up");
    press(editor, "missions.1.up");
    assertEquals(
        List.of(
            "Fel: campaign: missions[0].after: the campaign's first mission is locked: it waits"
                + " for '"
                + shipped
                + "', and the first must be open from the start"),
        campaignProblems(editor));
    // The campaign's problems are listed while its tool is in hand; the list is the level's own
    // again when another is taken.
    editor.tool(Tool.SELECT);
    assertEquals(List.of("Inga fel."), problems(editor));
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt() {
    MemoryHome home = homeWithMissions();
    home.files.put(
        "kampanjer/saknar.json",
        ("{ \"formatVersion\": 1, \"name\": \"Saknar\", \"description\": \"\", \"missions\": ["
                + " { \"mission\": \"uppdrag/egen-a.json\", \"after\": [] },"
                + " { \"mission\": \"uppdrag/borta.json\", \"after\": [\"uppdrag/egen-a.json\"] }"
                + " ] }")
            .getBytes(StandardCharsets.UTF_8));
    // A campaign that lists a mission twice is no campaign file: the format refuses it.
    home.files.put(
        "kampanjer/dubbel.json",
        ("{ \"formatVersion\": 1, \"name\": \"Dubbel\", \"description\": \"\", \"missions\": ["
                + " { \"mission\": \"uppdrag/egen-a.json\", \"after\": [] },"
                + " { \"mission\": \"uppdrag/egen-a.json\", \"after\": [] } ] }")
            .getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game = inEditor(home);
    EditorSession editor = game.session.editor();
    editor.open(editor.levels().indexOf("kampanjer/saknar.json (egen kampanj)"));
    assertEquals(
        List.of("Egen A (" + EGEN_A + ")", "uppdrag/borta.json (filen finns inte)"),
        shownMissions(editor));
    assertEquals(
        List.of(
            "Fel: campaign: missions[1].mission: there is no mission file"
                + " 'uppdrag/borta.json'"),
        campaignProblems(editor));
    // It is saved all the same, and the status says that it has problems.
    editor.enter("description", "Ett uppdrag kommer senare.");
    press(editor, "campaignPage.save");
    assertEquals(
        "Kampanjen är sparad som kampanjer/saknar.json, men har fel; se felen.", editor.status());
    assertEquals("Ett uppdrag kommer senare.", saved(game, "kampanjer/saknar.json").description());
    // The file made: the mission is there, and nothing is wrong.
    home.files.put("uppdrag/borta.json", mission("Borta"));
    editor.tool(Tool.CAMPAIGN);
    assertEquals(List.of(), campaignProblems(editor));
    assertEquals("Borta (uppdrag/borta.json)", shownMissions(editor).get(1));

    // The one the format refuses is named with the reason, and the campaign open stays open.
    editor.open(editor.levels().indexOf("kampanjer/dubbel.json (egen kampanj)"));
    assertEquals(
        "Kampanjen gick inte att öppna: kampanjer/dubbel.json: missions[1].mission:"
            + " 'uppdrag/egen-a.json' is listed more than once",
        editor.status());
    assertEquals("Kampanj: Saknar", editor.propertiesTitle());
    // So is one whose reading fails.
    home.files.put("kampanjer/disk.json", new byte[] {'{'});
    home.unreadable.add("kampanjer/disk.json");
    editor.open(editor.levels().indexOf("kampanjer/disk.json (egen kampanj)"));
    assertTrue(
        editor.status().startsWith("Kampanjen gick inte att öppna: kampanjer/disk.json: ")
            && editor.status().contains("the disk failed"),
        editor.status());
    assertEquals("Kampanj: Saknar", editor.propertiesTitle());
  }

  @Test
  @Krav("FX_R11.19")
  void everyShippedCampaignIsOpenedAndSavedAsOnesOwnWithItsMissionsAndWhatOpensThem() {
    for (String path : GameData.CAMPAIGNS) {
      GameSessionTest.Game game = inEditor(new MemoryHome());
      EditorSession editor = game.session.editor();
      CampaignDef shipped =
          Formats.readCampaign(
              new ByteArrayInputStream(GameSessionTest.file(Map.of(), path)), path);
      editor.open(editor.levels().indexOf(path + " (kampanj)"));
      assertEquals("Öppnade " + path + ".", editor.status());
      assertEquals("Kampanj: " + shipped.name(), editor.propertiesTitle());
      assertEquals(path, row(editor, "campaignPage.file").value());
      assertEquals(shipped.missions().size(), shownMissions(editor).size());
      assertEquals(List.of("Inga fel."), problems(editor), "a shipped campaign is whole");
      // Saved as one's own under a name of its own; the shipped file is not written to.
      editor.enter("name", "Min kampanj");
      press(editor, "campaignPage.save");
      assertEquals("Kampanjen är sparad som kampanjer/min-kampanj.json.", editor.status());
      CampaignDef own = saved(game, "kampanjer/min-kampanj.json");
      assertEquals(shipped.missions(), own.missions());
      assertEquals(shipped.description(), own.description());
      assertFalse(game.home.files.containsKey(path), "nothing is written over the game's own");
      // A new campaign given the same name does not take the file from the one saved.
      press(editor, "campaignPage.new");
      editor.enter("name", "Min kampanj");
      add(editor, GameSessionTest.MISSIONS.get(0));
      press(editor, "campaignPage.save");
      assertEquals(
          "Det finns redan en egen kampanj kampanjer/min-kampanj.json. Ge kampanjen ett annat"
              + " namn, eller öppna den i listan.",
          editor.status());
      assertEquals(own, saved(game, "kampanjer/min-kampanj.json"));
      // A name that makes no file name, and a file that cannot be written.
      editor.enter("name", "!?");
      press(editor, "campaignPage.save");
      assertEquals(
          "Ge kampanjen ett namn med en bokstav eller siffra; det ger filens namn.",
          editor.status());
      editor.enter("name", "Låst");
      game.home.refused.add("kampanjer/låst.json");
      press(editor, "campaignPage.save");
      assertEquals(
          "Filen kampanjer/låst.json gick inte att skriva; kampanjen är inte sparad.",
          editor.status());
      assertEquals("inte sparad (ändrad)", row(editor, "campaignPage.file").value());
    }
  }

  @Test
  @Krav("FX_R11.19")
  void theCampaignTheGameShipsWithOpensInTheToolWholeWithEveryMissionItLists() {
    // The game as it ships (docs/adr/0073), not the tests' game with the test campaign.
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome());
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    String path = GameSessionTest.SHIPPED_CAMPAIGN;
    CampaignDef shipped =
        Formats.readCampaign(new ByteArrayInputStream(ClientFixtures.asset(path)), path);
    assertTrue(shipped.missions().size() >= 4, "the tutorial and the missions after it");
    editor.open(editor.levels().indexOf(path + " (kampanj)"));
    assertEquals("Öppnade " + path + ".", editor.status());
    assertEquals("Kampanj: " + shipped.name(), editor.propertiesTitle());
    assertEquals(shipped.missions().size(), shownMissions(editor).size());
    assertEquals(List.of("Inga fel."), problems(editor), "the shipped campaign is whole");
    // It lists them all, so none is left to add; a new campaign is offered every one of them.
    assertEquals(List.of("välj uppdrag"), row(editor, "campaignPage.add").choices());
    press(editor, "campaignPage.new");
    List<String> offered = row(editor, "campaignPage.add").choices();
    for (CampaignDef.Entry entry : shipped.missions()) {
      assertTrue(
          offered.stream().anyMatch(choice -> choice.endsWith(" (" + entry.mission() + ")")),
          entry.mission() + " in " + offered);
    }
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo() {
    GameSessionTest.Game game = inEditor(homeWithMissions());
    EditorSession editor = threeMissions(game);
    String warning = "Kampanjen har ändringar som inte är sparade. Välj igen för att släppa dem.";
    // A new campaign over it: warned of once, then let go.
    press(editor, "campaignPage.new");
    assertEquals(warning, editor.status());
    assertEquals(3, shownMissions(editor).size(), "still there");
    press(editor, "campaignPage.new");
    assertEquals(0, shownMissions(editor).size());
    assertEquals("Kampanj: Ny kampanj", editor.propertiesTitle());
    // Another campaign opened over one with a change.
    add(editor, EGEN_A);
    int shipped = editor.levels().indexOf(GameData.CAMPAIGNS.get(0) + " (kampanj)");
    editor.open(shipped);
    assertEquals(warning, editor.status());
    assertEquals("Kampanj: Ny kampanj", editor.propertiesTitle());
    editor.open(shipped);
    assertEquals("Öppnade " + GameData.CAMPAIGNS.get(0) + ".", editor.status());
    // The editor left: a change made since a warning is warned of again.
    editor.enter("description", "En ändring.");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNotNull(game.session.editor());
    assertEquals(warning, editor.status());
    editor.enter("description", "En till.");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNotNull(game.session.editor(), "warned of again");
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor(), "the second time it is let go");
    // Opening a level leaves the campaign alone: it is no part of the level.
    game.select("Editor");
    game.press("Enter");
    editor = threeMissions(game);
    editor.open(0);
    assertEquals("Öppnade " + editor.levels().get(0) + ".", editor.status());
    editor.tool(Tool.CAMPAIGN);
    assertEquals(3, shownMissions(editor).size());
  }
}
