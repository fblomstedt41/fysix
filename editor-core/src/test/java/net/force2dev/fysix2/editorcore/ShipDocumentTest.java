package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.ShipDocument;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ship editor's document (FX_R11.20, docs/adr/0118): a class's outline and values built, saved,
 * read back and flown; an outline the format refuses named; every change undone and done again.
 */
class ShipDocumentTest {

  /** A duel on Tvillingarna, player 1 in a class and player 2 in the fighter. */
  private static Simulation duel(ShipDef ship) {
    LevelDef level =
        Formats.readLevel(
            new ByteArrayInputStream(Shipped.bytes("levels/tvillingarna.json")),
            "levels/tvillingarna.json");
    var play = Shipped.play();
    return Simulations.create(
        new MatchSetup(
            level,
            play.tuning(),
            play.ruleSets().get(0),
            play.weapons(),
            List.of(new Pilot(ship, 0, 3), new Pilot(play.fighter(), 1, 3)),
            0L));
  }

  /**
   * How far a ship turns right in a quarter of a second, then how far it flies in a second at full
   * gas, and its acceleration.
   */
  private static double[] flown(ShipDef ship) {
    Simulation sim = duel(ship);
    double heading = sim.view().ship(0).heading();
    PlayerInput right = new PlayerInput(1f, 0f, 0, Float.NaN);
    for (int t = 0; t < 30; t++) {
      sim.step(new TickInput(sim.tick(), List.of(right, PlayerInput.NONE), List.of()), e -> {});
    }
    double turned = Math.IEEEremainder(heading - sim.view().ship(0).heading(), 2 * Math.PI);
    double x = sim.view().ship(0).x();
    double y = sim.view().ship(0).y();
    PlayerInput gas = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < 120; t++) {
      sim.step(new TickInput(sim.tick(), List.of(gas, PlayerInput.NONE), List.of()), e -> {});
    }
    var flying = sim.view().ship(0);
    return new double[] {
      Math.hypot(flying.x() - x, flying.y() - y), turned, sim.view().status(0).acceleration()
    };
  }

  @Test
  @Krav("FX_R11.20")
  void aShapeAndAClassAreBuiltSavedReadAndFlown() {
    ShipDef fighter = Shipped.fighter();
    ShipDocument doc = ShipDocument.create(fighter, "pil");
    assertEquals(FormatVersion.SHIP, doc.ship().formatVersion());
    assertTrue(doc.modified() == false && doc.fileName() == null, "new and not saved");
    // The outline: a longer nose, a corner added on the left side and pulled out, one removed.
    doc.moveCorner(0, 9, 0);
    doc.addCorner(0);
    assertEquals(new Point(2, 2.25), doc.ship().shape().get(1), "halfway along the side");
    doc.moveCorner(1, 2, 4);
    doc.addCorner(3);
    doc.removeCorner(4);
    assertEquals(
        List.of(
            new Point(9, 0),
            new Point(2, 4),
            new Point(-5, 4.5),
            new Point(-3, 0),
            new Point(-5, -4.5)),
        doc.ship().shape());
    // The values: larger, heavier, a stronger engine and a slower turn.
    doc.setValue("radius", 7);
    doc.setValue("mass", 14);
    doc.setValue("engineForce", 4200);
    doc.setValue("turnRate", 150);
    doc.setValue("hull", 140);
    assertEquals(List.of(), doc.problems());
    assertTrue(doc.modified());
    byte[] file = doc.file("pil.json");
    doc.saved("pil.json");
    assertFalse(doc.modified());
    assertEquals("pil.json", doc.fileName());
    // Read back, it is the class built.
    ShipDocument read = ShipDocument.open(file, "pil.json");
    ShipDef pil = read.ship();
    assertEquals(doc.ship(), pil);
    assertEquals(7, pil.radius());
    assertEquals(fighter.weapons(), pil.weapons(), "its weapons the fighter's");
    // Flown, it flies as its values say: the engine's push over its mass, the turn at its rate.
    double[] own = flown(pil);
    double[] theFighter = flown(fighter);
    assertTrue(own[0] > 10, "it flew: " + own[0]);
    assertTrue(own[2] > theFighter[2], "more engine for its mass, it speeds up more: " + own[2]);
    assertEquals(150.0 / 300.0, own[1] / theFighter[1], 0.05, "it turns at half the rate");
    assertEquals(140, duel(pil).view().status(0).hull());
  }

  @Test
  @Krav("FX_R11.20")
  void anOutlineTheFormatRefusesIsNamedAndNotSaved() {
    ShipDocument doc = ShipDocument.create(Shipped.fighter(), "pil");
    // The notch at the tail pulled forward past the centre: the centre is left outside.
    doc.moveCorner(2, 3, 0);
    assertEquals(
        List.of("shape: the centre of mass (0, 0) must lie inside the outline"), doc.problems());
    FormatException refused = assertThrows(FormatException.class, () -> doc.file("pil.json"));
    assertTrue(refused.getMessage().contains("the centre of mass"), refused.getMessage());
    assertTrue(doc.fileName() == null, "nothing saved");
    // A corner past the reach of its radius, and two sides crossing, each by name.
    doc.undo();
    doc.moveCorner(0, 12, 0);
    assertEquals(
        List.of("shape[0]: 12.0 e from the centre, more than 1.5 times the radius 6.0 e"),
        doc.problems());
    doc.undo();
    doc.moveCorner(1, -5, -6);
    assertEquals(List.of("shape: sides 1 and 3 cross"), doc.problems());
    doc.undo();
    assertEquals(List.of(), doc.problems());
    // A value the format refuses, too.
    doc.setValue("mass", 0);
    assertEquals(List.of("mass: must be positive"), doc.problems());
  }

  @Test
  @Krav("FX_R11.20")
  void aClassBeyondTheFormatsBoundsIsNamedAndNotSaved() {
    // An engine whose jet would reach across the field (flight-lab judge, W9b gate, B3): refused
    // by the format's bound, by name, and not saved.
    ShipDocument doc = ShipDocument.create(Shipped.fighter(), "pil");
    doc.setValue("mass", 1_000);
    doc.setValue("engineForce", 220_000);
    assertEquals(List.of("engineForce: at most 10000.0, not 220000.0"), doc.problems());
    FormatException refused = assertThrows(FormatException.class, () -> doc.file("pil.json"));
    assertTrue(refused.getMessage().contains("engineForce: at most"), refused.getMessage());
    assertTrue(doc.fileName() == null && doc.modified(), "nothing saved");
    // Within the force's bound, but pushing its light hull too hard.
    doc.setValue("mass", 6);
    doc.setValue("engineForce", 9_000);
    assertEquals(
        List.of("engineForce: at most 1000.0 e/s² over the mass 6.0, not 1500.0"), doc.problems());
    // And within both, it is saved.
    doc.setValue("engineForce", 6_000);
    assertEquals(List.of(), doc.problems());
    doc.file("pil.json");
  }

  @Test
  void everyChangeIsUndoneAndDoneAgainAndARefusedOneChangesNothing() {
    ShipDef fighter = Shipped.fighter();
    ShipDocument doc = ShipDocument.create(fighter, "pil");
    ShipDef made = doc.ship();
    doc.setId("spjut");
    doc.setValue("mass", 12);
    doc.moveCorner(0, 8, 0);
    ShipDef done = doc.ship();
    doc.undo();
    doc.undo();
    doc.undo();
    assertEquals(made, doc.ship());
    assertFalse(doc.canUndo());
    doc.redo();
    doc.redo();
    doc.redo();
    assertEquals(done, doc.ship());
    assertFalse(doc.canRedo());
    // The same value again is no step.
    doc.setValue("mass", 12);
    doc.undo();
    assertEquals(12, doc.ship().mass(), "the step undone was the corner's");
    doc.redo();
    // Refused: no such value, no number, no corner, fewer than three corners.
    assertThrows(IllegalArgumentException.class, () -> doc.setValue("speed", 1));
    assertThrows(IllegalArgumentException.class, () -> doc.setValue("mass", Double.NaN));
    assertThrows(IllegalArgumentException.class, () -> doc.moveCorner(4, 0, 0));
    doc.removeCorner(3);
    assertThrows(IllegalArgumentException.class, () -> doc.removeCorner(0));
    assertEquals(3, doc.ship().shape().size());
    assertThrows(IllegalArgumentException.class, () -> doc.setId(null));
  }

  @Test
  @Krav("FX_R11.20")
  void aMotherShipIsNoClassToBuild() {
    var play = Shipped.play();
    ShipDef carrier =
        play.ships().stream().filter(s -> s.mother() != null).findFirst().orElseThrow();
    assertThrows(IllegalArgumentException.class, () -> ShipDocument.create(carrier, "moder"));
    assertThrows(
        IllegalArgumentException.class,
        () -> ShipDocument.open(Shipped.bytes("data/ships/enemy-carrier.json"), "moder.json"));
  }
}
