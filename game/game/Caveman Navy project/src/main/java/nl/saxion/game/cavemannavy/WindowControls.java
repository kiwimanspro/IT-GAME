package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;

/**
 * Volledig scherm aan/uit met F11 (werkt in elk scherm van het spel).
 * Het spel schaalt vanzelf mee, dus alles blijft even groot ten opzichte van elkaar.
 */
public class WindowControls {
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    public static void update() {
        if (GameApp.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(WINDOW_WIDTH, WINDOW_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }
    }

    /** Het spel afsluiten (handig in volledig scherm, want dan is er geen kruisje). */
    public static void quit() {
        Gdx.app.exit();
    }
}
