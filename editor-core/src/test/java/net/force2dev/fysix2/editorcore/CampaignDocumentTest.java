package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.editorcore.api.CampaignCheck;
import net.force2dev.fysix2.editorcore.api.CampaignDocument;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A campaign put together in the editor (FX_R11.19, docs/adr/0074): named, described, its missions
 * added, moved and removed, what opens each chosen, every step undone, and the campaign saved
 * through the format.
 */
class CampaignDocumentTest {

  static final String A = "missions/a.json";
  static final String B = "missions/b.json";
  static final String C = "missions/c.json";

  private static CampaignDef saved(CampaignDocument document) {
    byte[] file = document.file("campaigns/test.json");
    return Formats.readCampaign(new ByteArrayInputStream(file), "campaigns/test.json");
  }

  private static List<String> order(CampaignDocument document) {
    return document.campaign().missions().stream().map(CampaignDef.Entry::mission).toList();
  }

  /** A campaign of three missions: the second after the first, the third after both. */
  static CampaignDocument three() {
    CampaignDocument document = CampaignDocument.create("New campaign");
    document.add(A);
    document.add(B);
    document.add(C);
    document.setOpenedBy(1, A, true);
    document.setOpenedBy(2, A, true);
    document.setOpenedBy(2, B, true);
    return document;
  }

  /** The campaigns that ship with the game, as paths under the assets. */
  private static List<String> shippedCampaigns() {
    return shipped("campaigns");
  }

  static List<String> shipped(String folder) {
    try (Stream<Path> files = Files.list(Shipped.ASSETS.resolve(folder))) {
      List<String> found =
          files
              .map(path -> folder + "/" + path.getFileName())
              .filter(name -> name.endsWith(".json"))
              .sorted()
              .toList();
      assertFalse(found.isEmpty(), "nothing shipped under " + folder);
      return found;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignIsNamedGivenItsTextsAndItsMissionsInOrderAndSavedThroughTheFormat() {
    CampaignDocument document = CampaignDocument.create("New campaign");
    assertEquals(
        new CampaignDef(FormatVersion.CAMPAIGN, "New campaign", "", List.of()),
        document.campaign());
    assertNull(document.fileName());
    assertFalse(document.modified(), "a new campaign has nothing to save yet");
    document.setName("Egna uppdrag");
    document.setDescription("Tre i rad.");
    document.add(B);
    document.add(A);
    document.add(C);
    assertTrue(document.modified());
    // What opens each: the second by the first, the third by both the others.
    document.setOpenedBy(1, B, true);
    document.setOpenedBy(2, A, true);
    document.setOpenedBy(2, B, true);
    CampaignDef campaign = document.campaign();
    assertEquals("Egna uppdrag", campaign.name());
    assertEquals("Tre i rad.", campaign.description());
    assertEquals(List.of(B, A, C), order(document), "in the order they were added");
    assertEquals(List.of(), campaign.missions().get(0).after());
    assertEquals(List.of(B), campaign.missions().get(1).after());
    assertEquals(List.of(A, B), campaign.missions().get(2).after(), "in the order chosen");
    // Saved through the format: what is written reads back equal, and is marked saved.
    assertEquals(campaign, saved(document));
    assertTrue(document.modified(), "a file made is not yet a file written");
    document.saved("campaigns/egna.json");
    assertFalse(document.modified());
    assertEquals("campaigns/egna.json", document.fileName());
    // Turned off again, the mission is open from the start.
    document.setOpenedBy(1, B, false);
    assertEquals(List.of(), document.campaign().missions().get(1).after());
    assertTrue(document.modified());
    // One of two turned off leaves the other.
    document.setOpenedBy(2, A, false);
    assertEquals(List.of(B), document.campaign().missions().get(2).after());
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionIsMovedUpAndDownAndRemovedAndWhatOpensTheOthersStaysAsItWasChosen() {
    CampaignDocument document = three();
    document.move(2, -1);
    assertEquals(List.of(A, C, B), order(document));
    assertEquals(List.of(A, B), document.campaign().missions().get(1).after(), "C keeps its two");
    document.move(0, 1);
    assertEquals(List.of(C, A, B), order(document));
    document.move(0, 2);
    assertEquals(List.of(A, B, C), order(document), "two places down at once");
    assertEquals(three().campaign(), document.campaign(), "back as it was, with what opens each");
    // Past either end there is nowhere to move, and the campaign is as it was.
    assertThrows(IllegalArgumentException.class, () -> document.move(0, -1));
    assertThrows(IllegalArgumentException.class, () -> document.move(2, 1));
    assertThrows(IllegalArgumentException.class, () -> document.move(3, -1));
    assertEquals(List.of(A, B, C), order(document));
    // Removed: the others stay, and one it opened goes on naming it, for the check to list.
    document.remove(0);
    assertEquals(List.of(B, C), order(document));
    assertEquals(List.of(A), document.campaign().missions().get(0).after());
    assertEquals(List.of(A, B), document.campaign().missions().get(1).after());
    assertThrows(IllegalArgumentException.class, () -> document.remove(2));
    // The name left behind is turned off like any other.
    document.setOpenedBy(0, A, false);
    document.setOpenedBy(1, A, false);
    assertEquals(List.of(), CampaignCheck.check(document.campaign(), List.of(A, B, C)));
    // One in the middle removed: the ones round it stay, in their order.
    CampaignDocument middle = three();
    middle.remove(1);
    assertEquals(List.of(A, C), order(middle));
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionIsNotAddedTwiceAndIsOpenedOnlyByOtherMissionsOfTheCampaign() {
    CampaignDocument document = three();
    CampaignDef before = document.campaign();
    IllegalArgumentException twice =
        assertThrows(IllegalArgumentException.class, () -> document.add(B));
    assertTrue(twice.getMessage().contains("already"), twice.getMessage());
    assertThrows(IllegalArgumentException.class, () -> document.add(" "));
    IllegalArgumentException itself =
        assertThrows(IllegalArgumentException.class, () -> document.setOpenedBy(1, B, true));
    assertTrue(itself.getMessage().contains("cannot open itself"), itself.getMessage());
    IllegalArgumentException outside =
        assertThrows(
            IllegalArgumentException.class, () -> document.setOpenedBy(1, "missions/d.json", true));
    assertTrue(outside.getMessage().contains("not a mission of the campaign"));
    assertThrows(IllegalArgumentException.class, () -> document.setOpenedBy(3, A, true));
    assertEquals(before, document.campaign(), "a refused change changes nothing");
    assertFalse(document.canRedo());
    // Chosen twice, it is still named once.
    document.setOpenedBy(1, A, true);
    assertEquals(before, document.campaign());
  }

  @Test
  @Krav("FX_R11.19")
  void everyChangeOfACampaignIsUndoneAndDoneAgainStepByStep() {
    CampaignDocument document = CampaignDocument.create("New campaign");
    assertFalse(document.canUndo());
    List<CampaignDef> states = new ArrayList<>(List.of(document.campaign()));
    document.setName("Egna");
    states.add(document.campaign());
    document.setDescription("En text.");
    states.add(document.campaign());
    document.add(A);
    states.add(document.campaign());
    document.add(B);
    states.add(document.campaign());
    document.setOpenedBy(1, A, true);
    states.add(document.campaign());
    document.move(1, -1);
    states.add(document.campaign());
    document.remove(1);
    states.add(document.campaign());
    // A change that changes nothing is no step.
    document.setName("Egna");
    for (int s = states.size() - 2; s >= 0; s--) {
      assertTrue(document.canUndo());
      document.undo();
      assertEquals(states.get(s), document.campaign(), "undone to step " + s);
    }
    assertFalse(document.canUndo());
    assertFalse(document.modified(), "undone all the way, it is as it was made");
    assertThrows(IllegalStateException.class, document::undo);
    for (int s = 1; s < states.size(); s++) {
      document.redo();
      assertEquals(states.get(s), document.campaign(), "done again to step " + s);
    }
    assertThrows(IllegalStateException.class, document::redo);
    // A change after an undo forgets what was undone, and as many steps as a level's are kept.
    document.undo();
    document.setDescription("En annan.");
    assertFalse(document.canRedo());
    for (int n = 0; n < CampaignDocument.UNDO_STEPS + 10; n++) {
      document.setName("Namn " + n);
    }
    int undone = 0;
    while (document.canUndo()) {
      document.undo();
      undone++;
    }
    assertEquals(LevelDocument.UNDO_STEPS, undone);
    assertTrue(undone >= 100, "FX_R11.05 asks for a hundred");
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignTheFormatRefusesIsNotMadeAFileAndOneWithNothingListedIs() {
    CampaignDocument document = three();
    assertEquals(List.of(), CampaignCheck.check(document.campaign(), List.of(A, B, C)));
    assertEquals(document.campaign(), saved(document));
    // The third mission first: it waits for two listed after it, which the format refuses.
    document.move(2, -2);
    FormatException refused =
        assertThrows(FormatException.class, () -> document.file("campaigns/test.json"));
    assertTrue(
        refused.getMessage().startsWith("campaigns/test.json: missions[0].after"),
        refused.getMessage());
    document.undo();
    document.setName(" ");
    assertThrows(FormatException.class, () -> document.file("campaigns/test.json"));
    // A campaign without a mission is none.
    CampaignDocument empty = CampaignDocument.create("New campaign");
    assertThrows(FormatException.class, () -> empty.file("campaigns/test.json"));
  }

  @Test
  @Krav("FX_R11.19")
  void everyShippedCampaignIsOpenedPassesTheCheckAndIsSavedBackEqual() {
    List<String> missions = shipped("missions");
    for (String path : shippedCampaigns()) {
      CampaignDocument document = CampaignDocument.open(Shipped.bytes(path), path);
      assertEquals(path, document.fileName());
      assertFalse(document.modified());
      assertFalse(document.canUndo());
      assertEquals(List.of(), CampaignCheck.check(document.campaign(), missions), path);
      assertEquals(document.campaign(), saved(document), path);
      // Renamed and saved as one's own, it keeps its missions and what opens each.
      CampaignDef before = document.campaign();
      document.setName(before.name() + " 2");
      CampaignDef own = saved(document);
      assertEquals(before.missions(), own.missions());
      assertEquals(before.description(), own.description());
      assertEquals(before.name() + " 2", own.name());
    }
    // A file that is no campaign is refused, naming it.
    FormatException broken =
        assertThrows(
            FormatException.class,
            () -> CampaignDocument.open(new byte[] {'{'}, "campaigns/trasig.json"));
    assertTrue(broken.getMessage().startsWith("campaigns/trasig.json"), broken.getMessage());
  }
}
