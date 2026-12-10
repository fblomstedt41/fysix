package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.Looks;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Looks that do not affect play, unlocked by stars and aerobatics and chosen in a profile
 * (FX_R13.12, docs/adr/0106): a ship's shape, its engine's flame and its explosion, each drawn so
 * that the players stay told apart by colour and mark (FX_R14.19).
 */
class LooksTest {

  private static final int W = 1280;
  private static final int H = 720;

  private static Looks shipped() {
    return new Looks(GameViewTest.read("data/looks.json", Formats::readLooks));
  }

  @Test
  @Krav("FX_R13.12")
  void aLookOpensAtTheStarsAndPointsOfAerobaticsTheDataAsks() {
    Looks looks = shipped();
    assertEquals(List.of("standard"), looks.open(LooksDef.SHAPE, 0, 0));
    assertEquals(List.of("standard", "fins"), looks.open(LooksDef.SHAPE, 3, 0), "by stars");
    assertEquals(List.of("standard", "fins", "spine"), looks.open(LooksDef.SHAPE, 12, 0));
    assertEquals(List.of("standard", "white"), looks.open(LooksDef.FLAME, 0, 1500), "by points");
    assertEquals(List.of("standard", "ring"), looks.open(LooksDef.EXPLOSION, 6, 2999));
    assertEquals(
        List.of("standard", "ring", "embers"), looks.open(LooksDef.EXPLOSION, 6, 3000), "both");
    // What is worn: a look chosen but not open is drawn as the standard.
    assertEquals(
        new ProfilesDef.Look("fins", "standard", "standard"),
        looks.worn(new ProfilesDef.Look("fins", "player", "embers"), 3, 0));
    // The next to unlock: the fewest stars, then the fewest points.
    assertEquals("white", looks.next(0, 0).id(), "no stars asked");
    assertEquals("player", looks.next(0, 1500).id(), "no stars asked, before one that asks some");
    assertNull(looks.next(100, 100_000), "every look open");
  }

  @Test
  @Krav({"FX_R13.12", "FX_R13.09"})
  void theProfilesPageOffersTheUnlockedLooksAndTheFileKeepsTheChoice() {
    MemoryHome home = new MemoryHome();
    ProfilesDef.Profile ada =
        new ProfilesDef.Profile(
            "Ada",
            "green",
            InputMapperTest.shipped().players().get(0),
            new ProfilesDef.Stats(2, 1, 0, 0, 0, 0, 0, 30, 1600));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, List.of(ada)), out);
    home.files.put("profiler.json", out.toByteArray());
    // Three stars won in a mission.
    ByteArrayOutputStream won = new ByteArrayOutputStream();
    Formats.writeProgress(
        new net.force2dev.fysix2.format.api.ProgressDef(
            FormatVersion.PROGRESS,
            List.of(
                new net.force2dev.fysix2.format.api.ProgressDef.Entry(
                    "Ada", "missions/prov.json", 3))),
        won);
    home.files.put("framsteg.json", won.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    game.select("Profiler");
    game.press("Enter");
    game.select("Ada");
    game.press("Enter");
    assertEquals("vanlig", game.value("Skeppsform"));
    assertTrue(
        game.menu().lines().contains("Flygkonst 1600 poäng"), game.menu().lines().toString());
    assertTrue(
        game.menu()
            .lines()
            .contains("Nästa utseende: egen färg, vid 0 stjärnor och 6000 poäng i flygkonst"),
        game.menu().lines().toString());
    // The shapes open at three stars: plain and fins, round again; the spine asks twelve.
    game.select("Skeppsform");
    game.press("Right");
    assertEquals("fenor", game.value("Skeppsform"));
    game.press("Right");
    assertEquals("vanlig", game.value("Skeppsform"));
    game.press("Left");
    // The flames open at 1500 points: yellow and white-hot; the own colour asks 6000.
    game.select("Motorflamma");
    game.press("Right");
    assertEquals("vitglödande", game.value("Motorflamma"));
    game.press("Right");
    assertEquals("gul", game.value("Motorflamma"));
    game.press("Left");
    // No explosion but the standard is open yet.
    game.select("Explosion");
    game.press("Right");
    assertEquals("vanlig", game.value("Explosion"));
    ProfilesDef.Profile kept =
        Formats.readProfiles(
                new ByteArrayInputStream(home.files.get("profiler.json")), "profiler.json")
            .profiles()
            .get(0);
    assertEquals(new ProfilesDef.Look("fins", "white", "standard"), kept.look());
    assertEquals(1600, kept.stats().stuntPoints());
  }

  @Test
  @Krav("FX_R13.12")
  void theMatchsAerobaticsAreCountedForTheProfile() {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.view.update(
        duel.sim.view(),
        duel.input,
        List.of(
            new SimEvent.Aerobatics(1, 0, SimEvent.Stunt.SLING, "planet"),
            new SimEvent.Aerobatics(2, 0, SimEvent.Stunt.LAP, "planet")),
        1.0 / 60);
    // The shipped points: a sling 100, a lap 200.
    assertEquals(300, duel.view.stuntPoints(0));
  }

  /** The lines in a colour at full strength in the panes of a match. */
  private static List<float[]> lines(GameViewTest.Duel duel, Palette colour) {
    List<float[]> lines = new ArrayList<>();
    List<DrawList.Shape> shapes = new ArrayList<>();
    for (var pane : duel.view.panes(duel.sim.view(), 0, W, H)) {
      shapes.addAll(pane.scene().shapes());
    }
    for (DrawList.Shape shape : shapes) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == colour
          && line.strength() == 1f) {
        float[] xy = new float[line.size() * 2 + 1];
        xy[0] = line.closed() ? 1 : 0;
        for (int i = 0; i < line.size(); i++) {
          xy[1 + i * 2] = line.x(i);
          xy[2 + i * 2] = line.y(i);
        }
        lines.add(xy);
      }
    }
    return lines;
  }

  private static GameViewTest.Duel dressed(int players, ProfilesDef.Look look) {
    GameViewTest.Duel duel = new GameViewTest.Duel("tvillingarna", "modern", players);
    List<ProfilesDef.Look> worn = new ArrayList<>();
    for (int i = 0; i < players; i++) {
      worn.add(look);
    }
    duel.view.wear(worn);
    duel.frames(2);
    return duel;
  }

  @Test
  @Krav({"FX_R13.12", "FX_R14.19"})
  void aShapeAddsLinesToTheOutlineAndKeepsTheOutlineAndThePlayersMark() {
    for (int player = 0; player < 4; player++) {
      Palette colour =
          List.of(Palette.MINT, Palette.YELLOW, Palette.ROSE, Palette.INDIGO).get(player);
      List<float[]> plain = lines(dressed(4, ProfilesDef.Look.STANDARD), colour);
      List<float[]> fins =
          lines(dressed(4, new ProfilesDef.Look("fins", "standard", "standard")), colour);
      List<float[]> spine =
          lines(dressed(4, new ProfilesDef.Look("spine", "standard", "standard")), colour);
      // Everything the standard draws, the outline and the player's mark, is drawn the same.
      for (float[] line : plain) {
        assertTrue(
            fins.stream().anyMatch(f -> java.util.Arrays.equals(f, line)), "player " + player);
        assertTrue(
            spine.stream().anyMatch(f -> java.util.Arrays.equals(f, line)), "player " + player);
      }
      // And the look's lines besides: two open fins, or one open spine, for each outline drawn.
      long outlines = plain.stream().filter(f -> f[0] == 1).count();
      assertTrue(outlines > 0);
      assertEquals(plain.size() + 2 * outlines, fins.size(), "player " + player);
      assertEquals(plain.size() + outlines, spine.size(), "player " + player);
    }
  }

  @Test
  @Krav("FX_R13.12")
  void theFlameBurnsInTheChosenColourBetweenTheWhiteNozzleAndTheRed() {
    for (String flame : List.of("standard", "white", "player")) {
      GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
      duel.view.wear(List.of(new ProfilesDef.Look("standard", flame, "standard")));
      duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
      duel.frames(20);
      Particles particles = duel.view.particles();
      Palette wanted =
          switch (flame) {
            case "white" -> Palette.WHITE;
            case "player" -> Palette.MINT;
            default -> Palette.YELLOW;
          };
      int hot = 0;
      for (int i = 0; i < particles.count(); i++) {
        double age = particles.ageFraction(i);
        if (age >= 0.08 && age < 0.25) {
          assertEquals(wanted, particles.colour(i), flame);
          hot++;
        } else if (age >= 0.25 && age < 0.6) {
          assertEquals(Palette.RED, particles.colour(i), flame + ": red after, as FX_R14.07 asks");
        }
      }
      assertTrue(hot > 0, flame);
    }
  }

  @Test
  @Krav("FX_R13.12")
  void aPlayersShipExplodesInItsStyleAndOtherExplosionsAsAlways() {
    for (String style : List.of("standard", "ring", "embers")) {
      GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
      duel.view.wear(List.of(new ProfilesDef.Look("standard", "standard", style)));
      var ship = duel.sim.view().ship(0);
      duel.view.update(
          duel.sim.view(),
          duel.input,
          List.of(
              new SimEvent.Destroyed(5, 0, -1, SimEvent.DamageCause.WALL, ship.x(), ship.y()),
              new SimEvent.Exploded(5, ship.x(), ship.y(), 4000, 300, 40, 300)),
          0);
      Particles particles = duel.view.particles();
      List<Double> speeds = new ArrayList<>();
      for (int i = 0; i < particles.count(); i++) {
        if (!particles.smoke(i)) {
          speeds.add(Math.hypot(particles.velocityX(i), particles.velocityY(i)));
        }
      }
      assertFalse(speeds.isEmpty(), style);
      double least = speeds.stream().mapToDouble(d -> d).min().orElseThrow();
      double most = speeds.stream().mapToDouble(d -> d).max().orElseThrow();
      // A ring: every spark as fast, so that they spread as one growing ring.
      assertEquals(style.equals("ring"), most - least < 1e-9, style + ": " + least + " to " + most);
    }
    // Embers: the sparks hot in the player's colour.
    GameViewTest.Duel embers = new GameViewTest.Duel("grottan", "modern", 1);
    embers.view.wear(List.of(new ProfilesDef.Look("standard", "standard", "embers")));
    var ship = embers.sim.view().ship(0);
    embers.view.update(
        embers.sim.view(),
        embers.input,
        List.of(
            new SimEvent.Destroyed(5, 0, -1, SimEvent.DamageCause.WALL, ship.x(), ship.y()),
            new SimEvent.Exploded(5, ship.x(), ship.y(), 4000, 300, 40, 300)),
        0.02);
    // Past the white-hot start.
    embers.view.update(embers.sim.view(), embers.input, List.of(), 0.1);
    boolean mint = false;
    for (int i = 0; i < embers.view.particles().count(); i++) {
      mint |= embers.view.particles().colour(i) == Palette.MINT;
    }
    assertTrue(mint, "embers in the player's colour");
    // An explosion that is no player's ship's, such as a container's, is as always.
    GameViewTest.Duel other = new GameViewTest.Duel("grottan", "modern", 1);
    other.view.wear(List.of(new ProfilesDef.Look("standard", "standard", "ring")));
    other.view.update(
        other.sim.view(),
        other.input,
        List.of(new SimEvent.Exploded(5, 100, 100, 4000, 300, 40, 300)),
        0);
    List<Double> speeds = new ArrayList<>();
    for (int i = 0; i < other.view.particles().count(); i++) {
      if (!other.view.particles().smoke(i)) {
        speeds.add(
            Math.hypot(other.view.particles().velocityX(i), other.view.particles().velocityY(i)));
      }
    }
    assertTrue(
        speeds.stream().mapToDouble(d -> d).max().orElseThrow()
                - speeds.stream().mapToDouble(d -> d).min().orElseThrow()
            > 1,
        "not a ring");
  }

  /**
   * What a ship of a look leaves in the particles when it explodes: each spark's speed and colour.
   */
  private static List<String> explosion(String style) {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.view.wear(
        List.of(new ProfilesDef.Look(ProfilesDef.STANDARD, ProfilesDef.STANDARD, style)));
    var ship = duel.sim.view().ship(0);
    duel.view.update(
        duel.sim.view(),
        duel.input,
        List.of(
            new SimEvent.Destroyed(5, 0, -1, SimEvent.DamageCause.WALL, ship.x(), ship.y()),
            new SimEvent.Exploded(5, ship.x(), ship.y(), 4000, 300, 40, 300)),
        0);
    duel.view.update(duel.sim.view(), duel.input, List.of(), 0.1);
    Particles particles = duel.view.particles();
    List<String> sparks = new ArrayList<>();
    for (int i = 0; i < particles.count(); i++) {
      if (!particles.smoke(i)) {
        sparks.add(
            Math.round(Math.hypot(particles.velocityX(i), particles.velocityY(i)))
                + " "
                + particles.colour(i));
      }
    }
    return sparks;
  }

  /** The colours of the young exhaust of a ship burning with a flame's look. */
  private static java.util.Set<Palette> flame(String look) {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.view.wear(List.of(new ProfilesDef.Look(ProfilesDef.STANDARD, look, ProfilesDef.STANDARD)));
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(20);
    java.util.Set<Palette> colours = new java.util.TreeSet<>();
    Particles particles = duel.view.particles();
    for (int i = 0; i < particles.count(); i++) {
      double age = particles.ageFraction(i);
      if (age >= 0.08 && age < 0.25) {
        colours.add(particles.colour(i));
      }
    }
    return colours;
  }

  @Test
  @Krav({"FX_R13.12", "FX_R14.19"})
  void everyLookOfEveryKindIsDrawnUnlikeTheStandard() {
    List<float[]> plain = lines(dressed(1, ProfilesDef.Look.STANDARD), Palette.MINT);
    for (String shape : ProfilesDef.SHAPES) {
      if (!shape.equals(ProfilesDef.STANDARD)) {
        List<float[]> drawn =
            lines(
                dressed(1, new ProfilesDef.Look(shape, ProfilesDef.STANDARD, ProfilesDef.STANDARD)),
                Palette.MINT);
        assertTrue(drawn.size() > plain.size(), shape);
      }
    }
    java.util.Set<Palette> yellow = flame(ProfilesDef.STANDARD);
    for (String look : ProfilesDef.FLAMES) {
      if (!look.equals(ProfilesDef.STANDARD)) {
        assertFalse(flame(look).equals(yellow), look);
      }
    }
    List<String> standard = explosion(ProfilesDef.STANDARD);
    for (String style : ProfilesDef.EXPLOSIONS) {
      if (!style.equals(ProfilesDef.STANDARD)) {
        assertFalse(explosion(style).equals(standard), style);
      }
    }
  }

  /**
   * A duel from the menu on Grottan, player 1 a person with player 1's keys, with or without the
   * profile Ada seated, who has three stars and wears the fins, the own-colour flame and the ring.
   */
  private static GameSessionTest.Game duel(boolean seated) {
    MemoryHome home = new MemoryHome();
    if (seated) {
      ProfilesDef.Profile ada =
          new ProfilesDef.Profile(
              "Ada",
              "green",
              InputMapperTest.shipped().players().get(0),
              new ProfilesDef.Stats(0, 0, 0, 0, 0, 0, 0, 0, 7000),
              new ProfilesDef.Look(ProfilesDef.FINS, ProfilesDef.OWN_FLAME, ProfilesDef.RING));
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, List.of(ada)), out);
      home.files.put("profiler.json", out.toByteArray());
      ByteArrayOutputStream won = new ByteArrayOutputStream();
      Formats.writeProgress(
          new net.force2dev.fysix2.format.api.ProgressDef(
              FormatVersion.PROGRESS,
              List.of(
                  new net.force2dev.fysix2.format.api.ProgressDef.Entry(
                      "Ada", "missions/prov.json", 3))),
          won);
      home.files.put("framsteg.json", won.toByteArray());
    }
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home);
    game.press("Enter");
    game.select("Bana");
    game.press("Right");
    if (seated) {
      game.selectNth("Spelare 1", 1);
      game.press("Right");
      assertEquals("Ada", game.value("Spelare 1"));
    }
    game.select("Starta");
    game.press("Enter");
    game.session.input().keyDown("Up");
    game.session.input().keyDown("W");
    for (int f = 0; f < 120; f++) {
      game.session.frame(1.0 / 60);
    }
    return game;
  }

  /** The open lines in a colour at full strength in a game's panes: a mark, or a look's lines. */
  private static long openLines(GameSessionTest.Game game, Palette colour) {
    long open = 0;
    for (var pane : game.session.panes(W, H)) {
      for (DrawList.Shape shape : pane.scene().shapes()) {
        if (shape instanceof DrawList.Polyline line
            && !line.closed()
            && line.colour() == colour
            && line.strength() == 1f
            && line.size() == 2) {
          open++;
        }
      }
    }
    return open;
  }

  @Test
  @Krav("FX_R13.12")
  void aSeatedProfileFliesInTheLooksItChoseAndTheMatchPlaysAsWithout() {
    GameSessionTest.Game plain = duel(false);
    GameSessionTest.Game dressed = duel(true);
    // The profile's fins: two lines more for player 1's ship than the standard look has.
    assertEquals(openLines(plain, Palette.MINT) + 2, openLines(dressed, Palette.MINT));
    // Its own-colour flame: young exhaust in mint, where the standard is yellow.
    assertEquals(0, dots(plain, Palette.MINT));
    assertTrue(dots(dressed, Palette.MINT) > 0);
    // The looks change the picture only: both matches play the same, step by step.
    var a = plain.session.view();
    var b = dressed.session.view();
    assertEquals(a.tick(), b.tick());
    for (int slot = 0; slot < a.shipCount(); slot++) {
      assertEquals(a.ship(slot).x(), b.ship(slot).x(), 0, "slot " + slot);
      assertEquals(a.ship(slot).y(), b.ship(slot).y(), 0, "slot " + slot);
      assertEquals(a.ship(slot).heading(), b.ship(slot).heading(), 0, "slot " + slot);
      assertEquals(a.status(slot), b.status(slot), "slot " + slot);
    }
  }

  private static long dots(GameSessionTest.Game game, Palette colour) {
    long dots = 0;
    for (var pane : game.session.panes(W, H)) {
      for (DrawList.Shape shape : pane.scene().shapes()) {
        dots += shape instanceof DrawList.Dot dot && dot.colour() == colour ? 1 : 0;
      }
    }
    return dots;
  }
}
