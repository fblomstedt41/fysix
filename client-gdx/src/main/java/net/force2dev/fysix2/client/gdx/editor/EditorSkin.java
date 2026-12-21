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
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * The look of the editor's widgets: VisUI's skin with the interface's font (FX_R16.17,
 * docs/adr/0103), which has the Swedish letters that VisUI's font lacks (FX_R16.09).
 */
public final class EditorSkin {

  private static final String SKIN = "com/kotcrab/vis/ui/skin/x1/";

  /** The text size the skin was loaded at. */
  private static float loadedScale = 1f;

  private EditorSkin() {}

  /** Loads VisUI with the skin, once, at the standard text size; later calls do nothing. */
  public static void load() {
    if (VisUI.isLoaded()) {
      return;
    }
    load(1.0);
  }

  /**
   * Loads VisUI with the skin, its font at a text size (FX_R16.15); loaded already at another size,
   * the skin is made again. Widgets made before take the skin they were made with: make the
   * editor's screen after this.
   *
   * @param textScale the size, 1 for the standard size
   */
  public static void load(double textScale) {
    float scale = (float) textScale;
    if (VisUI.isLoaded()) {
      if (scale == loadedScale) {
        return;
      }
      VisUI.dispose();
    }
    loadedScale = scale;
    FileHandle json = Gdx.files.classpath(SKIN + "uiskin.json");
    // The skin's own fonts are left out; the game's take their names.
    String text =
        json.readString("UTF-8")
            .replaceFirst(
                "com\\.badlogic\\.gdx\\.graphics\\.g2d\\.BitmapFont: \\{(?:[^{}]|\\{[^{}]*\\})*\\},",
                "");
    // The skin's named colours take style B's roles (docs/adr/0103): text in its white, what is
    // chosen or a link in the solid blue, what is wrong in the red.
    text = recolour(text, "white", Palette.WHITE);
    text = recolour(text, "vis-blue", Palette.SOLID);
    text = recolour(text, "link-label", Palette.SOLID);
    text = recolour(text, "vis-red", Palette.RED);
    Skin skin = new Skin(new TextureAtlas(Gdx.files.classpath(SKIN + "uiskin.atlas")));
    // A font of its own for each name: the skin frees each resource it holds, and one font under
    // two names was freed twice (docs/adr/0103, addendum).
    skin.add("default-font", InterfaceFont.standard(scale), BitmapFont.class);
    skin.add("small-font", InterfaceFont.standard(scale), BitmapFont.class);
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

  /** A named colour of the skin's description set to one of the palette's. */
  private static String recolour(String skin, String name, Palette colour) {
    return skin.replaceFirst(
        "(?m)^(\\s*)" + java.util.regex.Pattern.quote(name) + ": \\{[^}]*\\}",
        "$1"
            + name
            + ": {a: 1, b: "
            + colour.blue()
            + ", g: "
            + colour.green()
            + ", r: "
            + colour.red()
            + " }");
  }

  /** Frees the skin, when the program ends. */
  public static void dispose() {
    if (VisUI.isLoaded()) {
      VisUI.dispose();
    }
  }
}
