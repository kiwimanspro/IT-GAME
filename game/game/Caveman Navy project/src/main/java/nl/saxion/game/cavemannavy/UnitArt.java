package nl.saxion.game.cavemannavy;

import nl.saxion.gameapp.GameApp;

import static nl.saxion.game.cavemannavy.Drawing.thickLine;
import static nl.saxion.game.cavemannavy.Drawing.triangle;

/**
 * Tekent de troepen. Elk tijdperk heeft eigen poppetjes en een eigen bootje:
 *  - Steentijd:      holbewoners op een boomstam (knots, steen, reuzenknots)
 *  - Vikingtijd:     vikingen in een langschip-bootje (helm met hoorns, bijlen, berenvel)
 *  - Piratentijd:    piraten in een roeiboot (bandana, driekante hoed, kanonsloep)
 *  - Onderzeeertijd: duiker, speedboot met torpedo en een mini-onderzeeer
 *
 * De speler heeft warme kleuren en een gele band, de computer grijsblauwe kleuren en een rode band.
 * Alles schaalt mee met de grootte van de troep (s = 1 bij grootte 32).
 */
public class UnitArt {

    public static void draw(Unit u, boolean isPlayer, float time) {
        int d = isPlayer ? 1 : -1;
        float s = u.type.size / 32f;
        float x = u.x;
        float y = Drawing.WATER_Y + (float) Math.sin(time * 3 + u.bobTime) * 3;

        // Aanvalsanimatie: 1 = net aangevallen, zakt in 0,3 seconde terug naar 0
        float swing = 0;
        if (u.attacking) {
            float since = u.type.attackInterval - u.attackTimer;
            if (since < 0.3f) {
                swing = 1 - since / 0.3f;
            }
        }

        Look look = new Look(isPlayer, u.type);

        switch (u.era) {
            case 0 -> drawStoneAge(u.type.kind, x, y, s, d, swing, look);
            case 1 -> drawViking(u.type.kind, x, y, s, d, swing, look);
            case 2 -> drawPirate(u.type.kind, x, y, s, d, swing, look, time);
            default -> drawModern(u.type.kind, x, y, s, d, swing, look, time);
        }

        // Levensbalk (alleen als de troep geraakt is)
        if (u.hp < u.type.maxHp) {
            float barW = u.type.size + 6;
            float barY = Drawing.WATER_Y + u.type.size * 1.55f + 8;
            GameApp.drawRect(x - barW / 2, barY, barW, 5, "hp-bg");
            GameApp.drawRect(x - barW / 2, barY, barW * Math.max(0, u.hp / u.type.maxHp), 5,
                    isPlayer ? "hp-green" : "hp-red");
        }
    }

    /** Kleuren voor speler of computer. */
    private static class Look {
        final String outfit;  // hoofdkleur kleding
        final String accent;  // teamkleur (geel of rood)
        final String dark;    // donkere variant

        Look(boolean isPlayer, UnitType type) {
            if (isPlayer) {
                outfit = type.color;
                accent = "player-band";
                dark = "wood-dark";
            } else {
                outfit = type.kind == UnitType.TANK ? "enemy-body-dark" : "enemy-body";
                accent = "enemy-band";
                dark = "enemy-body-dark";
            }
        }
    }

    // ==================================================================
    // Bouwstenen: lijf, hoofd, armen
    // ==================================================================

    private static float cosD(float a) {
        return (float) Math.cos(Math.toRadians(a));
    }

    private static float sinD(float a) {
        return (float) Math.sin(Math.toRadians(a));
    }

    /** Arm van de schouder in een hoek (0 = recht vooruit, 90 = omhoog). Geeft de hand terug. */
    private static float[] arm(float sx, float sy, float angle, float len, float s, int d, String color) {
        float hx = sx + d * cosD(angle) * len * s;
        float hy = sy + sinD(angle) * len * s;
        thickLine(sx, sy, hx, hy, 4.5f * s, color);
        GameApp.drawCircle(hx, hy, 2.6f * s, "skin");
        return new float[]{hx, hy};
    }

    /** Lijf (rechthoek met ronde hoeken). by = onderkant van het lijf. */
    private static void torso(float x, float by, float s, String color) {
        GameApp.drawRoundedRect(x - 9 * s, by, 18 * s, 22 * s, 5 * s, color);
    }

    /** Hoofd met oog en neus. Geeft het midden van het hoofd terug. */
    private static float[] head(float x, float by, float s, int d) {
        float hx = x + d * s;
        float hy = by + 29 * s;
        GameApp.drawCircle(hx, hy, 8 * s, "skin");
        GameApp.drawCircle(hx + d * 7.5f * s, hy - 0.5f * s, 2.4f * s, "skin-shade");
        GameApp.drawCircle(hx + d * 3.5f * s, hy + 1.5f * s, 1.5f * s, "outline");
        return new float[]{hx, hy};
    }

    /** Punt langs een richting: vanaf (px,py), afstand dist, hoek angle. */
    private static float px(float x, float angle, float dist, float s, int d) {
        return x + d * cosD(angle) * dist * s;
    }

    private static float py(float y, float angle, float dist, float s) {
        return y + sinD(angle) * dist * s;
    }

    // ==================================================================
    // STEENTIJD
    // ==================================================================
    private static void drawStoneAge(int kind, float x, float y, float s, int d, float swing, Look look) {
        // Boomstam
        GameApp.drawRoundedRect(x - 20 * s, y - 9 * s, 40 * s, 14 * s, 7 * s, "wood");
        thickLine(x - 14 * s, y - 2 * s, x + 10 * s, y - 2 * s, 1.5f * s, "wood-dark");
        GameApp.drawCircle(x + d * 20 * s, y - 2 * s, 7 * s, "wood-light");
        GameApp.drawCircle(x + d * 20 * s, y - 2 * s, 3.5f * s, "wood");

        float by = y + 12 * s; // onderkant van het lijf (hij staat op de stam)
        // Benen
        thickLine(x - 4 * s, by + 2 * s, x - 5 * s, y + 4 * s, 4.5f * s, "skin");
        thickLine(x + 4 * s, by + 2 * s, x + 5 * s, y + 4 * s, 4.5f * s, "skin");

        // Achterste arm
        float bsx = x - d * 4 * s;
        float sy = by + 17 * s;
        if (kind == UnitType.TANK) {
            arm(bsx, sy, -50, 10, s, d, "skin");
        } else {
            arm(bsx, sy, -70, 9, s, d, "skin");
        }

        // Lijf van vacht met gerafelde zoom en vlekken
        torso(x, by, s, look.outfit);
        for (int i = -1; i <= 1; i++) {
            float tx = x + i * 6 * s;
            triangle(tx - 3 * s, by + 1, tx + 3 * s, by + 1, tx, by - 4 * s, look.outfit);
        }
        GameApp.drawCircle(x - 3 * s, by + 14 * s, 2 * s, "wood-dark");
        GameApp.drawCircle(x + 4 * s, by + 7 * s, 1.6f * s, "wood-dark");
        GameApp.drawCircle(x - 5 * s, by + 5 * s, 1.3f * s, "wood-dark");
        // Teamband om het middel
        GameApp.drawRect(x - 9 * s, by + 9 * s, 18 * s, 3 * s, look.accent);

        if (kind == UnitType.TANK) {
            // Botten-ketting
            for (int i = -2; i <= 2; i++) {
                GameApp.drawCircle(x + i * 3.5f * s, by + 18 * s - Math.abs(i) * s, 1.6f * s, "bone");
            }
        }

        // Hoofd met wild haar en een dikke wenkbrauw
        float[] h = head(x, by, s, d);
        GameApp.drawEllipseCentered(h[0] - d * s, h[1] + 5 * s, 18 * s, 9 * s, "hair");
        for (int i = -1; i <= 1; i++) {
            float hx = h[0] + i * 4.5f * s;
            triangle(hx - 3 * s, h[1] + 8 * s, hx + 3 * s, h[1] + 8 * s, hx + i * 2 * s, h[1] + 13 * s, "hair");
        }
        thickLine(h[0] + d * 1 * s, h[1] + 4 * s, h[0] + d * 6.5f * s, h[1] + 3.5f * s, 2 * s, "hair");
        if (kind == UnitType.TANK) {
            GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 6 * s, 14 * s, 9 * s, "hair");
        }
        if (kind == UnitType.RANGED) {
            // Hoofdband met veer
            GameApp.drawRect(h[0] - 8 * s, h[1] + 2.5f * s, 16 * s, 2.5f * s, look.accent);
            triangle(h[0] - d * 7 * s, h[1] + 4 * s, h[0] - d * 4 * s, h[1] + 4 * s, h[0] - d * 9 * s, h[1] + 17 * s, "sail-white");
        }

        // Voorste arm met wapen
        float fsx = x + d * 5 * s;
        switch (kind) {
            case UnitType.MELEE -> {
                float angle = 75 - 110 * swing;
                float[] hand = arm(fsx, sy, angle, 10, s, d, "skin");
                club(hand[0], hand[1], angle, s, d, 18, 4, 5, false);
            }
            case UnitType.RANGED -> {
                // Zak met stenen op de heup
                GameApp.drawEllipseCentered(x - d * 7 * s, by + 4 * s, 7 * s, 8 * s, "wood");
                float angle = 20 + 130 * (1 - swing);
                float[] hand = arm(fsx, sy, angle, 10, s, d, "skin");
                if (swing < 0.3f) {
                    GameApp.drawCircle(hand[0], hand[1] + 2 * s, 3.5f * s, "stone");
                }
            }
            default -> {
                float angle = 80 - 120 * swing;
                float[] hand = arm(fsx, sy, angle, 11, s, d, "skin");
                club(hand[0], hand[1], angle, s, d, 22, 6, 8, true);
            }
        }
    }

    /** Knots: steel met een knobbel, eventueel met botten-stekels. */
    private static void club(float hx, float hy, float angle, float s, int d, float len, float width,
                             float headR, boolean spikes) {
        float ex = px(hx, angle, len, s, d);
        float ey = py(hy, angle, len, s);
        thickLine(px(hx, angle, -3, s, d), py(hy, angle, -3, s), ex, ey, width * s, "wood");
        GameApp.drawCircle(ex, ey, headR * s, spikes ? "wood-dark" : "wood-light");
        GameApp.drawCircle(ex - 2 * s, ey + 1 * s, 1.2f * s, "wood-dark");
        if (spikes) {
            for (int i = 0; i < 5; i++) {
                float a = angle - 80 + i * 40;
                float bx = px(ex, a, headR - 1, s, d);
                float byy = py(ey, a, headR - 1, s);
                float tx = px(ex, a, headR + 5, s, d);
                float ty = py(ey, a, headR + 5, s);
                thickLine(bx, byy, tx, ty, 2.5f * s, "bone");
            }
        }
    }

    // ==================================================================
    // VIKINGTIJD
    // ==================================================================
    private static void drawViking(int kind, float x, float y, float s, int d, float swing, Look look) {
        float by = y - 2 * s; // zit in het bootje
        float sy = by + 17 * s;

        // Rond schild op de rug (achterste arm)
        if (kind == UnitType.MELEE) {
            GameApp.drawCircle(x - d * 7 * s, by + 12 * s, 11 * s, "wood-dark");
            GameApp.drawCircle(x - d * 7 * s, by + 12 * s, 9.5f * s, look.accent);
            thickLine(x - d * 7 * s, by + 3 * s, x - d * 7 * s, by + 21 * s, 2.5f * s, "wood-dark");
            GameApp.drawCircle(x - d * 7 * s, by + 12 * s, 3 * s, "metal");
        } else {
            arm(x - d * 4 * s, sy, -60, 9, s, d, kind == UnitType.TANK ? "skin" : look.outfit);
        }

        if (kind == UnitType.TANK) {
            // Berserker: blote borst met riem en berenvel-cape
            GameApp.drawEllipseCentered(x - d * 3 * s, by + 14 * s, 22 * s, 26 * s, "body-brown");
            torso(x, by, s, "skin");
            thickLine(x - 8 * s, by + 18 * s, x + 8 * s, by + 4 * s, 3 * s, "wood-dark");
            GameApp.drawRect(x - 9 * s, by + 4 * s, 18 * s, 3.5f * s, look.accent);
        } else {
            torso(x, by, s, look.outfit);
            // Riem met gouden gesp
            GameApp.drawRect(x - 9 * s, by + 6 * s, 18 * s, 3.5f * s, "wood-dark");
            GameApp.drawRect(x - 2 * s, by + 5.5f * s, 4 * s, 4.5f * s, "gold");
            // Bontkraag
            GameApp.drawEllipseCentered(x, by + 21 * s, 20 * s, 7 * s, kind == UnitType.RANGED ? "body-brown" : "bone");
            GameApp.drawRect(x - 9 * s, by + 13 * s, 18 * s, 2.5f * s, look.accent);
        }

        float[] h = head(x, by, s, d);
        switch (kind) {
            case UnitType.MELEE -> {
                // Lange blonde baard met vlecht
                GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 5 * s, 15 * s, 12 * s, "beard-blond");
                thickLine(h[0] + d * 2 * s, h[1] - 9 * s, h[0] + d * 3 * s, h[1] - 16 * s, 3 * s, "beard-blond");
                // Helm met hoorns
                GameApp.drawEllipseCentered(h[0], h[1] + 4 * s, 18 * s, 13 * s, "metal");
                GameApp.drawRect(h[0] - 9 * s, h[1] + 2 * s, 18 * s, 2.5f * s, "metal-dark");
                GameApp.drawRect(h[0] + d * 4 * s - 1 * s, h[1] - 3 * s, 2 * s, 6 * s, "metal-dark");
                triangle(h[0] - 8 * s, h[1] + 5 * s, h[0] - 5 * s, h[1] + 8 * s, h[0] - 14 * s, h[1] + 17 * s, "bone");
                triangle(h[0] + 8 * s, h[1] + 5 * s, h[0] + 5 * s, h[1] + 8 * s, h[0] + 14 * s, h[1] + 17 * s, "bone");
                // Bijl
                float angle = 80 - 115 * swing;
                float[] hand = arm(x + d * 5 * s, sy, angle, 10, s, d, look.outfit);
                axe(hand[0], hand[1], angle, s, d, 16, false);
            }
            case UnitType.RANGED -> {
                // Rode baard en leren muts
                GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 5 * s, 13 * s, 9 * s, "beard-red");
                GameApp.drawEllipseCentered(h[0], h[1] + 5 * s, 17 * s, 9 * s, "wood");
                GameApp.drawRect(h[0] - 8.5f * s, h[1] + 2.5f * s, 17 * s, 2 * s, "wood-dark");
                // Werpbijl: zwaait van achter naar voren
                float angle = 20 + 130 * (1 - swing);
                float[] hand = arm(x + d * 5 * s, sy, angle, 10, s, d, look.outfit);
                if (swing < 0.3f) {
                    axe(hand[0], hand[1], angle, s * 0.7f, d, 10, false);
                }
            }
            default -> {
                // Berenvel-kap met oren en blauwe oorlogsverf
                thickLine(h[0] - 3 * s, h[1] + 1.5f * s, h[0] + d * 8 * s, h[1] + 1.5f * s, 2.2f * s, "paint-blue");
                GameApp.drawEllipseCentered(h[0] - d * 1 * s, h[1] + 5 * s, 20 * s, 12 * s, "body-brown");
                GameApp.drawCircle(h[0] - 6 * s, h[1] + 10 * s, 3 * s, "body-brown");
                GameApp.drawCircle(h[0] + 6 * s, h[1] + 10 * s, 3 * s, "body-brown");
                GameApp.drawCircle(h[0] + d * 7 * s, h[1] + 5 * s, 1.4f * s, "outline");
                GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 6 * s, 12 * s, 8 * s, "beard-red");
                // Grote dubbele bijl met twee handen
                float angle = 85 - 125 * swing;
                arm(x - d * 3 * s, sy, angle - 10, 9, s, d, "skin");
                float[] hand = arm(x + d * 5 * s, sy, angle, 10, s, d, "skin");
                axe(hand[0], hand[1], angle, s, d, 24, true);
            }
        }

        // Langschip-bootje met schildjes (over het onderlijf heen)
        GameApp.drawEllipseCentered(x, y - 2 * s, 50 * s, 18 * s, "raft1");
        GameApp.drawRect(x - 23 * s, y - 2 * s, 46 * s, 7 * s, "raft1");
        for (int i = -1; i <= 1; i++) {
            GameApp.drawCircle(x + i * 13 * s, y + 2 * s, 5 * s, i == 0 ? "gold" : look.accent);
            GameApp.drawCircle(x + i * 13 * s, y + 2 * s, 1.5f * s, "metal");
        }
        thickLine(x + d * 22 * s, y, x + d * 27 * s, y + 12 * s, 4 * s, "raft1");
        GameApp.drawCircle(x + d * 27 * s, y + 13 * s, 3.5f * s, "raft1");
        GameApp.drawCircle(x + d * 28.5f * s, y + 14 * s, 1 * s, "gold");
    }

    /** Bijl: steel met een metalen blad (of twee bladen). */
    private static void axe(float hx, float hy, float angle, float s, int d, float len, boolean doubleBlade) {
        float ex = px(hx, angle, len, s, d);
        float ey = py(hy, angle, len, s);
        thickLine(px(hx, angle, -3, s, d), py(hy, angle, -3, s), ex, ey, 2.8f * s, "wood");
        // Blad loodrecht op de steel, naar voren
        float bladeA = angle - 90;
        float bx = px(ex, bladeA, 9, s, d);
        float byy = py(ey, bladeA, 9, s);
        float b1x = px(bx, angle, 5, s, d);
        float b1y = py(byy, angle, 5, s);
        float b2x = px(bx, angle, -5, s, d);
        float b2y = py(byy, angle, -5, s);
        triangle(ex, ey, b1x, b1y, b2x, b2y, "metal-light");
        if (doubleBlade) {
            float cx = px(ex, bladeA + 180, 9, s, d);
            float cy = py(ey, bladeA + 180, 9, s);
            triangle(ex, ey, px(cx, angle, 5, s, d), py(cy, angle, 5, s),
                    px(cx, angle, -5, s, d), py(cy, angle, -5, s), "metal-light");
        }
    }

    // ==================================================================
    // PIRATENTIJD
    // ==================================================================
    private static void drawPirate(int kind, float x, float y, float s, int d, float swing, Look look, float time) {
        if (kind == UnitType.TANK) {
            drawCannonBoat(x, y, s, d, swing, look);
            return;
        }
        float by = y - 2 * s;
        float sy = by + 17 * s;

        if (kind == UnitType.MELEE) {
            arm(x - d * 4 * s, sy, -55, 9, s, d, "sail-white");
            // Gestreept shirt
            torso(x, by, s, "sail-white");
            for (int i = 0; i < 4; i++) {
                GameApp.drawRect(x - 9 * s, by + (3 + i * 5) * s, 18 * s, 2.3f * s, look.outfit);
            }
            float[] h = head(x, by, s, d);
            // Stoppelbaard en gouden oorbel
            GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 5 * s, 12 * s, 6 * s, "skin-shade");
            GameApp.drawCircle(h[0] - d * 2 * s, h[1] - 2 * s, 1.5f * s, "gold");
            // Bandana met knoop
            GameApp.drawEllipseCentered(h[0], h[1] + 5 * s, 18 * s, 9 * s, look.accent);
            triangle(h[0] - d * 8 * s, h[1] + 4 * s, h[0] - d * 14 * s, h[1] + 1 * s, h[0] - d * 12 * s, h[1] + 7 * s, look.accent);
            // Kromzwaard (sabel)
            float angle = 70 - 110 * swing;
            float[] hand = arm(x + d * 5 * s, sy, angle, 10, s, d, "sail-white");
            GameApp.drawEllipseCentered(hand[0], hand[1], 6 * s, 6 * s, "gold");
            float mx = px(hand[0], angle, 10, s, d);
            float my = py(hand[1], angle, 10, s);
            float tx = px(mx, angle - 25, 9, s, d);
            float ty = py(my, angle - 25, 9, s);
            thickLine(hand[0], hand[1], mx, my, 3 * s, "metal-light");
            thickLine(mx, my, tx, ty, 2.5f * s, "metal-light");
        } else {
            // Musketier met lange jas en driekante hoed
            arm(x - d * 4 * s, sy, -20, 9, s, d, look.outfit);
            torso(x, by, s, look.outfit);
            GameApp.drawRect(x - 9 * s, by + 8 * s, 18 * s, 3 * s, "wood-dark");
            for (int i = 0; i < 3; i++) {
                GameApp.drawCircle(x + d * 3 * s, by + (5 + i * 6) * s, 1.3f * s, "gold");
            }
            GameApp.drawRect(x - 9 * s, by + 17 * s, 18 * s, 2 * s, look.accent);
            float[] h = head(x, by, s, d);
            GameApp.drawEllipseCentered(h[0] + d * 2 * s, h[1] - 5 * s, 11 * s, 6 * s, "hair");
            // Driekante hoed
            GameApp.drawEllipseCentered(h[0], h[1] + 6 * s, 24 * s, 6 * s, "cannonball");
            triangle(h[0] - 9 * s, h[1] + 6 * s, h[0] + 9 * s, h[1] + 6 * s, h[0], h[1] + 15 * s, "cannonball");
            GameApp.drawRect(h[0] - 11 * s, h[1] + 5 * s, 22 * s, 1.5f * s, "gold");
            // Musket vooruit gericht
            float recoil = swing * 3 * s;
            float gx = x + d * 4 * s - d * recoil;
            float gy = by + 15 * s;
            thickLine(gx - d * 6 * s, gy - 2 * s, gx + d * 12 * s, gy, 4 * s, "wood");
            thickLine(gx + d * 10 * s, gy, gx + d * 28 * s, gy + 1 * s, 2.2f * s, "metal-dark");
            arm(x + d * 5 * s, sy, -25, 9, s, d, look.outfit);
            if (swing > 0.5f) {
                // Mondingsvuur en rook
                float fx = gx + d * 29 * s;
                triangle(fx, gy + 4 * s, fx, gy - 2 * s, fx + d * 9 * s, gy + 1 * s, "fire");
                GameApp.drawCircle(fx + d * 4 * s, gy + 7 * s, 4 * s, "smoke");
            }
        }

        // Roeiboot met gouden streep en een roeispaan
        GameApp.drawRoundedRect(x - 22 * s, y - 10 * s, 44 * s, 16 * s, 6 * s, "raft2");
        GameApp.drawRect(x - 22 * s, y + 1 * s, 44 * s, 2.5f * s, "gold");
        float oar = (float) Math.sin(time * 4) * 4;
        thickLine(x - d * 6 * s, y + 6 * s, x - d * (24 + oar) * s, y - 14 * s, 2.5f * s, "wood-light");
        GameApp.drawEllipseCentered(x - d * (25 + oar) * s, y - 16 * s, 5 * s, 9 * s, "wood-light");
    }

    /** Kanonsloep: grotere boot met een kanon en een piraat met ooglapje. */
    private static void drawCannonBoat(float x, float y, float s, int d, float swing, Look look) {
        // Masttje met zwarte vlag achterop
        thickLine(x - d * 20 * s, y, x - d * 20 * s, y + 34 * s, 2.5f * s, "wood-dark");
        GameApp.drawRect(Math.min(x - d * 20 * s, x - d * 32 * s), y + 25 * s, 12 * s, 8 * s, "cannonball");
        GameApp.drawCircle(x - d * 26 * s, y + 29 * s, 1.8f * s, "bone");

        // Kanonnier met ooglapje en bandana
        float gx = x - d * 9 * s;
        float gs = s * 0.75f;
        float gby = y + 2 * s;
        torso(gx, gby, gs, look.outfit);
        float[] h = head(gx, gby, gs, d);
        GameApp.drawEllipseCentered(h[0], h[1] + 4 * gs, 18 * gs, 9 * gs, look.accent);
        GameApp.drawCircle(h[0] + d * 3.5f * gs, h[1] + 1.5f * gs, 2.4f * gs, "cannonball");
        thickLine(h[0] - 7 * gs, h[1] + 4 * gs, h[0] + 7 * gs, h[1] + 1 * gs, 1 * gs, "cannonball");
        arm(gx + d * 4 * gs, gby + 16 * gs, -10, 11, gs, d, look.outfit);

        // Kanon (schiet terug bij een schot)
        float recoil = swing * 5 * s;
        float bx = x + d * (2 * s - recoil);
        float cy = y + 12 * s;
        GameApp.drawRect(x + d * 4 * s - 7 * s, y + 4 * s, 14 * s, 6 * s, "wood-dark");
        thickLine(bx, cy, bx + d * 22 * s, cy + 4 * s, 9 * s, "cannonball");
        GameApp.drawCircle(bx, cy, 5 * s, "cannonball");
        GameApp.drawCircle(bx + d * 22 * s, cy + 4 * s, 5.5f * s, "cannonball");
        thickLine(bx + d * 6 * s, cy - 3 * s, bx + d * 6 * s, cy + 5 * s, 2 * s, "gold");
        if (swing > 0.4f) {
            float fx = bx + d * 27 * s;
            GameApp.drawCircle(fx, cy + 6 * s, 7 * s * swing, "smoke");
            GameApp.drawCircle(fx + d * 6 * s, cy + 9 * s, 5 * s * swing, "smoke");
        }

        // Romp
        GameApp.drawRoundedRect(x - 28 * s, y - 12 * s, 56 * s, 20 * s, 8 * s, "raft2");
        GameApp.drawRect(x - 28 * s, y + 2 * s, 56 * s, 3 * s, "gold");
        GameApp.drawCircle(x - 10 * s, y - 3 * s, 2.5f * s, "outline");
        GameApp.drawCircle(x + 10 * s, y - 3 * s, 2.5f * s, "outline");
        GameApp.drawRect(x - 28 * s, y - 6 * s, 56 * s, 2 * s, look.accent);
    }

    // ==================================================================
    // ONDERZEEERTIJD
    // ==================================================================
    private static void drawModern(int kind, float x, float y, float s, int d, float swing, Look look, float time) {
        switch (kind) {
            case UnitType.MELEE -> drawDiver(x, y, s, d, swing, look);
            case UnitType.RANGED -> drawTorpedoBoat(x, y, s, d, swing, look, time);
            default -> drawMiniSub(x, y, s, d, swing, look, time);
        }
    }

    private static void drawDiver(float x, float y, float s, int d, float swing, Look look) {
        float by = y - 2 * s;
        float sy = by + 17 * s;
        // Luchtfles op de rug met slang
        GameApp.drawRoundedRect(x - d * 11 * s - 3.5f * s, by + 3 * s, 7 * s, 18 * s, 3.5f * s, "body-yellow");
        thickLine(x - d * 11 * s, by + 21 * s, x - d * 3 * s, by + 30 * s, 2 * s, "outline");
        arm(x - d * 4 * s, sy, -60, 9, s, d, "wetsuit");
        // Duikpak met teamstreep
        torso(x, by, s, "wetsuit");
        GameApp.drawRect(x - 9 * s, by + 12 * s, 18 * s, 3 * s, look.accent);
        // Koperen duikhelm met raampje en boutjes
        float hx = x + d * s;
        float hy = by + 29 * s;
        GameApp.drawCircle(hx, hy, 10 * s, "brass");
        GameApp.drawCircle(hx + d * 3 * s, hy, 6 * s, "outline");
        GameApp.drawCircle(hx + d * 3 * s, hy, 5 * s, "window");
        GameApp.drawCircle(hx + d * 4.5f * s, hy + 1 * s, 1.3f * s, "outline");
        for (int i = 0; i < 4; i++) {
            float a = 45 + i * 90;
            GameApp.drawCircle(px(hx + d * 3 * s, a, 7.5f, s, d), py(hy, a, 7.5f, s), 1.1f * s, "gold");
        }
        GameApp.drawRect(hx - 6 * s, hy - 11 * s, 12 * s, 3 * s, "brass");
        // Harpoen: steekt naar voren
        float thrust = swing * 8 * s;
        float[] hand = arm(x + d * 5 * s, sy, 5, 9, s, d, "wetsuit");
        float sx = hand[0] - d * 6 * s + d * thrust;
        float ex = hand[0] + d * 20 * s + d * thrust;
        thickLine(sx, hand[1], ex, hand[1] + 1 * s, 2.5f * s, "metal-dark");
        triangle(ex, hand[1] - 3 * s, ex, hand[1] + 5 * s, ex + d * 7 * s, hand[1] + 1 * s, "metal-light");

        // Rubberboot met motortje
        GameApp.drawRoundedRect(x - 22 * s, y - 9 * s, 44 * s, 15 * s, 7.5f * s, "metal");
        GameApp.drawRect(x - 18 * s, y - 3 * s, 36 * s, 2.5f * s, look.accent);
        GameApp.drawRect(x - d * 24 * s - 3 * s, y - 6 * s, 6 * s, 12 * s, "metal-dark");
    }

    private static void drawTorpedoBoat(float x, float y, float s, int d, float swing, Look look, float time) {
        // Kielzog
        GameApp.drawEllipseCentered(x - d * 30 * s, y - 6 * s, 14 * s, 4 * s, "wave");
        // Stuurhuis met voorruit
        GameApp.drawRoundedRect(x - d * 4 * s - 9 * s, y + 4 * s, 18 * s, 14 * s, 4 * s, "metal-light");
        GameApp.drawRect(x + d * 2 * s - (d > 0 ? 0 : 4 * s), y + 9 * s, 4 * s, 7 * s, "window");
        // Matroos met witte pet
        float hx = x - d * 6 * s;
        float hy = y + 24 * s;
        GameApp.drawCircle(hx, hy, 6 * s, "skin");
        GameApp.drawCircle(hx + d * 2.5f * s, hy + 1 * s, 1.2f * s, "outline");
        GameApp.drawEllipseCentered(hx, hy + 4 * s, 13 * s, 5 * s, "white");
        GameApp.drawRect(hx - 6.5f * s, hy + 2.5f * s, 13 * s, 1.5f * s, "cannonball");
        // Antenne
        thickLine(x - d * 12 * s, y + 6 * s, x - d * 14 * s, y + 26 * s, 1.2f * s, "metal-dark");
        // Torpedo onder de boeg (weg net na het schieten)
        if (swing < 0.2f) {
            GameApp.drawRoundedRect(x - 10 * s, y - 13 * s, 26 * s, 6 * s, 3 * s, "torpedo");
        }
        // Romp met puntige neus
        GameApp.drawRoundedRect(x - 24 * s, y - 9 * s, 44 * s, 14 * s, 6 * s, "metal");
        float nose = x + d * 20 * s;
        triangle(nose, y - 9 * s, nose, y + 5 * s, nose + d * 10 * s, y + 5 * s, "metal");
        GameApp.drawRect(x - 24 * s, y - 2 * s, 44 * s, 2.5f * s, look.accent);
        GameApp.drawCircle(x - d * 10 * s, y + 0.5f * s, 1.8f * s, "outline");
    }

    private static void drawMiniSub(float x, float y, float s, int d, float swing, Look look, float time) {
        String hull = look.outfit;
        float cy = y + 4 * s;
        // Periscoop
        thickLine(x - d * 2 * s, cy + 18 * s, x - d * 2 * s, cy + 32 * s, 2.5f * s, "metal-dark");
        thickLine(x - d * 2 * s, cy + 32 * s, x + d * 4 * s, cy + 32 * s, 2.5f * s, "metal-dark");
        // Torentje
        GameApp.drawRoundedRect(x - d * 8 * s - 8 * s, cy + 8 * s, 16 * s, 14 * s, 5 * s, hull);
        GameApp.drawRect(x - d * 8 * s - 8 * s, cy + 15 * s, 16 * s, 2.5f * s, look.accent);
        // Romp
        GameApp.drawEllipseCentered(x, cy, 58 * s, 26 * s, hull);
        GameApp.drawEllipseCentered(x, cy - 6 * s, 50 * s, 10 * s, "metal-dark");
        // Ramen, in het middelste zit de piloot
        for (int i = -1; i <= 1; i++) {
            float wx = x + d * i * 12 * s;
            GameApp.drawCircle(wx, cy + 2 * s, 5 * s, "outline");
            GameApp.drawCircle(wx, cy + 2 * s, 4 * s, "window");
        }
        GameApp.drawCircle(x, cy + 1.5f * s, 2.6f * s, "skin");
        GameApp.drawCircle(x + d * 1 * s, cy + 2 * s, 0.8f * s, "outline");
        // Torpedobuis vooraan (licht op bij een schot)
        GameApp.drawCircle(x + d * 27 * s, cy - 1 * s, 4 * s, swing > 0.5f ? "fire" : "metal-dark");
        // Draaiende schroef achteraan
        float spin = Math.abs((float) Math.sin(time * 14)) * 12 * s + 2 * s;
        GameApp.drawRect(x - d * 30 * s - 2 * s, cy - 2 * s, 4 * s, 4 * s, "metal-dark");
        GameApp.drawEllipseCentered(x - d * 33 * s, cy, 4 * s, spin, "metal-dark");
        // Bubbeltjes
        float b = (time * 1.5f) % 1;
        GameApp.drawCircle(x - d * 36 * s, cy + b * 16 * s, 1.8f * s, "wave");
    }
}
