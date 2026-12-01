package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A landing pad or station: a ship that stands landed on it is served (FX_R07.03.08).
 *
 * @param id name of the pad, unique within the level
 * @param x x of the middle of the pad's top
 * @param y y of the pad's top, which a ship lands on
 * @param width the width of the top, in e
 * @param team the team the pad serves, or -1 for every team (FX_R07.08)
 * @param services what the pad does: from {@link #SERVICES}
 */
public record PadDef(String id, double x, double y, double width, int team, List<String> services) {

  /** The pad fills the tank. */
  public static final String FUEL = "fuel";

  /** The pad mends the hull. */
  public static final String REPAIR = "repair";

  /** Equipment can be changed on the pad. */
  public static final String EQUIPMENT = "equipment";

  /** The pad is where a ship comes back. */
  public static final String CHECKPOINT = "checkpoint";

  /** What a pad can do. */
  public static final List<String> SERVICES = List.of(FUEL, REPAIR, EQUIPMENT, CHECKPOINT);

  /** Copies the list. */
  public PadDef {
    services = List.copyOf(services);
  }
}
