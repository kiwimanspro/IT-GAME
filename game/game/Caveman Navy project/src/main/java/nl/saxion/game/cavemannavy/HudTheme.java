package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import nl.saxion.gameapp.GameApp;

/** De gedeelde typografie, paletten en materiaalafwerking van de HUD. */
final class HudTheme {
    static final float TRANSITION_SECONDS = .4f;

    enum Tone {
        EDGE, RAIL, TRACK, FACE, DISABLED, READY, INK, SOFT, ACCENT, METAL, FRIEND, FOE, PROGRESS, GOLD, ALERT, OVERLAY;

        final String key = "caveman-hud-" + name().toLowerCase(java.util.Locale.ROOT);
    }

    enum State {
        NORMAL, DISABLED, READY, SELECTED
    }

    private enum Finish {
        LASHED_WOOD(2), ENGRAVED_BRONZE(-2), RIVETED_IRON(-5), BRUSHED_STEEL(-7), LUMINOUS_ALLOY(-9);

        final float cornerOffset;

        Finish(float cornerOffset) {
            this.cornerOffset = cornerOffset;
        }
    }

    private record Style(Finish finish, Color[] palette) {}

    private static final Tone[] TONES = Tone.values();
    private static final Finish[] FINISHES = Finish.values();
    private static final String[] FONTS = {"nano", "micro", "tiny", "small", "medium", "big"};
    private static final int[] FONT_SIZES = {9, 11, 14, 18, 26, 72};

    private static final Style[] STYLES = {
            style(Finish.LASHED_WOOD, "261812", "583419", "35251D", "573B29", "463B32", "77502A",
                    "FFF2DD", "E6D1B7", "F2CC93", "A87849", "39683C", "973E38", "366B7E", "F5C677", "FFADA1", "18100DAD"),
            style(Finish.ENGRAVED_BRONZE, "172328", "304044", "263035", "394541", "343D3D", "64502D",
                    "FFF3D6", "DDD6C5", "FAC676", "B48152", "326E53", "933D43", "306F8C", "FBD281", "FFB5AB", "121C24B0"),
            style(Finish.RIVETED_IRON, "1D1917", "342722", "282222", "493732", "383133", "68462D",
                    "FFF0D7", "DFCCC0", "EAB579", "98847C", "426844", "963C3D", "3B6789", "FFC36D", "FFAA9B", "1D1017B0"),
            style(Finish.BRUSHED_STEEL, "152024", "354247", "222E33", "39494A", "343C3F", "455B3E",
                    "EDF8F0", "C9D8D6", "C5E0A2", "869D9E", "32695A", "943C48", "2B6D7E", "F0CA76", "FFB4B5", "101A20B2"),
            style(Finish.LUMINOUS_ALLOY, "100F26", "162137", "121A30", "1D2E49", "24273D", "16495A",
                    "F1FCFF", "B9C9DE", "74F4F7", "496F9D", "226D6D", "993857", "285B8D", "FFE394", "FFABC5", "100E26B6")
    };

    private final Color[] ink = new Color[TONES.length];
    private final Color[] fromInk = new Color[TONES.length];
    private final float[] finishes = new float[FINISHES.length];
    private final float[] fromFinishes = new float[FINISHES.length];
    private final Color detail = new Color();
    private int era;
    private float elapsed = TRANSITION_SECONDS;

    HudTheme() {
        for (Tone tone : TONES) {
            ink[tone.ordinal()] = new Color();
            fromInk[tone.ordinal()] = new Color();
        }
    }

    void register() {
        for (Tone tone : TONES) GameApp.addColor(tone.key, ink[tone.ordinal()]);
    }

    static void loadFonts() {
        for (int i = 0; i < FONTS.length; i++) GameApp.addFont(FONTS[i], "fonts/basic.ttf", FONT_SIZES[i]);
    }

    static void disposeFonts() {
        for (String font : FONTS) GameApp.disposeFont(font);
    }

    void snap(int era) {
        this.era = era;
        elapsed = TRANSITION_SECONDS;
        blend(1);
    }

    void update(int activeEra, float dt) {
        if (activeEra != era) {
            for (int i = 0; i < ink.length; i++) fromInk[i].set(ink[i]);
            System.arraycopy(finishes, 0, fromFinishes, 0, finishes.length);
            era = activeEra;
            elapsed = 0;
        }
        if (elapsed < TRANSITION_SECONDS) {
            elapsed = Math.min(TRANSITION_SECONDS, elapsed + dt);
            float t = elapsed / TRANSITION_SECONDS;
            blend(t * t * (3 - 2 * t));
        }
    }

    private void blend(float fraction) {
        Style target = STYLES[era];
        for (int i = 0; i < ink.length; i++) ink[i].set(fromInk[i]).lerp(target.palette[i], fraction);
        for (Finish kind : FINISHES) {
            int i = kind.ordinal();
            finishes[i] = MathUtils.lerp(fromFinishes[i], target.finish == kind ? 1 : 0, fraction);
        }
    }

    private static Style style(Finish finish, String... values) {
        if (values.length != TONES.length) throw new IllegalArgumentException("Invalid HUD palette size");
        Color[] colors = new Color[values.length];
        for (int i = 0; i < values.length; i++) colors[i] = Color.valueOf(values[i]);
        return new Style(finish, colors);
    }

    private Color color(Tone tone) {
        return ink[tone.ordinal()];
    }

    void rail(float w, float h) {
        GameApp.drawRect(0, 0, w, h, color(Tone.RAIL));
        GameApp.drawRect(0, h - 6, w, 6, color(Tone.EDGE));
        GameApp.drawRect(0, h - 7, w, 1, color(Tone.METAL));
        for (Finish finish : FINISHES) {
            float alpha = finishes[finish.ordinal()];
            if (alpha <= 0) continue;
            detail.set(color(Tone.METAL));
            detail.a = alpha * .57f;
            ShapeRenderer shapes = GameApp.getShapeRenderer();
            shapes.setColor(detail);
            for (int x = 20; x < w - 24; x += 64) {
                switch (finish) {
                    case LASHED_WOOD -> {
                        shapes.rectLine(x, h - 2, x + 3, h - 10, 1.5f);
                        shapes.rectLine(x + 4, h - 2, x + 7, h - 10, 1.5f);
                        shapes.rectLine(x - 9, 8, x + 31, 8.6f, .8f);
                    }
                    case ENGRAVED_BRONZE -> {
                        shapes.rectLine(x, h - 4, x + 7, h - 1, 1);
                        shapes.rectLine(x + 7, h - 1, x + 14, h - 4, 1);
                        shapes.rectLine(x + 14, h - 4, x + 21, h - 1, 1);
                    }
                    case RIVETED_IRON -> {
                        shapes.circle(x, h - 3, 1.6f, 6);
                        shapes.circle(x + 2, 8, 1.3f, 6);
                    }
                    case BRUSHED_STEEL -> {
                        shapes.rect(x, h - 5, 37, 1);
                        shapes.rect(x + 13, h - 3, 18, .8f);
                    }
                    case LUMINOUS_ALLOY -> {
                        shapes.rect(x, h - 4, 22, 1);
                        shapes.rectLine(x + 22, h - 3.5f, x + 26, h - 1, 1);
                        shapes.rect(x + 26, h - 1.5f, 11, 1);
                    }
                }
            }
        }
    }

    void panel(float x, float y, float w, float h, float border, float outer, float inner, Tone fill) {
        float corner = corners();
        frame(x, y, w, h, outer + corner, State.NORMAL, 0);
        GameApp.drawRoundedRect(x + border, y + border, w - 2 * border, h - 2 * border,
                Math.max(1, inner + corner), color(fill));
        ornaments(x, y, w, h, border, fill == Tone.READY ? State.READY : State.NORMAL);
    }

    void button(float x, float y, float w, float h, float border, float outer, float inner,
                State state, float pressure) {
        float scale = 1 - ButtonPress.SHRINK * pressure;
        float px = x + w * (1 - scale) / 2;
        float py = y + h * (1 - scale) / 2 + ButtonPress.offsetY(pressure);
        w *= scale;
        h *= scale;
        Tone fill = switch (state) {
            case NORMAL -> Tone.FACE;
            case DISABLED -> Tone.DISABLED;
            case READY, SELECTED -> Tone.READY;
        };
        float corner = corners();
        frame(px, py, w, h, outer + corner, state, pressure);
        detail.set(color(fill)).lerp(color(Tone.EDGE), ButtonPress.DARKEN * pressure);
        float ix = px + border, iy = py + border, iw = w - 2 * border, ih = h - 2 * border;
        float round = Math.max(1, inner + corner);
        GameApp.drawRoundedRect(ix, iy, iw, ih, round, detail);
        if (pressure > 0) {
            GameApp.drawRoundedRect(ix, iy, iw, ih - ButtonPress.SHADOW * pressure, round, color(fill));
        }
        ornaments(px, py, w, h - ButtonPress.SHADOW * pressure, border, state);
    }

    private void frame(float x, float y, float w, float h, float radius, State state, float pressure) {
        GameApp.drawRoundedRect(x, y, w, h, Math.max(2, radius), color(Tone.EDGE));
        Tone trim = state == State.SELECTED ? Tone.ACCENT : Tone.METAL;
        float gloss = state == State.DISABLED ? .26f : .52f + .18f * pressure;
        if (state == State.READY || state == State.SELECTED) gloss += .16f;
        detail.set(color(Tone.EDGE)).lerp(color(trim), gloss);
        GameApp.drawRoundedRect(x + 1, y + 1, w - 2, h - 2, Math.max(1, radius - 1), detail);
    }

    private float corners() {
        float offset = 0;
        for (Finish finish : FINISHES) offset += finishes[finish.ordinal()] * finish.cornerOffset;
        return offset;
    }

    /** Kleine randdetails houden het oppervlak onder de teksten vrij. */
    private void ornaments(float x, float y, float w, float h, float border, State state) {
        ShapeRenderer shapes = GameApp.getShapeRenderer();
        float left = x + border + 6, right = x + w - border - 6;
        float low = y + border + 2, high = y + h - border - 2;
        detail.set(color(Tone.METAL));
        detail.a = state == State.DISABLED ? .36f : .63f;
        shapes.setColor(detail);
        shapes.rect(left + 8, high, Math.max(0, right - left - 16), 1);
        for (Finish finish : FINISHES) {
            float alpha = finishes[finish.ordinal()];
            if (alpha <= 0) continue;
            detail.set(color(state == State.SELECTED || state == State.READY ? Tone.ACCENT : Tone.METAL));
            detail.a = alpha * (state == State.DISABLED ? .35f : .75f);
            shapes.setColor(detail);
            for (int side : SIDES) {
                float edge = side == 1 ? left : right;
                switch (finish) {
                    case LASHED_WOOD -> {
                        for (int i = 0; i < 3; i++)
                            shapes.rectLine(edge + side * i * 3, low - 2, edge + side * (i * 3 + 2), low + 3, 1.45f);
                        shapes.rectLine(edge + side * 13, low, edge + side * 34, low + .8f, .8f);
                    }
                    case ENGRAVED_BRONZE -> {
                        shapes.rectLine(edge, low + 2, edge + side * 7, low + 5, 1);
                        shapes.rectLine(edge + side * 7, low + 5, edge + side * 14, low + 2, 1);
                        shapes.rectLine(edge + side * 14, low + 2, edge + side * 21, low + 5, 1);
                    }
                    case RIVETED_IRON -> {
                        shapes.circle(edge, low + 2, 2, 8);
                        shapes.circle(edge, high - 2, 1.7f, 8);
                    }
                    case BRUSHED_STEEL -> {
                        for (int i = 0; i < 4; i++) {
                            float vent = edge + side * i * 4;
                            shapes.rectLine(vent, low, vent + side * 2, low + 3, 1.1f);
                        }
                        shapes.rectLine(edge + side * 18, low, edge + side * 38, low, .75f);
                    }
                    case LUMINOUS_ALLOY -> {
                        shapes.rectLine(edge, low + 7, edge, low + 2, 1);
                        shapes.rectLine(edge, low + 2, edge + side * 5, low, 1);
                        shapes.rectLine(edge + side * 5, low, edge + side * 20, low, 1);
                        shapes.circle(edge + side * 24, low, 1.15f, 6);
                    }
                }
            }
        }
    }

    private static final int[] SIDES = {1, -1};

    void bar(float x, float y, float w, float h, float progress, Tone fill) {
        progress = MathUtils.clamp(progress, 0, 1);
        GameApp.drawRect(x, y, w, h, color(Tone.EDGE));
        float inset = Math.min(3, h / 4);
        float inside = w - 2 * inset;
        GameApp.drawRect(x + inset, y + inset, inside, h - 2 * inset, color(Tone.TRACK));
        if (progress > 0) {
            float active = inside * progress;
            float body = h - 2 * inset;
            GameApp.drawRect(x + inset, y + inset, active, body, color(fill));
            if (h >= 12) {
                detail.set(color(fill)).lerp(color(Tone.INK), .32f);
                GameApp.drawRect(x + inset, y + h - inset - 2, active, 2, detail);
            }
        }
        if (h >= 12) {
            GameApp.drawRect(x, y, w, 1, color(Tone.METAL));
            GameApp.drawRect(x, y + h - 1, w, 1, color(Tone.METAL));
        }
    }

    void skyText(String font, String text, float x, float y, boolean centered) {
        if (centered) {
            GameApp.drawTextCentered(font, text, x - 1, y - 1, color(Tone.EDGE));
            GameApp.drawTextCentered(font, text, x + 1, y - 1, color(Tone.EDGE));
            GameApp.drawTextCentered(font, text, x, y + 1, color(Tone.EDGE));
            GameApp.drawTextCentered(font, text, x, y, color(Tone.INK));
        } else {
            GameApp.drawTextVerticallyCentered(font, text, x - 1, y - 1, color(Tone.EDGE));
            GameApp.drawTextVerticallyCentered(font, text, x + 1, y - 1, color(Tone.EDGE));
            GameApp.drawTextVerticallyCentered(font, text, x, y + 1, color(Tone.EDGE));
            GameApp.drawTextVerticallyCentered(font, text, x, y, color(Tone.INK));
        }
    }
}

