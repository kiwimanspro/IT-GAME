package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import nl.saxion.gameapp.GameApp;

import java.util.HashMap;

/**
 * Indruk-effect voor alle knoppen.
 *
 * Staat de muis boven een knop, dan zakt hij een paar pixels, wordt hij heel iets kleiner
 * en verschijnt er bovenin een smalle schaduwrand aan de binnenkant: alsof je hem half indrukt.
 * Gaat de muis weg, dan veert hij in dezelfde tijd terug. Zonder hover ziet de knop er precies
 * hetzelfde uit als voorheen.
 *
 * Gebruik: vraag per frame {@link #amount} op met een vaste naam voor de knop, teken de knop met
 * {@link #draw} en verschuif de tekst/icoontjes op de knop met {@link #offsetY}.
 */
final class ButtonPress {
    static final float DURATION = 0.18f; // seconden om helemaal in (of uit) te drukken
    static final float DEPTH = 3f;       // zoveel pixels zakt de knop
    static final float SHRINK = 0.015f;  // zoveel kleiner (1,5%)
    static final float SHADOW = 4f;      // hoogte van de schaduwrand bovenin de knop
    static final float DARKEN = 0.25f;   // hoe donker die schaduwrand is (richting de randkleur)

    private static final class State {
        float progress;    // 0 = normaal, 1 = helemaal ingedrukt (lineair)
        long frame = -1;   // in welk frame hij voor het laatst is bijgewerkt
    }

    private static final HashMap<String, State> states = new HashMap<>();
    private static final Color shadowColor = new Color();

    private ButtonPress() {
    }

    /**
     * Hoe ver de knop nu ingedrukt is: 0 = normaal, 1 = helemaal, met een vloeiende overgang.
     * Mag meerdere keren per frame worden aangeroepen (vorm en tekst): hij schuift maar één keer per frame op.
     */
    static float amount(String id, boolean hovered) {
        return amount(id, hovered, false);
    }

    static float amount(String id, boolean hovered, boolean pressed) {
        State s = states.computeIfAbsent(id, k -> new State());
        long frame = Gdx.graphics.getFrameId();
        if (s.frame != frame) {
            s.frame = frame;
            float step = Math.min(Gdx.graphics.getDeltaTime(), 0.05f) / DURATION;
            s.progress = pressed ? 1 : hovered ? Math.min(1, s.progress + step) : Math.max(0, s.progress - step);
        }
        float t = s.progress;
        return t * t * (3 - 2 * t); // zacht beginnen en zacht stoppen
    }

    /** Hoeveel de tekst en icoontjes op de knop mee omlaag moeten. */
    static float offsetY(float press) {
        return -DEPTH * press;
    }

    /**
     * Tekent een knop: een rand met daarbinnen de vulling, eventueel (deels) ingedrukt.
     * Moet tussen startShapeRenderingFilled() en endShapeRendering() staan.
     *
     * @param x, y, w, h   buitenmaat van de rand (zoals de knop er normaal uitziet)
     * @param border       dikte van de rand
     * @param outerRadius  afronding van de rand
     * @param innerRadius  afronding van de vulling
     * @param press        uitkomst van {@link #amount}
     */
    static void draw(float x, float y, float w, float h, float border, float outerRadius, float innerRadius,
                     String outlineColor, String fillColor, float press) {
        if (press <= 0) {
            // Precies het bestaande ontwerp
            GameApp.drawRoundedRect(x, y, w, h, outerRadius, outlineColor);
            GameApp.drawRoundedRect(x + border, y + border, w - 2 * border, h - 2 * border, innerRadius, fillColor);
            return;
        }
        // Iets kleiner (vanuit het midden) en iets omlaag: de plek die de knop inneemt blijft gelijk
        float scale = 1 - SHRINK * press;
        float pw = w * scale, ph = h * scale;
        float px = x + (w - pw) / 2;
        float py = y + (h - ph) / 2 + offsetY(press);
        GameApp.drawRoundedRect(px, py, pw, ph, outerRadius, outlineColor);

        // Vulling met een smalle, donkerdere rand bovenin: de schaduw van de rand valt erop nu de knop dieper ligt
        float ix = px + border, iy = py + border, iw = pw - 2 * border, ih = ph - 2 * border;
        Color fill = GameApp.getColor(fillColor);
        shadowColor.set(fill).lerp(GameApp.getColor(outlineColor), DARKEN * press);
        shadowColor.a = 1;
        GameApp.drawRoundedRect(ix, iy, iw, ih, innerRadius, shadowColor);
        GameApp.drawRoundedRect(ix, iy, iw, ih - SHADOW * press, innerRadius, fill);
    }
}
