package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.lang.reflect.Field;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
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

  @Test
  void theWindowOpensAtTheSizeTheInterfaceIsLaidOutForAndGoesNoSmallerThanItFits()
      throws ReflectiveOperationException {
    // The interface's lists are measured to fit from the smallest window up (docs/adr/0070): the
    // window is not let go below that. libGDX keeps the numbers without getters.
    Lwjgl3ApplicationConfiguration config = DesktopLauncher.configuration("test");
    assertEquals(ScreenLayout.REFERENCE_WIDTH, number(config, "windowWidth"));
    assertEquals(ScreenLayout.REFERENCE_HEIGHT, number(config, "windowHeight"));
    assertEquals(ScreenLayout.SMALLEST_WIDTH, number(config, "windowMinWidth"));
    assertEquals(ScreenLayout.SMALLEST_HEIGHT, number(config, "windowMinHeight"));
  }

  private static int number(Lwjgl3ApplicationConfiguration config, String name)
      throws ReflectiveOperationException {
    Class<?> type = config.getClass();
    while (type != null) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(config);
      } catch (NoSuchFieldException e) {
        type = type.getSuperclass();
      }
    }
    throw new NoSuchFieldException(name);
  }
}
