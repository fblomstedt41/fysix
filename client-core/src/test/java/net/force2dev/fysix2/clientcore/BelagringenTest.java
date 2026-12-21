package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Belägringen (docs/adr/0084, the idea table of chapter 9): the mother ship
 * Härskaren knocked out part by part, its shield generator, a turret, its engine before it reaches
 * the station, and its core.
 */
class BelagringenTest {

  static final String FILE = "missions/belagringen.json";

  @Test
  @Krav({"FX_R09.16", "FX_R03.12", "FX_R12.08", "FX_R07.03.17"})
  void belagringenIsWonFromTheMenuPartByPart() {
    List<String> order = new ArrayList<>();
    double[] coreHurt = {Double.NaN};
    double[] stopped = {Double.NaN};
    boolean[] reached = {false};
    String[] shown = {"", ""};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            300,
            session -> {
              WorldView view = session.view();
              if (view.motherShips().isEmpty()) {
                return;
              }
              MotherShipState mother = view.motherShips().get(0);
              for (MotherShipState.Part part : mother.parts()) {
                String name = part.id().substring(part.id().indexOf('.') + 1);
                if (part.destroyed() && !order.contains(name)) {
                  order.add(name);
                }
                if (name.equals("kärna")
                    && part.hull() < part.fullHull()
                    && Double.isNaN(coreHurt[0])) {
                  coreHurt[0] = order.size();
                }
              }
              if (!mother.moving() && Double.isNaN(stopped[0])) {
                stopped[0] = mother.x();
              }
              reached[0] |= mother.x() >= 4600;
              for (var pane : session.panes(1280, 720)) {
                for (var block : pane.hud()) {
                  List<String> lines = block.lines();
                  for (int k = 0; k + 1 < lines.size() && shown[0].isEmpty(); k++) {
                    if (lines.get(k).startsWith("Härskaren: ")) {
                      shown[0] = lines.get(k);
                      shown[1] = lines.get(k + 1);
                    }
                  }
                }
              }
            });
    assertTrue(result.won(), result.told() + " " + order);
    assertEquals("Belägringen: uppdraget klart", result.title());
    // The scripted pilot's run: 3 stars (93 s, no fuel counted, 15 damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
    // The display named the mother ship's parts while it was near.
    assertTrue(shown[0].startsWith("Härskaren: sköld"), shown[0]);
    assertTrue(shown[1].startsWith("Kärna "), shown[1]);
    for (String goal : List.of("skölden", "tornet", "motorn", "kärnan")) {
      assertEquals(GoalStatus.State.DONE, result.goal(goal), goal);
    }
    // Part by part: the generator before the turret, the turret before the engine, the engine
    // before the core; the core was hurt only once the generator was gone.
    assertTrue(
        order.indexOf("sköld") >= 0 && order.indexOf("sköld") < order.indexOf("aktertorn-babord"),
        order.toString());
    assertTrue(order.indexOf("aktertorn-babord") < order.indexOf("motor"), order.toString());
    assertTrue(order.indexOf("motor") < order.indexOf("kärna"), order.toString());
    assertTrue(coreHurt[0] > order.indexOf("sköld"), "the core was hurt after the generator went");
    // The engine's loss stopped it short of the station.
    assertFalse(Double.isNaN(stopped[0]));
    assertFalse(reached[0], "it never reached the station");
  }

  @Test
  @Krav({"FX_R09.16", "FX_R12.08"})
  void theCoreIsNotHurtWhileTheShieldGeneratorStandsAndTheShortcutIsNotEnough() {
    // A pilot that fires at the core from astern, through the engine, and nothing else: the engine
    // goes, and with it the ship's motion, but the core takes nothing while the generator stands.
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    assertEquals(1, level.motherShips().size());
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionPilot astern = new Siege(MissionRun.weapon("cannon"), "kärna" + Siege.ASTERN);
    match.fly(astern, 150, () -> false);
    MotherShipState mother = match.view().motherShips().get(0);
    MotherShipState.Part core = Siege.part(mother, "kärna");
    assertTrue(Siege.part(mother, "motor").destroyed(), "the engine in the way went");
    assertEquals(core.fullHull(), core.hull(), "the core took nothing");
    assertFalse(mother.destroyed());
    assertEquals(GoalStatus.State.PENDING, match.goal("kärnan").state());
    assertFalse(match.mission().won());
    assertTrue(
        match.told(SimEvent.ObjectDestroyed.class).stream()
            .noneMatch(d -> d.id().equals("Härskaren.kärna")));
    assertTrue(mission.goals().stream().allMatch(g -> !g.id().equals("kärnan") || g.required()));
  }

  /**
   * When a part of Härskaren was destroyed, in the mission's seconds; not a number if it was not.
   */
  private static double destroyedAt(MissionRun.Match match, String part) {
    for (SimEvent.ObjectDestroyed gone : match.told(SimEvent.ObjectDestroyed.class)) {
      if (gone.id().equals("Härskaren." + part)) {
        return gone.tick() * SimConstants.TICK_SECONDS;
      }
    }
    return Double.NaN;
  }

  private static String text(String id) {
    return MissionRun.mission(FILE).texts().stream()
        .filter(text -> text.id().equals(id))
        .findFirst()
        .orElseThrow()
        .text();
  }

  @Test
  @Krav({"FX_R09.16", "FX_R12.08"})
  void theTurretAndTheEngineAreNotKnockedOutForThePlayerByBlowingUpTheCoreFirst() {
    // The W8 gate's mission review, D2 (docs/adr/0091): when the core goes, every part left breaks
    // up, and that ticked the goals for the turret and the engine. Its plan B: the hangar, then the
    // bow and the generator from ahead, then the hull section babord3 and the core behind it from
    // port, the turret and the engine never fired at. Before, it was won with three stars at 81.8
    // s.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege planned =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "bog", "sköld", "babord3", "kärna"),
            List.of(-100.0, 0.0, 0.0, 90.0, 90.0));
    match.fly(planned, 300, () -> match.mission().over());
    double core = destroyedAt(match, "kärna");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s with "
            + match.mission().stars()
            + " stars; the core went at "
            + core
            + " s";
    assertFalse(Double.isNaN(core), "the plan blew up the core: " + told);
    assertEquals(core, destroyedAt(match, "aktertorn-babord"), "the turret broke up with it");
    assertEquals(core, destroyedAt(match, "motor"), "and the engine");
    assertTrue(match.mission().over(), told);
    assertFalse(match.mission().won(), "won without the turret and the engine: " + told);
    assertEquals(
        "för tidigt", match.told(SimEvent.MissionText.class).getLast().id(), "and told why");
  }

  @Test
  @Krav("FX_R09.16")
  void theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom() {
    // The review's D3: the text told when the engine goes said to fire at the core from ahead,
    // where the armour (500 hull) and the hull sections cover it, and followed, the core went 58.4
    // s after the engine. A pilot that does what the texts say, the core from the side `motor`
    // names, wins, with the core gone soon after the engine.
    String after = text("motor");
    double side = after.contains("bakifrån") ? 180 : after.contains("framifrån") ? 0 : Double.NaN;
    assertFalse(Double.isNaN(side), "the text names a side: " + after);
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege following =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "bog", "sköld", "aktertorn-babord", "motor", "kärna"),
            List.of(-100.0, 0.0, 0.0, 120.0, 180.0, side));
    match.fly(following, 300, () -> match.mission().over());
    double engine = destroyedAt(match, "motor");
    double core = destroyedAt(match, "kärna");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s; the engine went at "
            + engine
            + " s and the core at "
            + core
            + " s";
    assertTrue(match.mission().won(), told);
    assertTrue(core - engine < 20, "the core went soon after the engine: " + told);
    double turret = destroyedAt(match, "aktertorn-babord");
    assertEquals(List.of("torn"), toldAt(match, turret), "told when the turret went: " + told);
    assertEquals(List.of("motor"), toldAt(match, engine), "told when the engine went: " + told);
  }

  /** The ids of the texts told in the step a part of Härskaren was destroyed at, in seconds. */
  private static List<String> toldAt(MissionRun.Match match, double seconds) {
    return match.told(SimEvent.MissionText.class).stream()
        .filter(text -> text.tick() * SimConstants.TICK_SECONDS == seconds)
        .map(SimEvent.MissionText::id)
        .toList();
  }

  /** The texts told in the step a part of Härskaren was destroyed at, in seconds, as one string. */
  private static String saidAt(MissionRun.Match match, double seconds) {
    return String.join(" ", toldAt(match, seconds).stream().map(BelagringenTest::text).toList());
  }

  @Test
  @Krav("FX_R09.16")
  void anEngineKnockedOutBeforeTheTurretSendsThePlayerToTheTurretNotTheCore() {
    // The W8 gate's levels review, round 2, B1 (docs/adr/0094): the text told when the engine went
    // always sent the player to the core, but a core blown up while the turret stands loses the
    // mission (`för tidigt`). A pilot that takes the engine before the turret, as the goal "before
    // it reaches the station" invites, must be sent to the turret first, then to the core, and
    // following that it wins.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege engineFirst =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "bog", "sköld", "motor", "aktertorn-babord", "kärna"),
            List.of(-100.0, 0.0, 0.0, 180.0, 120.0, 180.0));
    match.fly(engineFirst, 300, () -> match.mission().over());
    double engine = destroyedAt(match, "motor");
    double turret = destroyedAt(match, "aktertorn-babord");
    double core = destroyedAt(match, "kärna");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s; the engine went at "
            + engine
            + " s, the turret at "
            + turret
            + " s and the core at "
            + core
            + " s; told "
            + match.told(SimEvent.MissionText.class).stream()
                .map(SimEvent.MissionText::id)
                .toList();
    assertTrue(engine < turret, "the engine went first: " + told);
    String afterEngine = saidAt(match, engine);
    assertTrue(afterEngine.contains("aktertornet"), "sent to the turret: " + afterEngine);
    assertFalse(afterEngine.contains("skjut den därifrån"), "not to the core: " + afterEngine);
    String afterTurret = saidAt(match, turret);
    assertTrue(
        afterTurret.contains("Kärnan") && afterTurret.contains("bakifrån"),
        "then to the core, from astern: " + afterTurret);
    assertFalse(afterTurret.contains("Motorn sitter"), "not to the engine: " + afterTurret);
    assertTrue(match.mission().won(), told);
  }

  @Test
  @Krav("FX_R09.16")
  void aGeneratorLeftForLastIsNamedBeforeThePlayerIsSentToTheCore() {
    // The W8 gate's report, missions: the counter behind the texts counted the turret and the
    // engine, not the shield generator, so a player who took those two first was told the core
    // lay open while the generator still stood and the core took no damage. A pilot that takes
    // the turret and the engine first, and the generator last, is sent to the generator, then to
    // the core, and following that it wins.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege generatorLast =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "aktertorn-babord", "motor", "bog", "sköld", "kärna"),
            List.of(-100.0, 120.0, 180.0, 0.0, 0.0, 0.0));
    match.fly(generatorLast, 300, () -> match.mission().over());
    double turret = destroyedAt(match, "aktertorn-babord");
    double engine = destroyedAt(match, "motor");
    double generator = destroyedAt(match, "sköld");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s; the turret went at "
            + turret
            + " s, the engine at "
            + engine
            + " s and the generator at "
            + generator
            + " s; told "
            + match.told(SimEvent.MissionText.class).stream()
                .map(SimEvent.MissionText::id)
                .toList();
    assertTrue(turret < engine && engine < generator, "the generator went last: " + told);
    assertEquals(List.of("torn"), toldAt(match, turret), "to the engine: " + told);
    String afterEngine = saidAt(match, engine);
    assertTrue(afterEngine.contains("Sköldgeneratorn"), "sent to the generator: " + afterEngine);
    assertFalse(afterEngine.contains("skjut den därifrån"), "not to the core: " + afterEngine);
    String afterGenerator = saidAt(match, generator);
    // The pilot is ahead of the mother ship then, where the bow and the generator were: the core is
    // sent for from there, through the armour, not round the starboard turret astern, which shot
    // the pilot down three times on the way when the text sent it astern.
    assertTrue(
        afterGenerator.contains("Kärnan") && afterGenerator.contains("framifrån"),
        "then to the core, from ahead: " + afterGenerator);
    assertTrue(match.mission().won(), told);
  }

  @Test
  @Krav("FX_R01.08")
  void theLevelCallsItsGravityAShelterOnlyIfABodyStandsWithinTheTurretsReachOfTheirTrack() {
    // The review's D4: the level's role was a shelter, its description and the briefing said that
    // no turret fires through the planet Skyddet; but the planet lay 988 e from the turrets' track,
    // and they reach 450 e, so no ship within their reach ever had it between itself and them.
    // Worked out from the files: each turret's track along the mother ship's path, and how near
    // each body's surface comes to it.
    LevelDef level = MissionRun.level(FILE);
    MotherShipDef mother = level.motherShips().get(0);
    String path = "data/ships/" + mother.ship() + ".json";
    ShipDef carrier =
        Formats.readShip(new java.io.ByteArrayInputStream(MissionRun.bytes(path)), path);
    PathDef way =
        level.paths().stream().filter(p -> p.id().equals(mother.path())).findFirst().orElseThrow();
    double nearest = Double.MAX_VALUE;
    double reach = 0;
    for (PartDef part : carrier.mother().parts()) {
      if (!part.kind().equals(PartDef.TURRET)) {
        continue;
      }
      WeaponDef gun = MissionRun.weapon(part.weapon());
      reach = Math.max(reach, gun.muzzleSpeed() * gun.life());
      for (int k = 0; k + 1 < way.points().size(); k++) {
        Point a = way.points().get(k);
        Point b = way.points().get(k + 1);
        double heading = Math.atan2(b.y() - a.y(), b.x() - a.x());
        // The turret's place beside the path, the mother ship heading along it.
        double ox = part.x() * Math.cos(heading) - part.y() * Math.sin(heading);
        double oy = part.x() * Math.sin(heading) + part.y() * Math.cos(heading);
        for (BodyDef body : level.bodies()) {
          double surface =
              toSegment(body.x(), body.y(), a.x() + ox, a.y() + oy, b.x() + ox, b.y() + oy)
                  - body.radius();
          nearest = Math.min(nearest, surface);
        }
      }
    }
    boolean shelters = nearest < reach;
    String told = "the nearest body's surface is " + nearest + " e from a turret's track";
    assertEquals(shelters, level.gravityRole().equals("shelter"), told);
    assertEquals(shelters, MissionRun.mission(FILE).briefing().contains("ett skydd"), told);
    assertEquals(shelters, level.description().contains("ett skydd"), told);
  }

  /** What a pilot that held a spot as Härskaren went by met there. */
  private record Held(double seconds, double exposed, double hurt, double x, double y) {
    String told() {
      return String.format(
          java.util.Locale.ROOT,
          "held from %.1f s at %.0f, %.0f; a standing turret within reach for %.1f s (summed over"
              + " the turrets); its fire took %.0f there",
          seconds,
          x,
          y,
          exposed,
          hurt);
    }
  }

  /**
   * A pilot that takes out the hangar first, so that no fighter hunts it, and then holds a spot
   * while Härskaren goes by: landed on the moon Klippan's side away from the path, or hovering at a
   * given place. Counts the time a standing turret is within its reach while it is there, and what
   * the turrets' fire takes from it there.
   */
  private static Held hold(
      net.force2dev.fysix2.clientcore.internal.GameData data, boolean land, double x, double y) {
    return hold(data, land, 0, x, y);
  }

  /**
   * As {@link #hold(net.force2dev.fysix2.clientcore.internal.GameData, boolean, double, double)},
   * landed that many radians toward the east of the moon's side away from the path.
   */
  private static Held hold(
      net.force2dev.fysix2.clientcore.internal.GameData data,
      boolean land,
      double east,
      double x,
      double y) {
    MissionRun.Match match = new MissionRun.Match(data, FILE);
    LevelDef level = MissionRun.level(FILE);
    WeaponDef spreader = MissionRun.weapon("spreader");
    double reach = spreader.muzzleSpeed() * spreader.life();
    Siege hangar = new Siege(MissionRun.weapon("cannon"), List.of("hangar"), List.of(-100.0));
    BodyDef moon = level.bodies().get(0);
    // The side of the moon away from the path.
    double away = moon.y() < level.paths().get(0).points().get(0).y() ? -Math.PI / 2 : Math.PI / 2;
    double[] held = {Double.NaN, 0, 0, 0, 0};
    boolean[] there = {false};
    int[] seen = {0};
    match.fly(
        flight -> {
          for (int k = seen[0]; k < match.events.size(); k++) {
            // The turrets' shots are no ship's: their damage is booked on no one.
            if (there[0]
                && match.events.get(k) instanceof SimEvent.Damaged hit
                && hit.slot() == 0
                && hit.by() < 0
                && hit.cause() == SimEvent.DamageCause.SHOT) {
              held[2] += hit.shieldLoss() + hit.hullLoss();
            }
          }
          seen[0] = match.events.size();
          MotherShipState mother = flight.view().motherShips().get(0);
          if (Siege.standing(mother, "hangar")) {
            hangar.fly(flight);
            return;
          }
          if (!flight.flying()) {
            there[0] = false;
            return;
          }
          if (land) {
            there[0] = flight.land(moon.id(), away + east);
          } else {
            flight.flyTo(x, y, 250, 0);
            there[0] = Math.hypot(flight.ship().x() - x, flight.ship().y() - y) < 20;
          }
          if (!there[0]) {
            return;
          }
          if (Double.isNaN(held[0])) {
            held[0] = flight.view().mission().seconds();
            held[3] = flight.ship().x();
            held[4] = flight.ship().y();
          }
          for (MotherShipState.Part part : mother.parts()) {
            if (part.kind().equals(PartDef.TURRET)
                && !part.destroyed()
                && Math.hypot(part.x() - flight.ship().x(), part.y() - flight.ship().y()) < reach) {
              held[1] += 1.0 / 60;
            }
          }
        },
        200,
        () -> match.mission().over());
    return new Held(held[0], held[1], held[2], held[3], held[4]);
  }

  @Test
  @Krav("FX_R01.08")
  void aShipLandedInTheLeeOfTheMoonIsWithinTheTurretsReachAndNotFiredAtWhereInTheOpenItIs() {
    // The customer's answer of 2026-12-11 (docs/adr/0091, addendum 2026-12-11): Belägringen gets a
    // body whose role is real. Härskaren goes close by the moon Klippan; a ship landed on its far
    // side from the path stays within the turrets' reach as Härskaren goes by, and is not fired
    // at, since a turret fires through no body. Held at the very same place on the level without
    // the moon, the same pilot is fired at.
    assertEquals(1, MissionRun.level(FILE).bodies().size(), "the level has a body, the moon");
    Held landed = hold(MissionRun.shipped(), true, 0, 0);
    assertFalse(Double.isNaN(landed.seconds()), "it landed: " + landed.told());
    assertTrue(landed.exposed() > 20, "within the turrets' reach: " + landed.told());
    assertEquals(0, landed.hurt(), "in the lee: " + landed.told());
    // The W9 gate's levels review, round 2, N4 (docs/adr/0091, addendum 2026-12-11, later): the
    // texts said "its south side", but landed 30 degrees west of south the turrets took 43, and
    // 60 degrees west 278. They now say due south or south-east of it, as far as the lee goes, and
    // landed south-east it is a lee too.
    LevelDef level = MissionRun.level(FILE);
    assertTrue(
        level.bodies().get(0).y() < level.paths().get(0).points().get(0).y(),
        "the moon lies south of Härskaren's path");
    Held southEast = hold(MissionRun.shipped(), true, Math.PI / 4, 0, 0);
    assertFalse(Double.isNaN(southEast.seconds()), "it landed: " + southEast.told());
    assertTrue(southEast.exposed() > 20, "within the turrets' reach: " + southEast.told());
    assertEquals(0, southEast.hurt(), "in the lee, south-east: " + southEast.told());
    for (String said : List.of(MissionRun.mission(FILE).briefing(), level.description())) {
      assertTrue(said.contains("rakt söder eller sydost om"), said);
      assertFalse(said.contains("södra sida"), said);
    }
    String path = MissionRun.mission(FILE).level();
    String text = new String(MissionRun.bytes(path), java.nio.charset.StandardCharsets.UTF_8);
    String bare = text.replaceFirst("(?s)\"bodies\" : \\[ \\{.*?\\} \\],", "\"bodies\" : [ ],");
    java.util.Map<String, byte[]> replaced =
        new java.util.LinkedHashMap<>(GameSessionTest.shipped());
    replaced.put(path, bare.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    Held open = hold(GameSessionTest.data(replaced), false, landed.x(), landed.y());
    assertTrue(open.exposed() > 5, "the open place is within the turrets' reach: " + open.told());
    assertTrue(open.hurt() > 100, "and fired at: " + open.told());
  }

  /** How far a point lies from a segment. */
  private static double toSegment(double x, double y, double x0, double y0, double x1, double y1) {
    double dx = x1 - x0;
    double dy = y1 - y0;
    double t = Math.max(0, Math.min(1, ((x - x0) * dx + (y - y0) * dy) / (dx * dx + dy * dy)));
    return Math.hypot(x - x0 - t * dx, y - y0 - t * dy);
  }
}
