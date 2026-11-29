package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.Controls;

/** Reads the keyboard into {@link Controls}. The key choices of wave W1; made settable in W3. */
final class Keys {

  private Keys() {}

  static void read(Controls controls) {
    controls.set(Control.TURN_LEFT, Gdx.input.isKeyPressed(Input.Keys.LEFT));
    controls.set(Control.TURN_RIGHT, Gdx.input.isKeyPressed(Input.Keys.RIGHT));
    controls.set(Control.THRUST, Gdx.input.isKeyPressed(Input.Keys.UP));
    controls.set(Control.RETRO, Gdx.input.isKeyPressed(Input.Keys.DOWN));
    controls.set(Control.AID_TOGGLE, Gdx.input.isKeyPressed(Input.Keys.H));
    controls.set(Control.SANDBOX_OBJECT, Gdx.input.isKeyPressed(Input.Keys.NUM_1));
    controls.set(Control.SANDBOX_BLAST, Gdx.input.isKeyPressed(Input.Keys.NUM_2));
    controls.set(Control.PANEL_TOGGLE, Gdx.input.isKeyPressed(Input.Keys.TAB));
    controls.set(Control.PANEL_UP, Gdx.input.isKeyPressed(Input.Keys.W));
    controls.set(Control.PANEL_DOWN, Gdx.input.isKeyPressed(Input.Keys.S));
    controls.set(Control.PANEL_LESS, Gdx.input.isKeyPressed(Input.Keys.A));
    controls.set(Control.PANEL_MORE, Gdx.input.isKeyPressed(Input.Keys.D));
    controls.set(Control.RESTART, Gdx.input.isKeyPressed(Input.Keys.R));
    controls.set(Control.ZOOM_IN, Gdx.input.isKeyPressed(Input.Keys.Z));
    controls.set(Control.ZOOM_OUT, Gdx.input.isKeyPressed(Input.Keys.X));
    // F11 belongs to the system on many keyboards; F always reaches the program.
    controls.set(
        Control.FULLSCREEN,
        Gdx.input.isKeyPressed(Input.Keys.F) || Gdx.input.isKeyPressed(Input.Keys.F11));
    controls.set(Control.QUIT, Gdx.input.isKeyPressed(Input.Keys.ESCAPE));
  }
}
