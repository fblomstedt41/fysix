package net.force2dev.fysix2.client.gdx.editor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.kotcrab.vis.ui.VisUI;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The look of the editor's widgets: VisUI's skin with the game's own font, which has the Swedish
 * letters that VisUI's font lacks (FX_R16.09).
 */
public final class EditorSkin {

  private static final String SKIN = "com/kotcrab/vis/ui/skin/x1/";

  private EditorSkin() {}

  /** Loads VisUI with the skin, once; later calls do nothing. */
  public static void load() {
    if (VisUI.isLoaded()) {
      return;
    }
    FileHandle json = Gdx.files.classpath(SKIN + "uiskin.json");
    // The skin's own fonts are left out; the game's take their names.
    String text =
        json.readString("UTF-8")
            .replaceFirst(
                "com\\.badlogic\\.gdx\\.graphics\\.g2d\\.BitmapFont: \\{(?:[^{}]|\\{[^{}]*\\})*\\},",
                "");
    Skin skin = new Skin(new TextureAtlas(Gdx.files.classpath(SKIN + "uiskin.atlas")));
    skin.add("default-font", new BitmapFont(), BitmapFont.class);
    skin.add("small-font", new BitmapFont(), BitmapFont.class);
    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
    skin.load(
        new FileHandle(json.path()) {
          @Override
          public InputStream read() {
            return new ByteArrayInputStream(bytes);
          }
        });
    VisUI.load(skin);
  }

  /** Frees the skin, when the program ends. */
  public static void dispose() {
    if (VisUI.isLoaded()) {
      VisUI.dispose();
    }
  }

  /**
   * A text as the game's font can show it: the font has no raised two, so it is written plain, as
   * the game's other text is.
   *
   * @param text the text
   * @return the text with what the font lacks replaced
   */
  public static String printable(String text) {
    return text.replace('²', '2');
  }
}
