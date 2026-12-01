package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The file of the players' profiles. */
class ProfilesFormatTest {

  private static final SettingsDef.PlayerControlsDef KEYS = keys();

  private static SettingsDef.PlayerControlsDef keys() {
    Map<String, String> keys = new LinkedHashMap<>();
    keys.put("THRUST", "Up");
    keys.put("FIRE", ".");
    return new SettingsDef.PlayerControlsDef("keyboard", "turn", keys);
  }

  private static String written(ProfilesDef.Profile... profiles) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, List.of(profiles)), out);
    return out.toString(StandardCharsets.UTF_8);
  }

  private static ProfilesDef read(String json) {
    return Formats.readProfiles(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "profiler.json");
  }

  private static void assertRejected(String json, String expected) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R13.09")
  void aProfileKeepsItsNameColourKeysAndStatsThroughTheFile() {
    ProfilesDef.Profile anna =
        new ProfilesDef.Profile(
            "Anna", "yellow", KEYS, new ProfilesDef.Stats(3, 2, 40, 12, 5, 1, 0, 95.5));
    ProfilesDef read = read(written(anna));
    assertEquals(List.of(anna), read.profiles());
    assertEquals(
        new ProfilesDef.Stats(4, 2, 50, 15, 6, 2, 1, 125.5),
        anna.stats().plus(new ProfilesDef.Stats(1, 0, 10, 3, 1, 1, 1, 30)));
  }

  @Test
  @Krav({"FX_R13.09", "FX_R19.10"})
  void aProfilesFileThatCannotBeTrustedIsRejected() {
    ProfilesDef.Profile anna =
        new ProfilesDef.Profile("Anna", "green", KEYS, ProfilesDef.Stats.NONE);
    String good = written(anna, new ProfilesDef.Profile("Bo", "red", KEYS, ProfilesDef.Stats.NONE));
    assertRejected(good.replace("\"Bo\"", "\"ANNA\""), "is taken");
    assertRejected(good.replace("\"red\"", "\"purple\""), "colour");
    assertRejected(good.replace("\"Bo\"", "\"\""), "name");
    assertRejected(good.replace("\"Bo\"", "\"Abcdefghijklmnopq\""), "name");
    assertRejected(
        written(
            new ProfilesDef.Profile(
                "C", "red", KEYS, new ProfilesDef.Stats(1, 2, 0, 0, 0, 0, 0, 0))),
        "wins");
    assertRejected(good.replace("\"keyboard\"", "\"mouse\""), "device");
    assertRejected("{ \"formatVersion\" : 1, \"profiles\" : null }", "profiles");
  }
}
