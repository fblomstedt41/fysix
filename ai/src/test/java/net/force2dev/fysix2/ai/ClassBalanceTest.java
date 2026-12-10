package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import java.util.stream.IntStream;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Duels between the bots the game fields ({@link GameBots}) flying every pair of ship classes, each
 * with all its class carries and the first piece of equipment it offers, the afterburner, as the
 * setup gives it (docs/adr/0080): on every shipped duel level, under both rule sets, from both
 * start places, with two seeds each, one at the medium level and one at the hard: 40 matches a
 * pair. Both sides fly one personality, so that the pairing is of classes only. The plan's proof
 * for W8 is that each pair's share lies within 35–65 % (a draw counts half), read as docs/adr/0080
 * first showed it: with the game's neutral pilot, the named bot whose traits are both neutral and
 * who so flies as the bots' data says (docs/adr/0093). Whether the band must hold for every named
 * personality is the customer's question (docs/adr/0092, D2); their numbers are reported, not
 * asserted. Too long for every commit: it runs in {@code check}. The numbers go to build/bots/ in
 * this module: klasser-neutral.md and klasser.md.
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

  /** The game's neutral pilot: the named bot whose traits are both neutral (docs/adr/0093). */
  static final String NEUTRAL = "Dag";

  /** The playable classes, as they ship. */
  static final List<String> CLASSES = List.of("scout", "fighter", "bomber", "defender");

  /** The weapons the classes carry, and shrapnel. */
  private static final List<String> WEAPONS =
      List.of("cannon", "bomb", "mine", "shrapnel", "spreader", "rocket", "missile", "laser");

  /** What a pairing came to for one personality; A is the first class named. */
  record Pairing(
      String who, String a, String b, int matches, int winsA, int winsB, int draws, int timeUps) {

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

  /**
   * Plays one duel of two classes, both flown by the game's bot of one personality; tells who won:
   * 0, 1, or -1 for a draw, and whether in time.
   */
  static int[] duel(
      LevelDef level,
      RuleSet rules,
      ShipDef first,
      ShipDef second,
      String bots,
      long seed,
      PersonalitiesDef.Personality who) {
    GameBots.Duel duel =
        GameBots.duel(
            level,
            rules,
            new ShipDef[] {first, second},
            new String[] {bots, bots},
            new PersonalitiesDef.Personality[] {who, who},
            seed);
    return new int[] {duel.winner(), duel.timeUp() ? 1 : 0};
  }

  /** Every pairing of two classes for every named personality; played side by side. */
  static List<Pairing> play() throws IOException {
    List<Pairing> all = new ArrayList<>();
    for (PersonalitiesDef.Personality who : GameBots.named()) {
      all.addAll(play(who));
    }
    return all;
  }

  /** Every pairing of two classes for one personality; the pairs are played side by side. */
  static List<Pairing> play(PersonalitiesDef.Personality who) throws IOException {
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
                              ? duel(level, rule, shipA, shipB, bots, seed, who)
                              : duel(level, rule, shipB, shipA, bots, seed, who);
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
              return new Pairing(who.name(), a, b, matches, winsA, winsB, draws, timeUps);
            })
        .toList();
  }

  private static void write(List<Pairing> pairings, double seconds, String file)
      throws IOException {
    StringBuilder report = new StringBuilder("# The ship classes against each other\n\n");
    report.append(
        "Each pair: five duel levels, two rule sets, both start places, two seeds (bots at medium "
            + "and at hard); every class with all it carries and the afterburner; both sides the "
            + "game's bot of one named personality; a duel ends after "
            + (int) TIME_LIMIT
            + " s at the latest, and is then drawn, which counts half. Outside 35–65 % in bold. "
            + "The band is asserted for the game's neutral pilot, "
            + NEUTRAL
            + ", alone (docs/adr/0093).\n\n");
    report.append("| Personality |");
    List<Pairing> first = pairings.subList(0, 6);
    for (Pairing p : first) {
      report.append(' ').append(p.a()).append(" v ").append(p.b()).append(" |");
    }
    report.append(" On the clock |\n|---|---|---|---|---|---|---|---|\n");
    for (int i = 0; i < pairings.size(); i += 6) {
      report.append("| ").append(pairings.get(i).who()).append(" |");
      int clock = 0;
      for (Pairing p : pairings.subList(i, i + 6)) {
        boolean out = p.shareA() < LEAST || p.shareA() > MOST;
        report.append(
            String.format(
                Locale.ROOT,
                " %s%d–%d–%d, %.1f %%%s |",
                out ? "**" : "",
                p.winsA(),
                p.winsB(),
                p.draws(),
                100 * p.shareA(),
                out ? "**" : ""));
        clock += p.timeUps();
      }
      report.append(' ').append(clock).append(" of 240 |\n");
    }
    report.append(String.format(Locale.ROOT, "%n%.0f s.%n", seconds));
    Path out = Path.of("build", "bots", file);
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R03.04")
  void eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuelsWithTheGamesNeutralPilot()
      throws IOException {
    PersonalitiesDef.Personality neutral = GameBots.named(NEUTRAL);
    assertEquals(0.5, neutral.aggression(), NEUTRAL + " is neutral in aggression");
    assertEquals(0.5, neutral.caution(), NEUTRAL + " is neutral in caution");
    long start = System.nanoTime();
    List<Pairing> pairings = play(neutral);
    write(pairings, (System.nanoTime() - start) / 1e9, "klasser-neutral.md");
    StringBuilder outside = new StringBuilder();
    for (Pairing p : pairings) {
      assertEquals(40, p.matches(), p.toString());
      if (p.shareA() < LEAST || p.shareA() > MOST) {
        outside.append(p).append(String.format(Locale.ROOT, " %.3f%n", p.shareA()));
      }
    }
    assertTrue(outside.isEmpty(), "outside 35–65 %:\n" + outside);
  }

  /**
   * Every named personality flies every pair, for the customer's question whether the band must
   * hold for each of them (docs/adr/0092, D2): reported in build/bots/klasser.md, not asserted.
   */
  @Test
  void theClassDuelsOfEveryNamedPersonalityAreReported() throws IOException {
    long start = System.nanoTime();
    List<Pairing> pairings = play();
    write(pairings, (System.nanoTime() - start) / 1e9, "klasser.md");
    assertEquals(6 * GameBots.named().size(), pairings.size());
    for (Pairing p : pairings) {
      assertEquals(40, p.matches(), p.toString());
    }
  }
}
