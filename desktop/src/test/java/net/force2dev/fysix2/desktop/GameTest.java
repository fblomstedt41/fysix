package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.Application;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The window around the game. */
class GameTest {

  @Test
  @Krav("FX_R16.05")
  void theWindowEndsTheProgramWhenTheGameAsksAndOnlyThen() {
    List<String> calls = new ArrayList<>();
    Application app =
        (Application)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {Application.class},
                (proxy, method, args) -> {
                  calls.add(method.getName());
                  return null;
                });
    assertFalse(Game.quitIfAsked(() -> false, app));
    assertEquals(List.of(), calls);
    assertTrue(Game.quitIfAsked(() -> true, app));
    assertEquals(List.of("exit"), calls);
  }
}
