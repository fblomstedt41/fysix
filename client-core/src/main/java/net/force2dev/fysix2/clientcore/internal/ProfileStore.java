package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * The players' profiles in the player's own files (FX_R13.09, FX_R19.09). A profiles file that
 * cannot be read is set aside, and the game starts without profiles and says so (FX_R19.10).
 */
final class ProfileStore {

  /** The file's name in the player's directory. */
  static final String FILE = "profiler.json";

  /** The longest name a profile may have. */
  static final int NAME_LENGTH = 16;

  private final HomeFiles files;
  private final List<ProfilesDef.Profile> profiles = new ArrayList<>();

  /** The name a broken file was set aside as; empty when none was. */
  private final String setAside;

  ProfileStore(HomeFiles files, System.Logger logger) {
    this.files = files;
    String aside = "";
    try {
      byte[] content = files.read(FILE);
      if (content != null) {
        profiles.addAll(Formats.readProfiles(new ByteArrayInputStream(content), FILE).profiles());
      }
    } catch (RuntimeException e) {
      // A format error names the field; whatever else goes wrong with the player's file, the game
      // starts without it too (FX_R19.10; architecture review W6, round 2, D3).
      aside = files.setAside(FILE);
      logger.log(
          System.Logger.Level.WARNING,
          "profilerna gick inte att läsa och är sparade som " + aside,
          e);
    }
    setAside = aside;
  }

  /** What the main menu says of a broken file, in the language in force; empty for none. */
  String notice(Texts texts) {
    return setAside.isEmpty() ? "" : texts.format("notice.profiles", setAside);
  }

  /** The profiles, in the order they were made. */
  List<ProfilesDef.Profile> all() {
    return List.copyOf(profiles);
  }

  ProfilesDef.Profile get(int i) {
    return profiles.get(i);
  }

  int size() {
    return profiles.size();
  }

  /** Tells whether another profile than one has a name, whatever its case. */
  boolean taken(String name, int except) {
    for (int i = 0; i < profiles.size(); i++) {
      if (i != except && profiles.get(i).name().equalsIgnoreCase(name)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Makes a profile with a player's keys, in the first colour no other profile has, and saves.
   *
   * @return its index
   */
  int add(String name, SettingsDef.PlayerControlsDef controls) {
    String colour = ProfilesDef.COLOURS.get(0);
    for (String c : ProfilesDef.COLOURS) {
      if (profiles.stream().noneMatch(p -> p.colour().equals(c))) {
        colour = c;
        break;
      }
    }
    profiles.add(new ProfilesDef.Profile(name, colour, controls, ProfilesDef.Stats.NONE));
    save();
    return profiles.size() - 1;
  }

  /** Replaces a profile and saves. */
  void set(int i, ProfilesDef.Profile profile) {
    profiles.set(i, profile);
    save();
  }

  /** Removes a profile and saves. */
  void remove(int i) {
    profiles.remove(i);
    save();
  }

  /** Adds what a player did in a match to a profile and saves. */
  void record(int i, ProfilesDef.Stats match) {
    ProfilesDef.Profile p = profiles.get(i);
    profiles.set(
        i,
        new ProfilesDef.Profile(
            p.name(), p.colour(), p.controls(), p.stats().plus(match), p.look()));
    save();
  }

  /** The look, 0 to 3, a profile's colour gives: the player whose colour it is. */
  static int look(ProfilesDef.Profile profile) {
    return ProfilesDef.COLOURS.indexOf(profile.colour().toLowerCase(Locale.ROOT));
  }

  private void save() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, profiles), out);
    files.write(FILE, out.toByteArray());
  }
}
