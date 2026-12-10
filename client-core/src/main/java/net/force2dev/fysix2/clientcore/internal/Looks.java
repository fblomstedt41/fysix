package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.format.api.ProfilesDef;

/**
 * The looks a profile can choose and what has unlocked them (FX_R13.12, docs/adr/0106): a look is
 * open to a player who has won at least its stars in missions and flown at least its points of
 * aerobatics, as {@code data/looks.json} says. A look changes the picture only; nothing here
 * reaches the simulation.
 */
public final class Looks {

  /** The file among the game's data. */
  public static final String FILE = "data/looks.json";

  private final LooksDef looks;

  /**
   * The looks of the data file.
   *
   * @param looks what unlocks each look
   */
  public Looks(LooksDef looks) {
    this.looks = looks;
  }

  /**
   * Whether a look is open to a player.
   *
   * @param kind one of {@link LooksDef#KINDS}
   * @param id the look's name
   * @param stars the stars the player has won in missions
   * @param stunts the points of aerobatics the player has flown
   * @return true when both are at least what the look asks
   */
  public boolean open(String kind, String id, int stars, int stunts) {
    for (LooksDef.Look look : looks.looks()) {
      if (look.kind().equals(kind) && look.id().equals(id)) {
        return stars >= look.stars() && stunts >= look.stunts();
      }
    }
    return false;
  }

  /**
   * The looks of a kind open to a player, in the game's order, the standard first.
   *
   * @param kind one of {@link LooksDef#KINDS}
   * @param stars the stars the player has won
   * @param stunts the points of aerobatics the player has flown
   * @return the looks' names
   */
  public List<String> open(String kind, int stars, int stunts) {
    List<String> open = new ArrayList<>();
    for (String id : LooksDef.ids(kind)) {
      if (open(kind, id, stars, stunts)) {
        open.add(id);
      }
    }
    return open;
  }

  /**
   * What a player wears: each look chosen that is open, and the standard for one that is not, as a
   * profile file written elsewhere may name.
   *
   * @param chosen the profile's looks
   * @param stars the stars the player has won
   * @param stunts the points of aerobatics the player has flown
   * @return the looks drawn
   */
  public ProfilesDef.Look worn(ProfilesDef.Look chosen, int stars, int stunts) {
    return new ProfilesDef.Look(
        open(LooksDef.SHAPE, chosen.shape(), stars, stunts) ? chosen.shape() : ProfilesDef.STANDARD,
        open(LooksDef.FLAME, chosen.flame(), stars, stunts) ? chosen.flame() : ProfilesDef.STANDARD,
        open(LooksDef.EXPLOSION, chosen.explosion(), stars, stunts)
            ? chosen.explosion()
            : ProfilesDef.STANDARD);
  }

  /**
   * The next look a player can unlock: of those not yet open, the one that asks the fewest stars,
   * then the fewest points.
   *
   * @param stars the stars the player has won
   * @param stunts the points of aerobatics the player has flown
   * @return the look and what it asks, or null when every look is open
   */
  public LooksDef.Look next(int stars, int stunts) {
    LooksDef.Look next = null;
    for (LooksDef.Look look : looks.looks()) {
      if (stars >= look.stars() && stunts >= look.stunts()) {
        continue;
      }
      if (next == null
          || look.stars() < next.stars()
          || (look.stars() == next.stars() && look.stunts() < next.stunts())) {
        next = look;
      }
    }
    return next;
  }

  /**
   * The look of a kind a profile has chosen.
   *
   * @param look the profile's looks
   * @param kind one of {@link LooksDef#KINDS}
   * @return the name of the look of that kind
   */
  public static String of(ProfilesDef.Look look, String kind) {
    return switch (kind) {
      case LooksDef.SHAPE -> look.shape();
      case LooksDef.FLAME -> look.flame();
      default -> look.explosion();
    };
  }

  /**
   * The looks with one of a kind changed.
   *
   * @param look the profile's looks
   * @param kind one of {@link LooksDef#KINDS}
   * @param id the new look of that kind
   * @return the changed looks
   */
  public static ProfilesDef.Look with(ProfilesDef.Look look, String kind, String id) {
    return switch (kind) {
      case LooksDef.SHAPE -> new ProfilesDef.Look(id, look.flame(), look.explosion());
      case LooksDef.FLAME -> new ProfilesDef.Look(look.shape(), id, look.explosion());
      default -> new ProfilesDef.Look(look.shape(), look.flame(), id);
    };
  }
}
