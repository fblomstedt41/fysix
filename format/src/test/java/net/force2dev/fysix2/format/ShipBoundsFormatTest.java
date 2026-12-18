package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The bounds of a ship class's values (FX_R11.20, docs/adr/0118, addendum of the W9b gate): the
 * format refuses a class outside them by the value's name, and every shipped class and sample lies
 * well inside them.
 */
class ShipBoundsFormatTest {

  private static final ObjectMapper JSON = new ObjectMapper();

  /** The scout as it ships, in ship format 6, with side thrusters, as a tree to change. */
  private static ObjectNode scout() {
    try {
      return (ObjectNode)
          JSON.readTree(Files.readAllBytes(Path.of("..", "assets", "data/ships/scout.json")));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static ShipDef read(ObjectNode tree) {
    try {
      return Formats.readShip(new ByteArrayInputStream(JSON.writeValueAsBytes(tree)), "scout.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The scout with one value set: one of its own, or one of an object it holds. */
  private static ObjectNode with(String path, double value) {
    ObjectNode tree = scout();
    int dot = path.indexOf('.');
    ObjectNode at = dot < 0 ? tree : (ObjectNode) tree.get(path.substring(0, dot));
    at.put(path.substring(dot + 1), value);
    return tree;
  }

  /** Reading the scout with the value set is refused, by the value's name. */
  private static void refused(String path, double value, String problem) {
    FormatException e = assertThrows(FormatException.class, () -> read(with(path, value)));
    assertTrue(e.getMessage().contains(problem), path + " = " + value + ": " + e.getMessage());
  }

  @Test
  @Krav("FX_R11.20")
  void eachBoundRefusesAValueBeyondItByName() {
    refused("radius", 1.9, "radius: at least 2.0 e, not 1.9");
    refused("radius", 400.5, "radius: at most 400.0, not 400.5");
    refused("mass", 1.5, "mass: at least 2.0, not 1.5");
    refused("mass", 2000.5, "mass: at most 2000.0, not 2000.5");
    refused("engineForce", 10_000.5, "engineForce: at most 10000.0, not 10000.5");
    // The scout's mass of 6 lets its engine push 6 000 at most.
    refused(
        "engineForce", 6_001, "engineForce: at most 1000.0 e/s² over the mass 6.0, not 1000.17");
    refused("turnRate", 1_081, "turnRate: at most 1080.0, not 1081.0");
    refused("hull", 10_000_001, "hull: at most 1.0E7, not 1.0000001E7");
    refused("shield", 10_001, "shield: at most 10000.0, not 10001.0");
    refused("shieldDelay", 61, "shieldDelay: at most 60.0, not 61.0");
    refused("shieldRate", 1_001, "shieldRate: at most 1000.0, not 1001.0");
    refused("energy", 10_001, "energy: at most 10000.0, not 10001.0");
    refused("energyRate", 1_001, "energyRate: at most 1000.0, not 1001.0");
    refused("fuel", 10_001, "fuel: at most 10000.0, not 10001.0");
    refused("fuelMass", 0.11, "fuelMass: at most 0.1, not 0.11");
    refused("equipment.afterburner", 10.5, "equipment.afterburner: at most 10.0, not 10.5");
    refused("sideThrusters.force", 10_001, "sideThrusters.force: at most 10000.0, not 10001.0");
    // The side thrusters over the mass as the engine: the scout's mass of 6 lets them push 6 000.
    refused(
        "sideThrusters.force",
        6_001,
        "sideThrusters.force: at most 1000.0 e/s² over the mass 6.0, not 1000.17");
    refused("sideThrusters.settle", 10.5, "sideThrusters.settle: at most 10.0, not 10.5");
  }

  @Test
  @Krav("FX_R11.20")
  void aValueAtItsBoundIsRead() {
    ObjectNode lightest = with("mass", 2);
    lightest.put("engineForce", 2_000);
    assertEquals(ShipDef.LEAST_MASS, read(lightest).mass());
    assertEquals(ShipDef.MOST_RADIUS, read(with("radius", 400)).radius());
    assertEquals(ShipDef.MOST_MASS, read(with("mass", 2_000)).mass());
    ObjectNode strongest = with("mass", 10);
    strongest.put("engineForce", 10_000);
    assertEquals(ShipDef.MOST_ENGINE_FORCE, read(strongest).engineForce());
    assertEquals(ShipDef.MOST_TURN_RATE, read(with("turnRate", 1_080)).turnRate());
    assertEquals(ShipDef.MOST_FUEL_MASS, read(with("fuelMass", 0.1)).fuelMass());
    assertEquals(6_000, read(with("sideThrusters.force", 6_000)).sideThrusters().force());
    assertEquals(
        ShipDef.MOST_SETTLE, read(with("sideThrusters.settle", 10)).sideThrusters().settle());
  }

  /** Every ship class the repository ships or keeps as a sample, by file. */
  private static List<Path> shippedClasses() throws IOException {
    List<Path> files = new ArrayList<>();
    try (Stream<Path> found = Files.walk(Path.of("..", "assets", "data", "ships"))) {
      found.filter(p -> p.toString().endsWith(".json")).sorted().forEach(files::add);
    }
    files.add(Path.of("..", "assets", "stress", "sprayer.json"));
    try (Stream<Path> found = Files.walk(Path.of("src", "test", "resources", "data"))) {
      found
          .filter(p -> p.getParent().getFileName().toString().equals("ships"))
          .filter(p -> p.toString().endsWith(".json"))
          .sorted()
          .forEach(files::add);
    }
    return files;
  }

  @Test
  void everyShippedClassAndSampleLiesWellInsideTheBounds() throws IOException {
    List<Path> files = shippedClasses();
    assertTrue(files.size() >= 15, "found " + files);
    // Well inside: a half again from each bound, so that the game's own classes have room.
    double room = 1.5;
    for (Path file : files) {
      ShipDef ship;
      try (InputStream in = Files.newInputStream(file)) {
        ship = Formats.readShip(in, file.toString());
      }
      String name = file.toString();
      assertTrue(ship.radius() >= room * ShipDef.LEAST_RADIUS, name);
      assertTrue(ship.radius() * room <= ShipDef.MOST_RADIUS, name);
      assertTrue(ship.mass() >= room * ShipDef.LEAST_MASS, name);
      assertTrue(ship.mass() * room <= ShipDef.MOST_MASS, name);
      assertTrue(ship.engineForce() * room <= ShipDef.MOST_ENGINE_FORCE, name);
      assertTrue(ship.engineForce() / ship.mass() * room <= ShipDef.MOST_ACCELERATION, name);
      assertTrue(ship.turnRate() * room <= ShipDef.MOST_TURN_RATE, name);
      assertTrue(ship.hull() * room <= ShipDef.MOST_HULL, name);
      assertTrue(ship.shield() * room <= ShipDef.MOST_SHIELD, name);
      assertTrue(ship.shieldDelay() * room <= ShipDef.MOST_SHIELD_DELAY, name);
      assertTrue(ship.shieldRate() * room <= ShipDef.MOST_SHIELD_RATE, name);
      assertTrue(ship.energy() * room <= ShipDef.MOST_ENERGY, name);
      assertTrue(ship.energyRate() * room <= ShipDef.MOST_ENERGY_RATE, name);
      assertTrue(ship.fuel() * room <= ShipDef.MOST_FUEL, name);
      assertTrue(ship.fuelMass() * room <= ShipDef.MOST_FUEL_MASS, name);
      for (double mass : ship.equipment().values()) {
        assertTrue(mass * room <= ShipDef.MOST_EQUIPMENT_MASS, name);
      }
      if (ship.sideThrusters() != null) {
        assertTrue(ship.sideThrusters().force() * room <= ShipDef.MOST_SIDE_FORCE, name);
        assertTrue(
            ship.sideThrusters().force() / ship.mass() * room <= ShipDef.MOST_ACCELERATION, name);
        assertTrue(ship.sideThrusters().settle() * room <= ShipDef.MOST_SETTLE, name);
      }
    }
  }
}
