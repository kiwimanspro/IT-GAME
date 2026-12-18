package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import nl.saxion.gameapp.GameApp;

/** De losse sprites uit de transparante tijdperkbladen. */
public final class TextureArt {
    private static final TextureRegion[][] sprites = new TextureRegion[5][5];
    private static final TextureRegion[] enemyAlienSprites = new TextureRegion[5];
    private static Texture enemySatellite, enemyLaserBeam, enemyLaserGlow;
    private static final TextureRegion[][] attacks = new TextureRegion[5][3];
    private static final int[][] CUTS = {
        {0,350,660,1120,1525,2172}, {0,345,710,1138,1567,2172},
        {0,375,735,1190,1540,2172}, {0,350,770,1220,1570,2172},
        {0,264,542,876,1121,1672}
    };
    private static final TextureRegion[][] dancers = new TextureRegion[Era.ERAS.length][4];
    private static final TextureRegion[] specials = new TextureRegion[4];
    private static final java.util.ArrayList<Texture> owned=new java.util.ArrayList<>();
    private static final float ISLAND_X = 650;
    private static final float ISLAND_Y = 333;
    private static final float ISLAND_WIDTH = 320;
    private static final TextureRegion[] islands = new TextureRegion[Era.ERAS.length];
    private static final TextureRegion[] islandReflections = new TextureRegion[Era.ERAS.length];
    private static final float[] CAVE_DANCER_X = {752, 598, 702};
    private static final float[] CAVE_DANCER_FEET = {385, 377, 377};
    private static final float[] LATER_DANCER_X = {574, 708, 762};
    private static final float[] LATER_DANCER_FEET = {370, 365, 376};
    /** Turretpalen en -platforms in dezelfde stijl als de boot van elk tijdperk (hout, of metaal bij de onderzeeer). */
    private static final Texture[] turretPost = new Texture[5], turretPlatform = new Texture[5];
    // Waar de onderkant van een turretpaal zit (als deel van de hoogte, gemeten vanaf de bovenkant van de boot-sprite).
    // Dat punt ligt achter de voorgrond van de boot (boatfront), dus je ziet de paal achter de rand/schilden verdwijnen.
    private static final float[] POST_BOTTOM = {.84f, .92f, .78f, .52f, .78f};
    /** Voorste stuk van elke boot (romp onder de rand, schilden): wordt over de turretpalen heen getekend. */
    private static final TextureRegion[] boatFront = new TextureRegion[5];
    private static final float BOAT_WIDTH = 210;
    private static final float ALIEN_BOAT_WIDTH = 238;
    private static final float ALIEN_BOAT_CENTER = 122;
    private static final float FUTURE_SHIP_SCALE = 1.1f;
    private static final float FUTURE_SHIP_SHIFT = ALIEN_BOAT_WIDTH * (FUTURE_SHIP_SCALE - 1) / 2;
    private static final int BARREL_X = 145, BARREL_Y = 17, BARREL_HEIGHT = 53;
    private static final int BARREL_PIVOT_X = 158, BARREL_PIVOT_Y = 45;
    private static final TextureRegion[] alienTurretBodies = new TextureRegion[2];
    private static final TextureRegion[] alienTurretBarrels = new TextureRegion[2];
    /** Hoeveel van de onderzeeer (thuisschip) onder water ligt. Moet gelijk zijn aan UNDER in tools/onderzeeer. */
    private static final float SUB_UNDER = .38f;
    private static boolean loaded;
    /** De nieuwe troepplaatjes zijn breder dan het poppetje (de boot steekt uit), zodat de poppetjes even groot blijven. */
    private static final float NEW_BOAT_WIDEN = 1.16f;

    /** Tekenbreedte van een troep, inclusief de bredere boot in de piratentijd. */
    private static float troopWidth(Unit u) {
        float w = u.type.size * 1.48f * u.visualScale;
        // Het Bijlwerper-plaatje heeft meer lege ruimte en een kleiner mannetje dan de Viking: iets breder tekenen
        if (u.era == 1 && u.type.kind == UnitType.RANGED) w *= 1.18f;
        return u.era == 2 ? w * NEW_BOAT_WIDEN : w;
    }

    public static void load() {
        if (loaded) return;
        owned.add(AlienAttackArt.createTexture());
        for (int era = 0; era < Era.ERAS.length; era++) {
            String name = "navy-era" + era;
            GameApp.addTexture(name, "textures/navy/era" + era + ".png");
            Texture tex = GameApp.getTexture(name);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            Pixmap pixels = new Pixmap(Gdx.files.internal("textures/navy/era" + era + ".png"));
            for (int i=0; i<5; i++) clean(pixels,CUTS[era][i],CUTS[era][i+1]);
            GameApp.disposeTexture(name);
            tex=new Texture(pixels);
            owned.add(tex);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            for (int i=0; i<5; i++) sprites[era][i] = trim(tex, pixels, CUTS[era][i], CUTS[era][i+1]);
            pixels.dispose();
            name = "navy-attack" + era;
            // De aanvalseffecten en turretpalen van level 5 zijn voorlopig die van level 4.
            int fixtureEra = Math.min(era, 3);
            GameApp.addTexture(name, "textures/navy/attack" + fixtureEra + ".png");
            tex = GameApp.getTexture(name);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            pixels = new Pixmap(Gdx.files.internal("textures/navy/attack" + fixtureEra + ".png"));
            for (int i=0; i<3; i++) clean(pixels,pixels.getWidth()*i/3,pixels.getWidth()*(i+1)/3);
            GameApp.disposeTexture(name);
            tex=new Texture(pixels);
            owned.add(tex);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            for (int i=0; i<3; i++) attacks[era][i] = trim(tex, pixels, pixels.getWidth()*i/3, pixels.getWidth()*(i+1)/3);
            pixels.dispose();
            GameApp.addTexture("navy-bg"+era, "textures/navy/background"+era+".png");
            GameApp.addTexture("navy-post"+era, "textures/navy/turretpost"+fixtureEra+".png");
            GameApp.addTexture("navy-platform"+era, "textures/navy/turretplatform"+fixtureEra+".png");
            if (era != 4) {
                // de onderzeeer heeft een eigen bestandsnaam, zodat een oude boatfront3.png nooit meer gebruikt wordt
                GameApp.addTexture("navy-boatfront"+era, era == 3 ? "textures/navy/subfront3.png" : "textures/navy/boatfront"+era+".png");
                Texture front = GameApp.getTexture("navy-boatfront"+era);
                front.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                boatFront[era] = new TextureRegion(front);
            }
            turretPost[era] = GameApp.getTexture("navy-post"+era);
            turretPlatform[era] = GameApp.getTexture("navy-platform"+era);
            turretPost[era].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            turretPlatform[era].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        // Nieuwe, stevigere bootjes onder de troepen van de piratentijd.
        // Deze plaatjes (troop2K.png) vervangen de piratentroepen uit het tijdperkblad.
        for (int era = 2; era < 3; era++) for (int kind = 0; kind < 3; kind++) {
            String name = "navy-troop" + era + kind;
            GameApp.addTexture(name, "textures/navy/troop" + era + kind + ".png");
            Texture tex = GameApp.getTexture(name);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            sprites[era][kind] = new TextureRegion(tex);
        }
        // Moderne onderzeeer als thuisschip van de Onderzeeertijd (past bij de haven op de achtergrond)
        GameApp.addTexture("navy-base3", "textures/navy/base3.png");
        GameApp.getTexture("navy-base3").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        sprites[3][4] = new TextureRegion(GameApp.getTexture("navy-base3"));
        // Bijlwerper met de bijl in zijn hand (in plaats van een vliegende bijl in de lucht)
        GameApp.addTexture("navy-troop11", "textures/navy/troop11.png");
        GameApp.getTexture("navy-troop11").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        sprites[1][1] = new TextureRegion(GameApp.getTexture("navy-troop11"));
        // Duiker van nu: duikpak, gele fles, speergun en zwemvliezen (zonder vlotje, dus 270 hoog)
        GameApp.addTexture("navy-troop30", "textures/navy/troop30.png");
        GameApp.getTexture("navy-troop30").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        sprites[3][0] = new TextureRegion(GameApp.getTexture("navy-troop30"));
        // De losse level 5-sprites vervangen de oude tekeningen op het tijdperkblad.
        String[] alienSprites = {"troop40", "troop41", "troop42", "turret4", "base4"};
        for (int i = 0; i < alienSprites.length; i++) {
            String name = alienSprites[i];
            Texture texture;
            if (i == 4) {
                // Hetzelfde schip wordt op meerdere sterk verschillende afstanden getekend.
                texture = new Texture(Gdx.files.internal("textures/navy/" + name + ".png"), true);
                texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
                owned.add(texture);
            } else {
                GameApp.addTexture("navy-" + name, "textures/navy/" + name + ".png");
                texture = GameApp.getTexture("navy-" + name);
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
            sprites[4][i] = new TextureRegion(texture);
            enemyAlienSprites[i] = new TextureRegion(enemyLights(name, false, i == 4));
        }
        for (int i = 0; i < alienTurretBodies.length; i++) {
            TextureRegion turret = teamSprite(4, 3, i == 0);
            alienTurretBodies[i] = new TextureRegion(turret, 0, 0, 163, turret.getRegionHeight());
            alienTurretBarrels[i] = new TextureRegion(turret, BARREL_X, BARREL_Y,
                    turret.getRegionWidth() - BARREL_X, BARREL_HEIGHT);
        }
        String[][] modern = {{"troop31", "1"}, {"troop32", "2"}, {"turret3", "3"}};
        for (String[] m : modern) {
            GameApp.addTexture("navy-" + m[0], "textures/navy/" + m[0] + ".png");
            GameApp.getTexture("navy-" + m[0]).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            sprites[3][Integer.parseInt(m[1])] = new TextureRegion(GameApp.getTexture("navy-" + m[0]));
        }
        GameApp.addTexture("navy-gold", "textures/navy/gold.png");
        GameApp.addTexture("navy-splash", "textures/navy/splash.png");
        GameApp.addTexture("navy-hammer", "textures/navy/hammer.png");
        GameApp.addTexture("navy-bubble", "textures/navy/bubble.png");
        GameApp.addTexture("navy-torpedo", "textures/navy/torpedo.png");
        GameApp.getTexture("navy-torpedo").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        GameApp.getTexture("navy-bubble").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        for (String name : new String[]{"event_fireball", "event_lightning", "event_tentacle", "event_kraken",
                "event_nuke", "event_mushroom", "event_ufo", "event_flash", "event_coil", "event_volcano", "event_smoke",
                "event_cap", "event_stem", "event_ring", "event_shock", "event_column"}) {
            GameApp.addTexture("navy-" + name, "textures/navy/" + name + ".png");
            GameApp.getTexture("navy-" + name).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        for (String name : new String[]{"satellite", "laserbeam", "laserglow"}) {
            GameApp.addTexture("navy-"+name, "textures/navy/"+name+".png");
            GameApp.getTexture("navy-"+name).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        enemySatellite = enemyLights("satellite", false);
        enemyLaserBeam = enemyLights("laserbeam", true);
        enemyLaserGlow = enemyLights("laserglow", true);
        for (String name : new String[]{"bigball"}) {
            GameApp.addTexture("navy-"+name, "textures/navy/"+name+".png");
            GameApp.getTexture("navy-"+name).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        GameApp.getTexture("navy-hammer").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        GameApp.getTexture("navy-splash").setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        for (int era = 0; era < islands.length; era++) {
            String file = "textures/navy/island" + (era == 0 ? "" : era) + ".png";
            Pixmap pixels = new Pixmap(Gdx.files.internal(file));
            if (era != 4) islandReflections[era] = makeIslandReflection(pixels, era);
            softenIslandShore(pixels);
            Texture texture = new Texture(pixels);
            owned.add(texture);
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            islands[era] = trim(texture, pixels, 0, pixels.getWidth());
            pixels.dispose();
            loadExtra("dancers" + (era == 0 ? "" : era), dancers[era]);
        }
        loadExtra("specials",specials);
        loaded = true;
    }

    /** Spiegel alleen de kust, met een blauwe tint en een snelle vervaging in het water. */
    private static TextureRegion makeIslandReflection(Pixmap pixels, int era) {
        int bottom = pixels.getHeight() - 1;
        while (bottom >= 0) {
            boolean shoreFound = false;
            for (int x = 0; x < pixels.getWidth(); x += 8) {
                if ((pixels.getPixel(x, bottom) & 255) >= 64) {
                    shoreFound = true;
                    break;
                }
            }
            if (shoreFound) break;
            bottom--;
        }
        int height = pixels.getHeight() / 4;
        Pixmap reflected = new Pixmap(pixels.getWidth(), height, Pixmap.Format.RGBA8888);
        Color sea = GameApp.getColor(Era.ERAS[era].seaColor);
        for (int y = 0; y < height; y++) {
            int sourceY = bottom - y;
            if (sourceY < 0) break;
            float fade = 1 - (float)y / height;
            for (int x = 0; x < pixels.getWidth(); x++) {
                int rgba = pixels.getPixel(x, sourceY);
                int alpha = Math.round((rgba & 255) * .3f * fade * fade);
                if (alpha == 0) continue;
                int red = Math.round(((rgba >>> 24) & 255) * .3f + sea.r * 255 * .7f);
                int green = Math.round(((rgba >>> 16) & 255) * .3f + sea.g * 255 * .7f);
                int blue = Math.round(((rgba >>> 8) & 255) * .3f + sea.b * 255 * .7f);
                reflected.drawPixel(x, y, red << 24 | green << 16 | blue << 8 | alpha);
            }
        }
        Texture texture = new Texture(reflected);
        owned.add(texture);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        reflected.dispose();
        return new TextureRegion(texture);
    }

    /** Laat de onregelmatige zandrand geleidelijk in het water verdwijnen. */
    private static void softenIslandShore(Pixmap pixels) {
        int depth = Math.round(pixels.getHeight() * .15f);
        for (int x = 0; x < pixels.getWidth(); x++) {
            int bottom = pixels.getHeight() - 1;
            while (bottom >= 0 && (pixels.getPixel(x, bottom) & 255) < 64) bottom--;
            if (bottom < 0) continue;
            for (int y = Math.max(0, bottom - depth); y <= bottom; y++) {
                int rgba = pixels.getPixel(x, y);
                int alpha = rgba & 255;
                if (alpha == 0) continue;
                float fade = (float) (bottom - y) / depth;
                int softened = Math.round(alpha * (.08f + .92f * fade));
                pixels.drawPixel(x, y, (rgba & 0xFFFFFF00) | softened);
            }
        }
    }

    private static void loadExtra(String name, TextureRegion[] regions) {
        Pixmap p=new Pixmap(Gdx.files.internal("textures/navy/"+name+".png"));
        for(int i=0;i<4;i++) clean(p,p.getWidth()*i/4,p.getWidth()*(i+1)/4);
        Texture tex=new Texture(p); owned.add(tex);
        tex.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        for(int i=0;i<4;i++) regions[i]=trim(tex,p,p.getWidth()*i/4,p.getWidth()*(i+1)/4);
        p.dispose();
    }

    /** Vervang cyaan emissielicht. Donkerblauw metaal en amber statuslampjes houden hun kleur. */
    private static Texture enemyLights(String name, boolean effect) {
        return enemyLights(name, effect, false);
    }

    private static Texture enemyLights(String name, boolean effect, boolean mipmaps) {
        Pixmap pixels = new Pixmap(Gdx.files.internal("textures/navy/" + name + ".png"));
        try {
            pixels.setBlending(Pixmap.Blending.None);
            for (int y = 0; y < pixels.getHeight(); y++) {
                for (int x = 0; x < pixels.getWidth(); x++) {
                    int color = pixels.getPixel(x, y);
                    int red = recolorAlienLight(color, effect);
                    if (color != red) pixels.drawPixel(x, y, red);
                }
            }
            Texture texture = new Texture(pixels, mipmaps);
            texture.setFilter(mipmaps ? Texture.TextureFilter.MipMapLinearLinear : Texture.TextureFilter.Linear,
                    Texture.TextureFilter.Linear);
            owned.add(texture);
            return texture;
        } finally {
            pixels.dispose();
        }
    }

    private static int recolorAlienLight(int rgba, boolean effect) {
        int alpha = rgba & 255;
        int red = rgba >>> 24;
        int green = (rgba >>> 16) & 255;
        int blue = (rgba >>> 8) & 255;
        int cyan = Math.min(green, blue) - red;
        if (alpha == 0 || cyan <= 0) return rgba;

        // Zachte overgang aan de randen van de lichtjes voorkomt een gekartelde kleurgrens.
        float strength = effect ? 1f
                : Math.min(1f, Math.max(0f, (green - 89) / 35f))
                * Math.min(1f, Math.max(0f, (cyan - 20) / 32f))
                * Math.min(1f, Math.max(0f, (green - blue * .72f) / 26f));
        if (strength == 0f) return rgba;

        int light = Math.max(green, blue);
        int enemyRed = Math.round(red + (light - red) * strength);
        int enemyGreen = Math.round(green + (red + cyan * .06f - green) * strength);
        int enemyBlue = Math.round(blue + (red + cyan * .15f - blue) * strength);
        return (enemyRed << 24) | (enemyGreen << 16) | (enemyBlue << 8) | alpha;
    }

    private static TextureRegion teamSprite(int era, int index, boolean player) {
        return era == 4 && !player ? enemyAlienSprites[index] : sprites[era][index];
    }

    public static void dispose() {
        for(Texture t:owned) t.dispose();
        owned.clear(); loaded=false;
    }

    // Extra kleur over een troep heen (rode flits bij een treffer, doorzichtig bij zinken). 1,1,1,1 = normaal.
    private static float tintR=1, tintG=1, tintB=1, tintA=1;

    private static void setTint(boolean player) {
        float r = player ? 1f : 1f, g = player ? 1f : .72f, b = player ? 1f : .72f; // computer is roodachtig
        GameApp.getSpriteBatch().setColor(r*tintR, g*tintG, b*tintB, tintA);
    }

    private static void pose(TextureRegion r, float x, float y, float width, boolean player, float angle, float stretch) {
        pose(r, x, y, width, player, angle, stretch, true);
    }

    private static void pose(TextureRegion r, float x, float y, float width, boolean player, float angle, float stretch,
                             boolean tintEnemy) {
        float h=width*r.getRegionHeight()/r.getRegionWidth();
        setTint(player || !tintEnemy);
        GameApp.getSpriteBatch().draw(r,x-width/2,y,width/2,0,width,h,player?1:-1,stretch,player?angle:-angle);
        GameApp.getSpriteBatch().setColor(Color.WHITE);
    }

    public static void island(int era) {
        if (era == 4) {
            submerged(islands[era], ISLAND_X, ruinedIslandWaterline(), ISLAND_WIDTH, true, .5f);
        } else {
            sprite(islands[era], ISLAND_X, ISLAND_Y, ISLAND_WIDTH, true);
        }
    }

    static float ruinedIslandWaterline() {
        TextureRegion island = islands[4];
        float halfHeight = ISLAND_WIDTH * island.getRegionHeight() / island.getRegionWidth() / 2;
        return ISLAND_Y + halfHeight;
    }

    public static void islandReflection(int era, float time) {
        if (era == 4) return;
        float ripple = (float)Math.sin(time * 1.7f) * 2;
        GameApp.getSpriteBatch().draw(islandReflections[era], 490 - ripple, 299, 320 + ripple * 2, 34);
    }
    /**
     * Alle standen van de dansende holbewoner met dezelfde schaal tekenen, zodat hij niet groter
     * en kleiner wordt als hij van stand wisselt (de plaatjes zijn niet allemaal even groot geknipt).
     */
    private static float cavemanScale(float heightOfStand1) {
        return heightOfStand1 / dancers[0][1].getRegionHeight();
    }

    /** Holbewoner die van het vlotje valt (met armen en benen zwaaiend). */
    public static void faller(Faller f,float time) {
        // wisselt snel tussen twee standen van de dansende holbewoner: armen en benen zwaaien
        TextureRegion frame = dancers[0][((int) (time * 10)) % 2 == 0 ? 0 : 2];
        float k = cavemanScale(30);
        if(!f.splashed) pose(frame,f.x,f.y,frame.getRegionWidth()*k,f.isPlayer,(float)Math.sin(time*14)*28,1);
    }

    /**
     * Zwemmende holbewoner van het vlotje, half onder water.
     * Slaan: eerst naar achteren halen (aanloop), dan met de knots naar voren uithalen (klap).
     */
    public static void swimmer(Swimmer sw, boolean player, float time) {
        float y = Drawing.RAFT_Y - 2 + (float) Math.sin(time * 4 + sw.bob) * 2;
        float angle = (float) Math.sin(time * 5 + sw.bob) * 5; // rustig zwemmen
        float shift = 0;
        // Zwemmen: wisselen tussen armen opzij (stand 1) en armen laag (stand 3), zoals watertrappelen
        TextureRegion frame = dancers[0][Math.sin(time * 4 + sw.bob) > 0 ? 1 : 3];
        if (sw.attacking) {
            float since = Swimmer.ATTACK_INTERVAL - sw.attackTimer;              // tijd sinds de laatste klap
            float hit = since >= 0 && since < .25f ? (float) Math.sin(since / .25f * Math.PI) : 0;
            float windup = sw.attackTimer > 0 && sw.attackTimer < .3f ? 1 - sw.attackTimer / .3f : 0;
            angle = 14 * windup - 30 * hit;   // naar achteren leunen, dan naar voren slaan
            shift = -3 * windup + 7 * hit;    // en een stukje naar de vijand toe
            y += 2 * windup - 2 * hit;
            // aanloop: armen omhoog (stand 2); klap: armen naar voren (stand 1)
            if (windup > 0) frame = dancers[0][2];
            else if (hit > 0) frame = dancers[0][1];
        }
        // hele holbewoner: hoofd en armen boven water, benen onder water maar goed zichtbaar.
        // Elke stand even groot, en steeds even diep in het water (gemeten vanaf de voeten).
        float k = cavemanScale(36);
        float w = frame.getRegionWidth() * k, h = frame.getRegionHeight() * k;
        float underwater = 36 * .30f;                       // zoveel van de holbewoner zit onder water
        swim(frame, sw.x + (player ? shift : -shift), y, w, player, 1f, 1 - underwater / h, angle, .75f);
    }
    public static void dancerShadows(int era) {
        float[] xs = era == 0 ? CAVE_DANCER_X : LATER_DANCER_X;
        float[] feet = era == 0 ? CAVE_DANCER_FEET : LATER_DANCER_FEET;
        var shapes = GameApp.getShapeRenderer();
        shapes.setColor(.15f, .22f, .1f, .24f);
        for (int i = 0; i < xs.length; i++) shapes.ellipse(xs[i] - 12, feet[i] - 2, 24, 4);
    }
    // Nuke: de dansers op het eiland van dit tijdperk vallen om en blijven liggen
    public static int nukedEra = -1;
    public static float nukeTime;

    public static void nukeDancers(int era, float time) {
        nukedEra = era;
        nukeTime = time;
    }

    public static void dancers(int era, float time) {
        // In de steentijd rond het vuur; later voor de gebouwen, met vrije ruimte tussen de figuren.
        float[] xs = era == 0 ? CAVE_DANCER_X : LATER_DANCER_X;
        float[] feet = era == 0 ? CAVE_DANCER_FEET : LATER_DANCER_FEET;
        TextureRegion[] frames = dancers[era];
        if (era == nukedEra) {
            // omvallen (0,6 seconde) en daarna stil, zwartgeblakerd, op de grond liggen
            float k = Math.max(0, Math.min(1, (time - nukeTime) / 0.6f));
            k = k * k;
            for (int i = 0; i < 3; i++) {
                TextureRegion frameSprite = frames[0];
                float height = era == 0 ? 42 : 48;
                float width = height * frameSprite.getRegionWidth() / frames[0].getRegionHeight();
                float dir = i % 2 == 0 ? -1 : 1;
                tintR = tintG = tintB = 1 - .45f * k;
                pose(frameSprite, xs[i], feet[i] + width / 2 * k, width, true, dir * 90 * k, 1);
            }
            tintR = tintG = tintB = 1;
            return;
        }
        for(int i=0;i<3;i++) {
            float beat=time*4+i*1.3f;
            int frame=((int)(time*6)+i)%4;
            float foot = feet[i] + Math.abs((float)Math.sin(beat)) * 5;
            TextureRegion frameSprite = frames[frame];
            float height = era == 0 ? 42 : 48;
            float width = height * frameSprite.getRegionWidth() / frames[0].getRegionHeight();
            pose(frameSprite, xs[i] + (float)Math.sin(beat*.5f)*3, foot, width, true,
                    (float)Math.sin(beat)*5, 1);
        }
    }

    public static float bob(Unit u,float time) {
        float speed=switch(u.era){case 0->3.3f;case 1->4f;case 2->1.8f;default->5.5f;};
        float height=u.type.kind==UnitType.TANK?1.1f:2.4f;
        return (float)Math.sin(time*speed+u.bobTime)*height;
    }

    /** Achterste kielzog en voorste waterlijn worden apart van de sprite getekend. */
    public static void water(Unit u,boolean player,float time,boolean foreground) {
        float width=troopWidth(u);
        float y=Drawing.WATER_Y-7+bob(u,time), d=player?1:-1;
        var sr=GameApp.getShapeRenderer();
        if(!foreground) {
            sr.setColor(.02f,.18f,.24f,.26f);
            sr.ellipse(u.x-width*.52f,y-4,width*1.04f,6);
            if(u.moving) for(int i=0;i<3;i++) {
                float t=(time*(u.era==3?2.2f:1.3f)+i*.33f+u.bobTime)%1;
                sr.setColor(.65f,.96f,1f,(1-t)*.46f);
                sr.ellipse(u.x-d*(width*.55f+t*24)-12,y-3-t*3,18+t*14,2+t*2);
            }
        } else {
            Color sea=GameApp.getColor(Era.ERAS[u.era].seaColor);
            sr.setColor(sea.r,sea.g,sea.b,.65f);
            sr.ellipse(u.x-width*.47f,y-3,width*.94f,6);
            sr.setColor(.77f,.97f,1f,.76f);
            sr.ellipse(u.x-width*.44f,y,width*.33f,1.7f);
            sr.ellipse(u.x+width*.18f,y+1,width*.25f,1.5f);
        }
        if(!foreground && u.moving && u.era==1) {
            float stroke=(float)Math.sin(time*6+u.bobTime);
            Drawing.thickLine(u.x-d*5,y+9,u.x-d*(13+stroke*7),y-4,2,"wood");
        }
    }

    public static void special(AbilityShot a) {
        int era=switch(a.color){case "fire"->1;case "cannonball"->2;default->3;};
        sprite(specials[era],a.x,a.y-10,era==2?40:30,a.owner.isPlayer);
    }
    public static void raft(AbilityRaft raft,float time) {
        pose(specials[0],raft.x,Drawing.RAFT_Y-10,96,raft.owner.isPlayer,(float)Math.sin(time*5)*3,1);
    }
    // Het Grote Kanon is de Scheepskanon-turret, maar groter
    private static final float BIG_CANNON_WIDTH = 78;

    /** Onderkant van het Grote Kanon: onder de rand van de boot, zodat de stenen erachter verdwijnen. */
    private static float bigCannonBottom(AbilityCannon c, float time) {
        float appear = Math.min(1, c.time / 0.3f);
        float h = BIG_CANNON_WIDTH * sprites[2][3].getRegionHeight() / sprites[2][3].getRegionWidth();
        return postBottomY(2) - 6 + baseBob(time) - (1 - appear) * h * 0.45f; // komt omhoog achter de rand vandaan
    }

    private static float bigCannonRecoil(AbilityCannon c) {
        return c.flight() >= 0 && c.flight() < 0.3f ? (1 - c.flight() / 0.3f) * 8 : 0;
    }

    /** Het kanon zelf. Wordt getekend voor de voorgrond van de boot, zodat de rand ervoor valt. */
    public static void bigCannonBody(AbilityCannon c, float time) {
        TextureRegion r = sprites[2][3];
        float w = BIG_CANNON_WIDTH, h = w * r.getRegionHeight() / r.getRegionWidth();
        float fade = c.flight() > 0.6f ? Math.max(0, 1 - (c.flight() - 0.6f) / 0.4f) : 1;
        if (fade <= 0) return;
        float x = c.cannonX - c.dir * bigCannonRecoil(c);
        var batch = GameApp.getSpriteBatch();
        if (c.owner.isPlayer) batch.setColor(1, 1, 1, fade);
        else batch.setColor(1f, .72f, .72f, fade);
        batch.draw(r, c.dir > 0 ? x - w / 2 : x + w / 2, bigCannonBottom(c, time), c.dir > 0 ? w : -w, h);
        batch.setColor(Color.WHITE);
    }

    /** Grote Kanon: vuurflits, de vliegende kogel en de explosie. */
    public static void bigCannon(AbilityCannon c, float time) {
        var batch = GameApp.getSpriteBatch();
        TextureRegion r = sprites[2][3];
        float w = BIG_CANNON_WIDTH, h = w * r.getRegionHeight() / r.getRegionWidth();
        float muzzleX = c.cannonX - c.dir * bigCannonRecoil(c) + c.dir * w * 0.40f;
        float muzzleY = bigCannonBottom(c, time) + h * 0.86f;

        // Explosie uit de eigen art van de game (inslag van het piratentijdperk)
        TextureRegion boom = attacks[2][2];
        float boomRatio = (float) boom.getRegionHeight() / boom.getRegionWidth();
        // Vuurflits bij de loop
        if (c.flight() >= 0 && c.flight() < 0.15f) {
            float s = 40 * (1 - c.flight() / 0.15f) + 12;
            batch.draw(boom, muzzleX - s / 2, muzzleY - s * boomRatio / 2, s, s * boomRatio);
        }

        // De kogel in een boog
        float f = c.flight();
        if (f >= 0 && f < 1) {
            float bx = muzzleX + (c.targetX - muzzleX) * f;
            float by = muzzleY + (Drawing.WATER_Y + 12 - muzzleY) * f + AbilityCannon.ARC_HEIGHT * 4 * f * (1 - f);
            Texture ball = GameApp.getTexture("navy-bigball");
            float bw = 78, bh = bw * ball.getHeight() / ball.getWidth(); // grootte van de kanonskogel (3x zo groot als eerst)
            batch.draw(ball, bx - bw / 2, by - bh / 2, bw / 2, bh / 2, bw, bh, 1, 1, -c.dir * f * 360,
                    0, 0, ball.getWidth(), ball.getHeight(), false, false);
        }

        // De explosie
        float e = c.explosionTime();
        if (e >= 0 && e < AbilityCannon.EXPLOSION_TIME) {
            float t = e / AbilityCannon.EXPLOSION_TIME;
            float s = AbilityCannon.RADIUS * (1.0f + 0.8f * (float) Math.sqrt(t));
            batch.setColor(1, 1, 1, 1 - t * t);
            batch.draw(boom, c.targetX - s / 2, Drawing.WATER_Y - s * boomRatio * 0.2f, s, s * boomRatio);
            batch.setColor(Color.WHITE);
        }
    }

    /** Torpedosalvo: de torpedo met bellenspoor, en daarna de onderwater-explosie (art van de game zelf). */
    public static void torpedo(AbilityTorpedo t) {
        if (t.delay > 0) return;
        // bewegende bubbels achter de torpedo
        Texture bubble = GameApp.getTexture("navy-bubble");
        for (float[] b : t.bubbles) {
            float life = b[2] / AbilityTorpedo.BUBBLE_LIFE;
            float s = b[3] * (0.6f + 0.6f * life);
            GameApp.getSpriteBatch().setColor(1, 1, 1, 1 - life);
            GameApp.getSpriteBatch().draw(bubble, b[0] - s / 2, b[1] - s / 2, s, s);
        }
        GameApp.getSpriteBatch().setColor(Color.WHITE);
        if (!t.exploded) {
            TextureRegion r = new TextureRegion(GameApp.getTexture("navy-torpedo")); // alleen de torpedo, geen vaste bubbels
            float w = AbilityTorpedo.WIDTH, h = w * r.getRegionHeight() / r.getRegionWidth();
            // half onder water: t.y is de waterlijn, de onderste helft is blauwig en doorschijnend
            submerged(r, t.x - t.dir * w * 0.3f, t.y, w, t.owner.isPlayer, 0.5f);
            return;
        }
        TextureRegion boom = attacks[3][2];
        float f = t.explosionTime / AbilityTorpedo.EXPLOSION_TIME;
        float s = 80 + 70 * (float) Math.sqrt(f), h = s * boom.getRegionHeight() / boom.getRegionWidth();
        GameApp.getSpriteBatch().setColor(1, 1, 1, 1 - f * f);
        GameApp.getSpriteBatch().draw(boom, t.x - s / 2, Drawing.WATER_Y - h * 0.3f, s, h);
        GameApp.getSpriteBatch().setColor(Color.WHITE);
    }

    /** Orbitale Laser: de emitter laadt op, veegt over het water en dooft uit. */
    public static void laser(AbilityLaser laser) {
        var batch = GameApp.getSpriteBatch();
        boolean player = laser.owner.isPlayer;
        Texture satellite = player ? GameApp.getTexture("navy-satellite") : enemySatellite;
        Texture beam = player ? GameApp.getTexture("navy-laserbeam") : enemyLaserBeam;
        Texture glow = player ? GameApp.getTexture("navy-laserglow") : enemyLaserGlow;

        float charge = Math.min(1, laser.time / AbilityLaser.CHARGE_TIME);
        float phase = laser.sweep();
        float fade = 1 - Math.min(1, Math.max(0, (phase - 1) * AbilityLaser.SWEEP_TIME / AbilityLaser.FADE_TIME));
        float approach = 1 - charge;
        float x = laser.beamX();
        float satelliteY = AbilityLaser.SATELLITE_Y + approach * approach * 174
                + (float) Math.sin(laser.time * 6) * 2;
        float satelliteWidth = 136;
        float satelliteHeight = satelliteWidth * satellite.getHeight() / satellite.getWidth();
        float lensY = satelliteY + satelliteHeight * .05f;
        float waterY = Drawing.WATER_Y - 4;
        float pulse = (float) Math.sin(laser.time * 32);

        if (phase < 0) {
            float targetSize = 34 + 28 * charge;
            setLaserTint(player, .26f, .84f, 1, .34f * charge);
            batch.draw(glow, x - targetSize / 2, waterY - 5, targetSize, 10);
        } else {
            // Brede gekleurde rand met een heldere kern.
            float width = AbilityLaser.BEAM_WIDTH * (.88f + .12f * fade) + 3 * pulse;
            setLaserTint(player, .37f, .85f, 1, .52f * fade);
            batch.draw(beam, x - width * .75f, waterY, width * 1.5f, lensY - waterY);
            setLaserTint(player, .88f, 1, 1, fade);
            batch.draw(beam, x - width * .32f, waterY, width * .64f, lensY - waterY);

            float wash = 110 + 11 * pulse;
            setLaserTint(player, .38f, .84f, 1, .60f * fade);
            batch.draw(glow, x - wash / 2, waterY - 11, wash, 22);
            setLaserTint(player, .90f, 1, 1, .85f * fade);
            batch.draw(glow, x - 19, waterY - 7, 38, 21);
        }

        batch.setColor(1, 1, 1, fade);
        batch.draw(satellite, x - satelliteWidth / 2, satelliteY, satelliteWidth, satelliteHeight);

        float lensGlow = 16 + 18 * charge + 2 * pulse;
        setLaserTint(player, .48f, .92f, 1, charge * fade * .78f);
        batch.draw(glow, x - lensGlow / 2, lensY - 7, lensGlow, 14);
        batch.setColor(Color.WHITE);
    }

    // ------------------------------------------------------------------
    // Random events
    // ------------------------------------------------------------------
    private static void drawCentered(String tex, float cx, float bottom, float width, float alpha, float rotation) {
        Texture t = GameApp.getTexture(tex);
        float h = width * t.getHeight() / t.getWidth();
        var batch = GameApp.getSpriteBatch();
        batch.setColor(1, 1, 1, alpha);
        batch.draw(new TextureRegion(t), cx - width / 2, bottom, width / 2, h / 2, width, h, 1, 1, rotation);
        batch.setColor(Color.WHITE);
    }

    public static void randomEvent(RandomEvent e, float time) {
        var batch = GameApp.getSpriteBatch();
        float water = Drawing.WATER_Y;
        switch (e.type) {
            case 0 -> { // vuurballen vallen schuin uit de lucht (van de vulkaan links achter)
                for (int i = 0; i < RandomEvent.FIREBALLS; i++) {
                    float launch = RandomEvent.launchTime(i), land = RandomEvent.landTime(i);
                    if (e.time < launch) continue;
                    if (e.time <= land) {
                        // boog van de krater (ver weg, klein) naar de inslag (dichtbij, groot)
                        float t = (e.time - launch) / (land - launch);
                        float x = VOLCANO_X + (e.targetX[i] - VOLCANO_X) * t;
                        float y = volcanoCraterY() + (water - volcanoCraterY()) * t + 300 * 4 * t * (1 - t);
                        float size = RandomEvent.FIREBALL_SIZE * (.25f + .75f * t * t);
                        drawCentered("navy-event_fireball", x - size * .2f, y - size * .3f, size, 1, 0);
                    } else {
                        // gloed van de inslag
                        float k = Math.min(1, (e.time - land) / 0.6f);
                        Texture glow = GameApp.getTexture("navy-laserglow");
                        float gs = RandomEvent.FIREBALL_RADIUS * 2.4f * (0.6f + k);
                        batch.setColor(1f, .55f, .2f, 1 - k);
                        batch.draw(glow, e.targetX[i] - gs / 2, water - gs * .25f, gs, gs * .7f);
                        batch.setColor(Color.WHITE);
                    }
                }
            }
            case 1 -> { // bliksemschicht uit de lucht, kleine schichten naar de troepen dichtbij
                float t = e.time - RandomEvent.LIGHTNING_STRIKE;
                if (t < 0) {
                    // aankondiging: flikkerend licht in de lucht
                    float a = .25f * (float) Math.abs(Math.sin(e.time * 30));
                    drawFlash(.75f, .85f, 1f, a);
                } else if (t < RandomEvent.LIGHTNING_SHOW) {
                    float a = (float) Math.abs(Math.sin(t * 50)) * .5f + .5f;
                    Texture bolt = GameApp.getTexture("navy-event_lightning");
                    batch.setColor(1, 1, 1, a);
                    batch.draw(bolt, e.x - 30, water - 4, 60, 720 - water + 4);
                    for (float[] jump : e.chain) {
                        float fromX = jump[0], dx = jump[1] - jump[0], len = Math.abs(dx) + 20;
                        // de schicht staat rechtop in het plaatje: een kwartslag draaien naar de troep toe
                        batch.draw(new TextureRegion(bolt), fromX - 10, water + 22, 10, 0, 20, len, 1, 1,
                                dx >= 0 ? -90 : 90);
                    }
                    batch.setColor(Color.WHITE);
                    drawFlash(1, 1, 1, .35f * (1 - t / RandomEvent.LIGHTNING_SHOW));
                }
            }
            case 2 -> { // kraken: kop komt boven, tentakels trekken troepen onder water
                float t = e.time;
                float rise = t < 1 ? t : t > RandomEvent.KRAKEN_TIME - 1 ? RandomEvent.KRAKEN_TIME - t : 1;
                rise = Math.max(0, Math.min(1, rise));
                // de kraken komt hoog uit het water: kop, ogen, bek en een deel van het lijf boven water
                float sway = (float) Math.sin(time * 2) * 4;
                drawAboveWater("navy-event_kraken", e.x + sway, water - 270 + rise * 230, 240, water);
                for (int i = 0; i < e.grabX.size(); i++) {
                    float x = e.grabX.get(i);
                    float wiggle = (float) Math.sin(time * 4 + i) * 6;
                    if (t < RandomEvent.KRAKEN_GRAB) {
                        // tentakel komt onder de troep omhoog
                        float g = Math.min(1, Math.max(0, (t - .1f) / (RandomEvent.KRAKEN_GRAB - .1f)));
                        drawCentered("navy-event_tentacle", x, water - 110 + g * 95, 46, 1, wiggle);
                        continue;
                    }
                    Unit u = i < e.grabbed.size() ? e.grabbed.get(i) : null;
                    boolean player = i < e.grabbedPlayer.size() && e.grabbedPlayer.get(i);
                    float lift = Math.min(1, (t - RandomEvent.KRAKEN_GRAB) / (RandomEvent.KRAKEN_LIFT - RandomEvent.KRAKEN_GRAB));
                    float pull = Math.max(0, Math.min(1, (t - RandomEvent.KRAKEN_LIFT) / (RandomEvent.KRAKEN_PULL - RandomEvent.KRAKEN_LIFT)));
                    float down = pull * pull * 130;
                    float y = water - 7 + lift * 26 - down;
                    float alpha = Math.max(0, Math.min(1, 1 - (water - 10 - y) / 70));
                    if (alpha <= 0) continue;
                    drawCentered("navy-event_tentacle", x, water - 15 + lift * 26 - down, 46, alpha, wiggle * .3f);
                    if (u != null) {
                        float angle = (float) Math.sin(time * 18 + i) * (6 + 6 * pull);
                        heldUnit(u, player, x, y, angle, alpha);
                        float w = troopWidth(u);
                        TextureRegion r = sprites[u.era][u.type.kind];
                        float h = w * r.getRegionHeight() / r.getRegionWidth();
                        drawCentered("navy-event_coil", x, y + h * .18f, w * 1.15f, alpha, angle * .5f);
                    }
                }
            }
            case 3 -> nuke(e, time, water);
            default -> { // ufo met lasers
                for (float[] b : e.beams) {
                    float a = 1 - b[1] / RandomEvent.ALIEN_BEAM_TIME;
                    Texture beam = GameApp.getTexture("navy-laserbeam");
                    batch.setColor(.4f, 1f, .5f, a);
                    // de straal hangt aan het groene licht onder de ufo en gaat recht naar beneden
                    float bx = e.ufoX();
                    batch.draw(beam, bx - 14, water - 6, 28, e.ufoLightY() - water + 6);
                    Texture glow = GameApp.getTexture("navy-laserglow");
                    batch.draw(glow, bx - 40, water - 18, 80, 48);
                    batch.draw(glow, bx - 26, e.ufoLightY() - 14, 52, 28);
                    batch.setColor(Color.WHITE);
                }
                drawCentered("navy-event_ufo", e.ufoX(), e.ufoY(), 170, 1, (float) Math.sin(time * 1.5f) * 1.5f);
            }
        }
    }

    /** Een troep die door de kraken is vastgepakt (hij hoort niet meer bij een team). */
    private static void heldUnit(Unit u, boolean player, float x, float y, float angle, float alpha) {
        tintA = alpha;
        pose(sprites[u.era][u.type.kind], x, y, troopWidth(u), player, angle, 1);
        tintA = 1;
    }

    /** Plaatje dat deels onder water zit: onder de waterlijn blauwig en doorzichtig, erboven gewoon. */
    private static void drawAboveWater(String tex, float cx, float bottom, float width, float waterY) {
        Texture t = GameApp.getTexture(tex);
        float h = width * t.getHeight() / t.getWidth();
        var batch = GameApp.getSpriteBatch();
        batch.setColor(.35f, .6f, .75f, .45f);
        batch.draw(t, cx - width / 2, bottom, width, h);
        float aboveH = Math.max(0, Math.min(h, bottom + h - waterY));
        if (aboveH > 0) {
            int rows = Math.max(1, Math.round(t.getHeight() * aboveH / h));
            TextureRegion top = new TextureRegion(t, 0, 0, t.getWidth(), rows);
            batch.setColor(Color.WHITE);
            batch.draw(top, cx - width / 2, bottom + h - aboveH, width, aboveH);
        }
        batch.setColor(Color.WHITE);
    }

    // Vulkaan achter het eiland (vulkaan-event): blijft staan tot het volgende tijdperk
    public static int volcanoEra = -1;
    public static float volcanoSince;
    private static final float VOLCANO_X = 650, VOLCANO_BASE = 446, VOLCANO_W = 260;

    public static void startVolcano(int era, float time) {
        if (volcanoEra == era) return; // staat er al
        volcanoEra = era;
        volcanoSince = time;
    }

    private static float volcanoHeight() {
        Texture t = GameApp.getTexture("navy-event_volcano");
        return VOLCANO_W * t.getHeight() / t.getWidth();
    }

    /** Hoogte van de krater als de vulkaan helemaal boven water staat. */
    private static float volcanoCraterY() {
        return VOLCANO_BASE + volcanoHeight() * (1 - 58f / 270f);
    }

    public static void volcano(int era, float time) {
        if (era != volcanoEra) return;
        Texture t = GameApp.getTexture("navy-event_volcano");
        float h = volcanoHeight();
        float rise = Math.min(1, (time - volcanoSince) / RandomEvent.VOLCANO_RISE);
        rise = 1 - (1 - rise) * (1 - rise);
        float shake = rise < 1 ? (float) Math.sin(time * 60) * 2 : 0;
        float visible = h * rise;                       // alleen het deel boven water tekenen
        int rows = Math.max(1, Math.round(t.getHeight() * visible / h));
        var batch = GameApp.getSpriteBatch();
        batch.draw(new TextureRegion(t, 0, 0, t.getWidth(), rows), VOLCANO_X - VOLCANO_W / 2 + shake, VOLCANO_BASE, VOLCANO_W, visible);
        if (rise < 1) return;
        // gloeiende krater en rook die blijft opstijgen
        float craterY = volcanoCraterY();
        Texture glow = GameApp.getTexture("navy-laserglow");
        float pulse = .7f + .3f * (float) Math.sin(time * 3);
        batch.setColor(1f, .5f, .15f, .8f * pulse);
        batch.draw(glow, VOLCANO_X - 50, craterY - 16, 100, 44);
        Texture smoke = GameApp.getTexture("navy-event_smoke");
        for (int k = 0; k < 5; k++) {
            float phase = ((time - volcanoSince) * .22f + k / 5f) % 1;
            float size = 40 + phase * 70;
            float sx = VOLCANO_X + phase * 40 + (float) Math.sin(phase * 6 + k) * 8;
            float sy = craterY + phase * 150;
            batch.setColor(1, 1, 1, .85f * (1 - phase) * Math.min(1, phase * 6));
            batch.draw(smoke, sx - size / 2, sy, size, size * smoke.getHeight() / smoke.getWidth());
        }
        batch.setColor(Color.WHITE);
    }

    // ------------------------------------------------------------------
    // Nuke-animatie
    // ------------------------------------------------------------------
    private static float clamp01(float v) { return Math.max(0, Math.min(1, v)); }
    private static float easeOut(float v) { v = clamp01(v); return 1 - (1 - v) * (1 - v) * (1 - v); }

    /** Plaatje met de onderkant in het midden op (cx, bottom), met eigen breedte/hoogte en kleur. */
    private static void drawStretched(String tex, float cx, float bottom, float w, float h,
                                      float r, float g, float b, float a) {
        if (a <= 0 || w <= 0 || h <= 0) return;
        var batch = GameApp.getSpriteBatch();
        batch.setColor(r, g, b, a);
        batch.draw(GameApp.getTexture(tex), cx - w / 2, bottom, w, h);
        batch.setColor(Color.WHITE);
    }

    private static void nuke(RandomEvent e, float time, float water) {
        float t = e.time, cx = 640;
        Texture glow = GameApp.getTexture("navy-laserglow");
        var batch = GameApp.getSpriteBatch();
        if (t < RandomEvent.NUKE_FALL) {
            // 1. alarm: rood knipperend scherm en een doelwit op het water
            float f = t / RandomEvent.NUKE_FALL;
            drawFlash(1, .1f, .05f, .16f * (float) Math.abs(Math.sin(t * 7)));
            float ring = 160 - 110 * f + 10 * (float) Math.sin(t * 12);
            drawStretched("navy-event_shock", cx, water - 8, ring, ring * .12f, 1, .25f, .2f, .5f + .4f * f);
            batch.setColor(1, .2f, .1f, .35f + .3f * f);
            batch.draw(glow, cx - 30, water - 10, 60, 24);
            batch.setColor(Color.WHITE);
            // 2. bom valt steeds sneller, met een rookspoor erachter
            float y = water + (1 - f * f) * 560;
            float wobble = (float) Math.sin(t * 9) * 4;
            for (int i = 1; i <= 8; i++) {
                float back = i * .07f;
                if (t - back < 0) break;
                float pf = (t - back) / RandomEvent.NUKE_FALL;
                float py = water + (1 - pf * pf) * 560 + 70;
                float size = 22 + i * 5;
                drawStretched("navy-event_smoke", cx + (float) Math.sin(i * 1.7f) * 4, py, size, size * .78f, 1, 1, 1, .55f - i * .06f);
            }
            drawCentered("navy-event_nuke", cx, y, 46, 1, wobble);
            return;
        }
        float k = t - RandomEvent.NUKE_FALL;                    // tijd sinds de ontploffing
        float fade = clamp01((RandomEvent.NUKE_TIME - t) / 2.5f); // aan het eind lost alles op
        float dark = 1 - .4f * clamp01(k / 4.5f);               // wolk wordt donkerder als hij afkoelt

        // 3. vuurbal en hete gloed op de plek van de inslag
        float burst = easeOut(k / .5f);
        float gs = 120 + 520 * burst;
        batch.setColor(1, .85f, .5f, clamp01(1 - k / 1.6f));
        batch.draw(glow, cx - gs / 2, water - gs * .35f, gs, gs * .8f);
        batch.setColor(1, .45f, .15f, .6f * clamp01(1 - k / 3.5f) * fade);
        batch.draw(glow, cx - 220, water - 60, 440, 160);
        batch.setColor(Color.WHITE);

        // 4. twee schokgolven die over het water wegrollen
        for (int w = 0; w < 2; w++) {
            float s = k - w * .35f;
            if (s < 0 || s > 1.4f) continue;
            float sw = 120 + s * 1500;
            drawStretched("navy-event_shock", cx, water - 10 - s * 6, sw, 26 + s * 40, 1, 1, 1, 1 - s / 1.4f);
        }

        // 5. waterkolom die omhoog spuit en weer inzakt
        float up = easeOut(k / .45f), down = clamp01((k - .6f) / 1.1f);
        float colH = 260 * up * (1 - down * down);
        drawStretched("navy-event_column", cx, water - 12, 110 + 120 * up, colH, 1, 1, 1, clamp01(1 - down));

        // 6. paddenstoelwolk: steel groeit, kap stijgt en wordt breder, ademt een beetje
        float rise = easeOut(k / 2.6f);
        float stemH = 30 + 300 * rise;
        float stemW = 70 + 70 * rise;
        float stemBottom = water - 26;
        float breathe = 1 + .035f * (float) Math.sin(time * 3.2f);
        float drift = clamp01((k - 3.5f) / 3f) * 40;            // alles drijft omhoog tijdens het oplossen
        float g = dark, a = fade;
        drawStretched("navy-event_stem", cx, stemBottom + drift * .5f, stemW, stemH, g, g * .95f, g * .9f, a);
        // condensring rond de steel
        float ringK = clamp01((k - .5f) / 2.5f);
        if (ringK > 0 && ringK < 1) {
            float rw = 200 + 220 * ringK;
            drawStretched("navy-event_ring", cx, stemBottom + stemH * .55f + drift, rw, rw * .29f, 1, 1, 1, .9f * (1 - ringK) * a);
        }
        float capW = (150 + 290 * rise) * breathe;
        float capH = capW * 280f / 440f;
        float capBottom = stemBottom + stemH - capH * .32f + drift;
        drawStretched("navy-event_cap", cx, capBottom, capW, capH, g, g * .95f, g * .9f, a);
        // gloed in de kap (dooft langzaam uit)
        batch.setColor(1, .6f, .2f, .45f * clamp01(1 - k / 4f) * a);
        batch.draw(glow, cx - capW * .4f, capBottom + capH * .1f, capW * .8f, capH * .55f);
        batch.setColor(Color.WHITE);

        // 7. rook die over het water wegrolt
        for (int i = 0; i < 8; i++) {
            float s = clamp01((k - .3f) / 4f);
            if (s <= 0) break;
            float dir = i % 2 == 0 ? -1 : 1;
            float sx = cx + dir * (40 + s * (120 + i * 26));
            float size = 50 + s * 70 + i * 6;
            drawStretched("navy-event_smoke", sx, water - 18 + (i % 3) * 6, size, size * .78f, .75f, .7f, .68f, .8f * (1 - s) * a);
        }

        // 8. gloeiende brokstukken die omhoog vliegen en terugvallen
        for (int i = 0; i < 26; i++) {
            float ang = (float) Math.toRadians(25 + (i * 137.5f) % 130);
            float speed = 260 + (i * 53) % 220;
            float s = k - (i % 4) * .05f;
            if (s < 0) continue;
            float px = cx + (float) Math.cos(ang) * speed * s;
            float py = water + 20 + (float) Math.sin(ang) * speed * s - 330 * s * s;
            float life = clamp01(1 - s / 2.2f);
            if (py < water - 10 || life <= 0) continue;
            float sz = 10 + (i % 3) * 5;
            batch.setColor(1, .7f - (i % 3) * .15f, .2f, life);
            batch.draw(glow, px - sz / 2, py - sz / 2, sz, sz);
        }
        batch.setColor(Color.WHITE);

        // 9. verblindende flits, daarna een oranje gloed over het hele scherm
        drawFlash(1, 1, .95f, clamp01(1 - k / .8f));
        drawFlash(1, .5f, .15f, .22f * clamp01(1 - k / 4f) * fade);
    }

    /** Licht over het hele scherm (bliksem, nuke). */
    private static void drawFlash(float r, float g, float b, float a) {
        if (a <= 0) return;
        var batch = GameApp.getSpriteBatch();
        batch.setColor(r, g, b, a);
        batch.draw(GameApp.getTexture("navy-event_flash"), 0, 0, 1280, 720);
        batch.setColor(Color.WHITE);
    }

    private static void setLaserTint(boolean player, float red, float green, float blue, float alpha) {
        var batch = GameApp.getSpriteBatch();
        if (player) batch.setColor(red, green, blue, alpha);
        else batch.setColor(1, .78f, .78f, alpha);
    }

    /** Thors Hamer: draaiende hamer met een blauw spoor van bliksem erachter. */
    public static void hammer(AbilityHammer h) {
        Texture tex = GameApp.getTexture("navy-hammer");
        float w = 46, ht = w * tex.getHeight() / tex.getWidth();
        var batch = GameApp.getSpriteBatch();
        int moveDir = h.returning ? -h.dir : h.dir;
        // spoor: een paar vage kopieen achter de hamer
        for (int i = 3; i >= 1; i--) {
            batch.setColor(.55f, .85f, 1f, .18f * (4 - i) / 3f);
            batch.draw(tex, h.x - moveDir * i * 14 - w / 2, AbilityHammer.HEIGHT - ht / 2, w / 2, ht / 2,
                    w, ht, 1, 1, h.rotation + moveDir * i * 25, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
        }
        batch.setColor(Color.WHITE);
        batch.draw(tex, h.x - w / 2, AbilityHammer.HEIGHT - ht / 2, w / 2, ht / 2,
                w, ht, 1, 1, h.rotation, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
    }

    /** Inslag in het water: een kleine plons die iets groeit en vervaagt. */
    public static void impact(float[] hit) {
        float t=hit[2]/.55f;
        Texture splash=GameApp.getTexture("navy-splash");
        float scale=hit.length>4?hit[4]:1; // grote inslagen (vulkaan) geven een grotere plons
        float width=(30+t*26)*scale, height=width*splash.getHeight()/splash.getWidth();
        GameApp.getSpriteBatch().setColor(1,1,1,1-t*t);
        GameApp.getSpriteBatch().draw(splash,hit[0]-width/2,hit[1]-6,width,height);
        GameApp.getSpriteBatch().setColor(Color.WHITE);
    }

    /** Verwijder losse randfragmenten van het naastgelegen figuurtje. */
    private static void clean(Pixmap p, int left, int right) {
        p.setBlending(Pixmap.Blending.None);
        int w=right-left, h=p.getHeight();
        boolean[] visited=new boolean[w*h];
        int[] queue=new int[w*h];
        for(int start=0;start<w*h;start++) {
            if(visited[start]) continue;
            int sx=start%w+left, sy=start/w;
            if((p.getPixel(sx,sy)&255)<32) { visited[start]=true; continue; }
            int head=0,tail=1; queue[0]=start; visited[start]=true;
            while(head<tail) {
                int n=queue[head++], x=n%w,y=n/w;
                for(int dy=-1;dy<=1;dy++) for(int dx=-1;dx<=1;dx++) {
                    int nx=x+dx,ny=y+dy;
                    if(nx<0||nx>=w||ny<0||ny>=h) continue;
                    int next=ny*w+nx;
                    if(!visited[next] && (p.getPixel(nx+left,ny)&255)>=32) {
                        visited[next]=true; queue[tail++]=next;
                    }
                }
            }
            if(tail<500) for(int i=0;i<tail;i++) p.drawPixel(queue[i]%w+left,queue[i]/w,0);
        }
    }

    private static TextureRegion trim(Texture texture, Pixmap pixels, int left, int right) {
        int minX=right, maxX=left, minY=pixels.getHeight(), maxY=0;
        for (int x=left; x<right; x++) for (int y=0; y<pixels.getHeight(); y++) {
            if ((pixels.getPixel(x,y)&255)>90) {
                minX=Math.min(minX,x); maxX=Math.max(maxX,x);
                minY=Math.min(minY,y); maxY=Math.max(maxY,y);
            }
        }
        return new TextureRegion(texture,minX,minY,maxX-minX+1,maxY-minY+1);
    }

    private static void sprite(TextureRegion r, float x, float y, float width, boolean player) {
        sprite(r, x, y, width, player, true);
    }

    private static void sprite(TextureRegion r, float x, float y, float width, boolean player, boolean tintEnemy) {
        float h=width*r.getRegionHeight()/r.getRegionWidth();
        if (!player && tintEnemy) GameApp.getSpriteBatch().setColor(1f,.72f,.72f,1f);
        GameApp.getSpriteBatch().draw(r, player ? x-width/2 : x+width/2, y, player ? width : -width, h);
        GameApp.getSpriteBatch().setColor(Color.WHITE);
    }

    public static void background(int era) { GameApp.drawTexture("navy-bg"+era,0,0,1280,720); }

    static void futureAirBattle(FutureAirBattle battle) {
        battle.draw(GameApp.getSpriteBatch(), teamSprite(4, 4, true), teamSprite(4, 4, false));
    }
    /** Hoeveel de boot op dit moment omhoog/omlaag deint. Turrets en palen bewegen hiermee mee. */
    public static float baseBob(float time) {
        return (float)Math.sin(time*1.5f)*3;
    }

    /** Onderkant van de boot (zonder deinen). De onderzeeer ligt dieper. */
    private static float boatBottom(int era) {
        return Drawing.WATER_Y + switch (era) {
            case 3 -> -4;
            case 4 -> 6;
            default -> -16;
        };
    }

    private static float boatHeight(int era) {
        TextureRegion boat = sprites[era][4];
        return BOAT_WIDTH * boat.getRegionHeight() / boat.getRegionWidth();
    }

    /** Onderkant van het boot-plaatje zelf (de onderzeeer steekt voor 30% onder water). */
    private static float spriteBottom(int era) {
        return era == 3 ? boatBottom(3) - boatHeight(3) * SUB_UNDER : boatBottom(era);
    }

    /** Waar de onderkant van de turretpalen zit (zonder deinen). */
    public static float postBottomY(int era) {
        return spriteBottom(era) + (1 - POST_BOTTOM[era]) * boatHeight(era);
    }

    /** Tekent het voorste stuk van de boot opnieuw, over de turretpalen heen. */
    public static void boatFront(Team t, float time) {
        if (t.era == 4) return; // het slagschip heeft montagepunten op de romp zelf
        float x = t.isPlayer ? 113 : 1167;
        sprite(boatFront[t.era], x, spriteBottom(t.era) + baseBob(time), BOAT_WIDTH, t.isPlayer);
    }

    public static void base(Team t, float time) {
        float bob=baseBob(time);
        float x=t.isPlayer ? 113 : 1167;
        if (t.era == 3) {
            // Onderzeeer-schip: ligt half onder water
            submerged(sprites[3][4], x, boatBottom(3)+bob, BOAT_WIDTH, t.isPlayer, SUB_UNDER);
            return;
        }
        if (t.era == 4) {
            float center = alienHullCenter(t) + t.dir * FUTURE_SHIP_SHIFT;
            sprite(teamSprite(4, 4, t.isPlayer), center, boatBottom(4) + bob,
                    ALIEN_BOAT_WIDTH * FUTURE_SHIP_SCALE, t.isPlayer, false);
            return;
        }
        sprite(sprites[t.era][4], x, boatBottom(t.era)+bob, BOAT_WIDTH, t.isPlayer);
    }

    /**
     * Tekent een sprite die deels onder water ligt (de onderzeeers).
     * Het deel onder de waterlijn wordt blauwig en doorzichtig getekend, het deel erboven gewoon.
     *
     * @param waterY waterlijn
     * @param under  welk deel van de hoogte onder water ligt (0.3 = onderste 30%)
     */
    private static void submerged(TextureRegion r, float x, float waterY, float width, boolean player, float under) {
        float h = width * r.getRegionHeight() / r.getRegionWidth();
        float bottom = waterY - h * under;
        float left = player ? x - width / 2 : x + width / 2;
        float w = player ? width : -width;
        var batch = GameApp.getSpriteBatch();
        // 1. Hele sprite, blauwig en half doorzichtig: dit is het deel dat je door het water heen ziet
        batch.setColor(.35f, .6f, .75f, .45f * tintA);
        batch.draw(r, left, bottom, w, h);
        // 2. Alleen het deel boven de waterlijn, in normale kleuren
        int topRows = Math.max(1, Math.round(r.getRegionHeight() * (1 - under)));
        TextureRegion top = new TextureRegion(r, 0, 0, r.getRegionWidth(), topRows);
        setTint(player);
        batch.draw(top, left, waterY, w, h * topRows / r.getRegionHeight());
        batch.setColor(Color.WHITE);
    }
    /**
     * Zwemmende troep (de duiker): het vlotje onder het plaatje wordt weggelaten,
     * hoofd en schouders steken boven het water uit, de rest zie je vaag onder water.
     *
     * @param bodyPart  welk deel van de hoogte bij het poppetje hoort (daaronder zit het vlotje)
     * @param abovePart welk deel van de hoogte boven water uitsteekt
     */
    private static void swim(TextureRegion r, float x, float waterY, float width, boolean player,
                             float bodyPart, float abovePart, float angle) {
        swim(r, x, waterY, width, player, bodyPart, abovePart, angle, .4f);
    }

    /** Zoals hierboven, maar met een eigen doorzichtigheid voor het deel onder water. */
    private static void swim(TextureRegion r, float x, float waterY, float width, boolean player,
                             float bodyPart, float abovePart, float angle, float underwaterAlpha) {
        float h = width * r.getRegionHeight() / r.getRegionWidth();
        int bodyRows = Math.round(r.getRegionHeight() * bodyPart);
        int aboveRows = Math.round(r.getRegionHeight() * abovePart);
        TextureRegion body = new TextureRegion(r, 0, 0, r.getRegionWidth(), bodyRows);
        TextureRegion top = new TextureRegion(r, 0, 0, r.getRegionWidth(), aboveRows);
        float bodyH = h * bodyPart, topH = h * abovePart;
        var batch = GameApp.getSpriteBatch();
        float sx = player ? 1 : -1, rot = player ? angle : -angle;
        // Onder water: blauwig en doorzichtig
        batch.setColor(.35f, .6f, .75f, underwaterAlpha * tintA);
        batch.draw(body, x - width / 2, waterY - (bodyH - topH), width / 2, bodyH - topH, width, bodyH, sx, 1, rot);
        // Boven water: normaal
        setTint(player);
        batch.draw(top, x - width / 2, waterY, width / 2, 0, width, topH, sx, 1, rot);
        batch.setColor(Color.WHITE);
    }

    /** Hoe lang een dode troep erover doet om weg te zinken (seconden). */
    public static final float SINK_TIME = .9f;

    /** Dode troep: kantelt, zakt het water in en vervaagt. */
    public static void sinking(Unit u, float time) {
        float t = Math.min(1, (time - u.deathTime) / SINK_TIME);
        boolean player = u.ownedByPlayer;
        float width = troopWidth(u);
        float y = Drawing.WATER_Y - 7 - t * t * 38;
        tintR = 1; tintG = 1 - t * .3f; tintB = 1 - t * .3f; tintA = 1 - t;
        if (u.era == 3 && u.type.kind == UnitType.TANK) {
            submerged(sprites[3][2], u.x, Drawing.WATER_Y - 1 - t * 30, width, player, .33f + t * .5f);
        } else if (u.era == 3 && u.type.kind == UnitType.MELEE) {
            swim(sprites[3][0], u.x, Drawing.WATER_Y - 1 - t * 26, width, player, 1f, Math.max(.05f, .72f - t * .65f), -t * 20);
        } else {
            pose(teamSprite(u.era, u.type.kind, player), u.x, y, width, player, -t * 28, 1, u.era != 4);
        }
        tintR = tintG = tintB = tintA = 1;
    }

    /** Bovenkant van het plaatje van een troep (zonder deinen), voor de hp-balk er vlak boven. */
    public static float unitTop(Unit u) {
        float width = troopWidth(u);
        if (u.era == 3 && u.type.kind == UnitType.TANK) {
            TextureRegion r = sprites[3][2];
            return Drawing.WATER_Y - 1 + width * r.getRegionHeight() / r.getRegionWidth() * (1 - .33f);
        }
        if (u.era == 3 && u.type.kind == UnitType.MELEE) {
            TextureRegion r = sprites[3][0];
            return Drawing.WATER_Y - 1 + width * r.getRegionHeight() / r.getRegionWidth() * .72f;
        }
        TextureRegion r = sprites[u.era][u.type.kind];
        return Drawing.WATER_Y - 7 + width * r.getRegionHeight() / r.getRegionWidth();
    }

    public static void unit(Unit u, boolean player, float time) {
        boolean alien = u.era == 4;
        float since = alien ? time - u.lastAttackTime : u.type.attackInterval - u.attackTimer;
        // pulse: 0..1..0 vlak na een aanval (de klap zelf)
        float pulse = (alien || u.attacking) && since >= 0 && since < .3f
                ? (float) Math.sin(since / .3f * Math.PI) : 0;
        // windup: aanloop vlak voor de volgende klap (een beetje naar achteren leunen)
        float windup=u.attacking && u.attackTimer>0 && u.attackTimer<.2f?1-u.attackTimer/.2f:0;
        float pace=u.type.kind==UnitType.TANK?.65f:1f;
        float speed=u.era==0?3.3f:u.era==1?6f:u.era==2?1.8f:9f;
        float wave=(float)Math.sin(time*speed*pace+u.bobTime);
        float angle=wave*(u.era==0?2.8f:u.era==1?1.6f:u.era==2?2f:.5f);
        float shift=0, stretch=1, lift=0;

        // Varen: iets schommelen, voorover leunen en zacht op en neer op de maat van het peddelen.
        // moveBlend loopt geleidelijk van 0 naar 1, dus geen schokken als een troep in de rij even stilstaat.
        float m = u.moveBlend;
        if (m > 0.001f) {
            float paddleSpeed = Math.min(speed, 4f) * 1.1f * pace;   // niet te snel, ook in snelle tijdperken
            float paddle=(float)Math.sin(time*paddleSpeed+u.bobTime);
            angle+=(paddle*2f-3f)*m;
            lift+=paddle*paddle*1.2f*m;                              // zacht (geen harde knik zoals bij abs)
        }
        if (!u.attacking) {
            // Stilstaan: rustig ademen
            stretch*=1+(float)Math.sin(time*2.2f+u.bobTime)*.022f*(1-m);
        }

        switch (u.type.kind) {
            case UnitType.MELEE -> { // naar achteren halen, dan naar voren uitvallen
                shift+=-3*windup+9*pulse;
                angle+=-6*windup+10*pulse;
                stretch*=1-.06f*pulse;
            }
            case UnitType.RANGED -> { // terugslag na het schieten/gooien
                shift+=-4*pulse+1.5f*windup;
                angle+=-6*pulse;
                stretch*=1+.05f*pulse;
            }
            default -> { // zwaar: inveren en dan neerbeuken
                shift+=5*pulse-2*windup;
                stretch*=1+.06f*windup-.12f*pulse;
                angle+=4*pulse;
            }
        }
        if (u.era==0) stretch*=1+wave*.025f;

        // Geraakt: korte rode flits en een trilling
        float hitAge=time-u.lastHitTime;
        if (hitAge>=0 && hitAge<.18f) {
            float k=1-hitAge/.18f;
            tintR=1; tintG=1-.55f*k; tintB=1-.55f*k;
            shift+=(float)Math.sin(time*90)*2.5f*k;
        }

        float drawX=u.x+(player?shift:-shift);
        float width=troopWidth(u);
        float y = Drawing.WATER_Y - 7 + bob(u,time) + lift;
        if (u.era == 3 && u.type.kind == UnitType.TANK) {
            // Onderzeeer-troep: half onder water
            submerged(sprites[3][2], drawX, Drawing.WATER_Y-1+bob(u,time)+lift*.5f, width, player, .33f);
        } else if (u.era == 3 && u.type.kind == UnitType.MELEE) {
            // Duiker: zwemt in het water in plaats van op een vlotje
            swim(sprites[3][0], drawX, Drawing.WATER_Y-1+bob(u,time)+lift, width, player, 1f, .72f, angle);
        } else {
            pose(teamSprite(u.era, u.type.kind, player), drawX, y, width, player, angle, stretch, !alien);
        }
        tintR=tintG=tintB=tintA=1;
        if (alien && since >= 0 && since < .32f) {
            int dir = player ? 1 : -1;
            switch (u.type.kind) {
                case UnitType.MELEE -> AlienAttackArt.slash(drawX + dir * width * .33f, y + width * .42f, dir, width, since);
                case UnitType.RANGED -> AlienAttackArt.muzzle(alienUnitMuzzleX(u, drawX, dir),
                        alienUnitMuzzleY(u, time) + lift, dir, since);
                case UnitType.TANK -> AlienAttackArt.shockwave(drawX + dir * width * .44f, y + 9, dir, width, since);
            }
        } else if (!alien && u.attacking && since >= 0 && since < .22f && u.type.kind != UnitType.RANGED) {
            sprite(attacks[u.era][u.type.kind],u.x+(player?1:-1)*u.type.size*.8f,Drawing.WATER_Y+6,42+u.type.size*.5f,player);
        }
    }
    /**
     * Staande paal van een turretplek. Het plaatje wordt herhaald (niet uitgerekt),
     * zodat touw/banden er bij een lange en een korte paal hetzelfde uitzien.
     */
    public static void turretPost(float cx, float bottomY, float topY, float width, int era, boolean player) {
        Texture tex = turretPost[era];
        float tileH = width * tex.getHeight() / tex.getWidth();
        var batch = GameApp.getSpriteBatch();
        if (!player) batch.setColor(1f,.72f,.72f,1f);
        for (float y = bottomY; y < topY; y += tileH) {
            float h = Math.min(tileH, topY - y);
            int srcH = Math.max(1, Math.round(tex.getHeight() * h / tileH));
            batch.draw(tex, cx - width / 2, y, width, h, 0, tex.getHeight() - srcH, tex.getWidth(), srcH, false, false);
        }
        batch.setColor(Color.WHITE);
    }

    /** Platform bovenop een turretpaal. */
    public static void turretPlatform(float cx, float y, float width, float height, int era, boolean player) {
        if (!player) GameApp.getSpriteBatch().setColor(1f,.72f,.72f,1f);
        GameApp.getSpriteBatch().draw(turretPlatform[era], cx - width / 2, y, width, height);
        GameApp.getSpriteBatch().setColor(Color.WHITE);
    }

    private static float alienHullCenter(Team team) {
        return team.isPlayer ? ALIEN_BOAT_CENTER : Drawing.WORLD_WIDTH - ALIEN_BOAT_CENTER;
    }

    // Alleen de getekende bevestiging schaalt; het bereik en de botsingsgrenzen blijven gelijk.
    static float mountX(Team team, float x) {
        if (team.era != 4) return x;
        float center = alienHullCenter(team);
        return center + (x - center) * FUTURE_SHIP_SCALE + team.dir * FUTURE_SHIP_SHIFT;
    }

    static float mountY(Team team, float y) {
        if (team.era != 4) return y;
        float bottom = boatBottom(4);
        return bottom + (y - bottom) * FUTURE_SHIP_SCALE;
    }

    static float turretWidth(int shipEra) {
        return shipEra == 4 ? 40 * FUTURE_SHIP_SCALE : 62;
    }

    static float turretHeight(Turret turret, int shipEra) {
        TextureRegion region = sprites[turret.era][3];
        return turretWidth(shipEra) * region.getRegionHeight() / region.getRegionWidth();
    }

    static float turretSpriteX(Turret turret, Team team) {
        // De loop steekt uit, waardoor de voet links van het midden van de sprite zit.
        float offset = team.era == 4 && turret.era == 4 ? team.dir * 6.5f : 0;
        return mountX(team, turret.x + offset);
    }

    static float alienUnitMuzzleX(Unit unit, float centerX, int dir) {
        return centerX + dir * troopWidth(unit) * .38f;
    }

    static float alienUnitMuzzleY(Unit unit, float time) {
        return Drawing.WATER_Y - 7 + bob(unit, time) + troopWidth(unit) * .35f;
    }

    private static float turretPixelScale(Team team) {
        return turretWidth(team.era) / sprites[4][3].getRegionWidth();
    }

    private static float barrelPivotX(Turret turret, Team team) {
        return turretSpriteX(turret, team) + team.dir * (BARREL_PIVOT_X * turretPixelScale(team) - turretWidth(team.era) / 2);
    }

    private static float barrelPivotY(Turret turret, Team team, float bob) {
        return mountY(team, turret.y - 8) + bob + (sprites[4][3].getRegionHeight() - BARREL_PIVOT_Y) * turretPixelScale(team);
    }

    static void aimTurret(Turret turret, Team team, Unit target, float bob, float dt) {
        float desired = 0;
        if (target != null) {
            float dx = Math.max(12, team.dir * (target.x - barrelPivotX(turret, team)));
            float dy = Drawing.WATER_Y + 8 - barrelPivotY(turret, team, bob);
            desired = MathUtils.clamp(MathUtils.atan2(dy, dx), -.54f, .29f);
        }
        turret.barrelPitch = MathUtils.lerp(turret.barrelPitch, desired, 1 - (float)Math.exp(-14 * dt));
    }

    private static float recoil(Team team, float age) {
        float scale = team.era == 4 ? FUTURE_SHIP_SCALE : 1;
        return 3f * scale * Math.max(0, 1f - age / .17f);
    }

    private static float barrelReach(Team team, float age) {
        return (sprites[4][3].getRegionWidth() - BARREL_PIVOT_X - 1) * turretPixelScale(team) - recoil(team, age);
    }

    static float alienTurretMuzzleX(Turret turret, Team team, float age) {
        return barrelPivotX(turret, team) + team.dir * MathUtils.cos(turret.barrelPitch) * barrelReach(team, age);
    }

    static float alienTurretMuzzleY(Turret turret, Team team, float bob, float age) {
        return barrelPivotY(turret, team, bob) + MathUtils.sin(turret.barrelPitch) * barrelReach(team, age);
    }

    public static void turret(Turret turret, Team team, float bob, float time) {
        if (turret.era != 4) {
            sprite(teamSprite(turret.era, 3, team.isPlayer), turretSpriteX(turret, team),
                    mountY(team, turret.y - 8) + bob, turretWidth(team.era), team.isPlayer, true);
            return;
        }
        float age = time - turret.lastAttackTime;
        float pitch = turret.barrelPitch;
        float scale = turretPixelScale(team);
        int index = team.isPlayer ? 0 : 1;
        TextureRegion barrel = alienTurretBarrels[index], body = alienTurretBodies[index];
        var batch = GameApp.getSpriteBatch();
        float originX = (BARREL_PIVOT_X - BARREL_X) * scale + recoil(team, age);
        float originY = (BARREL_Y + BARREL_HEIGHT - BARREL_PIVOT_Y) * scale;
        batch.draw(barrel, barrelPivotX(turret, team) - originX, barrelPivotY(turret, team, bob) - originY,
                originX, originY, barrel.getRegionWidth() * scale, barrel.getRegionHeight() * scale,
                team.dir, 1, pitch * team.dir * MathUtils.radiansToDegrees);
        float left = turretSpriteX(turret, team) - team.dir * turretWidth(team.era) / 2;
        batch.draw(body, left, mountY(team, turret.y - 8) + bob,
                team.dir * body.getRegionWidth() * scale, body.getRegionHeight() * scale);
        if (age >= 0 && age < AlienAttackArt.MUZZLE_DURATION) {
            AlienAttackArt.muzzle(alienTurretMuzzleX(turret, team, age), alienTurretMuzzleY(turret, team, bob, age),
                    team.dir, age, pitch, team.era == 4 ? FUTURE_SHIP_SCALE : 1);
        }
    }

    public static void projectile(Projectile projectile) {
        if (projectile.textureEra == 4) {
            AlienAttackArt.bolt(projectile);
            return;
        }
        sprite(attacks[projectile.textureEra][projectile.textureKind], projectile.x, projectile.y - 9,
                projectile.textureKind == 1 ? 38 : 48, projectile.owner.isPlayer);
    }
    public static void gold() { GameApp.drawTexture("navy-gold",548,657,38,38); }
}

