package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.ColourDifference.Vision;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The colour choices for impaired colour vision (FX_R16.10, docs/adr/0100), checked as the proposal
 * checked the palettes: each colour as the kinds of colour vision see it (Machado 2009, full
 * strength), and how far apart each pair looks (CIEDE2000). The colours that must be told apart are
 * the four players', the enemies' red and the shared white; and each player's from the solid blue
 * of walls and planets.
 */
class ColourVisionTest {

  private static final List<Palette> TOLD_APART =
      List.of(
          Palette.MINT, Palette.YELLOW, Palette.ROSE, Palette.INDIGO, Palette.RED, Palette.WHITE);

  private static final List<Palette> PLAYERS =
      List.of(Palette.MINT, Palette.YELLOW, Palette.ROSE, Palette.INDIGO);

  /** The weakest pair of the six colours, as some kinds of vision see them. */
  private static double weakest(ColourVision colours, List<Vision> visions) {
    double weakest = Double.MAX_VALUE;
    for (Vision vision : visions) {
      for (int i = 0; i < TOLD_APART.size(); i++) {
        for (int j = i + 1; j < TOLD_APART.size(); j++) {
          weakest =
              Math.min(
                  weakest,
                  ColourDifference.between(
                      colours.rgb(TOLD_APART.get(i)), colours.rgb(TOLD_APART.get(j)), vision));
        }
      }
    }
    return weakest;
  }

  /** The weakest pair of a player's colour and the solid blue. */
  private static double weakestAgainstSolid(ColourVision colours, List<Vision> visions) {
    double weakest = Double.MAX_VALUE;
    for (Vision vision : visions) {
      for (Palette player : PLAYERS) {
        weakest =
            Math.min(
                weakest,
                ColourDifference.between(colours.rgb(player), colours.rgb(Palette.SOLID), vision));
      }
    }
    return weakest;
  }

  @Test
  void theColourDifferenceIsCiede2000() {
    // Sharma, Wu and Dalal's test pairs 1, 2 and 7.
    assertEquals(
        2.0425,
        ColourDifference.ciede2000(
            new double[] {50, 2.6772, -79.7751}, new double[] {50, 0, -82.7485}),
        1e-4);
    assertEquals(
        2.8615,
        ColourDifference.ciede2000(
            new double[] {50, 3.1571, -77.2803}, new double[] {50, 0, -82.7485}),
        1e-4);
    assertEquals(
        0.0,
        ColourDifference.ciede2000(new double[] {50, 0, 0}, new double[] {50, -1, 2}),
        2.4,
        "a small step of grey");
  }

  @Test
  @Krav("FX_R16.10")
  void theRedGreenColoursKeepThePlayersTheEnemiesAndTheSharedApartForRedGreenVision() {
    List<Vision> seen = List.of(Vision.NORMAL, Vision.PROTAN, Vision.DEUTAN);
    double chosen = weakest(ColourVision.RED_GREEN, seen);
    double standard = weakest(ColourVision.NORMAL, seen);
    assertTrue(chosen >= 20, "clearly apart for red-green vision: " + chosen);
    assertTrue(chosen > standard + 5, "and farther apart than style B's: " + standard);
    assertTrue(weakestAgainstSolid(ColourVision.RED_GREEN, seen) >= 9.5, "and from the walls");
    assertTrue(
        weakestAgainstSolid(ColourVision.RED_GREEN, seen)
            > weakestAgainstSolid(ColourVision.NORMAL, seen),
        "farther from the walls than style B's");
  }

  @Test
  @Krav("FX_R16.10")
  void theBlueYellowColoursKeepThePlayersTheEnemiesAndTheSharedApartForBlueYellowVision() {
    List<Vision> seen = List.of(Vision.NORMAL, Vision.TRITAN);
    double chosen = weakest(ColourVision.BLUE_YELLOW, seen);
    double standard = weakest(ColourVision.NORMAL, seen);
    assertTrue(chosen >= 24, "clearly apart for blue-yellow vision: " + chosen);
    assertTrue(chosen > standard + 10, "and farther apart than style B's: " + standard);
    assertTrue(weakestAgainstSolid(ColourVision.BLUE_YELLOW, seen) >= 12, "and from the walls");
  }

  @Test
  @Krav("FX_R16.10")
  void styleBsOwnColoursAreNotTheSameForAnyColourVisionThatIsChecked() {
    // B's colours stay apart, if not clearly, for every kind checked: the weakest pair is above 11.
    for (Vision vision : Vision.values()) {
      assertTrue(weakest(ColourVision.NORMAL, List.of(vision)) > 11, vision.name());
    }
  }

  @Test
  @Krav("FX_R16.10")
  void eachChoiceKeepsEveryColourInItsFamilySoTheNamesStayTrue() {
    for (ColourVision colours : ColourVision.values()) {
      for (Palette role : Palette.values()) {
        double drift =
            Math.abs(ColourDifference.hue(colours.rgb(role)) - ColourDifference.hue(role.rgb()));
        drift = Math.min(drift, 360 - drift);
        assertTrue(drift <= 21, colours + " " + role + " turned " + drift + " degrees");
      }
      // The ground, the solid blue and the white are the same for every colour vision.
      for (Palette fixed : List.of(Palette.BACKGROUND, Palette.SOLID, Palette.WHITE)) {
        assertEquals(fixed.rgb(), colours.rgb(fixed), colours + " " + fixed);
      }
      assertEquals(colours, ColourVision.of(colours.id()));
    }
    assertEquals(ColourVision.NORMAL, ColourVision.of("no such"));
    // The choices are those the settings file can hold.
    assertEquals(
        net.force2dev.fysix2.format.api.SettingsDef.COLOUR_VISIONS,
        java.util.Arrays.stream(ColourVision.values()).map(ColourVision::id).toList());
    for (Palette role : Palette.values()) {
      assertEquals(role.rgb(), ColourVision.NORMAL.rgb(role), "normal is style B's own");
    }
  }
}
