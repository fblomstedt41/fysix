package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.Pilot;

/**
 * Who goes aboard the level's mother ships (FX_R03.13, docs/adr/0117). In a team mode, each mother
 * ship of a team takes the first two people of that team, in slot order: the first at the helm, the
 * second at the guns. A team with one person has it at the helm, and the turrets aim by themselves;
 * a team with none has no crew, and the ship keeps its behaviour. A bot never goes aboard. No other
 * mode puts anyone aboard.
 *
 * <p>The game decides it the same way from the same seats, so a recording names no crew of its own:
 * it is played back with the crews its seats give.
 */
final class Crews {

  private Crews() {}

  /**
   * The crews of a match.
   *
   * @param pilots one per slot, in slot order
   * @param flown who flies each slot, {@link DuelRecording#PERSON} for a person
   * @param mode the match's mode
   * @return the crews, one for each mother ship that has a person of its team, in the level's order
   */
  static List<Crew> of(LevelDef level, List<Pilot> pilots, List<String> flown, String mode) {
    List<Crew> crews = new ArrayList<>();
    if (!LevelDef.TEAM_MODES.contains(mode)) {
      return crews;
    }
    List<Integer> taken = new ArrayList<>();
    for (int m = 0; m < level.motherShips().size(); m++) {
      MotherShipDef mother = level.motherShips().get(m);
      List<Integer> aboard = new ArrayList<>();
      for (int slot = 0; slot < pilots.size() && aboard.size() < 2; slot++) {
        if (pilots.get(slot).team() == mother.team()
            && slot < flown.size()
            && DuelRecording.PERSON.equals(flown.get(slot))
            && !taken.contains(slot)) {
          aboard.add(slot);
        }
      }
      if (!aboard.isEmpty()) {
        taken.addAll(aboard);
        crews.add(new Crew(m, aboard.get(0), aboard.size() > 1 ? aboard.get(1) : Crew.NONE));
      }
    }
    return crews;
  }
}
