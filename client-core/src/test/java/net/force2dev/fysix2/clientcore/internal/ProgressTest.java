package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.force2dev.fysix2.clientcore.MemoryHome;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The missions each player has won, and what they open (FX_R10.11, FX_R13.09). */
class ProgressTest {

  /** A campaign whose third mission is opened by the first two together. */
  private static final CampaignDef CAMPAIGN =
      new CampaignDef(
          FormatVersion.CAMPAIGN,
          "c",
          "",
          List.of(
              new CampaignDef.Entry("a", List.of()),
              new CampaignDef.Entry("b", List.of()),
              new CampaignDef.Entry("c", List.of("a", "b"))));

  @Test
  @Krav("FX_R10.11")
  void aMissionOpenedByMoreThanOneOpensWhenEveryOneOfThemIsWon() {
    Progress progress = new Progress(new MemoryHome(), System.getLogger("test"));
    assertEquals(List.of(), progress.stillToWin(CAMPAIGN, "", "a"));
    assertEquals(List.of("a", "b"), progress.stillToWin(CAMPAIGN, "", "c"));
    progress.win("", "b", 1);
    assertEquals(List.of("a"), progress.stillToWin(CAMPAIGN, "", "c"));
    progress.win("", "a", 0);
    assertEquals(List.of(), progress.stillToWin(CAMPAIGN, "", "c"));
    // Another player has won nothing.
    assertEquals(List.of("a", "b"), progress.stillToWin(CAMPAIGN, "Anna", "c"));
  }

  @Test
  @Krav("FX_R13.09")
  void theWinsAndStarsCountedAreThoseOfTheMissionsAskedFor() {
    // A win of a mission the game no longer has is kept, and not counted (docs/adr/0078).
    Progress progress = new Progress(new MemoryHome(), System.getLogger("test"));
    progress.win("Anna", "a", 2);
    progress.win("Anna", "gone", 3);
    progress.win("", "a", 1);
    assertEquals(1, progress.wins("Anna", List.of("a", "b")));
    assertEquals(2, progress.allStars("Anna", List.of("a", "b")));
    assertEquals(2, progress.wins("anna", List.of("a", "gone")), "by the name, whatever its case");
    assertEquals(5, progress.allStars("Anna", List.of("a", "gone")));
    assertEquals(3, progress.stars("Anna", "gone"), "the win is still there");
    assertEquals(0, progress.wins("Anna", List.of()));
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.09"})
  void eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase() {
    MemoryHome home = new MemoryHome();
    Progress progress = new Progress(home, System.getLogger("test"));
    progress.win("Anna", "a", 2);
    progress.win("anna", "a", 1);
    assertEquals(2, progress.stars("Anna", "a"), "a worse win does not lower the stars");
    progress.win("ANNA", "a", 3);
    assertEquals(3, progress.stars("anna", "a"));
    assertEquals(
        3,
        new Progress(home, System.getLogger("test")).stars("Anna", "a"),
        "the better win is in the file before anything else is saved");
    assertEquals(Progress.NOT_WON, progress.stars("", "a"), "the guest has won nothing");
    progress.win("Anna", "b", 1);
    List<String> missions = List.of("a", "b", "c");
    assertEquals(2, progress.wins("Anna", missions));
    assertEquals(4, progress.allStars("Anna", missions));
    progress.rename("Anna", "Bo");
    assertEquals(3, progress.stars("Bo", "a"));
    assertEquals(0, progress.wins("Anna", missions));
    // What was saved is read back.
    assertEquals(4, new Progress(home, System.getLogger("test")).allStars("Bo", missions));
    progress.forget("Bo");
    assertEquals(0, new Progress(home, System.getLogger("test")).wins("Bo", missions));
  }
}
