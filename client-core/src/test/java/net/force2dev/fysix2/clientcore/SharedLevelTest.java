package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A level one player made is one file that another player's game offers and plays (FX_R11.15). */
class SharedLevelTest {

  @Test
  @Krav("FX_R11.15")
  void aLevelSavedInOnePlayersGameIsOfferedAndPlayedInAnothersFromItsOneFile() {
    GameSessionTest.Game maker = EditorSessionTest.inEditor();
    EditorSession editor = maker.session.editor();
    editor.open(0);
    LevelDef made = editor.level();
    editor.saveAsOwn("Delad");
    byte[] file = maker.home.files.get("banor/delad.json");
    assertTrue(file != null, maker.home.files.keySet().toString());
    assertEquals(made, Formats.readLevel(new ByteArrayInputStream(file), "delad.json"));

    // The one file, given to another player whose game has never seen the level.
    MemoryHome other = new MemoryHome();
    other.files.put("banor/delad.json", file.clone());
    GameSessionTest.Game player =
        new GameSessionTest.Game(java.util.Map.of(), null, System.getLogger("test"), other);
    assertEquals(List.of(), player.menu().lines(), "nothing to tell");
    player.press("Enter");
    player.select("Bana");
    String own = made.name() + " (egen)";
    for (int i = 0; i < 30 && !player.value("Bana").equals(own); i++) {
      player.press("Right");
    }
    assertEquals(own, player.value("Bana"), "the other game offers the level");
    player.select("Starta");
    player.press("Enter");
    for (int f = 0; f < 120; f++) {
      player.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(player.session.matchVisible());
    assertEquals(made.width(), player.session.view().width(), 1e-9, "the level is played");
    assertEquals(made.bodies().size(), player.session.view().bodyCount());
  }
}
