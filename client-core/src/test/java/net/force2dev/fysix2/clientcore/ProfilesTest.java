package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The players' profiles: made, named, coloured, given keys, played with and counted (W5). */
class ProfilesTest {

  private static GameSessionTest.Game game(MemoryHome home, SettingsDef settings) {
    return new GameSessionTest.Game(Map.of(), settings, System.getLogger("test"), home);
  }

  private static List<String> labels(GameSessionTest.Game game) {
    return game.menu().rows().stream().map(MenuRow::label).toList();
  }

  private static void type(GameSessionTest.Game game, String keys) {
    for (int i = 0; i < keys.length(); i++) {
      char c = keys.charAt(i);
      game.press(c == ' ' ? "Space" : String.valueOf(c));
    }
  }

  private static ProfilesDef saved(MemoryHome home) {
    return Formats.readProfiles(
        new ByteArrayInputStream(home.files.get("profiler.json")), "profiler.json");
  }

  private static void put(MemoryHome home, ProfilesDef.Profile... profiles) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, List.of(profiles)), out);
    home.files.put("profiler.json", out.toByteArray());
  }

  @Test
  @Krav({"FX_R13.09", "FX_R19.09"})
  void aProfileIsNamedColouredAndGivenKeysAndKeptForTheNextStart() {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    GameSessionTest.Game game = game(home, null);
    game.select("Profiler");
    game.press("Enter");
    assertEquals("Profiler", game.menu().title());
    assertEquals(List.of("Ny profil", "Ranglista"), labels(game));
    game.press("Enter");
    assertEquals("Namn", game.menu().title());
    type(game, "ANNA");
    game.press("Delete");
    type(game, "A B");
    assertEquals("Anna B_", game.menu().lines().get(0), "big only at the start of a word");
    game.press("Delete");
    game.press("Delete");
    game.press("Enter");
    assertEquals("Anna", game.menu().title(), "the profile's page");
    assertEquals("mint", game.value("Färg"), "the first free colour: player 1's, mint");
    assertEquals("Matcher 0   Vinster 0", game.menu().lines().get(0));
    game.select("Färg");
    game.press("Right");
    assertEquals("gul", game.value("Färg"));
    game.select("Ta tangenterna från spelare");
    game.press("Right");
    assertEquals("2", game.value("Ta tangenterna från spelare"));
    game.press("Enter");
    assertTrue(
        game.menu().lines().contains("Profilen har nu spelare 2:s tangenter."),
        game.menu().lines().toString());
    ProfilesDef.Profile ann = saved(home).profiles().get(0);
    assertEquals("Anna", ann.name());
    assertEquals("yellow", ann.colour());
    assertEquals(shipped.players().get(1), ann.controls(), "player 2's keys");
    // A second profile cannot take a name another has, whatever its case.
    game.press("Escape");
    game.select("Ny profil");
    game.press("Enter");
    type(game, "ANNA");
    game.press("Enter");
    assertEquals("Det namnet har en annan profil.", game.menu().lines().get(1));
    game.press("Escape");
    assertEquals(List.of("Anna", "Ny profil", "Ranglista"), labels(game));
    // The next start finds it.
    GameSessionTest.Game next = game(home, null);
    next.select("Profiler");
    next.press("Enter");
    assertEquals(List.of("Anna", "Ny profil", "Ranglista"), labels(next));
  }

  @Test
  @Krav("FX_R13.09")
  void aPlayerWithAProfilePlaysWithItsKeysColourAndNameAndTheMatchIsAddedToIt() {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    put(
        home,
        new ProfilesDef.Profile("Bertil", "red", shipped.players().get(1), ProfilesDef.Stats.NONE));
    GameSessionTest.Game game = game(home, null);
    game.press("Enter");
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("Bertil", game.value("Spelare 1"), "after the guest, the profiles");
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("bot Bruno, lätt", game.value("Spelare 2"), "Bertil is not offered twice");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(
        shipped.players().get(1).keys().get("THRUST"),
        game.session.input().keyFor(0, Action.THRUST),
        "player 1 flies with Bertil's keys");
    HudBlock display = game.session.panes(1280, 720).get(0).hud().get(0);
    assertEquals("Bertil", display.lines().get(0));
    // The profile file's "red" is the fourth player's colour, indigo since style B (docs/adr/0100).
    assertEquals(Palette.INDIGO, display.colour(), "in Bertil's colour");
    game.playUntilResults(300);
    ProfilesDef.Stats stats = saved(home).profiles().get(0).stats();
    assertEquals(1, stats.matches());
    assertEquals(0, stats.wins(), "the bot won");
    assertTrue(stats.losses() >= 1, "Bertil was shot down");
    assertTrue(stats.flightSeconds() > 0);
    // Back in the menus the settings' own keys are in force again.
    game.press("Enter");
    assertEquals(
        shipped.players().get(0).keys().get("THRUST"),
        game.session.input().keyFor(0, Action.THRUST));
  }

  /**
   * The first duel level with a small moon that circles player 1's start every two seconds, far
   * from every pull: player 1's ship, left alone, goes a whole lap round the moon each time, an
   * aerobatic lap (FX_R13.05). Player 2 starts near, so that the match is soon over.
   */
  private static byte[] withAMoonRoundPlayerOne() throws java.io.IOException {
    String level =
        java.nio.file.Files.readString(
            java.nio.file.Path.of(System.getProperty("fysix.assets"))
                .resolve("levels/tvillingarna.json"));
    assertTrue(level.contains("\"x\": 900,\n      \"y\": 5000"), "player 1 starts at (900, 5000)");
    String moon =
        """
        { "id": "karusellen", "x": 0, "y": 0, "radius": 8, "surfaceGravity": 0.5, "falloff": 2,
          "range": 2000, "orbit": { "around": null, "centerX": 900, "centerY": 5000,
          "radius": 250, "periodSeconds": 2, "phaseDegrees": 0 }, "slingBonus": 0 },
        """;
    assertTrue(level.contains("\"x\": 8100,\n      \"y\": 1000"), "player 2 starts far away");
    return level
        .replace("\"x\": 8100,\n      \"y\": 1000", "\"x\": 1900,\n      \"y\": 5000")
        .replaceFirst("\"bodies\": \\[", "\"bodies\": [" + moon)
        .getBytes(StandardCharsets.UTF_8);
  }

  @Test
  @Krav({"FX_R13.12", "FX_R13.05"})
  void theStuntPointsAProfilesPlayerFliesInAMatchAreAddedToTheProfileFile()
      throws java.io.IOException {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    put(
        home,
        new ProfilesDef.Profile("Bertil", "red", shipped.players().get(1), ProfilesDef.Stats.NONE));
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("levels/tvillingarna.json", withAMoonRoundPlayerOne()),
            null,
            System.getLogger("test"),
            home);
    game.press("Enter");
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("Bertil", game.value("Spelare 1"));
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("bot Bruno, lätt", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    // Bertil's ship is left alone and goes round the moon until the bot shoots it down.
    game.playUntilResults(120);
    // The results tell the points each player's aerobatics gave (FX_R13.05).
    java.util.regex.Matcher told =
        java.util.regex.Pattern.compile("Flygkonst: spelare 1 (\\d+) p")
            .matcher(String.join("\n", game.menu().lines()));
    assertTrue(told.find(), "the points flown in the results: " + game.menu().lines());
    int shown = Integer.parseInt(told.group(1));
    assertTrue(shown >= 200, "at least one lap flown: " + shown);
    ProfilesDef.Stats stats = saved(home).profiles().get(0).stats();
    assertEquals(1, stats.matches());
    assertEquals(shown, stats.stuntPoints(), "the points flown, in the profile file");
  }

  @Test
  @Krav("FX_R13.09")
  void aProfileMadeBeforeAnActionCameFliesWithTheShippedKeyForItWhereThatKeyIsFree() {
    // A profile from before W7 has no key for the tether or the map (docs/adr/0068, 0070).
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    java.util.Map<String, String> old =
        new java.util.LinkedHashMap<>(shipped.players().get(0).keys());
    String tether = old.remove("TETHER");
    String map = old.remove("MAP");
    // Its fire is on the key the shipped settings give the map: that key is not taken from it.
    String fire = old.put("FIRE", map);
    SettingsDef.PlayerControlsDef controls =
        new SettingsDef.PlayerControlsDef(
            shipped.players().get(0).device(), shipped.players().get(0).steering(), old);
    put(home, new ProfilesDef.Profile("Gunnel", "green", controls, ProfilesDef.Stats.NONE));
    GameSessionTest.Game game = game(home, null);
    game.press("Enter");
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("Gunnel", game.value("Spelare 1"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(tether, game.session.input().keyFor(0, Action.TETHER), "the shipped key");
    assertEquals(map, game.session.input().keyFor(0, Action.FIRE), "her own key stays hers");
    assertEquals("–", game.session.input().keyFor(0, Action.MAP), "and is not given twice");
    assertFalse(fire.equals(map));
    // The profile itself is not rewritten.
    assertFalse(saved(home).profiles().get(0).controls().keys().containsKey("TETHER"));
  }

  @Test
  @Krav("FX_R13.09")
  void aProfileSeatedAsPlayerTwoGetsThatSeatsShippedKeyWhereItIsFreeAndNoKeySomeoneHas() {
    // As above, with the keys of the second seat: the profile lacks the tether and the map, and
    // its fire is on the key the shipped settings give the second seat's map.
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    java.util.Map<String, String> old =
        new java.util.LinkedHashMap<>(shipped.players().get(1).keys());
    String tether = old.remove("TETHER");
    String map = old.remove("MAP");
    String fire = old.put("FIRE", map);
    assertFalse(fire.equals(map));
    assertFalse(tether.equals(shipped.players().get(0).keys().get("TETHER")), "a key of its own");
    SettingsDef.PlayerControlsDef controls =
        new SettingsDef.PlayerControlsDef(
            shipped.players().get(1).device(), shipped.players().get(1).steering(), old);
    put(home, new ProfilesDef.Profile("Hedvig", "green", controls, ProfilesDef.Stats.NONE));
    GameSessionTest.Game game = game(home, null);
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("Hedvig", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(tether, game.session.input().keyFor(1, Action.TETHER), "the second seat's key");
    assertEquals(map, game.session.input().keyFor(1, Action.FIRE), "her own key stays hers");
    assertEquals("–", game.session.input().keyFor(1, Action.MAP), "and is not given twice");
    // The first seat, which has no profile, keeps the shipped keys of the first seat.
    assertEquals(
        shipped.players().get(0).keys().get("MAP"), game.session.input().keyFor(0, Action.MAP));
    assertEquals(
        shipped.players().get(0).keys().get("TETHER"),
        game.session.input().keyFor(0, Action.TETHER));
  }

  @Test
  @Krav("FX_R13.09")
  void twoPeopleWhoseKeysShareAKeyCannotStart() {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    put(
        home,
        new ProfilesDef.Profile(
            "Cecilia", "white", shipped.players().get(0), ProfilesDef.Stats.NONE));
    GameSessionTest.Game game = game(home, null);
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    assertEquals("Cecilia", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertFalse(game.session.matchVisible(), "not started");
    assertTrue(
        game.menu().lines().stream()
            .anyMatch(l -> l.startsWith("Spelare 1 och 2 har samma tangent")),
        game.menu().lines().toString());
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenProfilesFileIsSetAsideAndTheMainMenuSaysSo() {
    MemoryHome home = new MemoryHome();
    home.files.put("profiler.json", "{".getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game = game(home, null);
    assertEquals(
        List.of("Profilerna gick inte att läsa och är sparade som profiler.json.trasig."),
        game.menu().lines());
    assertTrue(home.files.containsKey("profiler.json.trasig"));
  }

  @Test
  @Krav({"FX_R13.09", "FX_R16.09"})
  void theProfilesScreensSpeakEnglish() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game = game(home, LanguageTest.speaking("en"));
    game.select("Profiles");
    game.press("Enter");
    assertEquals(List.of("New profile", "Ranking"), labels(game));
    game.press("Enter");
    assertEquals("Name", game.menu().title());
    assertEquals("Type the name  ·  Enter: save  ·  Esc: cancel", game.menu().help());
    type(game, "DORA");
    game.press("Enter");
    assertEquals("mint", game.value("Colour"));
    assertEquals("Matches 0   Wins 0", game.menu().lines().get(0));
    game.select("Delete");
    game.press("Enter");
    assertEquals(List.of("New profile", "Ranking"), labels(game), "deleted");
    assertEquals(List.of(), saved(home).profiles());
  }
}
