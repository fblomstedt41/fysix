package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Looks that do not affect play, chosen in a profile (profiles format 2), and what unlocks each
 * (looks format 1) (FX_R13.12, docs/adr/0106).
 */
class LooksFormatTest {

  private static final Path SHIPPED = Path.of("..", "assets", "data", "looks.json");

  private static String fixture(String resource) throws IOException {
    try (InputStream in = LooksFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, resource);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static ProfilesDef profiles(String json) {
    return Formats.readProfiles(text(json), "profiler.json");
  }

  private static LooksDef looks(String json) {
    return Formats.readLooks(text(json), "looks.json");
  }

  private static void assertRejected(Function<String, Object> read, String json, String part) {
    FormatException error = assertThrows(FormatException.class, () -> read.apply(json));
    assertTrue(error.getMessage().contains(part), error.getMessage());
  }

  @Test
  @Krav("FX_R13.12")
  void aProfileOfVersionOneHasTheStandardLookAndNoStuntPointsAndOneNamingALookIsRefused()
      throws IOException {
    String v1 = fixture("/profiles/v1/profiler.json");
    ProfilesDef.Profile ada = profiles(v1).profiles().get(0);
    assertEquals(ProfilesDef.Look.STANDARD, ada.look());
    assertEquals(0, ada.stats().stuntPoints());
    assertEquals(12.5, ada.stats().flightSeconds());
    assertRejected(
        LooksFormatTest::profiles,
        v1.replace("\"colour\" : \"green\",", "\"colour\" : \"green\", \"look\" : null,"),
        "look");
  }

  @Test
  @Krav("FX_R13.12")
  void aProfileKeepsItsLookAndStuntPointsThroughTheFileAndALookTheGameLacksIsRefused()
      throws IOException {
    ProfilesDef old = profiles(fixture("/profiles/v1/profiler.json"));
    ProfilesDef.Profile ada = old.profiles().get(0);
    ProfilesDef.Profile dressed =
        new ProfilesDef.Profile(
            ada.name(),
            ada.colour(),
            ada.controls(),
            ada.stats().plus(new ProfilesDef.Stats(1, 1, 0, 0, 0, 0, 0, 10, 450)),
            new ProfilesDef.Look("fins", "player", "ring"));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, List.of(dressed)), out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertEquals(dressed, profiles(written).profiles().get(0));
    assertEquals(450, profiles(written).profiles().get(0).stats().stuntPoints());
    assertEquals(2, FormatVersion.PROFILES);
    assertRejected(
        LooksFormatTest::profiles,
        written.replace("\"fins\"", "\"saucer\""),
        "profiles[0].look.shape");
    assertRejected(
        LooksFormatTest::profiles,
        written.replace("\"player\"", "\"green\""),
        "profiles[0].look.flame");
    assertRejected(
        LooksFormatTest::profiles,
        written.replace("\"ring\"", "\"confetti\""),
        "profiles[0].look.explosion");
    assertRejected(
        LooksFormatTest::profiles,
        written.replace("\"stuntPoints\" : 450", "\"stuntPoints\" : -1"),
        "profiles[0].stats");
  }

  @Test
  @Krav("FX_R13.12")
  void theVersionTwoSampleKeepsItsLooksAndPoints() throws IOException {
    ProfilesDef.Profile ada = profiles(fixture("/profiles/v2/profiler.json")).profiles().get(0);
    assertEquals(
        new ProfilesDef.Look(ProfilesDef.FINS, ProfilesDef.OWN_FLAME, ProfilesDef.RING),
        ada.look());
    assertEquals(450, ada.stats().stuntPoints());
  }

  @Test
  @Krav("FX_R13.12")
  void theShippedLooksFileNamesEveryLookOnceWithTheStandardOnesOpenAndTheOthersLocked()
      throws IOException {
    LooksDef shipped;
    try (InputStream in = Files.newInputStream(SHIPPED)) {
      shipped = Formats.readLooks(in, "looks.json");
    }
    assertEquals(FormatVersion.LOOKS, shipped.formatVersion());
    for (String kind : LooksDef.KINDS) {
      List<String> ids =
          shipped.looks().stream()
              .filter(l -> l.kind().equals(kind))
              .map(LooksDef.Look::id)
              .toList();
      assertEquals(LooksDef.ids(kind), ids, kind);
    }
    for (LooksDef.Look look : shipped.looks()) {
      boolean standard = look.id().equals(ProfilesDef.STANDARD);
      assertEquals(standard, look.stars() == 0 && look.stunts() == 0, look.toString());
    }
  }

  @Test
  @Krav({"FX_R13.12", "FX_R19.05"})
  void aLooksFileThatLacksALookNamesOneTwiceOrOneTheGameLacksIsRefusedAndNamed()
      throws IOException {
    String shipped = Files.readString(SHIPPED);
    assertRejected(
        LooksFormatTest::looks,
        shipped.replace("\"id\" : \"fins\"", "\"id\" : \"spine\""),
        "'spine' is named twice");
    // A look left out is named.
    assertRejected(
        LooksFormatTest::looks,
        shipped.replace(
            "    { \"kind\" : \"shape\", \"id\" : \"fins\", \"stars\" : 3, \"stunts\" : 0 },\n",
            ""),
        "the shape 'fins' is missing");
    assertRejected(
        LooksFormatTest::looks,
        shipped.replace("\"id\" : \"fins\"", "\"id\" : \"saucer\""),
        "saucer");
    assertRejected(
        LooksFormatTest::looks,
        shipped.replace("\"kind\" : \"flame\"", "\"kind\" : \"hat\""),
        "hat");
    assertRejected(
        LooksFormatTest::looks, shipped.replaceFirst("\"stars\" : 0", "\"stars\" : -1"), "stars");
    assertRejected(
        LooksFormatTest::looks,
        shipped.replace("\"formatVersion\" : 1", "\"formatVersion\" : 2"),
        "version 2");
  }
}
