package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.lang.reflect.Field;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The game's window as the program opens it. */
class DesktopLauncherTest {

  @Test
  @Krav("FX_R15.08")
  void theWindowHasMoreSoundSourcesThanTheGameHasVoices() throws ReflectiveOperationException {
    Lwjgl3ApplicationConfiguration config = DesktopLauncher.configuration("test");
    // libGDX keeps the number without a getter.
    Field sources =
        Lwjgl3ApplicationConfiguration.class.getDeclaredField("audioDeviceSimultaneousSources");
    sources.setAccessible(true);
    int n = sources.getInt(config);
    assertTrue(n >= AudioDirector.VOICES, n + " sources for " + AudioDirector.VOICES + " voices");
  }
}
