package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Duels between bots flying every pair of ship classes, each with all its class carries and the
 * first piece of equipment it offers (docs/adr/0080): on every shipped duel level, under both rule
 * sets, from both start places, with two seeds each, one at the medium level and one at the hard:
 * 40 matches a pair. The plan's proof for W8 is that each pair's share lies within 35–65 % (a draw
 * counts half). Too long for every commit: it runs in {@code check}. The numbers go to
 * build/bots/klasser.md in this module.
 */
@Tag("slow")
class ClassBalanceTest {

  /** A match ends here at the latest; one that does is a draw. */
  private static final double TIME_LIMIT = 180;

  /** The seeds of each pairing on each level, rule set and start place. */
  private static final int SEEDS = 2;

  /** The bots' levels the seeds fly at, in turn. */
  private static final List<String> BOT_LEVELS = List.of("medium", "hard");

  /** The least and the most share of a pairing's matches either class may take (W8's plan). */
  private static final double LEAST = 0.35;

  private static final double MOST = 0.65;

  /** The playable classes, as they ship. */
  static final List<String> CLASSES = List.of("scout", "fighter", "bomber", "defender");

  /** The weapons the classes carry, and shrapnel. */
  private static final List<String> WEAPONS =
      List.of("cannon", "bomb", "mine", "shrapnel", "spreader", "rocket", "missile", "laser");

  /** What a pairing came to; A is the first class named. */
  record Pairing(String a, String b, int matches, int winsA, int winsB, int draws, int timeUps) {

    double shareA() {
      return (winsA + draws / 2.0) / matches;
    }
  }

  private static <T> T read(String path, java.util.function.BiFunction<InputStream, String, T> r) {
    try (InputStream in = Files.newInputStream(Path.of("..", "assets").resolve(path))) {
      return r.apply(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static ShipDef ship(String id) {
    return read("data/ships/" + id + ".json", Formats::readShip);
  }

  static List<WeaponDef> weapons() {
    List<WeaponDef> all = new ArrayList<>();
    for (String id : WEAPONS) {
      all.add(read("data/weapons/" + id + ".json", Formats::readWeapon));
    }
    return all;
  }

  /** The first piece of equipment a class offers, as the setup gives it. */
  static Ability firstEquipment(ShipDef ship) {
    for (Ability ability : Ability.values()) {
      if (ability != Ability.NONE && ship.equipment().containsKey(ability.item())) {
        return ability;
      }
    }
    return Ability.NONE;
  }

  /** Plays one duel of two classes; tells who won: 0, 1, or -1 for a draw, and whether in time. */
  static int[] duel(
      LevelDef level, RuleSet rules, ShipDef first, ShipDef second, String bots, long seed) {
    List<WeaponDef> weapons = weapons();
    List<Pilot> pilots =
        List.of(
            new Pilot(first, 0, rules.lives(), firstEquipment(first)),
            new Pilot(second, 1, rules.lives(), firstEquipment(second)));
    Simulation sim =
        Simulations.create(new MatchSetup(level, BotWorlds.tuning(), rules, weapons, pilots, 0L));
    Bot[] pilotsBots = {
      Bots.duel(BotWorlds.bots(), bots, first, weapons, seed * 2),
      Bots.duel(BotWorlds.bots(), bots, second, weapons, seed * 2 + 1)
    };
    SplittableRandom random = new SplittableRandom(seed);
    while (!sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int k = 0; k < 2; k++) {
        // A second of controls drawn from the match's own seed, as in the soak, so that no two
        // matches play alike.
        inputs.add(
            sim.tick() < 120
                ? new PlayerInput(
                    (float) random.nextDouble(-1, 1),
                    (float) random.nextDouble(),
                    random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                    Float.NaN)
                : pilotsBots[k].decide(sim.view(), k));
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
    }
    return new int[] {sim.view().match().winner(), sim.tick() >= TIME_LIMIT * 120 ? 1 : 0};
  }

  /** Every pairing of two classes, played; the pairs are played side by side. */
  static List<Pairing> play() throws IOException {
    List<LevelDef> levels = new ArrayList<>();
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      levels.add(DuelLevelsTest.level(path));
    }
    List<RuleSet> rules =
        List.of(
            SoakTest.limited(BotWorlds.modern(), TIME_LIMIT),
            SoakTest.limited(DuelLevelsTest.classic(), TIME_LIMIT));
    List<int[]> pairs = new ArrayList<>();
    for (int i = 0; i < CLASSES.size(); i++) {
      for (int j = i + 1; j < CLASSES.size(); j++) {
        pairs.add(new int[] {i, j});
      }
    }
    return IntStream.range(0, pairs.size())
        .parallel()
        .mapToObj(
            p -> {
              String a = CLASSES.get(pairs.get(p)[0]);
              String b = CLASSES.get(pairs.get(p)[1]);
              ShipDef shipA = ship(a);
              ShipDef shipB = ship(b);
              int winsA = 0;
              int winsB = 0;
              int draws = 0;
              int timeUps = 0;
              int matches = 0;
              long seed = 1000L * p;
              for (LevelDef level : levels) {
                for (RuleSet rule : rules) {
                  for (int slotA = 0; slotA < 2; slotA++) {
                    for (int s = 0; s < SEEDS; s++) {
                      seed++;
                      String bots = BOT_LEVELS.get(s % BOT_LEVELS.size());
                      int[] result =
                          slotA == 0
                              ? duel(level, rule, shipA, shipB, bots, seed)
                              : duel(level, rule, shipB, shipA, bots, seed);
                      matches++;
                      timeUps += result[1];
                      if (result[0] < 0) {
                        draws++;
                      } else if (result[0] == slotA) {
                        winsA++;
                      } else {
                        winsB++;
                      }
                    }
                  }
                }
              }
              return new Pairing(a, b, matches, winsA, winsB, draws, timeUps);
            })
        .toList();
  }

  private static void write(List<Pairing> pairings, double seconds) throws IOException {
    StringBuilder report = new StringBuilder("# Skeppsklasserna mot varandra\n\n");
    report.append(
        "Varje par: fem duellbanor, två regeluppsättningar, båda startplatserna, två frön (botar "
            + "på medel och på svår); varje klass med allt den bär och sin första utrustning; "
            + "matchen slutar senast efter "
            + (int) TIME_LIMIT
            + " s, och då oavgjort, som räknas till hälften.\n\n");
    report.append("| A | B | Matcher | A vann | B vann | Oavgjort | Slut på tid | A:s andel |\n");
    report.append("|---|---|---|---|---|---|---|---|\n");
    for (Pairing p : pairings) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %d | %d | %.1f %% |%n",
              p.a(),
              p.b(),
              p.matches(),
              p.winsA(),
              p.winsB(),
              p.draws(),
              p.timeUps(),
              100 * p.shareA()));
    }
    report.append(String.format(Locale.ROOT, "%nKörtid: %.0f s.%n", seconds));
    Path out = Path.of("build", "bots", "klasser.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R03.04")
  void eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuels() throws IOException {
    long start = System.nanoTime();
    List<Pairing> pairings = play();
    write(pairings, (System.nanoTime() - start) / 1e9);
    StringBuilder outside = new StringBuilder();
    for (Pairing p : pairings) {
      assertTrue(p.matches() == 40, p.toString());
      if (p.shareA() < LEAST || p.shareA() > MOST) {
        outside.append(p).append(String.format(Locale.ROOT, " %.3f%n", p.shareA()));
      }
    }
    assertTrue(outside.isEmpty(), "outside 35–65 %:\n" + outside);
  }
}
