package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.CampaignChecks;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The campaign format and the progress format, each version 1 (docs/adr/0070). */
class CampaignFormatTest {

  private static final String CAMPAIGN =
      """
      {
        "formatVersion": 1,
        "name": "Provkampanjen",
        "description": "Två uppdrag.",
        "missions": [
          { "mission": "missions/a.json", "after": [] },
          { "mission": "missions/b.json", "after": [] },
          { "mission": "missions/c.json", "after": ["missions/a.json", "missions/b.json"] }
        ]
      }
      """;

  private static CampaignDef campaign(String json) {
    return Formats.readCampaign(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "kampanj.json");
  }

  private static void refused(String json, String... words) {
    FormatException error = assertThrows(FormatException.class, () -> campaign(json));
    assertTrue(error.getMessage().startsWith("kampanj.json: "), error.getMessage());
    for (String word : words) {
      assertTrue(error.getMessage().contains(word), error.getMessage() + " lacks " + word);
    }
  }

  @Test
  @Krav("FX_R10.11")
  void aCampaignOrdersItsMissionsEachOpenedByTheOnesItNames() {
    CampaignDef read = campaign(CAMPAIGN);
    assertEquals(FormatVersion.CAMPAIGN, read.formatVersion());
    assertEquals("Provkampanjen", read.name());
    assertEquals(
        List.of("missions/a.json", "missions/b.json", "missions/c.json"),
        read.missions().stream().map(CampaignDef.Entry::mission).toList());
    // The third is opened by both the others.
    assertEquals(List.of("missions/a.json", "missions/b.json"), read.missions().get(2).after());
    assertEquals(List.of(), read.missions().get(0).after());
  }

  @Test
  @Krav("FX_R10.11")
  void aCampaignThatCouldNeverOpenAMissionIsRefused() {
    // A mission opened by one listed after it, or by itself, would wait for ever.
    refused(
        CAMPAIGN.replace(
            "{ \"mission\": \"missions/b.json\", \"after\": [] }",
            "{ \"mission\": \"missions/b.json\", \"after\": [\"missions/c.json\"] }"),
        "missions[1].after",
        "missions/c.json",
        "listed before");
    refused(
        CAMPAIGN.replace(
            "{ \"mission\": \"missions/a.json\", \"after\": [] }",
            "{ \"mission\": \"missions/a.json\", \"after\": [\"missions/a.json\"] }"),
        "missions[0].after");
    // A mission listed twice, none at all, a name missing.
    refused(
        CAMPAIGN.replace("missions/b.json\", \"after\"", "missions/a.json\", \"after\""),
        "missions[1].mission",
        "more than once");
    refused(
        CAMPAIGN.replaceFirst("(?s)\"missions\": \\[.*\\]", "\"missions\": []"),
        "missions",
        "at least one");
    refused(CAMPAIGN.replace("\"Provkampanjen\"", "\" \""), "name");
  }

  @Test
  void aCampaignWrittenReadsBackEqualWithItsOrderItsUnlockingAndItsTexts() {
    // What the editor saves (docs/adr/0074): the name and the description, the missions in their
    // order, and what opens each.
    CampaignDef written =
        new CampaignDef(
            FormatVersion.CAMPAIGN,
            "Egna uppdrag",
            "Tre i rad, det sista efter de två första.",
            List.of(
                new CampaignDef.Entry("missions/b.json", List.of()),
                new CampaignDef.Entry("missions/a.json", List.of("missions/b.json")),
                new CampaignDef.Entry(
                    "missions/c.json", List.of("missions/a.json", "missions/b.json"))));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeCampaign(written, out);
    assertEquals(written, campaign(out.toString(StandardCharsets.UTF_8)));
    // A campaign that says it is of another version is not written.
    CampaignDef newer =
        new CampaignDef(
            FormatVersion.CAMPAIGN + 1, written.name(), written.description(), written.missions());
    IllegalArgumentException refused =
        assertThrows(
            IllegalArgumentException.class,
            () -> Formats.writeCampaign(newer, new ByteArrayOutputStream()));
    assertTrue(refused.getMessage().contains("version " + FormatVersion.CAMPAIGN));
  }

  @Test
  void aCampaignMadeInMemoryIsCheckedAsAFileOfItIsWhenRead() {
    CampaignDef read = campaign(CAMPAIGN);
    assertEquals(read, CampaignChecks.structure(read, "kampanj.json"));
    // Its last mission first: opened by two that are listed after it.
    List<CampaignDef.Entry> turned =
        List.of(read.missions().get(2), read.missions().get(0), read.missions().get(1));
    CampaignDef made =
        new CampaignDef(read.formatVersion(), read.name(), read.description(), turned);
    FormatException error =
        assertThrows(
            FormatException.class, () -> CampaignChecks.structure(made, "campaigns/egen.json"));
    assertEquals(
        "campaigns/egen.json: missions[0].after: 'missions/a.json' is not a mission listed before"
            + " it, so it could never be opened",
        error.getMessage());
    // The writer writes what it is given, and the reader refuses it with the same words.
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeCampaign(made, out);
    FormatException reading =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readCampaign(
                    new ByteArrayInputStream(out.toByteArray()), "campaigns/egen.json"));
    assertEquals(error.getMessage(), reading.getMessage());
  }

  private static ProgressDef progress(String json) {
    return Formats.readProgress(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "framsteg.json");
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.09"})
  void theProgressKeepsTheMissionsEachPlayerWonAndTheirStarsAndReadsBackWhatItWrote() {
    ProgressDef written =
        new ProgressDef(
            FormatVersion.PROGRESS,
            List.of(
                new ProgressDef.Entry("Anna", "missions/a.json", 3),
                new ProgressDef.Entry("", "missions/a.json", 1),
                new ProgressDef.Entry("Anna", "missions/b.json", 0)));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProgress(written, out);
    assertEquals(written, progress(out.toString(StandardCharsets.UTF_8)));
  }

  @Test
  @Krav("FX_R10.11")
  void progressOfNoMeaningIsRefused() {
    String one =
        """
        { "formatVersion": 1, "won": [ { "player": "Anna", "mission": "missions/a.json", "stars": 2 },
        %s ] }
        """;
    String good = "{ \"player\": \"Bo\", \"mission\": \"missions/a.json\", \"stars\": 1 }";
    progress(one.formatted(good));
    for (String[] bad :
        new String[][] {
          {
            "{ \"player\": \"Bo\", \"mission\": \"missions/a.json\", \"stars\": 4 }", "won[1].stars"
          },
          {
            "{ \"player\": \"Bo\", \"mission\": \"missions/a.json\", \"stars\": -1 }",
            "won[1].stars"
          },
          {"{ \"player\": \"Bo\", \"mission\": \"\", \"stars\": 1 }", "won[1].mission"},
          {"{ \"player\": \"anna\", \"mission\": \"missions/a.json\", \"stars\": 1 }", "won[1]"}
        }) {
      FormatException error =
          assertThrows(FormatException.class, () -> progress(one.formatted(bad[0])), bad[0]);
      assertTrue(error.getMessage().contains(bad[1]), error.getMessage());
    }
  }
}
