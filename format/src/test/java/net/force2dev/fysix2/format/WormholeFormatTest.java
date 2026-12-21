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
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Wormholes in level format 10 (FX_R07.03.15, docs/adr/0115): two mouths, each naming the other,
 * and what passes in at one comes out at the other.
 */
class WormholeFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = WormholeFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static LevelDef level(String json) {
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "test.json");
  }

  private static void assertRejected(String json, String... expected) {
    FormatException error = assertThrows(FormatException.class, () -> level(json));
    for (String part : expected) {
      assertTrue(
          error.getMessage().contains(part), "expected '" + part + "' in: " + error.getMessage());
    }
  }

  /** The version 10 sample with its wormholes replaced by the given entries. */
  private static String withWormholes(String entries) throws IOException {
    return fixture("/levels/v10/minimal.json")
        .replaceAll("\"wormholes\" : \\[[^\\]]*\\]", "\"wormholes\" : [ " + entries + " ]");
  }

  private static String mouth(String id, double radius, String pair) {
    return "{ \"id\" : \""
        + id
        + "\", \"x\" : 100, \"y\" : 400, \"radius\" : "
        + radius
        + ", \"pair\" : \""
        + pair
        + "\" }";
  }

  @Test
  @Krav("FX_R07.03.15")
  void aLevelHoldsPairedMouthsAndIsWrittenAndReadBackWithThem() throws IOException {
    LevelDef sample = level(fixture("/levels/v10/minimal.json"));
    assertEquals(
        List.of(
            new WormholeDef("in", 150, 400, 30, "ut"), new WormholeDef("ut", 600, 300, 20, "in")),
        sample.wormholes());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(sample, out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\"wormholes\""), written);
    assertEquals(sample, level(written));
  }

  @Test
  @Krav({"FX_R07.03.15", "FX_R11.14"})
  void aLevelOfVersionNineHasNoWormholesAndOneThatHoldsThemIsRefused() throws IOException {
    LevelDef old = level(fixture("/levels/v9/minimal.json"));
    assertEquals(List.of(), old.wormholes());
    assertEquals(10, old.formatVersion());
    String v9 = fixture("/levels/v9/minimal.json");
    assertRejected(
        v9.replace("\"name\" :", "\"wormholes\" : [ ], \"name\" :"), "wormholes", "version 9");
  }

  @Test
  @Krav({"FX_R07.03.15", "FX_R19.05"})
  void aMouthWithoutRoomOrANameOfItsOwnIsRefusedAndNamed() throws IOException {
    assertRejected(
        withWormholes(mouth("in", 0, "ut") + ", " + mouth("ut", 20, "in")), "wormholes[in].radius");
    assertRejected(
        withWormholes(mouth("in", -5, "ut") + ", " + mouth("ut", 20, "in")),
        "wormholes[in].radius");
    assertRejected(
        withWormholes(
            mouth("a", 30, "b") + ", " + mouth("b", 30, "a") + ", " + mouth("a", 30, "b")),
        "wormholes[a].id");
    // A mouth not yet paired is a level being built: whether it can be played is the
    // simulation's check, as for every name of another object.
    assertEquals(
        "",
        level(withWormholes(mouth("a", 30, "") + ", " + mouth("b", 10, "a")))
            .wormholes()
            .get(0)
            .pair());
  }
}
