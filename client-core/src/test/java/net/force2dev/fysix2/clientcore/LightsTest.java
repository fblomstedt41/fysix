package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Glow;
import net.force2dev.fysix2.clientcore.api.Light;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Lights;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Which sources light up the world and how much (FX_R14.12, docs/adr/0100): engines under thrust,
 * explosions and suns, each with a light that falls off smoothly to nothing at its reach. The light
 * stage draws what this decides; the render test shows that it does.
 */
class LightsTest {

  private static final int W = 1280;
  private static final int H = 720;
  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  @Test
  @Krav("FX_R14.12")
  void lightFallsOffSmoothlyFromItsCentreToNothingAtItsReach() {
    assertEquals(1.0, Light.falloff(0), 0);
    assertEquals(0.5625, Light.falloff(0.5), 1e-12, "(1 - 0.25)^2");
    assertEquals(0.0, Light.falloff(1), 0);
    assertEquals(0.0, Light.falloff(3), 0, "nothing beyond the reach");
    double previous = 1;
    for (int i = 1; i <= 100; i++) {
      double now = Light.falloff(i / 100.0);
      assertTrue(now < previous, "falls all the way: " + i);
      previous = now;
    }
    Light light = new Light(100, 100, 50, Palette.YELLOW, 0.8f);
    assertEquals(0.8, light.at(100, 100), 1e-6);
    assertEquals(0.8 * 0.5625, light.at(125, 100), 1e-6);
    assertEquals(0.0, light.at(100, 151), 0);
    assertThrows(IllegalArgumentException.class, () -> new Light(0, 0, 0, Palette.YELLOW, 1));
  }

  @Test
  @Krav("FX_R14.12")
  void aLightBrightensAFaintLineButNeverWashesAColourToWhite() {
    float[] white = {1f, 1f, 1f};
    // A faint grey line under a white light of strength 1 is twice as bright.
    float[] faint = Light.brighten(new float[] {0.2f, 0.2f, 0.2f}, white, new float[3]);
    assertEquals(0.4f, faint[0], 1e-6f);
    // Player 1's mint at full strength by its own engine's yellow light at full: still mint,
    // its brightest channel full and the others below it, not white.
    float[] yellow = {Palette.YELLOW.red(), Palette.YELLOW.green(), Palette.YELLOW.blue()};
    float[] mint = {Palette.MINT.red(), Palette.MINT.green(), Palette.MINT.blue()};
    float[] lit = Light.brighten(mint, new float[] {yellow[0], yellow[1], yellow[2]}, new float[3]);
    assertEquals(1f, lit[1], 1e-6f, "green is full");
    assertTrue(
        lit[0] < 0.5f && lit[2] < 0.6f, "red and blue stay well below: " + lit[0] + " " + lit[2]);
    // The haze adds a little of the light, on the empty ground too.
    float[] ground =
        Light.brighten(
            new float[] {0f, 0f, 0f},
            yellow,
            new float[] {0.1f * yellow[0], 0.1f * yellow[1], 0.1f * yellow[2]});
    assertEquals(0.1f * yellow[0], ground[0], 1e-6f);
  }

  private static float[] rgb(Palette colour) {
    return new float[] {colour.red(), colour.green(), colour.blue()};
  }

  private static float[] times(float[] colour, double share) {
    return new float[] {
      (float) (colour[0] * share), (float) (colour[1] * share), (float) (colour[2] * share)
    };
  }

  @Test
  @Krav({"FX_R14.12", "FX_R14.17", "FX_R14.19"})
  void theGlowAddsAHaloOnTheGroundButNeverWashesAColourPastItsOwnFullStrength() {
    Glow glow = Lights.glow(TUNING);
    double steps = glow.tight() + glow.wide();
    // The halo inside a large shape is the shape's bright part, less the threshold, from each step.
    float[] white = rgb(Palette.WHITE);
    float[] flash = times(new float[] {1, 1, 1}, (1 - glow.threshold()) * steps);
    // Player 2's yellow on a flash at its brightest stays player 2's yellow (bildgranskare W9 A,
    // O1): the glow adds nothing to a colour at its full strength.
    float[] yellow = rgb(Palette.YELLOW);
    float[] onFlash = Glow.add(yellow, flash);
    for (int c = 0; c < 3; c++) {
      assertEquals(yellow[c], onFlash[c], 1e-6f, "player 2's yellow on a flash, channel " + c);
    }
    // A filled body in the solid blue keeps its colour: no cyan (bildgranskare W9 A, D1).
    float[] solid = rgb(Palette.SOLID);
    float[] halo = new float[3];
    for (int c = 0; c < 3; c++) {
      halo[c] = (float) (Math.max(0, solid[c] - glow.threshold()) * steps);
    }
    float[] body = Glow.add(solid, halo);
    for (int c = 0; c < 3; c++) {
      assertEquals(solid[c], body[c], 6 / 255f, "the solid blue, channel " + c);
    }
    // On the empty ground the halo shows nearly whole: that is the glow.
    float[] ground = rgb(Palette.BACKGROUND);
    float[] near = times(white, 0.3);
    float[] glowing = Glow.add(ground, near);
    for (int c = 0; c < 3; c++) {
      assertTrue(glowing[c] > ground[c] + 0.8f * near[c], "the halo on the ground, channel " + c);
    }
    // A halo stronger than full is scaled back as a whole, keeping its hue.
    float[] strong = Glow.add(new float[3], new float[] {2f, 1f, 0f});
    assertEquals(1f, strong[0], 1e-6f);
    assertEquals(0.5f, strong[1], 1e-6f);
  }

  @Test
  @Krav({"FX_R14.12", "FX_R14.17"})
  void theHazeOfALightDoesNotWashAColourAtItsFullStrength() {
    float[] yellow = rgb(Palette.YELLOW);
    float[] light = times(yellow, 2);
    float[] lit = Light.brighten(yellow, light, times(light, 0.5));
    float[] alone = Light.brighten(yellow, light, new float[3]);
    for (int c = 0; c < 3; c++) {
      assertEquals(alone[c], lit[c], 1e-6f, "no haze on a colour at full strength, channel " + c);
    }
  }

  /** The fixtures' ship above its planet, seen from right above it. */
  private static List<Light> lights(Simulation sim, double zoom) {
    var ship = sim.view().ship(0);
    return Lights.of(sim.view(), 0, new CameraState(ship.x(), ship.y(), zoom), W, H, TUNING, 2.0);
  }

  @Test
  @Krav("FX_R14.12")
  void anEngineLightsAtItsNozzleOnlyWhileItThrustsAndAsMuchAsItThrusts() {
    Simulation idle = ClientFixtures.simulation();
    ClientFixtures.step(idle, 10, PlayerInput.NONE);
    assertEquals(List.of(), lights(idle, 2), "a planet gives no light, nor an idle engine");
    for (float thrust : new float[] {0.5f, 1f}) {
      Simulation sim = ClientFixtures.simulation();
      ClientFixtures.step(sim, 10, new PlayerInput(0f, thrust, 0, Float.NaN));
      List<Light> lights = lights(sim, 2);
      assertEquals(1, lights.size(), "one engine");
      Light engine = lights.get(0);
      assertEquals(Palette.YELLOW, engine.colour());
      assertEquals(TUNING.lightEngine() * thrust, engine.strength(), 1e-6);
      assertEquals(TUNING.lightEngineReach() * 2, engine.reach(), 1e-3, "70 e at 2 px a unit");
      assertEquals(TUNING.lightHaze(), engine.haze(), 1e-6, "its haze is the tuning value's");
      // The ship points right: its nozzle is behind it, as many radii as the tuning value says.
      var ship = sim.view().ship(0);
      double back = ship.radius() * TUNING.lightNozzle() * 2;
      assertEquals(W / 2.0 - back * Math.cos(ship.heading()), engine.x(), 0.5);
      assertEquals(H / 2.0 - back * Math.sin(ship.heading()), engine.y(), 0.5);
    }
  }

  /** A sun and a planet, and a ship between them. */
  private static Simulation sunAndPlanet() {
    LevelDef level =
        new LevelDef(
            1,
            "sun",
            20_000,
            20_000,
            List.of(),
            List.of(
                new BodyDef("sol", 9000, 10_000, 100, 10, 2, 600, null, 0, new StarDef(5, 200)),
                new BodyDef("planet", 11_000, 10_000, 100, 10, 2, 600, null, 0)),
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 0)),
            new Point(0, 0),
            false);
    return Simulations.create(level, ClientFixtures.tuning(), 1);
  }

  @Test
  @Krav("FX_R14.12")
  void aSunShinesSteadilyAsFarAsItsRadiiSayAndAPlanetGivesNoLight() {
    Simulation sim = sunAndPlanet();
    List<Light> lights =
        Lights.of(sim.view(), 0, new CameraState(10_000, 10_000, 0.25), W, H, TUNING, 2.0);
    assertEquals(1, lights.size(), "the sun alone: " + lights);
    Light sun = lights.get(0);
    assertEquals(Palette.YELLOW, sun.colour());
    assertEquals(W / 2.0 - 1000 * 0.25, sun.x(), 1e-3);
    assertEquals(100 * TUNING.lightStarReach() * 0.25, sun.reach(), 1e-3);
    assertEquals(TUNING.lightStar(), sun.strength(), 1e-6);
    // Panned away until its light no longer reaches the pane, the sun lights nothing in it.
    double far = 1000 + (W / 2.0 + 100 * TUNING.lightStarReach() * 0.25) / 0.25 + 10;
    assertEquals(
        List.of(),
        Lights.of(sim.view(), 0, new CameraState(9000 + far, 10_000, 0.25), W, H, TUNING, 2.0));
  }

  @Test
  @Krav({"FX_R14.12", "FX_R14.13"})
  void anExplosionLightsAsBrightAsItsFlashYellowAndThenRedAndGoesOutWithIt() {
    GameViewTest.Duel duel = GameViewTest.duelInStillSpace();
    duel.frames(2);
    assertEquals(List.of(), duel.panes().get(0).lights(), "no light before");
    GameViewTest.explodeAt(duel, 5000, 10_150, 2400);
    Light first = explosion(duel.panes().get(0));
    assertEquals(Palette.YELLOW, first.colour(), "at first yellow");
    assertTrue(first.reach() > 0);
    float strength = first.strength();
    assertTrue(
        strength > 0.9 * TUNING.lightExplosion(), "nearly as bright as it gets: " + strength);
    List<Light> seen = new ArrayList<>();
    for (int f = 0; f < 30; f++) {
      duel.frames(1);
      List<Light> now = duel.panes().get(0).lights();
      if (now.isEmpty()) {
        break;
      }
      seen.add(explosion(duel.panes().get(0)));
    }
    assertTrue(seen.size() >= 3, "it lasts a few frames: " + seen.size());
    int yellow = 1;
    for (int i = 1; i < seen.size(); i++) {
      assertTrue(seen.get(i).strength() < seen.get(i - 1).strength(), "fading");
    }
    for (Light light : seen) {
      yellow += light.colour() == Palette.YELLOW ? 1 : 0;
    }
    assertEquals(Palette.RED, seen.get(seen.size() - 1).colour(), "and red as it goes out");
    // Yellow for the share of the flash's life the tuning value says, give or take a frame.
    int frames = seen.size() + 1;
    assertEquals(
        TUNING.lightExplosionYellow(),
        yellow / (double) frames,
        1.0 / frames,
        yellow + " of " + frames + " frames yellow");
    assertEquals(List.of(), duel.panes().get(0).lights(), "out with the flash");
  }

  private static Light explosion(GamePane pane) {
    assertEquals(1, pane.lights().size(), "the explosion's light alone: " + pane.lights());
    return pane.lights().get(0);
  }

  @Test
  @Krav("FX_R14.12")
  void aPaneKeepsTheSixteenStrongestLightsAndItsFrameCarriesThemAndTheGlow() {
    // Twenty suns round a ship whose engine shines brighter than any of them.
    List<BodyDef> suns = new ArrayList<>();
    for (int i = 0; i < 20; i++) {
      double angle = 2 * Math.PI * i / 20;
      suns.add(
          new BodyDef(
              "sol" + i,
              10_000 + 300 * Math.cos(angle),
              10_000 + 300 * Math.sin(angle),
              20,
              1,
              2,
              60,
              null,
              0,
              new StarDef(1, 30)));
    }
    LevelDef level =
        new LevelDef(
            1,
            "suns",
            20_000,
            20_000,
            List.of(),
            suns,
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 0)),
            new Point(0, 0),
            false);
    Simulation sim = Simulations.create(level, ClientFixtures.tuning(), 1);
    ClientFixtures.step(sim, 2, new PlayerInput(0f, 1f, 0, Float.NaN));
    List<Light> lights =
        Lights.of(sim.view(), 0, new CameraState(10_000, 10_000, 0.5), W, H, TUNING, 2.0);
    assertEquals(FrameContext.MAX_LIGHTS, lights.size(), "the stage has room for sixteen");
    assertTrue(TUNING.lightEngine() > TUNING.lightStar());
    assertEquals(TUNING.lightEngine(), lights.get(0).strength(), 1e-6, "the engine first");
    for (int i = 1; i < lights.size(); i++) {
      assertTrue(lights.get(i - 1).strength() >= lights.get(i).strength(), "strongest first");
    }
    List<Light> many = new ArrayList<>(lights);
    many.add(lights.get(1));
    assertThrows(
        IllegalArgumentException.class,
        () -> new FrameContext(W, H, List.of(), many, Lights.glow(TUNING)));
  }

  @Test
  @Krav("FX_R14.12")
  void aPanesFrameCarriesItsLightsAndTheGlowOfTheTuningValues() {
    GameViewTest.Duel duel = GameViewTest.duelInStillSpace();
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(5);
    GamePane pane = duel.panes().get(0);
    FrameContext frame = pane.frame();
    assertEquals(1, pane.lights().size(), "player 1's engine");
    assertEquals(pane.lights(), frame.lights());
    assertEquals(List.of(pane.width(), pane.height()), List.of(frame.width(), frame.height()));
    assertEquals(
        new Glow(
            (float) TUNING.glowTight(),
            (float) TUNING.glowWide(),
            (float) TUNING.glowThreshold(),
            (float) TUNING.glowTightSpread(),
            (float) TUNING.glowWideSpread()),
        frame.glow(),
        "the glow is the tuning values'");
    assertEquals(TUNING.lightHaze(), frame.lights().get(0).haze(), 1e-6, "the haze is the light's");
    assertTrue(frame.glow().tight() > 0 && frame.glow().wide() > 0, "in two steps");
  }

  @Test
  void aShareOfTheLightsOrOfTheFlashesAboveWholeIsRefusedAndABlurMustSpread() {
    for (String name :
        List.of(
            "glow.threshold",
            "light.haze",
            "light.explosionYellow",
            "flash.calm",
            "flash.calmProtected",
            "backdrop.strength")) {
      assertEquals("", ClientTuning.problem(name, 1.0), name + " may be whole");
      assertTrue(!ClientTuning.problem(name, 1.01).isEmpty(), name + " may not be more");
    }
    for (String name : List.of("glow.tightSpread", "glow.wideSpread")) {
      assertTrue(!ClientTuning.problem(name, 0).isEmpty(), name + " must be more than nothing");
      assertEquals("", ClientTuning.problem(name, 2.5), name);
    }
  }
}
