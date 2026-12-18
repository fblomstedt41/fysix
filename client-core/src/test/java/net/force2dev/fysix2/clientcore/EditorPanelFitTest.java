package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Kind;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import org.junit.jupiter.api.Test;

/**
 * The campaign's page as the editor's panel is given it (docs/adr/0074, addendum 2026-12-03). The
 * panel is a fixed width and does not scroll sideways. It breaks what can be broken: a text shown
 * onto lines, a row of boxes onto lines, a list to its place. What it cannot break is a row's
 * label, a button's word and one box's word; this test measures those, in the interface's font,
 * against the panel's width, for the campaign the game ships with and for one of sixty missions
 * with long names. How the panel lays its widgets out is libGDX's and is measured where it is laid
 * out: the render probe's {@code layout.txt}, which a render test reads.
 */
class EditorPanelFitTest {

  /** The room the panel's rows have: its width less its scroll bar, which is libGDX's to size. */
  private static final double ROOM = ScreenLayout.EDITOR_PANEL_WIDTH - 20;

  /** What a button and a box take beside their words: their frames, and the box itself. */
  private static final double BUTTON_FRAME = 12;

  private static final double BOX = 30;

  /** The narrowest a field to type in and a list to choose from are drawn. */
  private static final double FIELD = 150;

  private static final double LIST = 60;

  /** What of a page's rows the panel could not fit, whatever it breaks. */
  private static List<String> faults(EditorSession editor) {
    List<String> faults = new ArrayList<>();
    for (EditorSession.PropertyRow row : editor.properties()) {
      double label = TextMetrics.width(row.label());
      double unit = TextMetrics.width(row.unit());
      switch (row.kind()) {
        case BUTTON -> check(faults, row, "its button", label + BUTTON_FRAME);
        case NUMBER, TEXT -> check(faults, row, "its label and field", label + FIELD + unit + 12);
        case CHOICE -> check(faults, row, "its label and list", label + LIST + unit + 12);
        case FLAG -> check(faults, row, "its label and box", label + BOX + unit + 12);
        case INFO -> check(faults, row, "its label, with a word of its text", label + 60);
        case CHOICES -> {
          check(faults, row, "its label", label);
          // A box whose word is wider than the panel is cut by the panel, which the probe
          // measures; here every box of the page must show its number, the word's beginning.
          for (String word : row.choices()) {
            String number = word.replaceFirst("^(\\d+: ).*", "$1");
            check(faults, row, "the box " + number, TextMetrics.width(number + "...") + BOX + 12);
          }
        }
      }
    }
    return faults;
  }

  private static void check(
      List<String> faults, EditorSession.PropertyRow row, String what, double width) {
    if (width > ROOM) {
      faults.add(row.path() + ": " + what + " is " + width + " wide, the panel " + ROOM);
    }
  }

  private static String longName(int mission) {
    return "Ett eget uppdrag med ett långt namn som inte tar slut, nummer " + (mission + 1);
  }

  @Test
  void noLabelButtonOrBoxOfTheCampaignPageIsWiderThanThePanelForALongCampaignEither() {
    // The campaign the game ships with.
    GameSessionTest.Game shipped =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome());
    shipped.select("Editor");
    shipped.press("Enter");
    EditorSession editor = shipped.session.editor();
    editor.open(editor.levels().indexOf(GameSessionTest.SHIPPED_CAMPAIGN + " (kampanj)"));
    assertEquals("Kampanj: Stjärnvägen", editor.propertiesTitle());
    assertEquals(List.of(), faults(editor));
    // A campaign of sixty of the player's own missions, with long names and long file names.
    int missions = 60;
    MemoryHome home = new MemoryHome();
    StringBuilder campaign =
        new StringBuilder(
            "{ \"formatVersion\": 1, \"name\": \"En mycket lång kampanj med ett långt namn\","
                + " \"description\": \"\", \"missions\": [");
    for (int m = 0; m < missions; m++) {
      String path = "uppdrag/ett-eget-uppdrag-med-ett-langt-filnamn-" + m + ".json";
      home.files.put(path, EditorCampaignTest.mission(longName(m)));
      campaign.append(m == 0 ? "" : ",").append("{ \"mission\": \"").append(path);
      campaign.append("\", \"after\": [] }");
    }
    home.files.put(
        "kampanjer/lang.json", campaign.append("] }").toString().getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), InputMapperTest.shipped(), System.getLogger("t"), home);
    game.select("Editor");
    game.press("Enter");
    EditorSession own = game.session.editor();
    own.open(own.levels().indexOf("kampanjer/lang.json (egen kampanj)"));
    assertEquals("Öppnade kampanjer/lang.json.", own.status());
    EditorSession.PropertyRow last = EditorSessionTest.row(own, "missions.59.after");
    assertEquals(Kind.CHOICES, last.kind());
    assertEquals(missions - 1, last.choices().size(), "every other mission is offered");
    assertEquals("1: " + longName(0), last.choices().get(0));
    assertEquals(List.of(), faults(own));
  }

  @Test
  void noLabelButtonOrListOfTheShipPageIsWiderThanThePanelInEitherLanguage() {
    for (String language : List.of("sv", "en")) {
      MemoryHome home = new MemoryHome();
      home.files.put(
          "skepp/ett-eget-skepp-med-ett-langt-filnamn.json", "{".getBytes(StandardCharsets.UTF_8));
      GameSessionTest.Game game =
          new GameSessionTest.Game(
              Map.of(), LanguageTest.speaking(language), System.getLogger("t"), home);
      // The editor is called the same in both languages.
      game.select("Editor");
      game.press("Enter");
      EditorSession editor = game.session.editor();
      editor.tool(Tool.SHIP);
      // The bomber, whose outline has eight corners.
      editor.choose("shipPage.from", 3);
      assertEquals(List.of(), faults(editor), language);
    }
  }

  @Test
  void theTitleAndTheFileLastAskedForNameTheCampaignWhileItsToolIsInHand() {
    GameSessionTest.Game game = EditorCampaignTest.inEditor(EditorCampaignTest.homeWithMissions());
    EditorSession editor = game.session.editor();
    assertEquals("", editor.opened(), "nothing asked for yet");
    assertEquals("Editor: ny bana", editor.title());
    String campaign = GameSessionTest.SHIPPED_CAMPAIGN + " (kampanj)";
    editor.open(editor.levels().indexOf(campaign));
    assertEquals(campaign, editor.opened(), "the list of files shows the campaign opened");
    assertEquals(
        "Editor: kampanjen Provkampanjen, " + GameSessionTest.SHIPPED_CAMPAIGN, editor.title());
    // A change shows in the title, as a level's does.
    editor.enter("name", "Annat namn");
    assertEquals(
        "Editor: kampanjen Annat namn, " + GameSessionTest.SHIPPED_CAMPAIGN + " (ändrad)",
        editor.title());
    // With another tool in hand the title is the level's again; a new campaign has no file yet.
    editor.tool(Tool.SELECT);
    assertEquals("Editor: ny bana", editor.title());
    editor.tool(Tool.CAMPAIGN);
    editor.choose("campaignPage.new", 0);
    editor.choose("campaignPage.new", 0);
    assertEquals("Editor: kampanjen Ny kampanj, inte sparad", editor.title());
    // A level asked for is what the list shows next.
    editor.open(0);
    assertEquals(editor.levels().get(0), editor.opened());
    assertTrue(editor.title().startsWith("Editor: levels/"), editor.title());
  }
}
