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
import net.force2dev.fysix2.client.gdx.render.InterfaceFont;

/**
 * The look of the editor's widgets: VisUI's skin with the interface's font (FX_R16.17,
 * docs/adr/0103), which has the Swedish letters that VisUI's font lacks (FX_R16.09).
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
    BitmapFont font = InterfaceFont.standard();
    skin.add("default-font", font, BitmapFont.class);
    skin.add("small-font", font, BitmapFont.class);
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
}
