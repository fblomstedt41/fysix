package net.force2dev.fysix2.lab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LabTest {

  private static List<SceneResult> results;

  @BeforeAll
  static void runTheLab() {
    String assets = System.getProperty("fysix.assets");
    assertTrue(assets != null, "system property fysix.assets is not set");
    results = Lab.runAll(Path.of(assets));
  }

  private static SceneResult scene(String id) {
    for (SceneResult result : results) {
      if (result.id().equals(id)) {
        return result;
      }
    }
    throw new AssertionError("no scene " + id);
  }

  private static void assertRequirementsHold(String id, int atLeast) {
    SceneResult result = scene(id);
    List<String> failed = new ArrayList<>();
    int requirements = 0;
    for (Measurement m : result.measurements()) {
      if (m.kind() == Measurement.Kind.REQUIREMENT) {
        requirements++;
        if (!m.ok()) {
          failed.add(m.name() + " = " + m.value() + " " + m.unit() + "; " + m.expected());
        }
      }
    }
    assertTrue(failed.isEmpty(), result.title() + ": " + failed);
    assertTrue(
        requirements >= atLeast,
        result.title() + " checks only " + requirements + " requirements; expected " + atLeast);
  }

  @Test
  @Krav({"FX_R04.05", "FX_R04.07", "FX_R04.08"})
  void pullNeverExceedsSurfaceGravityAndIsZeroFromTheRangeOut() {
    assertRequirementsHold("gravitation", 8);
  }

  @Test
  @Krav("FX_R04.13")
  void aPassPastABodyThatStandsStillKeepsTheSpeed() {
    assertRequirementsHold("passage", 4);
  }

  @Test
  @Krav("FX_R04.13")
  void everyPassBehindAMovingMoonGainsSpeedAndNeverMoreThanTwiceItsSpeed() {
    assertRequirementsHold("slunga", 4);
  }

  @Test
  @Krav("FX_R04.23")
  void aCircularOrbitHoldsForTenMinutes() {
    assertRequirementsHold("bana", 3);
  }

  @Test
  @Krav({"FX_R04.18", "FX_R04.19"})
  void nothingAtTheHardSpeedCapPassesAThinWallOrABody() {
    assertRequirementsHold("tunnling", 4);
  }

  @Test
  @Krav("FX_R04.03")
  void theShippedLevelFlownTwiceWithTheSameControlsGivesTheSameCourse() {
    assertRequirementsHold("determinism", 1);
  }

  @Test
  @Krav("FX_R07.09")
  void theShippedLevelIsPlayable() {
    assertRequirementsHold("banan", 1);
  }

  @Test
  @Krav({"FX_R07.03.02", "FX_R06.10", "FX_R05.10", "FX_R06.04.06", "FX_R03.10"})
  void theObjectsOfWaveSixMeasureAsTheyShould() {
    assertRequirementsHold("foremal", 16);
  }

  @Test
  @Krav({"FX_R06.04.04", "FX_R06.04.05"})
  void aMissileLedRoundAPlanetDoesNotTurnWhileItIsHiddenAndTheLaserIsNotBent() {
    assertRequirementsHold("vapen-w8", 3);
  }

  @Test
  @Krav({"FX_R12.08", "FX_R03.12"})
  void theMotherShipIsSluggishTakesHitsOnItsShieldFirstAndPushesAFighterAhead() {
    assertRequirementsHold("moderskepp", 8);
  }

  @Test
  @Krav("FX_R04.24")
  void theTetherHangsSwingsDragsAndBreaksAsItShould() {
    assertRequirementsHold("vajer", 6);
  }

  @Test
  @Krav("FX_R04.30")
  void anAtmosphereBrakesByItsDragInsideItsShellAndNothingOutside() {
    assertRequirementsHold("atmosfar", 4);
  }

  @Test
  @Krav({"FX_R06.04.11", "FX_R06.04.12", "FX_R07.12", "FX_R04.18"})
  void theJumpThePulseAndAMotherShipsPullMeasureAsTheirValuesSay() {
    assertRequirementsHold("formagor-w8", 18);
  }

  @Test
  @Krav({"FX_R14.02", "FX_R14.05", "FX_R05.05", "FX_R05.13"})
  void theWavesOfEachSizeTheJetAndLooseCollisionsMeasureAsTheirValuesSay() {
    assertRequirementsHold("krafter-w4", 20);
  }

  @Test
  @Krav("FX_R02.11")
  void aTouchdownJustUnderTheLandingLimitLandsUnhurtAndOneJustOverBouncesHurt() {
    // Landing and wall damage meet at the limit: the lab's rows that guard it, on either side.
    List<Measurement> rows =
        scene("krafter-w4").measurements().stream()
            .filter(m -> m.name().startsWith("Nedslag") && m.kind() == Measurement.Kind.REQUIREMENT)
            .toList();
    assertEquals(4, rows.size(), rows.toString());
    for (Measurement m : rows) {
      assertTrue(m.ok(), m.name() + " = " + m.value() + " " + m.unit() + "; " + m.expected());
    }
  }

  @Test
  @Krav("FX_R18.08")
  void theLabRunsWithoutGraphicsAndEveryRequirementItChecksHolds() {
    assertEquals(0, Report.failedRequirements(results));
    assertEquals(18, results.size());
  }

  @Test
  void theReportShowsEveryMeasurementAndTheDiagrams(@TempDir Path directory) throws IOException {
    Report.write(results, directory);
    String report = Files.readString(directory.resolve("rapport.md"));
    for (SceneResult result : results) {
      assertTrue(report.contains("## " + result.title()), result.title());
      for (Measurement m : result.measurements()) {
        assertTrue(report.contains("| " + m.name() + " |"), m.name());
      }
      for (Plot plot : result.plots()) {
        String svg = Files.readString(directory.resolve(plot.file()));
        assertTrue(svg.startsWith("<svg") && svg.contains("<polyline"), plot.file());
        assertTrue(report.contains("(" + plot.file() + ")"), plot.file());
      }
    }
    assertTrue(Files.readString(directory.resolve("matvarden.csv")).lines().count() > 50);
  }

  @Test
  void aRequirementThatDoesNotHoldIsCountedAndMarkedInTheReport() {
    SceneResult broken =
        new SceneResult(
            "x",
            "Trasig scen",
            "",
            List.of(
                Measurement.atMost("för djupt", 2.0, "e", 1.0, "FX_R00.00"),
                Measurement.guide("ungefär", 120, "e/s", 100, 0.1, "kap. 21"),
                Measurement.info("bara ett tal", 7, "st")),
            List.of());
    assertFalse(broken.requirementsHold());
    assertEquals(1, Report.failedRequirements(List.of(broken)));
    String report = Report.markdown(List.of(broken));
    assertTrue(
        report.contains("**Krav:** 0 av 1 uppfyllda. **Riktvärden:** 0 av 1 inom tolerans."));
    assertTrue(
        report.contains("| för djupt | 2 e | högst 1 (FX_R00.00) | krav | **EJ UPPFYLLT** |"));
    assertTrue(
        report.contains(
            "| ungefär | 120 e/s | cirka 100 (kap. 21), inom 10 % | riktvärde | **avviker** |"));
    assertTrue(report.contains("| bara ett tal | 7 st | – | mätvärde | – |"));
  }

  @Test
  void comparisonsAreInclusiveAtTheirLimits() {
    assertTrue(Measurement.atMost("a", 1.0, "", 1.0, "k").ok());
    assertFalse(Measurement.atMost("a", 1.0000001, "", 1.0, "k").ok());
    assertTrue(Measurement.atLeast("a", 1.0, "", 1.0, "k").ok());
    assertTrue(Measurement.near("a", 10.5, "", 10, 0.5, "k").ok());
    assertFalse(Measurement.near("a", 10.6, "", 10, 0.5, "k").ok());
    assertTrue(Measurement.guide("a", 102, "", 85, 0.2, "k").ok());
    assertFalse(Measurement.guide("a", 103, "", 85, 0.2, "k").ok());
    assertEquals("1500", Measurement.number(1500.4));
    assertEquals("103.1", Measurement.number(103.14));
    assertEquals("0.25", Measurement.number(0.249));
    assertEquals("1.00e-06", Measurement.number(1e-6));
  }

  @Test
  void aMapOfPositionsUsesTheSameScaleOnBothAxes() {
    Plot plot = new Plot("p.svg", "Titel", "x", "y", true);
    plot.circle("kropp", 0, 0, 100);
    plot.line("spår", List.of(new double[] {-1000, 0}, new double[] {1000, 0}));
    String svg = plot.toSvg();
    // 2000 units across 670 pixels: the circle of radius 100 is drawn with radius 33.5.
    assertTrue(svg.contains("r=\"33.5\""), svg);
    assertTrue(svg.contains("<polyline"), svg);
    assertTrue(svg.contains(">Titel<"), svg);
  }
}
