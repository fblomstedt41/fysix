package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.sim.api.Pilot;
import org.junit.jupiter.api.Test;

/** The parts of a shield in directions are in the state sum (docs/adr/0114). */
class ShieldPartsSumTest {

  @Test
  void twoShipsWithTheSameShieldInDifferentPartsHaveDifferentSums() {
    ShipDef parted = TestWorlds.fighter();
    Ships front = ships(parted);
    Ships back = ships(parted);
    front.sectors[0][Ships.FRONT] -= 40;
    front.shield[0] -= 40;
    back.sectors[0][Ships.BACK] -= 40;
    back.shield[0] -= 40;
    assertNotEquals(front.hash(0, 0), back.hash(0, 0), "the same sum of the shield, other parts");
  }

  private static Ships ships(ShipDef ship) {
    return new Ships(
        List.of(new SpawnDef(0, 0, 0, 0)),
        1,
        List.of(new Pilot(ship, 0, 3)),
        List.of(TestWorlds.cannon()),
        0,
        true);
  }
}
