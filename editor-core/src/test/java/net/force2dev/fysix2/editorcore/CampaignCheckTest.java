package net.force2dev.fysix2.editorcore;

import static net.force2dev.fysix2.editorcore.CampaignDocumentTest.A;
import static net.force2dev.fysix2.editorcore.CampaignDocumentTest.B;
import static net.force2dev.fysix2.editorcore.CampaignDocumentTest.C;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.CampaignCheck;
import net.force2dev.fysix2.editorcore.api.CampaignDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.CampaignChecks;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Test;

/**
 * The editor's check of a campaign (FX_R11.19, docs/adr/0074): a mission file that does not exist,
 * a mission named twice, a mission opened by one outside the campaign, missions that wait for each
 * other, a first mission that is locked, a mission opened by one listed after it, and what the
 * format refuses besides.
 */
class CampaignCheckTest {

  private static final List<String> FILES = List.of(A, B, C);

  private static List<String> messages(CampaignDef campaign) {
    List<Problem> problems = CampaignCheck.check(campaign, FILES);
    for (Problem problem : problems) {
      assertEquals(Problem.Severity.ERROR, problem.severity(), problem.message());
      assertNull(problem.kind(), "a campaign's problem is about no object of a level");
      assertEquals(-1, problem.index());
      assertTrue(problem.message().startsWith("campaign: "), problem.message());
    }
    return problems.stream().map(Problem::message).toList();
  }

  private static List<String> messages(CampaignDocument document) {
    return messages(document.campaign());
  }

  private static CampaignDef campaign(CampaignDef.Entry... missions) {
    return new CampaignDef(FormatVersion.CAMPAIGN, "Egna", "", List.of(missions));
  }

  private static CampaignDef.Entry entry(String mission, String... after) {
    return new CampaignDef.Entry(mission, List.of(after));
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignWhoseMissionsAreThereEachOpenedByOnesBeforeItHasNoProblem() {
    assertEquals(List.of(), messages(CampaignDocumentTest.three()));
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionFileThatDoesNotExistIsListed() {
    CampaignDocument document = CampaignDocumentTest.three();
    document.add("missions/borta.json");
    assertEquals(
        List.of("campaign: missions[3].mission: there is no mission file 'missions/borta.json'"),
        messages(document));
    // It does not stop the saving: the file may come later, and the format does not know the
    // files.
    assertEquals(
        document.campaign(), CampaignChecks.structure(document.campaign(), "campaigns/x.json"));
    assertEquals(
        List.of(),
        CampaignCheck.check(document.campaign(), List.of(A, B, C, "missions/borta.json")));
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionNamedTwiceIsListed() {
    // The editor does not add a mission twice; a campaign made elsewhere may hold one.
    assertEquals(
        List.of("campaign: missions[2].mission: 'missions/a.json' is listed more than once"),
        messages(campaign(entry(A), entry(B, A), entry(A))));
    // It is listed also when the format stops at something before it: here the first mission's
    // lock, which is all the format's own check says of this campaign.
    assertEquals(
        List.of(
            "campaign: missions[0].after: the campaign's first mission is locked: it waits for"
                + " 'missions/b.json', and the first must be open from the start",
            "campaign: missions[2].mission: 'missions/a.json' is listed more than once"),
        messages(campaign(entry(A, B), entry(B), entry(A))));
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionOpenedByOneOutsideTheCampaignIsListed() {
    CampaignDocument document = CampaignDocumentTest.three();
    // The first is removed: the two it opened still wait for it.
    document.remove(0);
    assertEquals(
        List.of(
            "campaign: missions[0].after: the campaign's first mission is locked: it waits for"
                + " 'missions/a.json', and the first must be open from the start",
            "campaign: missions[0].after: 'missions/a.json' is not a mission of the campaign, so"
                + " it could never be won to open this one",
            "campaign: missions[1].after: 'missions/a.json' is not a mission of the campaign, so"
                + " it could never be won to open this one"),
        messages(document));
    document.setOpenedBy(0, A, false);
    document.setOpenedBy(1, A, false);
    assertEquals(List.of(), messages(document));
  }

  @Test
  @Krav("FX_R11.19")
  void missionsThatWaitForEachOtherAreListedAsNeverOpened() {
    // Two that open each other.
    CampaignDocument document = CampaignDocument.create("Egna");
    document.add(A);
    document.add(B);
    document.add(C);
    document.setOpenedBy(1, C, true);
    document.setOpenedBy(2, B, true);
    assertEquals(
        List.of(
            "campaign: missions[1].after: 'missions/c.json' waits for this mission in its turn, so"
                + " neither could ever be opened",
            "campaign: missions[2].after: 'missions/b.json' waits for this mission in its turn, so"
                + " neither could ever be opened"),
        messages(document));
    document.setOpenedBy(1, C, false);
    assertEquals(List.of(), messages(document), "the chain broken, C opens after B");
    // Three in a ring, behind a mission that is open: each link of the ring is listed.
    CampaignDef ring =
        campaign(entry(A), entry(B, "missions/d.json"), entry(C, B), entry("missions/d.json", C));
    List<Problem> found = CampaignCheck.check(ring, List.of(A, B, C, "missions/d.json"));
    assertEquals(
        List.of(
            "campaign: missions[1].after: 'missions/d.json' waits for this mission in its turn, so"
                + " neither could ever be opened",
            "campaign: missions[2].after: 'missions/b.json' waits for this mission in its turn, so"
                + " neither could ever be opened",
            "campaign: missions[3].after: 'missions/c.json' waits for this mission in its turn, so"
                + " neither could ever be opened"),
        found.stream().map(Problem::message).toList());
    // A mission that names itself, which the editor does not make.
    assertEquals(
        List.of("campaign: missions[1].after: a mission cannot open itself"),
        messages(campaign(entry(A), entry(B, B))));
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignWhoseFirstMissionIsLockedIsListed() {
    CampaignDocument document = CampaignDocumentTest.three();
    // The second, which the first opens, is moved to the top.
    document.move(1, -1);
    assertEquals(
        List.of(
            "campaign: missions[0].after: the campaign's first mission is locked: it waits for"
                + " 'missions/a.json', and the first must be open from the start"),
        messages(document));
    FormatException refused =
        assertThrows(
            FormatException.class, () -> CampaignChecks.structure(document.campaign(), "x"));
    assertTrue(refused.getMessage().startsWith("x: missions[0].after"), refused.getMessage());
    document.undo();
    assertEquals(List.of(), messages(document));
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionOpenedByOneListedAfterItIsListedUntilOneOfThemIsMoved() {
    CampaignDocument document = CampaignDocumentTest.three();
    // The third, which the second helps open, is moved above the second.
    document.move(2, -1);
    assertEquals(
        List.of(
            "campaign: missions[1].after: 'missions/b.json' is listed after it, and a mission is"
                + " opened by missions listed before it; move one of them"),
        messages(document));
    document.move(1, 1);
    assertEquals(List.of(), messages(document));
  }

  @Test
  @Krav("FX_R11.19")
  void whatTheFormatRefusesBesidesIsListedAndNothingIsListedTwice() {
    CampaignDocument document = CampaignDocument.create("New campaign");
    assertEquals(List.of("campaign: missions: a list of at least one mission"), messages(document));
    document.setName("");
    assertEquals(List.of("campaign: name: must be given"), messages(document), "the first only");
    document.add(A);
    document.add(B);
    document.setOpenedBy(0, B, true);
    // The format's problem is listed after the check's own, when it is about something else.
    assertEquals(
        List.of(
            "campaign: missions[0].after: the campaign's first mission is locked: it waits for"
                + " 'missions/b.json', and the first must be open from the start",
            "campaign: name: must be given"),
        messages(document));
    // With a name, the format stops at the first mission's lock, which the check has said: once.
    document.setName("Egna");
    assertEquals(
        List.of(
            "campaign: missions[0].after: the campaign's first mission is locked: it waits for"
                + " 'missions/b.json', and the first must be open from the start"),
        messages(document));
    // A name twice among those that open a mission, which the editor does not make.
    assertEquals(
        List.of("campaign: missions[1].after: 'missions/a.json' is named more than once"),
        messages(campaign(entry(A), entry(B, A, A))));
  }

  /** A campaign of a few missions with what opens each drawn at random, some of it wrong. */
  private static CampaignDef drawn(java.util.SplittableRandom random) {
    List<String> pool =
        List.of(A, B, C, "missions/d.json", "missions/e.json", "missions/borta.json", "");
    List<CampaignDef.Entry> entries = new ArrayList<>();
    int count = 1 + random.nextInt(5);
    for (int m = 0; m < count; m++) {
      List<String> after = new ArrayList<>();
      for (String other : pool) {
        if (random.nextInt(6) == 0 && !after.contains(other)) {
          after.add(other);
        }
      }
      entries.add(new CampaignDef.Entry(pool.get(random.nextInt(pool.size())), after));
    }
    return new CampaignDef(FormatVersion.CAMPAIGN, "Egna", "", entries);
  }

  @Test
  @Krav("FX_R11.19")
  void theCheckFindsNothingExactlyWhenTheFormatTakesTheCampaign() {
    List<String> pool = List.of(A, B, C, "missions/d.json", "missions/e.json");
    int[] taken = {0};
    int[] withMissing = {0};
    Props.forAll(
        2000,
        7419,
        random -> {
          CampaignDef campaign = drawn(random);
          List<Problem> problems = CampaignCheck.check(campaign, pool);
          boolean accepted;
          try {
            CampaignChecks.structure(campaign, "x");
            accepted = true;
          } catch (FormatException e) {
            accepted = false;
          }
          // A mission file that is not there is listed, and is all the format does not refuse.
          List<String> refused = new ArrayList<>();
          int missing = 0;
          for (Problem problem : problems) {
            if (problem.message().contains(": there is no mission file '")) {
              missing++;
            } else {
              refused.add(problem.message());
            }
          }
          assertEquals(accepted, refused.isEmpty(), campaign + " gives " + problems);
          long notThere =
              campaign.missions().stream().filter(e -> !pool.contains(e.mission())).count();
          assertEquals(notThere, missing, campaign + " gives " + problems);
          taken[0] += accepted ? 1 : 0;
          withMissing[0] += accepted && missing > 0 ? 1 : 0;
        });
    assertTrue(taken[0] > 100 && taken[0] < 1900, "both kinds are drawn: " + taken[0]);
    assertTrue(withMissing[0] > 20, "taken with a file missing: " + withMissing[0]);
  }

  @Test
  @Krav("FX_R11.19")
  void aMissionFileThatIsNotThereDoesNotHideWhatTheFormatRefusesInTheSameField() {
    // A mission without a path, which the editor does not make: no such file, and no campaign.
    assertEquals(
        List.of(
            "campaign: missions[1].mission: there is no mission file ''",
            "campaign: missions[1].mission: the mission's file"),
        messages(campaign(entry(A), entry(""))));
  }
}
