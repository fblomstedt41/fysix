package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/**
 * The team modes' objects as they are drawn (FX_R07.03.13, docs/adr/0081). A team's colour is red
 * for team 0 and blue for team 1, white for every team's. A base is a ring in its team's colour; a
 * flag is a pole with a pennant in its team's colour, at home, where it lies, or over the ship that
 * carries it; the ball a heavy white disc with a ring round it; a crystal a white diamond, and a
 * carrier's crystals small diamonds beside it; a zone to hold two white rings, filled faintly in
 * the colour of the team that holds it. In a match of two teams a mark round each ship shows its
 * team by colour and shape: a circle for red, a square for blue (FX_R14.19).
 */
final class TeamMarks {

  /** The fewest pixels an object is drawn across, at the reference height. */
  private static final double SMALLEST = 4;

  /**
   * How far, in pixels at the reference height, a team's mark stands outside the ring a small
   * ship's player gets, so that the two read as two marks.
   */
  private static final double TEAM_GAP = 4;

  private TeamMarks() {}

  /** The colour of a team: red, blue, or white for every team's and for teams beyond two. */
  static Palette colour(int team) {
    return switch (team) {
      case 0 -> Palette.RED;
      case 1 -> Palette.SOLID;
      default -> Palette.WHITE;
    };
  }

  /** A flag, the ball or a crystal in play, at its place on the screen. */
  static void addObject(
      FreeBodyState object, float x, float y, CameraState camera, double scale, DrawList out) {
    float r = (float) Math.max(SMALLEST * scale, object.radius() * camera.zoom());
    switch (object.kind()) {
      case FLAG -> flag(x, y, r, colour(object.team()), out);
      case BALL -> ball(x, y, r, out);
      default -> crystal(x, y, r, out);
    }
  }

  /** What a match of a team mode shows on the ground, under all that flies: bases and zones. */
  static void add(WorldView view, CameraState camera, int width, int height, DrawList out) {
    TeamStatus teams = view.teams();
    if (!teams.on()) {
      return;
    }
    for (BaseDef base : view.bases()) {
      base(base, camera, width, height, out);
    }
    for (ZoneStatus zone : teams.zones()) {
      zone(
          zone.x(),
          zone.y(),
          zone.inner(),
          zone.outer(),
          zone.holder(),
          camera,
          width,
          height,
          out);
    }
  }

  /**
   * What a match of a team mode shows with the ships, over the smoke and sparks (FX_R14.17): the
   * flags and crystals they carry, and the ring of each ship's team.
   */
  static void addCarried(WorldView view, CameraState camera, int width, int height, DrawList out) {
    TeamStatus teams = view.teams();
    if (!teams.on()) {
      return;
    }
    double scale = Camera.screenScale(height);
    for (FlagStatus flag : teams.flags()) {
      if (flag.carrier() >= 0) {
        ShipState ship = view.ship(flag.carrier());
        float r = (float) Math.max(SMALLEST * scale, ship.radius() * camera.zoom());
        flag(
            camera.screenX(ship.x(), width),
            camera.screenY(ship.y(), height) + 2 * r,
            r,
            colour(flag.team()),
            out);
      }
    }
    for (int slot = 0; slot < teams.crystals().size(); slot++) {
      int carried = teams.crystals().get(slot);
      ShipState ship = view.ship(slot);
      float r = (float) (SMALLEST * scale) * 0.6f;
      for (int k = 0; k < carried; k++) {
        crystal(
            camera.screenX(ship.x(), width)
                + (float) (ship.radius() * camera.zoom())
                + r * (2 * k + 2),
            camera.screenY(ship.y(), height),
            r,
            out);
      }
    }
    if (teams.byTeam()) {
      for (int slot = 0; slot < view.shipCount(); slot++) {
        if (view.status(slot).destroyed()) {
          continue;
        }
        ShipState ship = view.ship(slot);
        float r =
            (float)
                Math.max(
                    (SceneBuilder.RING_RADIUS + TEAM_GAP) * scale,
                    1.8 * ship.radius() * camera.zoom());
        teamMark(
            camera.screenX(ship.x(), width),
            camera.screenY(ship.y(), height),
            r,
            view.status(slot).team(),
            out);
      }
    }
  }

  /**
   * The mark of a ship's team, told by shape as well as colour (FX_R14.19): a circle for the red
   * team, a square for the blue, {@code r} the circle's radius and the square's half side.
   */
  private static void teamMark(float x, float y, float r, int team, DrawList out) {
    if (team == 1) {
      out.add(
          new DrawList.Polyline(
              new float[] {x - r, y - r, x + r, y - r, x + r, y + r, x - r, y + r},
              true,
              colour(team),
              0.6f));
    } else {
      out.add(new DrawList.Disc(x, y, r, false, colour(team), 0.6f));
    }
  }

  /** The team modes' objects as the level places them, in the editor. */
  static void addPlaced(LevelDef level, CameraState camera, int width, int height, DrawList out) {
    double scale = Camera.screenScale(height);
    for (BaseDef base : level.bases()) {
      base(base, camera, width, height, out);
    }
    for (HoldZoneDef zone : level.holdZones()) {
      double x = zone.x();
      double y = zone.y();
      for (var body : level.bodies()) {
        if (body.id().equals(zone.body()) && body.orbit() == null) {
          x = body.x();
          y = body.y();
        }
      }
      zone(x, y, zone.inner(), zone.outer(), -1, camera, width, height, out);
    }
    for (FlagDef flag : level.flags()) {
      flag(
          camera.screenX(flag.x(), width),
          camera.screenY(flag.y(), height),
          (float) Math.max(SMALLEST * scale, flag.radius() * camera.zoom()),
          colour(flag.team()),
          out);
    }
    for (BallDef ball : level.balls()) {
      ball(
          camera.screenX(ball.x(), width),
          camera.screenY(ball.y(), height),
          (float) Math.max(SMALLEST * scale, ball.radius() * camera.zoom()),
          out);
    }
    for (CrystalDef crystal : level.crystals()) {
      crystal(
          camera.screenX(crystal.x(), width),
          camera.screenY(crystal.y(), height),
          (float) Math.max(SMALLEST * scale, crystal.radius() * camera.zoom()),
          out);
    }
  }

  private static void base(BaseDef base, CameraState camera, int width, int height, DrawList out) {
    float x = camera.screenX(base.x(), width);
    float y = camera.screenY(base.y(), height);
    float r = (float) (base.radius() * camera.zoom());
    out.add(new DrawList.Disc(x, y, r, false, colour(base.team()), 0.8f));
    out.add(new DrawList.Disc(x, y, r, true, colour(base.team()), 0.08f));
  }

  private static void zone(
      double cx,
      double cy,
      double inner,
      double outer,
      int holder,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    float x = camera.screenX(cx, width);
    float y = camera.screenY(cy, height);
    float in = (float) (inner * camera.zoom());
    float on = (float) (outer * camera.zoom());
    if (holder >= 0) {
      out.add(new DrawList.Disc(x, y, on, true, colour(holder), 0.12f));
    }
    out.add(new DrawList.Disc(x, y, on, false, Palette.WHITE, 0.6f));
    if (in > 0) {
      out.add(new DrawList.Disc(x, y, in, false, Palette.WHITE, 0.6f));
    }
  }

  /** A pole with a pennant; screen y grows upward. */
  private static void flag(float x, float y, float r, Palette colour, DrawList out) {
    out.add(new DrawList.Polyline(new float[] {x, y - r, x, y + 2 * r}, false, Palette.WHITE, 1f));
    out.add(
        new DrawList.Polyline(
            new float[] {x, y + 2 * r, x + 1.6f * r, y + 1.4f * r, x, y + 0.8f * r},
            true,
            colour,
            1f));
  }

  private static void ball(float x, float y, float r, DrawList out) {
    out.add(new DrawList.Disc(x, y, r, true, Palette.WHITE, 0.8f));
    out.add(new DrawList.Disc(x, y, r * 1.3f, false, Palette.WHITE, 0.9f));
  }

  private static void crystal(float x, float y, float r, DrawList out) {
    out.add(
        new DrawList.Polyline(
            new float[] {x, y + r, x + 0.7f * r, y, x, y - r, x - 0.7f * r, y},
            true,
            Palette.WHITE,
            1f));
  }
}
