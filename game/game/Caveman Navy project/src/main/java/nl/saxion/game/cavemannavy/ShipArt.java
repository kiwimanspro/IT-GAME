package nl.saxion.game.cavemannavy;

import nl.saxion.gameapp.GameApp;

import static nl.saxion.game.cavemannavy.Drawing.thickLine;
import static nl.saxion.game.cavemannavy.Drawing.triangle;

/**
 * Tekent de schepen (bases) van elk tijdperk, met veel details:
 *  - Steentijd:      vlot van vastgebonden boomstammen met een rieten hut, huidenzeil en rokend vuurtje
 *  - Vikingtijd:     langschip met drakenkop, schilden, roeiriemen en gestreept zeil
 *  - Piratentijd:    galjoen met kanonnen, kajuit, twee masten, kraaiennest en piratenvlag
 *  - Onderzeeertijd: onderzeeer met toren, periscoop, radar, ramen en draaiende schroef
 *
 * Alle maten zijn "vanaf de achterkant" (0) tot "de voorkant" (150) van het schip.
 * Zo wordt het schip van de computer vanzelf gespiegeld.
 */
public class ShipArt {
    private static Team t;
    private static float y;
    private static float time;

    public static void draw(Team team, float waterY, float currentTime) {
        t = team;
        y = waterY;
        time = currentTime;
        switch (team.era) {
            case 0 -> drawLogRaft();
            case 1 -> drawLongship();
            case 2 -> drawGalleon();
            default -> drawSubmarine();
        }
    }

    // ------------------------------------------------------------------
    // Hulpmiddelen voor gespiegelde coordinaten
    // ------------------------------------------------------------------

    /** x-positie van een punt, gemeten vanaf de achterkant van het schip. */
    private static float px(float offset) {
        return t.isPlayer ? t.baseLeft + offset : t.baseRight - offset;
    }

    /** Linkerkant van een rechthoek die op 'offset' begint en 'width' breed is. */
    private static float rx(float offset, float width) {
        return t.isPlayer ? t.baseLeft + offset : t.baseRight - offset - width;
    }

    private static int d() {
        return t.isPlayer ? 1 : -1;
    }

    private static void rect(float offset, float yy, float w, float h, String color) {
        GameApp.drawRect(rx(offset, w), yy, w, h, color);
    }

    private static void line(float o1, float y1, float o2, float y2, float width, String color) {
        thickLine(px(o1), y1, px(o2), y2, width, color);
    }

    private static void tri(float o1, float y1, float o2, float y2, float o3, float y3, String color) {
        triangle(px(o1), y1, px(o2), y2, px(o3), y3, color);
    }

    private static void circle(float offset, float yy, float r, String color) {
        GameApp.drawCircle(px(offset), yy, r, color);
    }

    /** Gevulde bolle veelhoek (punten: offset, y, offset, y, ...). */
    private static void polygon(float[] pts, String color) {
        for (int i = 2; i + 3 < pts.length; i += 2) {
            tri(pts[0], pts[1], pts[i], pts[i + 1], pts[i + 2], pts[i + 3], color);
        }
    }

    private static String flagColor() {
        return t.isPlayer ? "player-band" : "enemy-band";
    }

    /** Wapperend vlaggetje aan een mast. */
    private static void flag(float mastOffset, float topY, float size) {
        float wave = (float) Math.sin(time * 6) * 3;
        tri(mastOffset, topY, mastOffset, topY - size * 0.6f, mastOffset - size, topY - size * 0.3f + wave, flagColor());
    }

    // ==================================================================
    // STEENTIJD: vlot van boomstammen
    // ==================================================================
    private static void drawLogRaft() {
        // Golfjes tegen het vlot
        GameApp.drawEllipseCentered(px(75), y - 14, 175, 12, "wave");

        // Twee lagen boomstammen
        for (int row = 0; row < 2; row++) {
            float ly = y - 20 + row * 14;
            String c = row == 0 ? "wood-dark" : "wood";
            GameApp.drawRoundedRect(t.baseLeft - 4 + row * 4, ly, 158 - row * 8, 16, 8, c);
            // Schorslijnen
            line(20 + row * 10, ly + 8, 60 + row * 10, ly + 8, 1.5f, "wood-dark");
            line(85 - row * 5, ly + 6, 130 - row * 5, ly + 6, 1.5f, "wood-dark");
            // Uiteinden van de stammen (jaarringen) aan de voorkant
            float endX = px(152 - row * 4);
            GameApp.drawCircle(endX, ly + 8, 8, "wood-light");
            GameApp.drawCircle(endX, ly + 8, 5, "sand");
            GameApp.drawCircle(endX, ly + 8, 2, "wood-light");
        }
        // Touwen om de stammen
        for (float o : new float[]{22, 75, 128}) {
            rect(o, y - 22, 6, 32, "bone");
            line(o, y - 22, o + 6, y + 10, 1.2f, "sand");
        }
        // Dek van platte planken
        rect(8, y + 8, 134, 6, "wood-light");
        for (int i = 0; i < 9; i++) {
            rect(14 + i * 15, y + 8, 1.5f, 6, "wood");
        }

        // Rieten hut
        float hx = 26;
        float hw = 72;
        float hb = y + 14;
        rect(hx, hb, hw, 52, "wood-light");
        for (int i = 0; i < 8; i++) {
            rect(hx + 4 + i * 9, hb, 2.5f, 52, i % 2 == 0 ? "wood" : "palm");
        }
        // Deuropening met huid als gordijn
        rect(hx + 26, hb, 22, 30, "outline");
        GameApp.drawEllipseCentered(px(hx + 37), hb + 30, 22, 14, "outline");
        tri(hx + 26, hb + 30, hx + 37, hb + 30, hx + 28, hb + 6, "sail");
        // Raampje
        rect(hx + 56, hb + 28, 10, 10, "outline");
        line(hx + 56, hb + 33, hx + 66, hb + 33, 1.5f, "wood");
        // Rieten dak met strolijnen
        tri(hx - 10, hb + 50, hx + hw + 10, hb + 50, hx + hw / 2, hb + 92, "sand");
        tri(hx - 4, hb + 50, hx + hw + 4, hb + 50, hx + hw / 2, hb + 84, "beard-blond");
        for (int i = 0; i < 6; i++) {
            float o = hx - 6 + i * 16;
            line(o, hb + 51, hx + hw / 2 + (o - hx - hw / 2) * 0.3f, hb + 80, 1.5f, "palm");
        }
        // Rook uit het dak
        for (int i = 0; i < 3; i++) {
            float tt = (time * 0.5f + i / 3f) % 1f;
            circle(hx + hw / 2 + (float) Math.sin(tt * 6) * 4, hb + 92 + tt * 50, 5 + tt * 7, "smoke");
        }

        // Mast met een zeil van dierenhuiden (voorop)
        line(128, y + 12, 128, y + 175, 6, "wood-dark");
        line(108, y + 160, 146, y + 160, 4, "wood-dark");
        float billow = (float) Math.sin(time * 2) * 3;
        polygon(new float[]{110, y + 157, 146, y + 157, 150 + billow, y + 95, 112, y + 92}, "sail");
        line(112, y + 125, 148, y + 127, 1.5f, "wood");
        line(128, y + 157, 128 + billow * 0.5f, y + 93, 1.2f, "wood");
        circle(122, y + 135, 4, "wood-dark");
        circle(136, y + 112, 3, "wood-dark");
        // Schedeltje bovenop de mast en de teamvlag
        circle(128, y + 180, 6, "bone");
        circle(128 + 2 * 1, y + 181, 1.5f, "outline");
        flag(128, y + 172, 24);

        // Stapel stenen (munitie) en een kruik
        circle(108, y + 19, 6, "stone");
        circle(116, y + 18, 5, "stone");
        circle(112, y + 26, 5, "stone");
        GameApp.drawEllipseCentered(px(12), y + 22, 12, 16, "flame-red");
        rect(9, y + 29, 6, 4, "flame-red");

        // Hengel achterop met een lijntje in het water
        line(6, y + 16, -22, y + 48, 2.5f, "wood");
        line(-22, y + 48, -30, y - 10, 1, "outline");
        circle(-30, y - 10, 2.5f, "flame-red");
    }

    // ==================================================================
    // VIKINGTIJD: langschip
    // ==================================================================
    private static void drawLongship() {
        GameApp.drawEllipseCentered(px(75), y - 14, 190, 12, "wave");

        // Roeiriemen (roeien heen en weer)
        float row = (float) Math.sin(time * 2.5f) * 10;
        for (int i = 0; i < 4; i++) {
            float o = 30 + i * 28;
            line(o, y + 6, o - 14 + row, y - 24, 3, "wood-light");
            GameApp.drawEllipseCentered(px(o - 15 + row), y - 26, 8, 5, "wood-light");
        }

        // Romp: gebogen, hoog aan beide uiteinden
        polygon(new float[]{-12, y + 26, 162, y + 26, 150, y + 4, 120, y - 18, 30, y - 18, 0, y + 4}, "raft1");
        // Planken (gangen) van de romp
        line(-6, y + 18, 156, y + 18, 2, "wood-dark");
        line(4, y + 8, 146, y + 8, 2, "wood-dark");
        line(18, y - 4, 132, y - 4, 2, "wood-dark");
        line(-12, y + 26, 162, y + 26, 3, "wood");

        // Drakenkop voorop: lange gebogen nek
        line(156, y + 20, 166, y + 50, 7, "raft1");
        line(166, y + 50, 168, y + 78, 7, "raft1");
        line(168, y + 78, 160, y + 98, 7, "raft1");
        GameApp.drawEllipseCentered(px(164), y + 100, 22, 14, "raft1");
        tri(170, y + 96, 182, y + 98, 170, y + 104, "raft1");      // snuit
        tri(171, y + 95, 180, y + 96, 175, y + 92, "bone");         // tandjes
        circle(162, y + 103, 2.5f, "gold");                          // oog
        tri(156, y + 106, 150, y + 118, 160, y + 108, "raft1");     // hoorn
        tri(180, y + 97, 192, y + 95 + (float) Math.sin(time * 8) * 2, 182, y + 99, "flame-red"); // tong
        // Gekrulde staart achterop
        line(-6, y + 20, -14, y + 50, 6, "raft1");
        line(-14, y + 50, -6, y + 66, 6, "raft1");
        circle(-1, y + 64, 6, "raft1");
        circle(-1, y + 64, 2.5f, "wood-dark");

        // Schilden langs de reling
        for (int i = 0; i < 6; i++) {
            float o = 16 + i * 22;
            String c = i % 2 == 0 ? flagColor() : "sail-white";
            circle(o, y + 30, 10, "wood-dark");
            circle(o, y + 30, 8.5f, c);
            line(o - 6, y + 30, o + 6, y + 30, 2, i % 2 == 0 ? "sail-white" : flagColor());
            circle(o, y + 30, 3, "metal");
        }

        // Mast, ra en gestreept zeil dat bolt in de wind
        line(92, y + 26, 92, y + 205, 6, "wood-dark");
        line(50, y + 190, 134, y + 190, 4, "wood-dark");
        float billow = (float) Math.sin(time * 1.8f) * 4;
        for (int i = 0; i < 6; i++) {
            float o1 = 52 + i * 13.5f;
            float o2 = o1 + 13.5f;
            String c = i % 2 == 0 ? "sail-red" : "sail-white";
            polygon(new float[]{o1, y + 188, o2, y + 188, o2 + billow, y + 110, o1 + billow, y + 110}, c);
        }
        line(52 + billow, y + 110, 133 + billow, y + 110, 3, "wood-dark");
        // Touwen
        line(92, y + 205, 0, y + 22, 1, "wood-dark");
        line(92, y + 205, 150, y + 22, 1, "wood-dark");
        // Windvaan en vlag
        flag(92, y + 205, 26);
        circle(92, y + 208, 3, "gold");
    }

    // ==================================================================
    // PIRATENTIJD: galjoen
    // ==================================================================
    private static void drawGalleon() {
        GameApp.drawEllipseCentered(px(75), y - 16, 200, 14, "wave");

        // Boegspriet met fok (driehoekig zeil) voorop
        line(140, y + 36, 186, y + 64, 4, "wood-dark");
        tri(184, y + 62, 120, y + 52, 124, y + 160, "sail-white");
        line(124, y + 160, 186, y + 64, 1, "wood-dark");

        // Romp: hoge achterkant (kasteel)
        polygon(new float[]{-8, y + 36, 0, y - 6, 20, y - 22, 130, y - 22, 155, y + 4, 160, y + 36}, "raft2");
        polygon(new float[]{-8, y + 64, 40, y + 64, 40, y + 36, -8, y + 36}, "raft2");
        // Gouden sierlijsten
        line(-6, y + 62, 40, y + 62, 3, "gold");
        line(40, y + 36, 160, y + 36, 3, "gold");
        line(0, y + 2, 156, y + 2, 2.5f, "gold");
        line(10, y - 12, 140, y - 12, 1.5f, "wood-dark");
        // Kajuitramen achterop
        for (int i = 0; i < 3; i++) {
            rect(2 + i * 12, y + 44, 9, 10, "gold");
            rect(3.5f + i * 12, y + 45.5f, 6, 7, "window");
        }
        // Lantaarn
        line(-6, y + 64, -12, y + 74, 2, "outline");
        circle(-12, y + 70, 5, "outline");
        circle(-12, y + 70, 3.5f, (int) (time * 2) % 2 == 0 ? "gold" : "fire");
        // Kanonpoorten met kanonlopen
        for (int i = 0; i < 4; i++) {
            float o = 46 + i * 24;
            rect(o, y + 12, 12, 12, "outline");
            rect(o + 1.5f, y + 13.5f, 9, 9, "flame-red");
            line(o + 6, y + 18, o + 6 + 3, y + 18, 7, "cannonball");
        }
        // Anker aan de zijkant
        line(132, y + 30, 132, y + 8, 2.5f, "metal-dark");
        line(124, y + 10, 140, y + 10, 2.5f, "metal-dark");
        circle(132, y + 32, 3, "metal-dark");
        // Boegbeeld
        circle(158, y + 30, 5, "gold");

        // Twee masten met bolle zeilen, kraaiennest en touwen
        float billow = (float) Math.sin(time * 1.6f) * 4;
        drawGalleonMast(66, 210, billow, true);
        drawGalleonMast(118, 170, billow, false);
        line(66, y + 210, 118, y + 170, 1, "wood-dark");
        line(118, y + 170, 186, y + 64, 1, "wood-dark");
        line(66, y + 210, -8, y + 64, 1, "wood-dark");

        // Piratenvlag met doodshoofd achterop
        line(4, y + 64, 4, y + 120, 3, "wood-dark");
        float wave = (float) Math.sin(time * 5) * 2;
        polygon(new float[]{4, y + 118, 4, y + 96, -30, y + 98 + wave, -30, y + 120 + wave}, "cannonball");
        circle(-13, y + 110, 5, "bone");
        line(-20, y + 101, -6, y + 106, 2, "bone");
        line(-20, y + 106, -6, y + 101, 2, "bone");
        // Wimpel in teamkleur op de hoofdmast
        flag(66, y + 222, 28);
    }

    private static void drawGalleonMast(float o, float top, float billow, boolean crowsNest) {
        line(o, y + 36, o, y + top + 12, 6, "wood-dark");
        // Twee raas met zeilen
        float[][] sails = {{top - 20, top - 70, 30}, {top - 82, top - 140, 36}};
        for (float[] s : sails) {
            float sTop = y + s[0];
            float sBot = y + s[1];
            float half = s[2];
            line(o - half - 2, sTop, o + half + 2, sTop, 3, "wood-dark");
            polygon(new float[]{o - half, sTop, o + half, sTop, o + half + billow, sBot, o - half + billow, sBot}, "sail-white");
            GameApp.drawEllipseCentered(px(o + billow * 0.5f), (sTop + sBot) / 2, half * 1.6f, (sTop - sBot) * 0.35f, "cream");
            line(o - half + billow, sBot, o + half + billow, sBot, 2, "wood");
        }
        if (crowsNest) {
            rect(o - 10, y + top - 8, 20, 10, "wood");
            rect(o - 10, y + top - 8, 20, 2.5f, "wood-dark");
        }
    }

    // ==================================================================
    // ONDERZEEERTIJD: onderzeeer
    // ==================================================================
    private static void drawSubmarine() {
        GameApp.drawEllipseCentered(px(75), y - 12, 200, 12, "wave");

        // Draaiende schroef achteraan met beschermring
        float spin = Math.abs((float) Math.sin(time * 12)) * 26 + 4;
        line(-6, y + 8, -18, y + 8, 6, "metal-dark");
        GameApp.drawEllipseCentered(px(-20), y + 8, 6, spin, "metal-dark");
        GameApp.drawEllipseCentered(px(-20), y + 8, 10, 32, "metal");
        GameApp.drawEllipseCentered(px(-20), y + 8, 5, 26, "metal-dark");
        // Staartvinnen
        tri(-4, y + 14, 14, y + 14, -10, y + 32, "metal-dark");
        tri(-4, y + 2, 14, y + 2, -10, y - 16, "metal-dark");

        // Romp: lange capsule met donkere onderkant
        GameApp.drawEllipseCentered(px(78), y + 10, 186, 64, "metal");
        GameApp.drawEllipseCentered(px(78), y - 6, 170, 30, "metal-dark");
        // Paneelnaden en klinknagels
        for (int i = 0; i < 6; i++) {
            float o = 12 + i * 26;
            line(o, y - 14, o, y + 38, 1.2f, "metal-dark");
            circle(o + 4, y + 30, 1.3f, "metal-dark");
            circle(o + 4, y + 22, 1.3f, "metal-dark");
        }
        // Teamstreep en ramen met licht
        line(-4, y + 4, 160, y + 4, 4, flagColor());
        for (int i = 0; i < 5; i++) {
            float o = 22 + i * 26;
            circle(o, y + 16, 8, "outline");
            circle(o, y + 16, 6, "window");
            circle(o - 2, y + 18, 2, "white");
        }
        // Torpedobuizen voorop
        circle(164, y + 14, 5, "outline");
        circle(164, y + 2, 5, "outline");
        // Duikroer voorop
        tri(138, y + 30, 158, y + 30, 132, y + 40, "metal-dark");

        // Reling op het dek
        line(20, y + 44, 140, y + 44, 1.5f, "metal-dark");
        for (int i = 0; i < 7; i++) {
            line(20 + i * 20, y + 38, 20 + i * 20, y + 44, 1.5f, "metal-dark");
        }

        // Toren met ramen
        polygon(new float[]{44, y + 38, 104, y + 38, 98, y + 92, 54, y + 92}, "metal");
        rect(56, y + 86, 40, 6, "metal-dark");
        for (int i = 0; i < 3; i++) {
            rect(60 + i * 12, y + 70, 8, 8, "window");
        }
        line(46, y + 60, 102, y + 60, 3, flagColor());
        // Duikroeren aan de toren
        tri(102, y + 56, 120, y + 54, 102, y + 50, "metal-dark");
        // Periscoop (gaat een beetje op en neer)
        float scope = (float) Math.sin(time * 0.7f) * 8;
        line(66, y + 92, 66, y + 128 + scope, 4, "metal-dark");
        line(66, y + 128 + scope, 76, y + 128 + scope, 4, "metal-dark");
        rect(74, y + 125 + scope, 3, 6, "window");
        // Draaiende radar
        line(88, y + 92, 88, y + 116, 2.5f, "metal-dark");
        float radarW = 4 + Math.abs((float) Math.cos(time * 2.5f)) * 24;
        GameApp.drawEllipseCentered(px(88), y + 118, radarW, 6, "metal-light");
        // Antenne met knipperlicht
        line(98, y + 92, 102, y + 140, 1.5f, "metal-dark");
        circle(102, y + 141, 3, (int) (time * 2) % 2 == 0 ? "torpedo" : "metal-dark");
        // Vlaggetje op de toren
        line(56, y + 92, 56, y + 122, 2, "metal-dark");
        flag(56, y + 122, 22);

        // Luchtbelletjes
        for (int i = 0; i < 3; i++) {
            float tt = (time * 0.8f + i / 3f) % 1f;
            circle(-24 + i * 4, y - 10 + tt * 40, 2 + i, "wave");
        }
    }
}
