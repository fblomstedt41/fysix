package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import org.junit.jupiter.api.Test;

/**
 * The soak plays each team mode to the limit of points the setup gives it by default
 * (docs/adr/0094, 0109). The soak, in ai's tests, cannot see the setup, so it keeps a copy of the
 * limits; this test reads the copy's lines from the soak's source and checks them against the
 * setup.
 */
class SoakLimitsTest {

  private static final Path SOAK =
      Path.of(System.getProperty("fysix.assets"))
          .resolveSibling(Path.of("ai", "src", "test", "java", "net", "force2dev", "fysix2", "ai"))
          .resolve("SoakTest.java");

  @Test
  void theSoakPlaysEveryTeamModeToTheSetupsDefaultLimitOfPoints() throws IOException {
    Map<String, Integer> soak = new LinkedHashMap<>();
    Matcher line =
        Pattern.compile("TEAM_LIMITS\\.put\\(MatchSetup\\.([A-Z]+), (\\d+)\\);")
            .matcher(Files.readString(SOAK, StandardCharsets.UTF_8));
    while (line.find()) {
      soak.put(mode(line.group(1)), Integer.parseInt(line.group(2)));
    }
    DuelSetup setup = new DuelSetup(List.of("a"), List.of("b"), List.of("Modern"), List.of(3));
    List<List<String>> team = new ArrayList<>();
    for (int i = 0; i < LevelDef.TEAM_MODES.size(); i++) {
      team.add(List.of("level"));
    }
    setup.teamLevels(team, java.util.Collections.nCopies(team.size(), 0));
    Map<String, Integer> game = new LinkedHashMap<>();
    for (int i = 0; i < 12 && game.size() < LevelDef.TEAM_MODES.size(); i++) {
      if (setup.teamMode()) {
        game.put(setup.modeName(), setup.scoreLimit());
      }
      setup.change(0, 1);
    }
    assertEquals(new java.util.TreeMap<>(game), new java.util.TreeMap<>(soak), "limits by mode");
  }

  /** The mode of one of MatchSetup's constants, by the constant's name. */
  private static String mode(String constant) {
    try {
      return (String) MatchSetup.class.getField(constant).get(null);
    } catch (ReflectiveOperationException e) {
      throw new LinkageError("no mode MatchSetup." + constant, e);
    }
  }
}
