package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import nl.saxion.gameapp.GameApp;

/**
 * Tekent alles met simpele vormen (rechthoeken, cirkels, ellipsen).
 * Later kunnen jullie dit vervangen door echte plaatjes met GameApp.addTexture / drawTexture.
 *
 * Let op: alle methoden hier moeten aangeroepen worden tussen
 * GameApp.startShapeRenderingFilled() en GameApp.endShapeRendering().
 */
public class Drawing {
    public static final float WORLD_WIDTH = 1280;
    public static final float WORLD_HEIGHT = 720;
    public static final float HUD_HEIGHT = 110;   // hoogte van de knoppenbalk onderin
    public static final float WATER_Y = 235;      // hoogte waarop de troepen drijven
    public static final float SEA_TOP = 245;      // bovenkant van de zee (dichtbij)
    public static final float FAR_SEA_TOP = 295;  // horizon: bovenkant van de zee in de verte
    public static final float RAFT_Y = 200;       // vaarlijn van het Overvol Vlotje (voor de troepen langs)

    // ------------------------------------------------------------------
    // Hulpmiddelen voor schuine lijnen en driehoeken
    // (GameApp heeft die niet, dus we gebruiken de ShapeRenderer van LibGDX zelf)
    // ------------------------------------------------------------------
    private static ShapeRenderer sr() {
        return GameApp.getShapeRenderer();
    }

    /** Dikke lijn van (x1,y1) naar (x2,y2), bijvoorbeeld een arm, stok of kanonloop. */
    public static void thickLine(float x1, float y1, float x2, float y2, float width, String color) {
        sr().setColor(GameApp.getColor(color));
        sr().rectLine(x1, y1, x2, y2, width);
    }

    public static void triangle(float x1, float y1, float x2, float y2, float x3, float y3, String color) {
        sr().setColor(GameApp.getColor(color));
        sr().triangle(x1, y1, x2, y2, x3, y3);
    }

    private static float cosD(float degrees) {
        return (float) Math.cos(Math.toRadians(degrees));
    }

    private static float sinD(float degrees) {
        return (float) Math.sin(Math.toRadians(degrees));
    }

    // ------------------------------------------------------------------
    // Achtergrond
    // ------------------------------------------------------------------
    /** Ondiep water en schaduw onder het eiland, in de kleur van het huidige tijdperk. */
    public static void drawIslandWaterUnderlay(int era, float time) {
        Color sea = GameApp.getColor(Era.ERAS[era].seaColor);
        float drift = (float) Math.sin(time * 1.4f) * 2;
        sr().setColor(sea.r * .75f, sea.g * .75f, sea.b * .75f, .14f);
        sr().ellipse(482, 327, 336, 25);
        sr().setColor(sea.r * .8f + .2f, sea.g * .8f + .2f, sea.b * .8f + .2f, .09f);
        sr().ellipse(490 + drift, 330, 320, 18);
    }

    /** Een dunne, bewegende waterlijn verbergt de harde onderrand van de eiland-sprite. */
    public static void drawIslandWaterline(int era, float time) {
        Color sea = GameApp.getColor(Era.ERAS[era].seaColor);
        float wave = (float) Math.sin(time * 2) * 2;
        float rise = era == 4 ? TextureArt.ruinedIslandWaterline() - 337 : 0;
        sr().setColor(sea.r, sea.g, sea.b, .24f);
        sr().ellipse(498, 330 + rise + wave * .5f, 304, 15);
        sr().setColor(.85f, .97f, 1f, .52f);
        for (int i = 0; i < 6; i++) {
            float x = 501 + i * 53 + (float) Math.sin(time * 1.8f + i) * 3;
            float y = 334 + rise + (i % 3) * 1.5f + wave;
            sr().ellipse(x, y, 29 + (i % 3) * 6, 2.4f);
        }
        sr().setColor(.85f, .97f, 1f, .42f);
        sr().ellipse(482 + wave, 343 + rise, 35, 2.5f);
        sr().ellipse(786 - wave, 343 + rise, 37, 2.5f);
        sr().setColor(.85f, .97f, 1f, .31f);
        sr().ellipse(526 + wave * 2, 318, 46, 2);
        sr().ellipse(624 - wave, 314, 54, 2);
        sr().ellipse(733 + wave * 2, 319, 42, 2);
    }

    public static void drawBackground(int era, float time) {
        Era e = Era.ERAS[era];

        // Zon (of maan in het laatste tijdperk)
        if (era == 3) {
            GameApp.drawCircle(1100, 600, 40, "cream");
            GameApp.drawCircle(1085, 610, 36, e.skyColor);
        } else {
            GameApp.drawCircle(1100, 600, 55, "sun");
        }

        // Wolken die langzaam bewegen
        float cloudShift = (time * 12) % (WORLD_WIDTH + 400);
        drawCloud(200 + cloudShift - 200, 560);
        drawCloud(((700 + cloudShift) % (WORLD_WIDTH + 400)) - 200, 610);
        drawCloud(((1100 + cloudShift * 0.7f) % (WORLD_WIDTH + 400)) - 200, 520);

        // Zee in de verte met het eilandje
        GameApp.drawRect(0, SEA_TOP, WORLD_WIDTH, FAR_SEA_TOP - SEA_TOP, "farsea" + era);
        drawCampfireIsland(640, 268, time);

        // Zee dichtbij
        GameApp.drawRect(0, HUD_HEIGHT, WORLD_WIDTH, SEA_TOP - HUD_HEIGHT, e.seaColor);
        GameApp.drawRect(0, HUD_HEIGHT, WORLD_WIDTH, 50, e.seaDarkColor);

        // Golfjes die bewegen
        float waveShift = (time * 30) % 120;
        for (float x = -120; x < WORLD_WIDTH + 120; x += 120) {
            GameApp.drawEllipseCentered(x + waveShift, SEA_TOP - 2, 70, 10, e.seaColor);
            GameApp.drawEllipseCentered(x + 60 - waveShift, 190, 40, 5, "wave");
            GameApp.drawEllipseCentered(x + waveShift * 0.5f, 150, 30, 4, "wave");
        }
    }

    // ------------------------------------------------------------------
    // Eilandje met kampvuur en drie dansende holbewoners (achtergrond)
    // ------------------------------------------------------------------
    public static void drawAmbient(int era,float time) {
        if(era!=4) {
            for(int i=0;i<4;i++) {
                float x=(time*(20+i*3)+i*330) % 1560-140;
                float y=520+i%2*40+(float)Math.sin(time*.7f+i)*12;
                float flap=(float)Math.sin(time*6+i)*5;
                thickLine(x-9,y+flap,x,y,1.5f,"outline");
                thickLine(x,y,x+9,y+flap,1.5f,"outline");
            }
        } else {
            for(int i=0;i<12;i++) {
                float x=500+i*23+(float)Math.sin(time*.9f+i)*15;
                float y=397+(float)Math.sin(time*1.4f+i*2)*29;
                GameApp.drawCircle(x,y,1+(float)Math.sin(time*3+i)*.5f,"gold");
            }
            float meteor=(time+4)%17;
            if(meteor<.7f) {
                float x=380+meteor*600,y=580-meteor*170;
                thickLine(x-40,y+12,x,y,2,"cream");
                GameApp.drawCircle(x,y,2,"cream");
            }
        }
        float jump=(time+3)%10;
        if(jump<1.25f) {
            float t=jump/1.25f,x=875+t*80,y=300+(float)Math.sin(t*Math.PI)*38;
            GameApp.drawEllipseCentered(x,y,12,5,"body-orange");
            triangle(x-5,y,x-11,y-4,x-11,y+4,"body-orange");
            GameApp.drawCircle(x+3,y+1,1,"outline");
            GameApp.drawEllipseCentered(900,298,15+t*20,2,"wave");
        }
    }

    /** De golfkammen dichtbij bewegen sneller en zijn groter dan die in de verte. */
    public static void drawFutureSea(float time) {
        var shapes = GameApp.getShapeRenderer();
        for (int row = 0; row < 7; row++) {
            float depth = row / 6f;
            float y = 396 - depth * 246;
            float speed = 16 + depth * 30;
            float spacing = (WORLD_WIDTH + 144) / 11;
            for (int crest = 0; crest < 11; crest++) {
                float x = (crest * spacing + row * 53 + time * speed) % (WORLD_WIDTH + 144) - 72;
                float phase = time * (1.3f + depth) + crest * 2.4f + row;
                float swell = .5f + .5f * (float) Math.sin(phase);
                float width = (19 + depth * 51) * (.65f + .35f * swell);
                float waveY = y + (float) Math.sin(phase * .7f) * (3 + depth * 6);
                shapes.setColor(.08f, .05f, .24f, .13f + swell * .12f);
                shapes.ellipse(x - width * .54f, waveY - 2, width * 1.08f, 2 + depth * 2);
                shapes.setColor(.55f, .49f, .93f, .065f + swell * .16f);
                shapes.ellipse(x - width * .5f, waveY, width, .8f + depth * 1.8f);
            }
        }
    }

    public static void drawCampfireIsland(float cx, float groundY, float time) {
        float fireX = cx + 10;
        float fireY = groundY + 12;

        // De holbewoner achter het vuur (wordt eerst getekend, staat er dus achter)

        // Kampvuur: houtblokken
        thickLine(fireX - 16, fireY - 2, fireX + 16, fireY + 6, 6, "wood-dark");
        thickLine(fireX - 16, fireY + 6, fireX + 16, fireY - 2, 6, "wood");
        // Vlammen die flakkeren
        float h = 30 + sinD(time * 700) * 5 + sinD(time * 330) * 3;
        float lean = sinD(time * 500) * 4;
        triangle(fireX - 14, fireY + 2, fireX + 14, fireY + 2, fireX + lean, fireY + h, "flame-red");
        triangle(fireX - 9, fireY + 2, fireX + 9, fireY + 2, fireX - lean * 0.5f, fireY + h * 0.75f, "fire");
        triangle(fireX - 5, fireY + 2, fireX + 5, fireY + 2, fireX + lean * 0.3f, fireY + h * 0.45f, "gold");
        // Vonkjes
        for (int i = 0; i < 4; i++) {
            float t = (time * 0.9f + i * 0.27f) % 1f;
            float sx = fireX + sinD(time * 200 + i * 90) * 8;
            GameApp.drawCircle(sx, fireY + h * 0.6f + t * 40, 2 * (1 - t) + 0.5f, "gold");
        }

        // Twee holbewoners voor het vuur
    }

    /** Een holbewoner die rond het vuur danst: springen en met de armen zwaaien. */
    private static void drawDancer(float x, float footY, float scale, String body, float time, float phase) {
        float t = time * 4 + phase;
        float jump = Math.abs((float) Math.sin(t)) * 7 * scale;
        float step = (float) Math.sin(t * 0.5f) * 6;   // een beetje heen en weer stappen
        float armL = 110 + (float) Math.sin(t * 1.5f) * 50;
        float armR = 70 - (float) Math.sin(t * 1.5f + 1) * 50;
        float facing = (float) Math.sin(t * 0.5f) > 0 ? 1 : -1;
        // schaduw op de grond
        GameApp.drawEllipseCentered(x + step, footY - 1, 18 * scale, 4 * scale, "grass-dark");
        drawCaveman(x + step, footY + jump, scale, body, facing, armL, armR, (float) Math.sin(t * 2));
    }

    /**
     * Een klein holbewonertje, bijvoorbeeld voor op het vlotje of rond het kampvuur.
     *
     * @param footY  hoogte van de voeten
     * @param scale  1 = ongeveer 40 pixels hoog
     * @param facing +1 kijkt naar rechts, -1 naar links
     * @param armL   hoek van de linkerarm in graden (90 = recht omhoog)
     * @param armR   hoek van de rechterarm in graden
     * @param legs   -1..1, hoe ver de benen uit elkaar staan
     */
    public static void drawCaveman(float x, float footY, float scale, String body, float facing,
                                   float armL, float armR, float legs) {
        float s = scale;
        // Benen
        thickLine(x - 3 * s, footY + 12 * s, x - (4 + legs * 3) * s, footY, 4 * s, "skin");
        thickLine(x + 3 * s, footY + 12 * s, x + (4 + legs * 3) * s, footY, 4 * s, "skin");
        // Armen
        float shoulderY = footY + 22 * s;
        thickLine(x - 6 * s, shoulderY, x - 6 * s + cosD(armL) * 11 * s, shoulderY + sinD(armL) * 11 * s, 3.5f * s, "skin");
        thickLine(x + 6 * s, shoulderY, x + 6 * s + cosD(armR) * 11 * s, shoulderY + sinD(armR) * 11 * s, 3.5f * s, "skin");
        // Lijf van vacht
        GameApp.drawEllipseCentered(x, footY + 18 * s, 16 * s, 17 * s, body);
        GameApp.drawCircle(x - 3 * s, footY + 16 * s, 1.6f * s, "wood-dark");
        GameApp.drawCircle(x + 3 * s, footY + 21 * s, 1.3f * s, "wood-dark");
        // Hoofd met haar
        GameApp.drawCircle(x, footY + 32 * s, 6.5f * s, "skin");
        GameApp.drawEllipseCentered(x - facing * s, footY + 36.5f * s, 14 * s, 7 * s, "hair");
        GameApp.drawCircle(x + facing * 2.8f * s, footY + 32 * s, 1.2f * s, "outline");
    }

    private static void drawCloud(float x, float y) {
        GameApp.drawEllipseCentered(x, y, 140, 46, "cloud");
        GameApp.drawEllipseCentered(x + 40, y + 16, 90, 50, "cloud");
        GameApp.drawEllipseCentered(x - 40, y + 6, 70, 36, "cloud");
    }

    // ------------------------------------------------------------------
    // Bases: elk tijdperk heeft een eigen schip
    // ------------------------------------------------------------------

    public static void drawBase(Team t, float time) {
        float bob = (float) Math.sin(time * 1.5f + (t.isPlayer ? 0 : 2)) * 3;
        ShipArt.draw(t, WATER_Y + bob, time); // zie ShipArt.java voor alle schepen
    }

    // ------------------------------------------------------------------
    // Troepen
    // ------------------------------------------------------------------
    public static void drawUnit(Unit u, boolean isPlayer, float time) {
        UnitArt.draw(u, isPlayer, time); // zie UnitArt.java voor alle poppetjes
    }

    // ------------------------------------------------------------------
    // Turrets, projectielen en abilities
    // ------------------------------------------------------------------
    /** Hoe lang geleden de turret geschoten heeft (groot getal = al lang geladen). */
    private static float shotAge(Turret t) {
        return t.type.interval - t.timer;
    }

    /** Waar het projectiel van de turret vandaan komt. */
    public static float turretMuzzleX(Turret t, int dir) {
        return switch (t.era) {
            case 0 -> t.x + dir * 16;
            case 1 -> t.x + dir * 36;
            case 2 -> t.x + dir * 36;
            default -> t.x + dir * 38;
        };
    }

    public static float turretMuzzleY(Turret t) {
        return switch (t.era) {
            case 0 -> t.y + 78;
            case 1 -> t.y + 33;
            case 2 -> t.y + 36;
            default -> t.y + 44;
        };
    }

    /** Uitkijkpaal waar een turret op staat. */
    private static void drawTurretPole(float cx, float cy, int era) {
        String pole = era == 3 ? "metal-dark" : "wood-dark";
        thickLine(cx, WATER_Y + 15, cx, cy - 6, 10, pole);
        thickLine(cx - 14, cy - 30, cx + 14, cy - 30, 5, pole);
    }

    /** Een vrijgespeelde turretplek waar nog niks op staat. */
    public static void drawEmptyTurretSlot(float cx, float cy, int era) {
        drawTurretPole(cx, cy, era);
        GameApp.drawRoundedRect(cx - 30, cy - 8, 60, 12, 5, era == 3 ? "metal" : "wood-light");
        GameApp.drawRect(cx - 2, cy + 6, 4, 14, "cream");
        GameApp.drawRect(cx - 7, cy + 11, 14, 4, "cream");
    }

    public static void drawTurret(Turret turret, boolean isPlayer, float time) {
        int d = isPlayer ? 1 : -1;
        float cx = turret.x;
        float cy = turret.y;

        drawTurretPole(cx, cy, turret.era);

        switch (turret.era) {
            case 0 -> drawCatapult(cx, cy, d, shotAge(turret));
            case 1 -> drawBallista(cx, cy, d, shotAge(turret));
            case 2 -> drawCannon(cx, cy, d, shotAge(turret));
            default -> drawRocketLauncher(cx, cy, d, shotAge(turret), time);
        }
    }

    /** Steentijd: houten katapult met een arm die zwaait als hij gooit. */
    private static void drawCatapult(float cx, float cy, int d, float age) {
        // Platform van boomstammetjes
        GameApp.drawRoundedRect(cx - 34, cy - 8, 68, 14, 6, "wood");
        GameApp.drawCircle(cx - 34, cy - 1, 7, "wood-light");
        GameApp.drawCircle(cx + 34, cy - 1, 7, "wood-light");
        // A-frame
        thickLine(cx - 20, cy, cx, cy + 38, 6, "wood-dark");
        thickLine(cx + 20, cy, cx, cy + 38, 6, "wood-dark");
        thickLine(cx - 12, cy + 14, cx + 12, cy + 14, 4, "wood-dark");

        // Arm: vlak na het schot naar voren, daarna langzaam terug
        float rest = 200;  // naar achteren (geladen)
        float fired = 70;  // naar voren omhoog (net gegooid)
        float angle;
        if (age < 0.12f) {
            angle = rest + (fired - rest) * (age / 0.12f);
        } else if (age < 0.9f) {
            angle = fired + (rest - fired) * ((age - 0.12f) / 0.78f);
        } else {
            angle = rest;
        }
        float px = cx;
        float py = cy + 34;
        float ax = (float) Math.cos(Math.toRadians(angle));
        float ay = (float) Math.sin(Math.toRadians(angle));
        float endX = px + d * ax * 46;
        float endY = py + ay * 46;
        thickLine(px - d * ax * 14, py - ay * 14, endX, endY, 6, "wood-light");
        // Tegengewicht (een grote steen)
        GameApp.drawCircle(px - d * ax * 16, py - ay * 16, 9, "stone");
        // Bakje met steen
        GameApp.drawCircle(endX, endY, 8, "wood-dark");
        if (age > 0.9f) {
            GameApp.drawCircle(endX, endY + 4, 5, "stone");
        }
        GameApp.drawCircle(px, py, 4, "bone");
    }

    /** Vikingtijd: een grote kruisboog (ballista) met een speer. */
    private static void drawBallista(float cx, float cy, int d, float age) {
        GameApp.drawRoundedRect(cx - 32, cy - 8, 64, 14, 6, "wood-dark");
        // Schild aan de voorkant
        GameApp.drawCircle(cx + d * 26, cy + 2, 11, "sail-red");
        GameApp.drawCircle(cx + d * 26, cy + 2, 4, "gold");
        // Standaard
        thickLine(cx, cy, cx, cy + 26, 10, "wood-dark");
        // Lijf van de kruisboog (iets schuin omhoog)
        thickLine(cx - d * 26, cy + 28, cx + d * 26, cy + 34, 8, "wood");
        // Boog-armen
        float tipX = cx + d * 2;
        thickLine(cx + d * 12, cy + 31, tipX, cy + 58, 5, "wood-dark");
        thickLine(cx + d * 12, cy + 31, tipX, cy + 4, 5, "wood-dark");
        // Pees: naar achteren getrokken als hij geladen is
        boolean loaded = age > 0.6f;
        float pullX = loaded ? cx - d * 16 : cx + d * 8;
        thickLine(tipX, cy + 58, pullX, cy + 31, 2, "bone");
        thickLine(tipX, cy + 4, pullX, cy + 31, 2, "bone");
        // Speer
        if (loaded) {
            thickLine(cx - d * 18, cy + 31, cx + d * 30, cy + 33, 3, "wood-light");
            triangle(cx + d * 30, cy + 28, cx + d * 30, cy + 38, cx + d * 40, cy + 33, "metal");
        }
        // Drakenkopje achterop
        GameApp.drawCircle(cx - d * 28, cy + 30, 6, "wood");
        GameApp.drawCircle(cx - d * 30, cy + 32, 1.5f, "gold");
    }

    /** Piratentijd: zwart scheepskanon op wielen dat terugschiet en rookt. */
    private static void drawCannon(float cx, float cy, int d, float age) {
        float recoil = age < 0.3f ? (1 - age / 0.3f) * 9 : 0;
        // Onderstel en wielen
        GameApp.drawRoundedRect(cx - 30, cy - 2, 60, 18, 6, "raft2");
        float[] wheels = {cx - 18, cx + 18};
        for (float wx : wheels) {
            GameApp.drawCircle(wx, cy - 2, 11, "wood-dark");
            thickLine(wx - 8, cy - 2, wx + 8, cy - 2, 2, "wood");
            thickLine(wx, cy - 10, wx, cy + 6, 2, "wood");
            GameApp.drawCircle(wx, cy - 2, 3, "gold");
        }
        // Loop
        float bx = cx - d * (22 + recoil);
        float mx = cx + d * (34 - recoil);
        thickLine(bx, cy + 24, mx, cy + 34, 15, "cannonball");
        GameApp.drawCircle(bx, cy + 24, 8, "cannonball");
        GameApp.drawCircle(mx, cy + 34, 9, "cannonball");
        GameApp.drawCircle(mx, cy + 34, 4, "outline");
        thickLine(cx - d * (4 + recoil), cy + 24, cx - d * (2 + recoil), cy + 34, 4, "gold");
        // Rookwolkje na het schot
        if (age < 0.8f) {
            float r = 6 + age * 22;
            float sx = cx + d * (40 + age * 30);
            GameApp.drawCircle(sx, cy + 36 + age * 20, r, "smoke");
            GameApp.drawCircle(sx + d * r * 0.7f, cy + 42 + age * 26, r * 0.7f, "smoke");
        }
    }

    /** Onderzeeertijd: metalen raketlanceerder met radar en zwaailicht. */
    private static void drawRocketLauncher(float cx, float cy, int d, float age, float time) {
        GameApp.drawRoundedRect(cx - 32, cy - 8, 64, 20, 6, "metal-dark");
        GameApp.drawRoundedRect(cx - 24, cy + 10, 48, 24, 8, "metal");
        // Radarschotel die draait
        thickLine(cx - d * 16, cy + 34, cx - d * 16, cy + 52, 3, "metal-dark");
        float dishW = 4 + Math.abs((float) Math.cos(time * 2)) * 22;
        GameApp.drawEllipseCentered(cx - d * 16, cy + 56, dishW, 10, "metal");
        // Drie lanceerbuizen
        for (int i = 0; i < 3; i++) {
            float y0 = cy + 22 + i * 7;
            thickLine(cx - d * 4, y0, cx + d * 32, y0 + 10, 6, "metal-dark");
            // De raketten komen één voor één terug na het schieten
            boolean loaded = age > 0.3f + i * 0.3f;
            if (loaded) {
                float tx = cx + d * 32;
                float ty = y0 + 10;
                triangle(tx, ty - 3, tx, ty + 3, tx + d * 9, ty + 2.5f, "torpedo");
            }
        }
        // Zwaailicht
        boolean on = ((int) (time * 3)) % 2 == 0;
        GameApp.drawCircle(cx + d * 6, cy + 38, 4, on ? "torpedo" : "metal-dark");
    }

    // ------------------------------------------------------------------
    // Overvol Vlotje
    // ------------------------------------------------------------------
    public static void drawRaft(AbilityRaft raft, float time) {
        boolean isPlayer = raft.dir == 1;
        int d = raft.dir;
        float x = raft.x;
        float y = RAFT_Y + (float) Math.sin(time * 5) * 2;
        String[] colors = isPlayer
                ? new String[]{"body-orange", "body-tan", "body-brown"}
                : new String[]{"enemy-body", "enemy-body-dark", "enemy-body"};

        // Kielzog achter het vlot
        GameApp.drawEllipseCentered(x - d * 64, y - 2, 40, 7, "wave");
        GameApp.drawEllipseCentered(x - d * 96, y - 4, 26, 5, "wave");

        // Het vlotje: veel te klein, zakt in het midden door
        thickLine(x - 46, y + 5, x, y - 5, 13, "wood");
        thickLine(x, y - 5, x + 46, y + 5, 13, "wood");
        GameApp.drawCircle(x - 46, y + 5, 7, "wood-light");
        GameApp.drawCircle(x + 46, y + 5, 7, "wood-light");
        GameApp.drawRect(x - 26, y - 9, 5, 14, "bone");
        GameApp.drawRect(x + 21, y - 9, 5, 14, "bone");

        // Peddelaar die achteraan aan het vlot hangt
        float paddle = (float) Math.sin(time * 8) * 14;
        Drawing.drawCaveman(x - d * 56, y - 8, AbilityRaft.RIDER_SCALE, colors[0], d, 200, -20, 0.5f);
        thickLine(x - d * 52, y + 12, x - d * (70 + paddle), y - 18, 4, "wood-dark");
        GameApp.drawEllipseCentered(x - d * (71 + paddle), y - 20, 8, 13, "wood-dark");

        // De toren van holbewoners op elkaars schouders
        for (int i = 0; i < raft.present.length; i++) {
            if (!raft.present[i]) {
                continue;
            }
            int row = AbilityRaft.rowOf(i);
            float wobble = (float) Math.sin(time * 7 + i * 1.3f) * (1 + row * 0.8f);
            float rx = x + AbilityRaft.riderOffsetX(i) + wobble;
            float fy = y + 6 + row * AbilityRaft.ROW_HEIGHT;
            boolean holdsStone = row >= AbilityRaft.ROWS.length - 2;
            float armL = holdsStone ? 100 : 120 + (float) Math.sin(time * 9 + i) * 20;
            float armR = holdsStone ? 80 : 60 - (float) Math.sin(time * 9 + i) * 20;
            Drawing.drawCaveman(rx, fy, AbilityRaft.RIDER_SCALE, colors[i % colors.length], d, armL, armR, 0.3f);
            if (holdsStone) {
                GameApp.drawCircle(rx, fy + 44 * AbilityRaft.RIDER_SCALE, 5, "stone");
            }
        }
    }

    /** Holbewoner die zwemt na het breken van het Overvol Vlotje. */
    public static void drawSwimmer(Swimmer sw, boolean isPlayer, float time) {
        float x = sw.x;
        float y = RAFT_Y - 2 + (float) Math.sin(time * 4 + sw.bob) * 2;

        // De holbewoner zelf wordt met het Holbewoner-plaatje getekend (TextureArt.swimmer).
        // Hier alleen nog de levensbalk.
        if (sw.hp < Swimmer.MAX_HP) {
            GameApp.drawRect(x - 12, y + 28, 24, 4, "hp-bg");
            GameApp.drawRect(x - 12, y + 28, 24 * Math.max(0, sw.hp / Swimmer.MAX_HP), 4, isPlayer ? "hp-green" : "hp-red");
        }
    }

    public static void drawFaller(Faller f, float time) {
        String body = f.isPlayer ? "body-orange" : "enemy-body";
        if (!f.splashed) {
            float flail = (float) Math.sin(time * 25) * 50;
            drawCaveman(f.x, f.y, AbilityRaft.RIDER_SCALE, body, f.vx >= 0 ? 1 : -1,
                    90 + flail, 90 - flail, 1);
        } else {
            float t = f.splashTime;
            for (int k = -2; k <= 2; k++) {
                float sx = f.x + k * 5 * (1 + t * 4);
                float sy = RAFT_Y - 4 + (float) Math.sin(Math.PI * Math.min(1, t * 2)) * (14 - Math.abs(k) * 3);
                GameApp.drawCircle(sx, sy, 3 * (1 - t), "wave");
            }
            GameApp.drawEllipseCentered(f.x, RAFT_Y - 6, 16 + t * 30, 5, "wave");
        }
    }

    public static void drawProjectile(Projectile p) {
        GameApp.drawCircle(p.x, p.y, p.radius, p.color);
    }

    public static void drawAbilityShot(AbilityShot a) {
        switch (a.color) {
            case "fire" -> {
                GameApp.drawCircle(a.x, a.y, 11, "fire");
                GameApp.drawCircle(a.x, a.y - 3, 6, "gold");
                GameApp.drawEllipseCentered(a.x, a.y + 14, 10, 20, "fire");
            }
            case "torpedo" -> {
                GameApp.drawEllipseCentered(a.x, a.y, 12, 34, "torpedo");
                GameApp.drawRect(a.x - 8, a.y + 12, 16, 4, "metal-dark");
            }
            default -> GameApp.drawCircle(a.x, a.y, 10, a.color);
        }
    }

    // ------------------------------------------------------------------
    // HUD hulpmiddelen
    // ------------------------------------------------------------------
    public static void drawBar(float x, float y, float w, float h, float fraction, String fillColor) {
        fraction = Math.max(0, Math.min(1, fraction));
        GameApp.drawRect(x, y, w, h, "hp-bg");
        // Rand om de vulling: 3 pixels, maar kleiner bij dunne balkjes (anders wordt de vulling onzichtbaar)
        float pad = Math.min(3, h / 4);
        if (fraction > 0) {
            GameApp.drawRect(x + pad, y + pad, (w - 2 * pad) * fraction, h - 2 * pad, fillColor);
        }
    }
}
