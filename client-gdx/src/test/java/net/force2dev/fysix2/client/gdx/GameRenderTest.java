package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The game's screens as the render probe draws them (W3). */
@Tag("render")
class GameRenderTest {

  /** As for the lab's screens: text is drawn by the font and may round a few pixels apart. */
  private static final double MAX_DIFFERING_FRACTION = 0.00005;

  private static BufferedImage rendered(String name) {
    String dir = System.getProperty("fysix.renderDir");
    assertTrue(dir != null, "system property fysix.renderDir is not set; run ./gradlew renderTest");
    Path file = Path.of(dir).resolve(name);
    assertTrue(Files.exists(file), "the render probe did not write " + file);
    try {
      return ImageIO.read(file.toFile());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static int count(BufferedImage image, int x0, int y0, int x1, int y1, Kind kind) {
    int n = 0;
    for (int y = y0; y < y1; y++) {
      for (int x = x0; x < x1; x++) {
        n += kind.test(image.getRGB(x, y)) ? 1 : 0;
      }
    }
    return n;
  }

  private interface Kind {
    boolean test(int argb);
  }

  private static boolean green(int argb) {
    int r = (argb >> 16) & 0xFF;
    int g = (argb >> 8) & 0xFF;
    int b = argb & 0xFF;
    return g > 150 && r < g - 60 && b < g - 40;
  }

  private static boolean yellow(int argb) {
    int r = (argb >> 16) & 0xFF;
    int g = (argb >> 8) & 0xFF;
    int b = argb & 0xFF;
    return r > 180 && g > 170 && b < r - 40;
  }

  /** The display's numbers: white. */
  private static boolean white(int argb) {
    int r = (argb >> 16) & 0xFF;
    int g = (argb >> 8) & 0xFF;
    int b = argb & 0xFF;
    return r > 180 && g > 180 && b > 180;
  }

  /**
   * A display's numbers in a pane whose left edge is at {@code left}: white in the dials, from
   * under the name line to the panel's foot, and white in the strip of chips under the panel (the
   * weapon, the mass and the acceleration). Each region holds 0 to 10 white pixels where no display
   * is, and about 125 where a white object lies; the dials hold 236 to 358 and the strip 279 to 311
   * in the references of docs/adr/0130, so each threshold tells a part drawn from one missing.
   */
  private static void assertNumbers(BufferedImage image, int left, String player) {
    assertTrue(
        count(image, left, 30, left + 240, 150, GameRenderTest::white) > 160,
        player + "'s numbers in the dials");
    assertTrue(
        count(image, left, 150, left + 380, 180, GameRenderTest::white) > 180,
        player + "'s numbers in the strip");
  }

  /** The divider: a light grey, not the walls' blue. */
  private static boolean divider(int argb) {
    int r = (argb >> 16) & 0xFF;
    int g = (argb >> 8) & 0xFF;
    int b = argb & 0xFF;
    return r > 70 && g > 70 && b > 70 && Math.abs(r - b) < 40;
  }

  @Test
  @Krav("FX_R16.04")
  void theMainMenuAndTheDuelSetupMatchTheirReferences() {
    RenderChainTest.assertMatchesReference("game-menu.png", MAX_DIFFERING_FRACTION);
    RenderChainTest.assertMatchesReference("game-setup.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R08.12", "FX_R16.01"})
  void aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays() {
    BufferedImage split = rendered("game-split.png");
    assertTrue(count(split, 638, 0, 642, 720, GameRenderTest::divider) > 700, "the divider");
    // Since style B the name is in the player's colour and the numbers white (docs/adr/0100).
    // Since the marks (docs/adr/0130) the numbers stand in the dials and in the strip of chips
    // under the panel, each counted on its own.
    assertTrue(count(split, 0, 0, 300, 30, GameRenderTest::green) > 80, "player 1's name");
    assertNumbers(split, 0, "player 1");
    assertTrue(count(split, 640, 0, 940, 30, GameRenderTest::yellow) > 80, "player 2's name");
    assertNumbers(split, 640, "player 2");
    RenderChainTest.assertMatchesReference("game-split.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R16.05", "FX_R02.13"})
  void thePauseMenuIsDrawnOverTheMatchWithoutTheDisplays() {
    BufferedImage pause = rendered("game-pause.png");
    assertTrue(
        count(pause, 0, 0, 300, 110, GameRenderTest::green) < 20, "no display under the menu");
    RenderChainTest.assertMatchesReference("game-pause.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R08.12", "FX_R14.19"})
  void aSharedDuelShowsBothPlayersInTheirColoursInOnePane() {
    BufferedImage shared = rendered("game-shared.png");
    assertTrue(count(shared, 638, 0, 642, 720, GameRenderTest::divider) < 300, "no divider");
    // Since style B the name is in the player's colour and the numbers white (docs/adr/0100).
    assertTrue(count(shared, 0, 0, 300, 30, GameRenderTest::green) > 80, "player 1's name");
    assertTrue(count(shared, 980, 0, 1280, 30, GameRenderTest::yellow) > 80, "player 2's name");
    // The dials and the strip, as in the split duel (docs/adr/0130).
    assertNumbers(shared, 0, "player 1");
    RenderChainTest.assertMatchesReference("game-shared.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R07.03.10", "FX_R07.03.09", "FX_R09.05"})
  void aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay() {
    RenderChainTest.assertMatchesReference("game-race.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R07.03.08", "FX_R07.03.09", "FX_R07.03.03", "FX_R07.06", "FX_R07.08"})
  void padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo() {
    RenderChainTest.assertMatchesReference("game-marks.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R07.03.02")
  void aStarTurretsPickupsContainersAndMinesAreDrawnByWhatTheyAre() {
    RenderChainTest.assertMatchesReference("game-objects.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R12.06", "FX_R14.19"})
  void eachEnemyClassIsDrawnInItsOwnOutlineInTheEmbersColourBesideThePlayers() {
    RenderChainTest.assertMatchesReference("game-enemies.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R09.01.04")
  void theWavesShowTheWaveItsEnemiesLeftAndTheirMarksOnTheRadar() {
    RenderChainTest.assertMatchesReference("game-waves.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R18.15")
  void theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties() {
    RenderChainTest.assertMatchesReference("editor.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R11.11")
  void theEditorsMissionToolShowsTheMissionsPartsAndTheGoalInHandWithItsZoneRinged() {
    RenderChainTest.assertMatchesReference("editor-mission.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R11.19")
  void theEditorsCampaignToolShowsEachMissionWithWhatOpensItInsideThePanel() {
    RenderChainTest.assertMatchesReference("editor-campaign.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R11.19")
  void aCampaignOfFortyMissionsWithLongNamesStaysInsideThePanel() {
    RenderChainTest.assertMatchesReference("editor-campaign-long.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R11.20")
  void theEditorsShipToolShowsTheShipLargeWithItsRadiusReachCentreAndNoseBesideItsPage() {
    RenderChainTest.assertMatchesReference("editor-ship.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R11.21")
  void theTestPlaysPanelShowsGoalsCountersFlagsTimersAndTheEventsSetOff() {
    RenderChainTest.assertMatchesReference("editor-testplay.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.06"})
  void theMissionsSetupShowsTheCampaignWithItsLocksAndTheStarsLimitsBesideTheRows() {
    RenderChainTest.assertMatchesReference("game-campaign.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R10.07")
  void theBriefingIsTypedOutOnTheBoardBeforeTheMission() {
    RenderChainTest.assertMatchesReference("game-briefing.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R16.08")
  void theMapShowsTheWholeLevelWithItsBodiesGoalsAndTheOwnPosition() {
    RenderChainTest.assertMatchesReference("game-map.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R16.08")
  void theMapDrawsADoorAsFarAsItIsOut() {
    RenderChainTest.assertMatchesReference("game-door-map.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theTutorialsFirstStepIsToldOnTheDisplayWithItsTargetRinged() {
    RenderChainTest.assertMatchesReference("game-tutorial.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aMovingDoorIsDrawnAsFarAsItIsOutWithAChevronTheWayItsEndGoes() {
    RenderChainTest.assertMatchesReference("game-door.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aSlackTetherHangsAndATautOneIsStraightEachToItsCargo() {
    RenderChainTest.assertMatchesReference("game-tether.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R13.06")
  void aWonMissionsResultsShowItsSummaryItsStarsAndWhatTheNextStarAsks() {
    RenderChainTest.assertMatchesReference("game-results.png", MAX_DIFFERING_FRACTION);
  }

  // W8's images (docs/adr/0089). Each is skipped while it has no reference, until the image review
  // approves its first one and it is installed in a commit of its own.

  @Test
  void theFourClassesAreToldApartByTheirOutlinesEachFiringItsWeapons() {
    RenderChainTest.assertMatchesReference("game-classes.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aBattleOfTwoTeamsShowsEachShipsTeamRingAndThePointsWithEveryOwnShipClearOfTheDisplays() {
    RenderChainTest.assertMatchesReference("game-battle.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aFlagMatchShowsACarriedFlagClearOfTheRadarAndWhereEachTeamsFlagIs() {
    RenderChainTest.assertMatchesReference("game-flag.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aCollectingMatchShowsTheCrystalsTheBasesForEveryTeamAndThePoints() {
    RenderChainTest.assertMatchesReference("game-collect.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aBallMatchShowsTheBallAndBothGoalsClearOfTheRadar() {
    RenderChainTest.assertMatchesReference("game-ball.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aHoldMatchShowsTheZoneToHoldAsTwoRingsWithTheShipsInIt() {
    RenderChainTest.assertMatchesReference("game-hold.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theRankingListShowsTheEloSentenceAndEachProfilesRatingAndRecord() {
    RenderChainTest.assertMatchesReference("game-ranking.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aTournamentsTableShowsEachEntrantsRecordAndTheNextMatch() {
    RenderChainTest.assertMatchesReference("game-tournament.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aTeamModesSetupIsTitledByItsModeWithItsLimitLengthTeamsAndSixteenShips() {
    RenderChainTest.assertMatchesReference("game-team-setup.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aTeamMatchsResultsNameTheWinningTeamAndThePoints() {
    RenderChainTest.assertMatchesReference("game-team-results.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theDuelSetupNamesTheBomberAndCountsItsMinesWhenItIsChosen() {
    RenderChainTest.assertMatchesReference("game-setup-bomber.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aNewTournamentsSetupShowsItsEntrantsProfilesGuestsAndNamedBots() {
    RenderChainTest.assertMatchesReference("game-tournament-setup.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aTournamentPlayedToItsEndNamesItsWinnerUnderTheTable() {
    RenderChainTest.assertMatchesReference("game-tournament-end.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aMotherShipWithinFightingDistanceIsFramedWholeWithEachPartByItsKind() {
    RenderChainTest.assertMatchesReference("game-mother.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aMotherShipUnderFireShowsItsLostSectionOverTheSmokeAndItsShieldGone() {
    RenderChainTest.assertMatchesReference("game-mother-combat.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aPlanetsShellOfAirIsDrawnFaintRoundItAndNotRoundTheMoon() {
    RenderChainTest.assertMatchesReference("game-atmosphere.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void aMissionFlownByTwoHasAPaneEachWithTheStepAndTheSharedGoals() {
    RenderChainTest.assertMatchesReference("game-mission-together.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theEditorDrawsTheTeamModesObjectsWithAPlacedBallAndAZonesPanel() {
    RenderChainTest.assertMatchesReference("editor-team.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theEditorDrawsAMotherShipWhereTheLevelPlacesItWithItsPanel() {
    RenderChainTest.assertMatchesReference("editor-mother.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  void theEditorShowsABodysAirInTheCanvasAndItsFieldsInThePanel() {
    RenderChainTest.assertMatchesReference("editor-atmosphere.png", MAX_DIFFERING_FRACTION);
  }

  // W9b's images (docs/adr/0114). Each fails while it has no reference, until the image review
  // approves its first one and it is installed in a commit of its own.

  @Test
  void underRiktadSkoldEveryShipsShieldShowsAsFourArcs() {
    RenderChainTest.assertMatchesReference("game-shield.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R06.11")
  void aShieldInDirectionsShowsEachPartAsBrightAsItIsFullOutsideTheRingOfAFarShip() {
    RenderChainTest.assertMatchesReference("game-shield-parts.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R07.03.15")
  void aWormholesMouthsShowAsRingsAndAShipGoingThroughFlashesAtBoth() {
    RenderChainTest.assertMatchesReference("game-wormhole.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsShowsTheHolesShotIntoItWithItsGrainAndDust() {
    RenderChainTest.assertMatchesReference("game-worn.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R03.13")
  void aMotherShipFlownByTwoShowsItsHelmsColourAndItsGunnersAim() {
    RenderChainTest.assertMatchesReference("game-crew.png", MAX_DIFFERING_FRACTION);
  }
}
