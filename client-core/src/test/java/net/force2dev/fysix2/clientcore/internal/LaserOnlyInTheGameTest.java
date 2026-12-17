package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The game's rule set "Bara laser" played as the game plays it (FX_R06.12, docs/adr/0113): two of
 * the shipped classes, which carry other weapons, flown by the hardest bots on the first duel
 * level.
 */
class LaserOnlyInTheGameTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Krav("FX_R06.12")
  void inALaserOnlyMatchEveryShipFiresTheLaserAloneAndEachHitOnAShipDestroysIt() {
    GameData data = GameData.read(LaserOnlyInTheGameTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(LaserOnlyInTheGameTest::asset).get(Texts.DEFAULT);
    int laserOnly = data.ruleNames().indexOf("Bara laser");
    assertTrue(laserOnly >= 0, "the game offers the rule set: " + data.ruleNames());
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    setup.carry(data.classes);
    // Månringen: the duel bot fires the laser only when its nose lines up with the target, which
    // on some levels it seldom does (docs/adr/0113).
    int level = data.levelNames("duel").indexOf("Månringen");
    assertTrue(level >= 0, "the duel levels: " + data.levelNames("duel"));
    setup.tournamentMatch(
        level,
        laserOnly,
        new DuelSetup.Seat[] {DuelSetup.Seat.BOT, DuelSetup.Seat.BOT},
        new int[] {-1, -1},
        new String[] {null, null},
        DuelSetup.BOT_LEVELS.indexOf("hard"));
    GameMatch match =
        new GameMatch(
            data,
            setup,
            new InputMapper(settings),
            settings,
            "test",
            texts,
            Collections.nCopies(4, null));
    for (int slot = 0; slot < 2; slot++) {
      assertTrue(
          !setup.shipOf(match.players.get(slot)).weapons().contains("laser"),
          "a class that carries no laser of its own: "
              + setup.shipOf(match.players.get(slot)).weapons());
    }
    for (int slot = 0; slot < 2; slot++) {
      List<String> hud = match.picture.hud(match.match.view(), slot, slot, 1920, 1080).lines();
      String weapon = texts.get("weapon.laser");
      assertTrue(
          hud.stream().anyMatch(line -> line.contains(weapon)),
          "the display names the laser: " + hud);
      assertTrue(
          hud.stream().noneMatch(line -> line.contains(texts.get("weapon.cannon"))),
          "and not the class's own cannon: " + hud);
    }
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0;
        t < 120 * 120 && events.stream().noneMatch(LaserOnlyInTheGameTest::shotDown);
        t++) {
      match.match.step(events::add);
    }
    List<String> fired =
        events.stream()
            .filter(e -> e instanceof SimEvent.Fired)
            .map(e -> ((SimEvent.Fired) e).weaponId())
            .distinct()
            .toList();
    assertEquals(List.of("laser"), fired, "the weapons fired");
    for (int slot = 0; slot < 2; slot++) {
      int shooter = slot;
      assertTrue(
          events.stream().anyMatch(e -> e instanceof SimEvent.Fired f && f.slot() == shooter),
          "ship " + slot + " fired");
    }
    assertTrue(events.stream().anyMatch(LaserOnlyInTheGameTest::shotDown), "a ship was shot down");
    for (SimEvent e : events) {
      if (e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHOT) {
        assertTrue(
            events.stream()
                .anyMatch(
                    f ->
                        f instanceof SimEvent.Destroyed x
                            && x.slot() == d.slot()
                            && x.tick() == d.tick()),
            "the hit at step " + d.tick() + " destroyed ship " + d.slot());
      }
    }
  }

  @Test
  @Krav("FX_R06.12")
  void everyClassAPlayerMayFlyCarriesTheLaserAloneUnderTheRuleSetAsATeamModePlaysIt() {
    GameData data = GameData.read(LaserOnlyInTheGameTest::asset);
    // A team mode plays the rule set with a time limit (FX_R09.03).
    RuleSet rules = GameMatch.timed(data.rules.get(data.ruleNames().indexOf("Bara laser")), 300);
    assertEquals("laser", rules.onlyWeapon());
    assertTrue(rules.oneHit());
    for (ShipDef ship : data.classes) {
      Pilot armed = new Pilot(ship, 0, 3).armedBy(rules);
      assertEquals(List.of("laser"), armed.ship().weapons(), ship.id());
      assertEquals(List.of(ship.magazine("laser")), armed.rounds(), ship.id());
      assertEquals(ship.hull(), armed.ship().hull(), ship.id());
      assertEquals(ship.shield(), armed.ship().shield(), ship.id());
      assertEquals(ship.engineForce(), armed.ship().engineForce(), ship.id());
      assertEquals(ship.sideThrusters(), armed.ship().sideThrusters(), ship.id());
      assertTrue(
          ship.energy()
              >= data.weapons().stream()
                  .filter(w -> w.id().equals("laser"))
                  .findFirst()
                  .orElseThrow()
                  .energyCost(),
          ship.id() + " can fire it");
    }
  }

  private static boolean shotDown(SimEvent e) {
    return e instanceof SimEvent.Destroyed d && d.cause() == SimEvent.DamageCause.SHOT;
  }
}
