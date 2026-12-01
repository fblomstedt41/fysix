package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files;
import com.badlogic.gdx.files.FileHandle;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.client.gdx.audio.GdxAudio;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The game's sounds through libGDX, with libGDX's audio replaced by one that writes down calls. */
class GdxAudioTest {

  @Test
  @Krav({"FX_R15.08", "FX_R15.10", "FX_R15.01", "FX_R15.03"})
  void everySoundIsLoadedOnceFromItsOwnFileNothingWhilePlayingAndAllAreFreedAtTheEnd() {
    List<String> loaded = new ArrayList<>();
    List<String> calls = new ArrayList<>();
    int[] freed = {0};
    Object sound =
        Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[] {com.badlogic.gdx.audio.Sound.class},
            (proxy, method, args) -> {
              if (method.getName().equals("dispose")) {
                freed[0]++;
              }
              if (args != null) {
                calls.add(method.getName() + Arrays.toString(args));
              }
              return method.getReturnType() == long.class ? 1L : null;
            });
    Audio audio =
        (Audio)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {Audio.class},
                (proxy, method, args) -> {
                  if (method.getName().equals("newSound")) {
                    loaded.add(((FileHandle) args[0]).path());
                    return sound;
                  }
                  throw new UnsupportedOperationException(method.getName());
                });
    Audio realAudio = Gdx.audio;
    Files realFiles = Gdx.files;
    Gdx.audio = audio;
    Gdx.files = new Lwjgl3Files();
    try {
      GdxAudio sounds = new GdxAudio();
      List<String> files =
          Arrays.stream(Sound.values()).map(s -> "sounds/" + s.id() + ".wav").toList();
      assertEquals(files, loaded, "each sound from its own file, which can be replaced");
      // Pitch and side reach libGDX, when a sound starts and while it plays (FX_R15.01, FX_R15.03).
      sounds.play(Sound.ENGINE, 0.5f, 1.25f, 0.75f, true);
      assertEquals(List.of("loop[0.5, 1.25, 0.75]"), calls);
      calls.clear();
      sounds.change(Sound.ENGINE, 1, 0.5f, 1.5f, -0.25f);
      assertEquals(List.of("setPitch[1, 1.5]", "setPan[1, -0.25, 0.5]"), calls);
      for (int i = 0; i < 100; i++) {
        sounds.play(Sound.SHOT, 1f, 1f, 0f, false);
        sounds.change(Sound.SHOT, 1, 1f, 1f, 0f);
        sounds.stop(Sound.SHOT, 1);
      }
      assertEquals(files.size(), loaded.size(), "nothing loaded while the game plays");
      sounds.dispose();
      assertEquals(files.size(), freed[0], "every sound freed at the end");
    } finally {
      Gdx.audio = realAudio;
      Gdx.files = realFiles;
    }
  }
}
