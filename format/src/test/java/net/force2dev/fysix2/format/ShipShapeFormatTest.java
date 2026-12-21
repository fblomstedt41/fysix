package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A ship class's file as the ship editor writes it (FX_R11.20, docs/adr/0118): written in the
 * current version and read back equal, and its outline judged by the format, each fault by name.
 */
class ShipShapeFormatTest {

  private static final String FIGHTER =
      """
      { "formatVersion" : 4, "id" : "fighter",
        "shape" : [ { "x" : 7, "y" : 0 }, { "x" : -5, "y" : 4.5 }, { "x" : -3, "y" : 0 },
                    { "x" : -5, "y" : -4.5 } ],
        "radius" : 6, "mass" : 10, "engineForce" : 2200, "turnRate" : 300, "hull" : 100,
        "shield" : 50, "shieldDelay" : 3, "shieldRate" : 10, "energy" : 100, "energyRate" : 20,
        "fuel" : 100, "fuelMass" : 0.01, "weapons" : [ "cannon", "bomb" ],
        "equipment" : { "afterburner" : 0.5, "brake" : 0.3 }, "magazines" : { "bomb" : 4 } }
      """;

  private static ShipDef fighter() {
    return Formats.readShip(
        new ByteArrayInputStream(FIGHTER.getBytes(StandardCharsets.UTF_8)), "fighter.json");
  }

  /** The class with another id and outline. */
  private static ShipDef shaped(ShipDef ship, String id, List<Point> shape) {
    return new ShipDef(
        ship.formatVersion(),
        id,
        shape,
        ship.radius(),
        ship.mass(),
        ship.engineForce(),
        ship.turnRate(),
        ship.hull(),
        ship.shield(),
        ship.shieldDelay(),
        ship.shieldRate(),
        ship.energy(),
        ship.energyRate(),
        ship.fuel(),
        ship.fuelMass(),
        ship.weapons(),
        ship.equipment(),
        ship.magazines(),
        ship.mother(),
        ship.sideThrusters());
  }

  private static byte[] written(ShipDef ship) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeShip(ship, out);
    return out.toByteArray();
  }

  /** What the format says of a class, written and, as a file, read. */
  private static void refused(ShipDef ship, String problem) {
    FormatException written = assertThrows(FormatException.class, () -> written(ship));
    assertTrue(written.getMessage().contains(problem), written.getMessage());
    // The same class as a file, as one written by hand: refused by the reader with the same words.
    ShipDef fine = shaped(ship, "pil", fighter().shape());
    String text = new String(written(fine), StandardCharsets.UTF_8);
    StringBuilder corners = new StringBuilder("[");
    for (Point p : ship.shape()) {
      corners.append(corners.length() > 1 ? ", " : "");
      corners.append("{ \"x\" : ").append(p.x()).append(", \"y\" : ").append(p.y()).append(" }");
    }
    corners.append("]");
    String bad =
        text.replaceFirst("(?s)\"shape\" : \\[.*?\\]", "\"shape\" : " + corners)
            .replace("\"id\" : \"pil\"", "\"id\" : \"" + ship.id() + "\"");
    FormatException read =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readShip(
                    new ByteArrayInputStream(bad.getBytes(StandardCharsets.UTF_8)), "pil.json"));
    assertTrue(read.getMessage().contains(problem), read.getMessage());
  }

  @Test
  @Krav("FX_R11.20")
  void aClassWrittenIsInTheCurrentVersionAndReadsBackEqual() {
    ShipDef pil =
        shaped(
            fighter(),
            "pil",
            List.of(new Point(8, 0), new Point(-4, 5), new Point(-6, 0), new Point(-4, -5)));
    assertEquals(FormatVersion.SHIP, pil.formatVersion(), "read in the current version");
    ShipDef back = Formats.readShip(new ByteArrayInputStream(written(pil)), "pil.json");
    assertEquals(pil, back);
    ShipDef old =
        new ShipDef(
            4,
            "pil",
            pil.shape(),
            pil.radius(),
            pil.mass(),
            pil.engineForce(),
            pil.turnRate(),
            pil.hull(),
            pil.shield(),
            pil.shieldDelay(),
            pil.shieldRate(),
            pil.energy(),
            pil.energyRate(),
            pil.fuel(),
            pil.fuelMass(),
            pil.weapons(),
            pil.equipment(),
            pil.magazines(),
            pil.mother(),
            pil.sideThrusters());
    assertThrows(IllegalArgumentException.class, () -> written(old), "only the current version");
  }

  @Test
  @Krav("FX_R11.20")
  void theFormatsCheckRefusesAFaultyOutlineByName() {
    ShipDef fighter = fighter();
    refused(
        shaped(fighter, "pil", List.of(new Point(6, 0), new Point(-4, 4))),
        "shape: a ship outline needs at least three points");
    // A bow tie: the second and the fourth side cross.
    refused(
        shaped(
            fighter,
            "pil",
            List.of(new Point(6, 3), new Point(-6, -3), new Point(-6, 3), new Point(6, -3))),
        "shape: sides 0 and 2 cross");
    refused(
        shaped(fighter, "pil", List.of(new Point(2, 1), new Point(6, 1), new Point(4, 5))),
        "shape: the centre of mass (0, 0) must lie inside the outline");
    refused(
        shaped(fighter, "pil", List.of(new Point(10, 0), new Point(-4, 4), new Point(-4, -4))),
        "shape[0]: 10.0 e from the centre, more than 1.5 times the radius 6.0 e");
    refused(
        shaped(
            fighter,
            "pil",
            List.of(new Point(6, 0), new Point(-4, 4), new Point(-4, 4), new Point(-4, -4))),
        "shape[2]: the same point as the corner before");
    List<Point> many = new ArrayList<>();
    for (int k = 0; k < 25; k++) {
      double a = 2 * Math.PI * k / 25;
      many.add(new Point(5 * Math.cos(a), 5 * Math.sin(a)));
    }
    refused(shaped(fighter, "pil", many), "shape: at most 24 corners, not 25");
    refused(shaped(fighter, " ", fighter.shape()), "id: must not be empty");
    // Twenty-four corners round the centre, and a corner on the reach, are a class.
    written(shaped(fighter, "pil", many.subList(0, 24)));
    written(shaped(fighter, "pil", List.of(new Point(9, 0), new Point(-4, 4), new Point(-4, -4))));
  }

  @Test
  @Krav("FX_R11.20")
  void sidesThatTouchALastCornerOnTheFirstAndACentreOnASideAreRefusedByName() {
    ShipDef fighter = fighter();
    // A notch from the top whose tip rests on the bottom side: the sides touch, not cross.
    refused(
        shaped(
            fighter,
            "pil",
            List.of(
                new Point(-5, -5),
                new Point(5, -5),
                new Point(5, 5),
                new Point(4, 5),
                new Point(3, -5),
                new Point(2, 5),
                new Point(-5, 5))),
        "shape: sides 0 and 3 cross");
    // The last corner where the first is: the wrap from the last to the first is a side too.
    refused(
        shaped(
            fighter,
            "pil",
            List.of(new Point(6, 0), new Point(-4, 4), new Point(-4, -4), new Point(6, 0))),
        "shape[0]: the same point as the corner before");
    // The centre on the left side: not inside.
    refused(
        shaped(
            fighter,
            "pil",
            List.of(new Point(0, -4), new Point(6, -4), new Point(6, 4), new Point(0, 4))),
        "shape: the centre of mass (0, 0) must lie inside the outline");
  }

  @Test
  @Krav("FX_R11.20")
  void aClassNameIsLettersDigitsDashesAndUnderscoresSoThatARecordingCarriesIt() {
    ShipDef fighter = fighter();
    // A recording's setup line splits at spaces and at ':'.
    refused(
        shaped(fighter, "pil två", fighter.shape()),
        "id: letters, digits, '-' and '_' only, not 'pil två'");
    refused(shaped(fighter, "pil:1", fighter.shape()), "id: letters, digits, '-' and '_' only");
    refused(shaped(fighter, "pil/1", fighter.shape()), "id: letters, digits, '-' and '_' only");
    // Letters beyond a to z, digits, '-' and '_' are a name.
    ShipDef named = shaped(fighter, "Pil-två_2ö", fighter.shape());
    assertEquals(named, Formats.readShip(new ByteArrayInputStream(written(named)), "pil.json"));
  }
}
