package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import nl.saxion.game.cavemannavy.HudTheme.State;
import nl.saxion.game.cavemannavy.HudTheme.Tone;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

import java.util.ArrayList;

/**
 * Het speelscherm van Caveman Navy.
 *
 * Elke frame gebeurt er dit (zie render):
 *  1. input verwerken (muis en toetsenbord)
 *  2. de wereld updaten (troepen, turrets, projectielen, AI)
 *  3. alles tekenen
 */
public class GameScreen extends ScalableGameScreen {

    // Knoppen onderin het scherm
    private static final float BTN_Y = 14;
    private static final float OVERKILL_RADIUS = 40; // kleine aoe voor overgebleven schade
    private static final float BTN_H = 82;
    private static final float[] UNIT_BTN_X = {15, 171, 327};
    private static final float UNIT_BTN_W = 148;
    private static final float TURRET_BTN_X = 483;
    private static final float TURRET_BTN_W = 140;
    private static final float UPGRADE_BTN_X = 631;
    private static final float UPGRADE_BTN_W = 140;
    private static final float ABILITY_BTN_X = 779;
    private static final float ABILITY_BTN_W = 160;
    private static final float EVOLVE_BTN_X = 947;
    private static final float EVOLVE_BTN_W = 140;
    // Troepen doen extra schade aan een base, zodat een goede aanval het spel ook echt beslist
    private static final float BASE_DAMAGE_MULTIPLIER = 2f;
    private static final float PAUSE_BTN_X = 1124;
    private static final float PAUSE_BTN_W = 140;
    // Knoppen in het pauzemenu
    private static final float MENU_BTN_X = 540;
    private static final float MENU_BTN_W = 200;
    private static final float MENU_BTN_H = 60;
    private static final float RESUME_BTN_Y = 330;
    private static final float QUIT_BTN_Y = 250;
    // Sandbox-paneel bovenin: rechterkant besturen, events starten en slagveld resetten.
    private static final float SB_BTN_Y = 528;
    private static final float SB_BTN_H = 46;
    private static final float SB_BTN_W = 128;
    private static final float SB_BTN_GAP = 8;
    private static final int SB_BUTTONS = 9;
    private static final int SB_RIGHT_UPGRADE = 7;
    private static final int SB_RIGHT_TURRET = 8;
    private static final float SB_FIRST_X = 640 - (SB_BUTTONS * SB_BTN_W + (SB_BUTTONS - 1) * SB_BTN_GAP) / 2;

    static boolean localVersus;
    static boolean tutorialMode;      // gekozen in het menu: met uitleg spelen
    private Tutorial tutorial;        // null als er geen tutorial is
    private static final String[] LEFT_UNIT_KEYS = {"A", "W", "D"};
    private static final String[] RIGHT_UNIT_KEYS = {"Links", "Omhoog", "Rechts"};

    private Team player;
    private Team enemy;
    private EnemyAI ai;
    private final ArrayList<float[]> impacts=new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<AbilityShot> abilityShots = new ArrayList<>();
    private final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
    private final ArrayList<AbilityRaft> rafts = new ArrayList<>();
    private final ArrayList<AbilityHammer> hammers = new ArrayList<>();
    private final ArrayList<AbilityCannon> cannons = new ArrayList<>();
    private final ArrayList<AbilityTorpedo> torpedoes = new ArrayList<>();
    private final ArrayList<AbilityLaser> lasers = new ArrayList<>();
    // Random events (vulkaan, bliksem, kraken, nuke, alien): raken beide kanten
    private RandomEvent event;
    private int eventRolledLevel = -1;   // voor welk level (tijdperk) er al gegooid is
    private boolean eventPending;        // komt er in dit tijdperk nog een event?
    private float eventProgressTarget;   // bij deze voortgang (0..1) richting het volgende tijdperk gebeurt het
    private float eventStartXpPlayer, eventStartXpEnemy;
    private float eventTimeTarget;       // (laatste tijdperk) op dit moment gebeurt het
    private final ArrayList<Faller> fallers = new ArrayList<>();
    private final ArrayList<Unit> sinking = new ArrayList<>(); // dode troepen die nog even wegzinken

    private int previewFrames;
    private float time = 0;
    private final HudTheme hud = new HudTheme();
    private final State[] hudStates = new State[8];
    private final FutureAirBattle futureAirBattle = new FutureAirBattle();
    private float endTime = 0; // hoe lang het potje duurde (in seconden), voor het eindscherm
    private boolean gameOver = false;
    private boolean paused = false;
    // Turret verkopen: klik op je eigen turret, dan verschijnt er een verkoopknop boven
    private static final float SELL_BTN_W = 116;
    private static final float SELL_BTN_H = 40;
    private static final float SELL_REFUND = 0.5f; // je krijgt 50% van de aankoopprijs terug
    private int selectedTurret = -1;               // welke turretplek van de speler is aangeklikt (-1 = geen)
    private boolean aiEnabled = true; // sandbox: de computer speelt zelf (uit = jij bestuurt de vijand)
    private boolean playerWon = false;
    private int musicEra = -1;

    public GameScreen() {
        super(1280, 720);
    }

    @Override
    public void show() {
        Colors.load();
        TextureArt.load();
        HudTheme.loadFonts();
        hud.register();
        resetGame();
        if (Boolean.getBoolean("navy.preview")) {
            player.era=enemy.era=Integer.getInteger("navy.preview.era",0);
            for(int i=0;i<3;i++) {
                player.units.add(new Unit(player.getEra().units[i],player.era,310+i*100));
                enemy.units.add(new Unit(enemy.getEra().units[i],enemy.era,970-i*100));
            }
            player.gold=enemy.gold=2000;
            buyTurret(player); buyTurret(enemy);
            if(Boolean.getBoolean("navy.preview.special")) useAbility(player);
        }
        hud.snap(player.era);
    }

    @Override
    public void hide() {
        GameApp.stopAllMusic();
        musicEra = -1;
        HudTheme.disposeFonts();
    }

    private void resetGame() {
        player = new Team(true, 20, 170);
        hud.snap(player.era);
        enemy = new Team(false, 1110, 1260);
        ai = localVersus ? null : new EnemyAI();
        tutorial = tutorialMode && !localVersus ? new Tutorial(player, enemy) : null;
        impacts.clear();
        projectiles.clear();
        abilityShots.clear();
        floatingTexts.clear();
        rafts.clear();
        hammers.clear();
        cannons.clear();
        torpedoes.clear();
        lasers.clear();
        event = null;
        eventRolledLevel = -1;
        eventPending = false;
        TextureArt.nukedEra = -1;
        TextureArt.volcanoEra = -1;
        sinking.clear();
        fallers.clear();
        time = 0;
        futureAirBattle.reset();
        endTime = 0;
        gameOver = false;
        paused = false;
        aiEnabled = true;
        selectedTurret = -1;
        playerWon = false;
        playEraMusic(0);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        WindowControls.update();
        float dt = Math.min(delta, 0.05f); // voorkomt rare sprongen als het spel even hapert

        handleInput();
        if (!gameOver && !paused && !tutorialCompleted()) {
            update(dt);
            if (player.era == 4) futureAirBattle.update(dt);
        }
        hud.update(player.era, dt);
        draw();
        if (Boolean.getBoolean("navy.preview") && ++previewFrames==Integer.getInteger("navy.preview.frames",8)) {
            int w=com.badlogic.gdx.Gdx.graphics.getBackBufferWidth();
            int h=com.badlogic.gdx.Gdx.graphics.getBackBufferHeight();
            byte[] pixels=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true);
            com.badlogic.gdx.graphics.Pixmap image=new com.badlogic.gdx.graphics.Pixmap(w,h,com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            image.getPixels().put(pixels);
            com.badlogic.gdx.graphics.PixmapIO.writePNG(com.badlogic.gdx.Gdx.files.absolute(System.getProperty("navy.preview.path")),image);
            image.dispose();
            com.badlogic.gdx.Gdx.app.exit();
        }
    }

    // ==================================================================
    // 1. INPUT
    // ==================================================================
    private void handleInput() {
        if (tutorialCompleted()) {
            // Tutorial gehaald: alleen de knop terug naar het beginscherm (of ENTER / SPATIE / ESC)
            boolean click = GameApp.isButtonJustPressed(Input.Buttons.LEFT)
                    && GameApp.pointInRect(getMouseX(), getMouseY(), TUTORIAL_BTN_X, TUTORIAL_BTN_Y, TUTORIAL_BTN_W, TUTORIAL_BTN_H);
            if (click || GameApp.isKeyJustPressed(Input.Keys.ENTER) || GameApp.isKeyJustPressed(Input.Keys.SPACE)
                    || GameApp.isKeyJustPressed(Input.Keys.ESCAPE)) {
                GameApp.switchScreen("MainMenuScreen");
            }
            return;
        }
        if (gameOver) {
            if (GameApp.isKeyJustPressed(Input.Keys.ENTER)) {
                resetGame();
            }
            if (GameApp.isKeyJustPressed(Input.Keys.ESCAPE)) {
                GameApp.switchScreen("MainMenuScreen");
            }
            return;
        }

        // Pauze: knop rechtsonder, P of ESC
        boolean clicked = GameApp.isButtonJustPressed(Input.Buttons.LEFT);
        float mouseX = getMouseX();
        float mouseY = getMouseY();
        boolean pauseClicked = clicked && GameApp.pointInRect(mouseX, mouseY, PAUSE_BTN_X, BTN_Y, PAUSE_BTN_W, BTN_H);
        if (GameApp.isKeyJustPressed(Input.Keys.P) || GameApp.isKeyJustPressed(Input.Keys.ESCAPE) || pauseClicked) {
            paused = !paused;
            return;
        }
        if (paused) {
            if (clicked && GameApp.pointInRect(mouseX, mouseY, MENU_BTN_X, RESUME_BTN_Y, MENU_BTN_W, MENU_BTN_H)) {
                paused = false;
            }
            if (clicked && GameApp.pointInRect(mouseX, mouseY, MENU_BTN_X, QUIT_BTN_Y, MENU_BTN_W, MENU_BTN_H)) {
                GameApp.switchScreen("MainMenuScreen");
            }
            return; // tijdens de pauze kun je niks kopen
        }

        if (localVersus) {
            handleVersusKeys(player, Input.Keys.A, Input.Keys.W, Input.Keys.D, Input.Keys.S, Input.Keys.SHIFT_LEFT);
            handleVersusKeys(enemy, Input.Keys.LEFT, Input.Keys.UP, Input.Keys.RIGHT, Input.Keys.DOWN, Input.Keys.SHIFT_RIGHT);
            return;
        }

        // Tutorial: verder met SPATIE, ENTER of een klik op het uitlegvak
        if (tutorial != null && !tutorial.isFreePlay()) {
            boolean boxClicked = clicked && GameApp.pointInRect(mouseX, mouseY,
                    Tutorial.BOX_X, Tutorial.BOX_Y, Tutorial.BOX_W, Tutorial.BOX_H);
            if (boxClicked || GameApp.isKeyJustPressed(Input.Keys.SPACE) || GameApp.isKeyJustPressed(Input.Keys.ENTER)) {
                tutorial.continuePressed();
            }
        }

        // Muis: eigen turret aanklikken en verkopen
        handleTurretClick(clicked, mouseX, mouseY);

        // Toetsenbord: 1 t/m 7
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_1)) buyUnit(player, 0);
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_2)) buyUnit(player, 1);
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_3)) buyUnit(player, 2);
        boolean turretClicked = clicked && GameApp.pointInRect(mouseX, mouseY, TURRET_BTN_X, BTN_Y, TURRET_BTN_W, BTN_H);
        boolean upgradeClicked = clicked && GameApp.pointInRect(mouseX, mouseY, UPGRADE_BTN_X, BTN_Y, UPGRADE_BTN_W, BTN_H);
        if (turretClicked || GameApp.isKeyJustPressed(Input.Keys.NUM_4)) buyTurret(player);
        if (upgradeClicked || GameApp.isKeyJustPressed(Input.Keys.NUM_5)) upgradeShip(player);
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_6)) useAbility(player);
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_7)) evolve(player);

        if (sandbox()) {
            handleSandboxInput(clicked, mouseX, mouseY);
        }

        // Muis: op een knop klikken
        if (GameApp.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mx = getMouseX();
            float my = getMouseY();
            for (int i = 0; i < 3; i++) {
                if (GameApp.pointInRect(mx, my, UNIT_BTN_X[i], BTN_Y, UNIT_BTN_W, BTN_H)) {
                    buyUnit(player, i);
                }
            }
            if (GameApp.pointInRect(mx, my, ABILITY_BTN_X, BTN_Y, ABILITY_BTN_W, BTN_H)) useAbility(player);
            if (GameApp.pointInRect(mx, my, EVOLVE_BTN_X, BTN_Y, EVOLVE_BTN_W, BTN_H)) evolve(player);
        }
    }

    // ==================================================================
    private void handleVersusKeys(Team team, int left, int up, int right, int down, int shift) {
        if (Gdx.input.isKeyPressed(shift)) {
            if (GameApp.isKeyJustPressed(left)) upgradeShip(team);
            if (GameApp.isKeyJustPressed(up)) useAbility(team);
            if (GameApp.isKeyJustPressed(right)) evolve(team);
        } else {
            if (GameApp.isKeyJustPressed(left)) buyUnit(team, 0);
            if (GameApp.isKeyJustPressed(up)) buyUnit(team, 1);
            if (GameApp.isKeyJustPressed(right)) buyUnit(team, 2);
            if (GameApp.isKeyJustPressed(down)) buyTurret(team);
        }
    }

    // ==================================================================
    // ACTIES (gebruikt door spelers en door de AI)
    // ==================================================================

    // ==================================================================
    // SANDBOX
    // ==================================================================

    private boolean sandbox() {
        return Difficulty.current.isSandbox();
    }

    /** In de sandbox hoeft de speler (niet de computer) nergens voor te betalen. */
    private boolean isFree(Team team) {
        return team.isPlayer && sandbox();
    }

    private boolean sandboxControlsRight(Team team) {
        return sandbox() && team == enemy && !aiEnabled;
    }

    /** Tekst op een knop: de prijs, of "Gratis" in de sandbox. */
    private String price(int cost) {
        return sandbox() ? "Free" : cost + " gold";
    }

    /** Mag dit team nu evolueren? In de sandbox mag de speler altijd (behalve in het laatste tijdperk). */
    private boolean canEvolveNow(Team team) {
        return isFree(team) ? !team.getEra().isLast() : team.canEvolve();
    }

    /** X-positie van een sandbox-knop. */
    private static float sandboxBtnX(int i) {
        return SB_FIRST_X + i * (SB_BTN_W + SB_BTN_GAP);
    }

    /**
     * Sandbox-besturing van de vijand.
     * Q / W / E = vijandelijke troep spawnen, A = vijandelijke special,
     * T = AI aan/uit, R = reset, V = event, U = schip rechts upgraden, I = turret rechts kopen.
     */
    private void handleSandboxInput(boolean clicked, float mx, float my) {
        boolean[] hit = new boolean[SB_BUTTONS];
        if (clicked) {
            for (int i = 0; i < SB_BUTTONS; i++) {
                hit[i] = GameApp.pointInRect(mx, my, sandboxBtnX(i), SB_BTN_Y, SB_BTN_W, SB_BTN_H);
            }
        }
        if (GameApp.isKeyJustPressed(Input.Keys.Q) || hit[0]) spawnEnemyUnit(0);
        if (GameApp.isKeyJustPressed(Input.Keys.W) || hit[1]) spawnEnemyUnit(1);
        if (GameApp.isKeyJustPressed(Input.Keys.E) || hit[2]) spawnEnemyUnit(2);
        if (GameApp.isKeyJustPressed(Input.Keys.A) || hit[3]) {
            enemy.abilityCooldown = 0;
            useAbility(enemy);
        }
        if (GameApp.isKeyJustPressed(Input.Keys.T) || hit[4]) {
            aiEnabled = !aiEnabled;
            floatingTexts.add(new FloatingText(640, 480, aiEnabled ? "Computer plays again" : "You now control the enemy", "cream"));
        }
        if (GameApp.isKeyJustPressed(Input.Keys.R) || hit[5]) {
            resetBattlefield();
        }
        // V: meteen een random event van het huidige tijdperk (om te testen)
        if ((GameApp.isKeyJustPressed(Input.Keys.V) || hit[6]) && event == null) {
            startEvent();
        }
        if (!aiEnabled) {
            if (GameApp.isKeyJustPressed(Input.Keys.U) || hit[SB_RIGHT_UPGRADE]) upgradeShip(enemy);
            if (GameApp.isKeyJustPressed(Input.Keys.I) || hit[SB_RIGHT_TURRET]) buyTurret(enemy);
        }
    }

    /** Sandbox: een gratis vijandelijke troep van het tijdperk van de vijand. */
    private void spawnEnemyUnit(int index) {
        if (enemy.units.size() + enemy.queue.size() >= Team.MAX_UNITS) {
            return;
        }
        enemy.queue.add(new Unit(enemy.getEra().units[index], enemy.era, enemy.spawnX()));
    }

    /**
     * Sandbox: alle troepen, zwemmers, kogels en specials weg en beide schepen weer vol hp.
     * Tijdperken, turrets en schip-upgrades blijven zoals ze zijn.
     */
    private void resetBattlefield() {
        for (Team team : new Team[]{player, enemy}) {
            team.units.clear();
            team.queue.clear();
            team.swimmers.clear();
            team.baseHp = team.baseMaxHp;
            team.abilityCooldown = 0;
        }
        impacts.clear();
        projectiles.clear();
        abilityShots.clear();
        rafts.clear();
        hammers.clear();
        cannons.clear();
        torpedoes.clear();
        lasers.clear();
        fallers.clear();
        sinking.clear();
        floatingTexts.clear();
        floatingTexts.add(new FloatingText(640, 480, "Everything reset", "cream"));
    }

    /** Koopt een troep. Hij komt in de wachtrij en spawnt zodra er plek is. */
    public boolean buyUnit(Team team, int index) {
        UnitType type = team.getEra().units[index];
        if (!isFree(team) && team.gold < type.cost) {
            return false;
        }
        if (team.units.size() + team.queue.size() >= Team.MAX_UNITS) {
            return false;
        }
        if (!isFree(team)) {
            team.gold -= type.cost;
            team.statGoldSpent += type.cost;
        }
        team.queue.add(new Unit(type, team.era, team.spawnX()));
        return true;
    }

    /**
     * Koopt een turret van het huidige tijdperk. Hij komt op een lege plek,
     * of vervangt de oudste turret als alle plekken vol zijn.
     */
    public boolean buyTurret(Team team) {
        TurretType type = team.getEra().turret;
        int slot = team.freeTurretSlot();
        boolean free = isFree(team) || sandboxControlsRight(team);
        if (slot < 0 || (!free && team.gold < type.cost)) {
            return false;
        }
        if (!free) {
            team.gold -= type.cost;
            team.statGoldSpent += type.cost;
        }
        team.turrets[slot] = new Turret(type, team.era, team.turretSlotX(slot), team.turretSlotY(slot));
        team.turrets[slot].paid = free ? 0 : type.cost;
        if (team.isPlayer && slot == selectedTurret) {
            selectedTurret = -1;
        }
        return true;
    }

    /** Hoeveel goud je terugkrijgt als je deze turret verkoopt. */
    private static int sellValue(Turret t) {
        return Math.round(t.paid * SELL_REFUND);
    }

    /** Verkoopt de turret op deze plek: de plek wordt weer leeg en je krijgt de helft van de prijs terug. */
    public int sellTurret(Team team, int slot) {
        Turret t = team.turrets[slot];
        if (t == null) {
            return 0;
        }
        int refund = sellValue(t);
        team.gold += refund;
        team.statGoldEarned += refund;
        team.turrets[slot] = null;
        if (team.isPlayer) {
            floatingTexts.add(new FloatingText(t.x + 40, t.y + 70, refund > 0 ? "+" + refund + " gold" : "Sold", "gold"));
        }
        return refund;
    }

    /** Linksonder van de verkoopknop boven een turret. */
    private float sellBtnX(Turret t) {
        return Math.max(8, TextureArt.mountX(player, t.x) - SELL_BTN_W / 2);
    }

    private float sellBtnY(Turret t) {
        if (player.era == 4) return TextureArt.mountY(player, t.y) + TextureArt.turretHeight(t, player.era) + TextureArt.baseBob(time);
        return t.y + 62;
    }

    private boolean clickedTurret(Turret turret, float mx, float my) {
        if (player.era != 4) {
            return GameApp.pointInRect(mx, my, turret.x - 36, turret.y - 20, 72, 78);
        }
        float width = TextureArt.turretWidth(player.era) + 8;
        float height = TextureArt.turretHeight(turret, player.era) + 8;
        float bottom = TextureArt.mountY(player, turret.y - 8) - 5 + TextureArt.baseBob(time);
        float center = TextureArt.turretSpriteX(turret, player);
        return GameApp.pointInRect(mx, my, center - width / 2, bottom, width, height);
    }

    /**
     * Klik op je eigen turret: hij wordt geselecteerd en er komt een verkoopknop boven.
     * Klik op de verkoopknop om te verkopen, of ergens anders om te annuleren.
     */
    private void handleTurretClick(boolean clicked, float mx, float my) {
        if (!clicked) {
            return;
        }
        if (selectedTurret >= 0 && player.turrets[selectedTurret] != null) {
            Turret t = player.turrets[selectedTurret];
            if (GameApp.pointInRect(mx, my, sellBtnX(t), sellBtnY(t), SELL_BTN_W, SELL_BTN_H)) {
                sellTurret(player, selectedTurret);
                selectedTurret = -1;
                return;
            }
        }
        for (int i = 0; i < player.turretSlots; i++) {
            Turret t = player.turrets[i];
            if (t != null && clickedTurret(t, mx, my)) {
                selectedTurret = (selectedTurret == i) ? -1 : i;
                return;
            }
        }
        selectedTurret = -1;
    }

    /** Schip upgraden: geeft een extra plek voor een turret. */
    public boolean upgradeShip(Team team) {
        boolean free = isFree(team) || sandboxControlsRight(team);
        if (!team.canUpgradeShip() || (!free && team.gold < team.shipUpgradeCost())) {
            return false;
        }
        if (!free) {
            team.statGoldSpent += team.shipUpgradeCost();
            team.gold -= team.shipUpgradeCost();
        }
        team.turretSlots++;
        if (team.isPlayer || free) {
            floatingTexts.add(new FloatingText(team.baseCenterX() + team.dir * 60, 470, "New turret slot!", "cream"));
        }
        return true;
    }

    /** Special ability: een regen van projectielen op alle vijanden. */
    public boolean useAbility(Team team) {
        if (team.abilityCooldown > 0 && !isFree(team)) {
            return false;
        }
        Team other = (team == player) ? enemy : player;
        Era era = team.getEra();
        if (!isFree(team)) {
            team.abilityCooldown = Team.ABILITY_COOLDOWN; // in de sandbox geen wachttijd
        }

        if (team.era == 0) {
            // Steentijd: het Overvol Vlotje vaart naar de vijand
            rafts.add(new AbilityRaft(team.baseFrontX() + team.dir * 30, team.dir, team));
            if (team.isPlayer) {
                floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
            }
            return true;
        }

        if (team.era == 1) {
            // Vikingtijd: Thors Hamer vliegt naar de vijand en komt terug
            float start = team.baseFrontX() + team.dir * 20;
            float turn = other.baseFrontX() - team.dir * 40;
            hammers.add(new AbilityHammer(start, turn, team.dir, team));
            if (team.isPlayer) {
                floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
            }
            return true;
        }

        if (team.era == 2) {
            // Piratentijd: een groot kanon schiet een exploderende kogel op de grootste groep vijanden
            float cannonX = team.baseFrontX() - team.dir * 45;
            cannons.add(new AbilityCannon(team, cannonX, cannonTarget(team, other)));
            if (team.isPlayer) {
                floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
            }
            return true;
        }

        if (team.era == 3) {
            // Onderzeeertijd: drie torpedo's door het water naar de vijand
            float startX = team.baseFrontX() - team.dir * 20;
            float[] depth = {Drawing.WATER_Y - 2, Drawing.WATER_Y - 5, Drawing.WATER_Y - 3}; // waterlijn per torpedo
            for (int i = 0; i < AbilityTorpedo.COUNT; i++) {
                torpedoes.add(new AbilityTorpedo(startX, depth[i % depth.length], team.dir, team,
                        i * AbilityTorpedo.DELAY_BETWEEN));
            }
            if (team.isPlayer) {
                floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
            }
            return true;
        }

        if (team.era == 4) {
            // Toekomsttijd: een satelliet veegt met een laserstraal van ons schip naar de vijand
            lasers.add(new AbilityLaser(team, team.baseFrontX() + team.dir * 20, other.baseFrontX() - team.dir * 20));
            if (team.isPlayer) {
                floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
            }
            return true;
        }

        // Andere tijdperken: een regen van projectielen uit de lucht
        float minX = Math.min(team.baseFrontX(), other.baseFrontX()) + 20;
        float maxX = Math.max(team.baseFrontX(), other.baseFrontX()) - 20;
        for (int i = 0; i < 16; i++) {
            float x = GameApp.random(minX, maxX);
            float y = 760 + i * 40;
            abilityShots.add(new AbilityShot(x, y, 650, era.abilityDamage, team, era.abilityColor));
        }
        if (team.isPlayer) {
            floatingTexts.add(new FloatingText(640, 520, era.abilityName + "!", "cream"));
        }
        return true;
    }

    /** Naar het volgende tijdperk. */
    public boolean evolve(Team team) {
        if (!canEvolveNow(team)) {
            return false;
        }
        if (isFree(team)) {
            // Sandbox: geef precies genoeg xp om te mogen evolueren
            team.xp = Math.max(team.xp, team.getEra().xpToEvolve);
        }
        team.evolve();
        if (team.isPlayer) {
            floatingTexts.add(new FloatingText(640, 480, "New age: " + team.getEra().name, "cream"));
            playEraMusic(team.era);
            // Sandbox: de computer gaat mee naar hetzelfde tijdperk, zodat je alles tegen elkaar kunt testen
            if (sandbox()) {
                while (enemy.era < team.era) {
                    enemy.xp = Math.max(enemy.xp, enemy.getEra().xpToEvolve);
                    enemy.evolve();
                }
            }
        }
        return true;
    }

    // ==================================================================
    // 2. UPDATE
    // ==================================================================
    private void update(float dt) {
        time += dt;

        // Een klein beetje goud vanzelf, zodat je nooit helemaal vastloopt
        Difficulty diff = Difficulty.current;
        float playerIncome = dt * 3 * (player.era + 1) * diff.playerIncomeMultiplier;
        player.gold += playerIncome;
        player.statGoldEarned += playerIncome;
        float enemyIncome = localVersus ? 3 * diff.playerIncomeMultiplier : 3.5f * diff.aiIncomeMultiplier;
        enemy.gold += dt * (enemy.era + 1) * enemyIncome;
        enemy.statGoldEarned += dt * (enemy.era + 1) * enemyIncome;

        player.abilityCooldown = Math.max(0, player.abilityCooldown - dt);
        enemy.abilityCooldown = Math.max(0, enemy.abilityCooldown - dt);

        if (tutorial != null) {
            tutorial.update(dt);
        }
        boolean aiMayPlay = tutorial == null || tutorial.isFreePlay(); // tijdens de uitleg doet de computer niks
        if (!localVersus && (aiEnabled || !sandbox()) && aiMayPlay) {
            ai.update(dt, enemy, player, this);
        }

        spawnFromQueue(player);
        spawnFromQueue(enemy);

        updateUnits(player, enemy, dt);
        updateUnits(enemy, player, dt);

        for (Turret t : player.turrets) updateTurret(t, player, enemy, dt);
        for (Turret t : enemy.turrets) updateTurret(t, enemy, player, dt);
        updateSwimmers(player, enemy, dt);
        updateSwimmers(enemy, player, dt);

        updateProjectiles(dt);
        for(float[] hit:impacts) hit[2]+=dt;
        impacts.removeIf(hit->hit[2]>.55f);
        updateAbilityShots(dt);
        updateRafts(dt);
        updateHammers(dt);
        updateCannons(dt);
        updateTorpedoes(dt);
        updateLasers(dt);
        updateEvent(dt);
        updateFallers(dt);
        updateFloatingTexts(dt);

        // Dode troepen weghalen
        // Dode troepen weghalen, maar eerst nog even laten wegzinken
        for (Team team : new Team[]{player, enemy}) {
            for (Unit u : team.units) {
                if (!u.isAlive()) {
                    u.deathTime = time;
                    u.ownedByPlayer = team.isPlayer;
                    sinking.add(u);
                }
            }
        }
        player.units.removeIf(u -> !u.isAlive());
        enemy.units.removeIf(u -> !u.isAlive());
        sinking.removeIf(u -> time - u.deathTime > TextureArt.SINK_TIME);
    }

    private void spawnFromQueue(Team team) {
        if (team.queue.isEmpty()) {
            return;
        }
        Unit next = team.queue.get(0);
        if (!team.units.isEmpty()) {
            Unit last = team.units.get(team.units.size() - 1);
            float nextFront = team.spawnX() + team.dir * next.halfWidth();
            float gap = team.dir * (last.back(team.dir) - nextFront);
            if (gap < 6) {
                return; // nog geen plek
            }
        }
        next.x = team.spawnX();
        team.units.add(next);
        team.queue.remove(0);
    }

    private void updateUnits(Team team, Team other, float dt) {
        Unit ahead = null; // de eigen troep die vóór deze troep vaart
        for (Unit u : team.units) {
            if (!u.isAlive()) {
                continue;
            }
            u.attackTimer -= dt;
            u.attacking = false;
            u.moving = false;

            float front = u.front(team.dir);
            Unit target = other.frontUnit();
            float distToEnemy = (target == null) ? Float.MAX_VALUE : team.dir * (target.front(other.dir) - front);
            float distToBase = team.dir * (other.baseFrontX() - front);

            if (target != null && distToEnemy <= u.type.range) {
                // Vijandelijke troep binnen bereik: aanvallen
                u.attacking = true;
                if (u.attackTimer <= 0) {
                    u.attackTimer = u.type.attackInterval;
                    attack(u, team, target, null);
                }
            } else if (distToBase <= u.type.range) {
                // Vijandelijke base binnen bereik: aanvallen
                u.attacking = true;
                if (u.attackTimer <= 0) {
                    u.attackTimer = u.type.attackInterval;
                    attack(u, team, null, other);
                }
            } else if (hitSwimmer(u, team, other)) {
                u.attacking = true;
            } else {
                // Niks binnen bereik: vooruit varen, tenzij er een eigen troep vóór ons zit
                boolean blocked = false;
                if (ahead != null) {
                    float gap = team.dir * (ahead.back(team.dir) - front);
                    blocked = gap < 6;
                }
                if (!blocked) {
                    u.moving=true;
                    u.x += team.dir * u.type.speed * dt;
                }
            }
            // Vaar-animatie geleidelijk aan/uit, zodat stop-start in een rij niet trilt
            float targetBlend = u.moving ? 1 : 0;
            u.moveBlend += (targetBlend - u.moveBlend) * Math.min(1, dt * 4);
            ahead = u;
        }
    }

    /** Valt een zwemmende holbewoner van de tegenstander aan als die dichtbij is. */
    private boolean hitSwimmer(Unit u, Team team, Team other) {
        for (Swimmer sw : other.swimmers) {
            if (sw.isAlive() && Math.abs(sw.x - u.x) <= u.halfWidth() + Math.min(u.type.range, 60)) {
                if (u.attackTimer <= 0) {
                    u.attackTimer = u.type.attackInterval;
                    u.lastAttackTime = time;
                    sw.hp -= u.type.damage;
                }
                return true;
            }
        }
        return false;
    }

    /** Een troep valt een vijandelijke troep (targetUnit) of base (targetBase) aan. */
    private void attack(Unit u, Team team, Unit targetUnit, Team targetBase) {
        u.lastAttackTime = time;
        if (u.type.kind == UnitType.RANGED) {
            String color = Era.ERAS[u.era].abilityColor;
            boolean alien = u.era == 4;
            float muzzleX = alien ? TextureArt.alienUnitMuzzleX(u, u.x, team.dir) : u.x;
            float muzzleY = alien ? TextureArt.alienUnitMuzzleY(u, time) : Drawing.WATER_Y + u.type.size;
            Projectile shot = new Projectile(muzzleX, muzzleY, targetUnit, targetBase,
                    team, u.type.damage, 420, color, 5);
            shot.textureEra = u.era;
            shot.textureKind = u.type.kind;
            projectiles.add(shot);
        } else if (targetUnit != null) {
            damageUnit(targetUnit, u.type.damage, team);
        } else {
            damageBase(targetBase, u.type.damage);
        }
    }

    private void updateTurret(Turret turret, Team team, Team other, float dt) {
        if (turret == null) {
            return;
        }
        turret.timer -= dt;
        Unit target = other.frontUnit();
        boolean inRange = target != null && Math.abs(target.x - turret.x) <= turret.type.range;
        boolean alien = turret.era == 4;
        float bob = TextureArt.baseBob(time);
        if (alien) TextureArt.aimTurret(turret, team, inRange ? target : null, bob, dt);
        if (!inRange) return;
        if (turret.timer <= 0) {
            turret.timer = turret.type.interval;
            turret.lastAttackTime = time;
            String color = switch (turret.era) {
                case 0 -> "stone";
                case 1 -> "wood-dark";
                case 2 -> "cannonball";
                default -> "torpedo";
            };
            float muzzleX = alien ? TextureArt.alienTurretMuzzleX(turret, team, 0) : Drawing.turretMuzzleX(turret, team.dir);
            float muzzleY = alien ? TextureArt.alienTurretMuzzleY(turret, team, bob, 0) : Drawing.turretMuzzleY(turret);
            if (!alien && team.era == 4) {
                muzzleX = TextureArt.turretSpriteX(turret, team) + team.dir * TextureArt.turretWidth(4) * .46f;
                muzzleY = TextureArt.mountY(team, turret.y - 8) + bob + TextureArt.turretHeight(turret, 4) * .66f;
            }
            Projectile p = new Projectile(muzzleX, muzzleY, target, null,
                    team, turret.type.damage, 520, color, turret.era == 2 ? 8 : 6);
            p.textureEra = turret.era;
            p.textureKind = turret.era == 2 ? 2 : 1;
            p.splash = turret.type.splash;
            projectiles.add(p);
        }
    }

    private void updateProjectiles(float dt) {
        for (Projectile p : projectiles) {
            if (p.textureEra == 4) p.visualAge += dt;
            if (p.targetUnit != null && !p.targetUnit.isAlive()) {
                p.done = true;
                continue;
            }
            float tx = p.targetX();
            float ty = p.targetY();

            float dist = GameApp.distance(p.x, p.y, tx, ty);
            float step = p.speed * dt;
            if (dist <= step + 6) {
                // Raak!
                if (p.targetUnit != null) {
                    if (p.splash > 0) {
                        // Splash: ook troepen vlak naast het doel krijgen schade
                        Team other = (p.owner == player) ? enemy : player;
                        for (Unit u : other.units) {
                            if (u != p.targetUnit && Math.abs(u.x - p.targetUnit.x) <= p.splash) {
                                damageUnit(u, p.damage * 0.6f, p.owner);
                            }
                        }
                    }
                    damageUnit(p.targetUnit, p.damage, p.owner);
                } else {
                    damageBase(p.targetBase, p.damage);
                }
                p.done = true;
            } else {
                p.x += (tx - p.x) / dist * step;
                p.y += (ty - p.y) / dist * step;
            }
        }
        projectiles.removeIf(p -> p.done);
    }

    private void updateAbilityShots(float dt) {
        for (AbilityShot a : abilityShots) {
            a.y -= a.speed * dt;
            if (a.y <= Drawing.WATER_Y + 10) {
                impacts.add(new float[]{a.x,Drawing.WATER_Y,0,a.color.equals("fire")?1:a.color.equals("cannonball")?2:3});
                Team other = (a.owner == player) ? enemy : player;
                for (Unit u : other.units) {
                    if (Math.abs(u.x - a.x) <= 45) {
                        damageUnit(u, a.damage, a.owner);
                    }
                }
                a.done = true;
            }
        }
        abilityShots.removeIf(a -> a.done);
    }

    /** Thors Hamer: heen naar de vijand, terug naar het eigen schip, en elke vijand een keer raken. */
    private void updateHammers(float dt) {
        for (AbilityHammer h : hammers) {
            Team other = (h.owner == player) ? enemy : player;
            int moveDir = h.returning ? -h.dir : h.dir;
            h.x += moveDir * AbilityHammer.SPEED * dt;
            h.rotation -= moveDir * AbilityHammer.SPIN_SPEED * dt;

            for (Unit u : other.units) {
                if (u.isAlive() && !h.hit.contains(u) && Math.abs(u.x - h.x) <= u.halfWidth() + 16) {
                    h.hit.add(u);
                    float damage = h.takeHitDamage();
                    damageUnit(u, damage, h.owner);
                    impacts.add(new float[]{u.x, Drawing.WATER_Y, 0, 1});
                    if (h.owner.isPlayer) {
                        floatingTexts.add(new FloatingText(u.x, Drawing.WATER_Y + 95, "-" + Math.round(damage), "cream"));
                    }
                }
            }

            if (!h.returning && h.dir * (h.x - h.turnX) >= 0) {
                h.returning = true;
                h.hit.clear(); // op de terugweg kan hij elke vijand nog een keer raken
            } else if (h.returning && h.dir * (h.x - h.startX) <= 0) {
                h.done = true;
            }
        }
        hammers.removeIf(h -> h.done);
    }

    /** Mikt het Grote Kanon op de plek waar de meeste vijanden binnen de explosie vallen. */
    private float cannonTarget(Team team, Team other) {
        float best = other.baseFrontX() - team.dir * 160; // geen vijanden: voor het vijandelijke schip
        int bestCount = 0;
        for (Unit u : other.units) {
            if (!u.isAlive()) continue;
            int count = 0;
            for (Unit v : other.units) {
                if (v.isAlive() && Math.abs(v.x - u.x) <= AbilityCannon.RADIUS * 0.7f) count++;
            }
            // bij gelijk aantal: de groep die het dichtst bij ons eigen schip is
            boolean closer = Math.abs(u.x - team.baseFrontX()) < Math.abs(best - team.baseFrontX());
            if (count > bestCount || (count == bestCount && closer)) {
                bestCount = count;
                best = u.x;
            }
        }
        return best;
    }

    /** Grote Kanon: kanon verschijnt, vuurt, kogel vliegt in een boog en ontploft (AOE-schade). */
    private void updateCannons(float dt) {
        for (AbilityCannon c : cannons) {
            c.time += dt;
            if (!c.exploded && c.flight() >= 1) {
                c.exploded = true;
                Team other = (c.owner == player) ? enemy : player;
                for (Unit u : other.units) {
                    float dist = Math.abs(u.x - c.targetX);
                    if (u.isAlive() && dist <= AbilityCannon.RADIUS + u.halfWidth()) {
                        float damage = AbilityCannon.damageAt(Math.max(0, dist - u.halfWidth()));
                        damageUnit(u, damage, c.owner);
                        if (c.owner.isPlayer) {
                            floatingTexts.add(new FloatingText(u.x, Drawing.WATER_Y + 95, "-" + Math.round(damage), "cream"));
                        }
                    }
                }
            }
            if (c.explosionTime() > AbilityCannon.EXPLOSION_TIME) {
                c.done = true;
            }
        }
        cannons.removeIf(c -> c.done);
    }

    /** Torpedosalvo: torpedo's varen naar de vijand en ontploffen bij de eerste die ze raken. */
    private void updateTorpedoes(float dt) {
        for (AbilityTorpedo t : torpedoes) {
            t.updateBubbles(dt, !t.exploded && t.delay <= 0);
            if (t.exploded) {
                t.explosionTime += dt;
                if (t.explosionTime > AbilityTorpedo.EXPLOSION_TIME && t.bubbles.isEmpty()) t.done = true;
                continue;
            }
            if (t.delay > 0) {
                t.delay -= dt;
                continue;
            }
            Team other = (t.owner == player) ? enemy : player;
            t.x += t.dir * AbilityTorpedo.SPEED * dt;

            Unit target = null;
            for (Unit u : other.units) {
                if (u.isAlive() && Math.abs(u.x - t.x) <= u.halfWidth() + 10) {
                    target = u;
                    break;
                }
            }
            boolean atShip = t.dir * (other.baseFrontX() - t.x) <= 20; // het schip zelf krijgt geen schade
            if (target != null || atShip) {
                t.exploded = true;
                // Overgebleven schade (bijv. Torpedoboot 450 hp -> 150) gaat via damageUnit als splash naar de buren
                if (target != null) {
                    if (t.owner.isPlayer) {
                        floatingTexts.add(new FloatingText(target.x, Drawing.WATER_Y + 95, "-" + Math.round(AbilityTorpedo.DAMAGE), "cream"));
                    }
                    damageUnit(target, AbilityTorpedo.DAMAGE, t.owner);
                }
            }
        }
        torpedoes.removeIf(t -> t.done);
    }

    /** Orbitale Laser: de straal veegt over het water en raakt elke vijand een keer. */
    private void updateLasers(float dt) {
        for (AbilityLaser l : lasers) {
            l.time += dt;
            if (l.firing()) {
                Team other = (l.owner == player) ? enemy : player;
                float bx = l.beamX();
                for (Unit u : other.units) {
                    if (u.isAlive() && !l.hit.contains(u) && Math.abs(u.x - bx) <= u.halfWidth() + AbilityLaser.BEAM_WIDTH / 2) {
                        l.hit.add(u);
                        float damage = AbilityLaser.damageFor(u);
                        damageUnit(u, damage, l.owner);
                        if (l.owner.isPlayer) {
                            floatingTexts.add(new FloatingText(u.x, Drawing.WATER_Y + 95, "-" + Math.round(damage), "cream"));
                        }
                    }
                }
            }
            if (l.time > AbilityLaser.CHARGE_TIME + AbilityLaser.SWEEP_TIME + AbilityLaser.FADE_TIME) {
                l.done = true;
            }
        }
        lasers.removeIf(l -> l.done);
    }

    private void updateRafts(float dt) {
        for (AbilityRaft raft : rafts) {
            Team other = (raft.owner == player) ? enemy : player;
            raft.x += raft.dir * raft.speed * dt;

            // Stenen gooien naar vijanden vlak voor (of naast) het vlot
            raft.throwTimer -= dt;
            if (raft.throwTimer <= 0) {
                raft.throwTimer = 0.5f; // 2x zo langzaam gooien als eerst
                ArrayList<Unit> targets = new ArrayList<>();
                for (Unit u : other.units) {
                    float ahead = raft.dir * (u.x - raft.x);
                    if (u.isAlive() && ahead > -40 && ahead < 300) {
                        targets.add(u);
                    }
                }
                if (!targets.isEmpty()) {
                    Unit target = GameApp.random(targets);
                    float damage = Era.ERAS[0].abilityDamage;
                    projectiles.add(new Projectile(raft.x, Drawing.RAFT_Y + 130, target, null, raft.owner,
                            damage, 380, "stone", 5));
                }
            }

            // Af en toe valt er een holbewoner van het vlot
            raft.fallTimer -= dt;
            if (raft.fallTimer <= 0 && raft.ridersLeft() > 7) {
                raft.fallTimer = GameApp.random(0.7f, 1.4f);
                int index = GameApp.randomInt(AbilityRaft.ROWS[0], raft.present.length - 1);
                if (raft.present[index]) {
                    raft.present[index] = false;
                    dropRider(raft, index);
                }
            }

            // Het vlot gaat kapot als het tegen de voorste vijand botst,
            // of als het te dicht bij het vijandelijke schip komt (het schip krijgt geen schade)
            Unit front = other.frontUnit();
            boolean hitEnemy = front != null
                    && raft.dir * (front.front(other.dir) - (raft.x + raft.dir * 46)) <= 0;
            boolean tooClose = raft.dir * (other.baseFrontX() - raft.x) < Swimmer.KEEP_AWAY_FROM_SHIP;
            if (hitEnemy || tooClose) {
                breakRaft(raft);
            }
        }
        rafts.removeIf(r -> r.done);
    }

    /** Het vlot breekt: 2 holbewoners gaan zwemmend verder vechten, de rest valt in het water. */
    private void breakRaft(AbilityRaft raft) {
        int swimmersLeft = 2;
        for (int i = 0; i < raft.present.length; i++) {
            if (!raft.present[i]) {
                continue;
            }
            raft.present[i] = false;
            if (swimmersLeft > 0 && AbilityRaft.rowOf(i) == 0) {
                raft.owner.swimmers.add(new Swimmer(raft.x + AbilityRaft.riderOffsetX(i) * 1.6f));
                swimmersLeft--;
            } else {
                dropRider(raft, i);
            }
        }
        raft.done = true;
    }

    /** Zwemmende holbewoners: vallen vijanden in de buurt aan, maar blijven weg bij het vijandelijke schip. */
    private void updateSwimmers(Team team, Team other, float dt) {
        for (Swimmer sw : team.swimmers) {
            sw.life -= dt;
            sw.attackTimer -= dt;
            sw.attacking = false;

            // Dichtstbijzijnde vijand zoeken
            Unit target = null;
            float best = Float.MAX_VALUE;
            for (Unit u : other.units) {
                float dist = Math.abs(u.x - sw.x);
                if (u.isAlive() && dist < best) {
                    best = dist;
                    target = u;
                }
            }

            if (target != null && best <= Swimmer.REACH + target.halfWidth() * 0.5f) {
                sw.attacking = true;
                if (sw.attackTimer <= 0) {
                    sw.attackTimer = Swimmer.ATTACK_INTERVAL;
                    damageUnit(target, Swimmer.DAMAGE, team);
                    impacts.add(new float[]{target.x, Drawing.WATER_Y, 0, 0}); // plonsje bij de klap
                }
            } else if (target != null && best < 300) {
                // Naar de vijand toe zwemmen, maar niet te dicht bij het vijandelijke schip
                float step = Math.signum(target.x - sw.x) * Swimmer.SPEED * dt;
                float newX = sw.x + step;
                if (team.dir * (other.baseFrontX() - newX) >= Swimmer.KEEP_AWAY_FROM_SHIP) {
                    sw.x = newX;
                }
            }

            if (!sw.isAlive()) {
                fallers.add(new Faller(sw.x, Drawing.RAFT_Y - 7, 0, 0, team.isPlayer));
            }
        }
        team.swimmers.removeIf(sw -> !sw.isAlive());
    }

    private void dropRider(AbilityRaft raft, int index) {
        float x = raft.x + AbilityRaft.riderOffsetX(index);
        float side = AbilityRaft.riderOffsetX(index) >= 0 ? 1 : -1;
        fallers.add(new Faller(x, AbilityRaft.riderFootY(index), side * GameApp.random(30, 90),
                GameApp.random(80, 160), raft.owner.isPlayer));
    }

    private void updateFallers(float dt) {
        for (Faller f : fallers) {
            if (!f.splashed) {
                f.vy -= 500 * dt;
                f.x += f.vx * dt;
                f.y += f.vy * dt;
                if (f.y <= Drawing.RAFT_Y - 8) {
                    f.splashed = true;
                }
            } else {
                f.splashTime += dt;
            }
        }
        fallers.removeIf(f -> f.splashTime > 0.5f);
    }

    private void updateFloatingTexts(float dt) {
        for (FloatingText t : floatingTexts) {
            t.y += 40 * dt;
            t.life -= dt;
        }
        floatingTexts.removeIf(t -> t.life <= 0);
    }

    /** Schade aan een troep. Als hij doodgaat krijgt de aanvaller goud en xp. */
    private void damageUnit(Unit u, float damage, Team attacker) {
        damageUnit(u, damage, attacker, true);
    }

    /** @param canSplash false voor splash-schade zelf: die geeft geen nieuwe splash */
    private void damageUnit(Unit u, float damage, Team attacker, boolean canSplash) {
        if (!u.isAlive()) {
            return;
        }
        float overkill = damage - u.hp; // schade die over is als de troep doodgaat
        u.hp -= damage;
        u.lastHitTime = time; // voor de rode flits
        if (!u.isAlive()) {
            if (overkill > 0 && canSplash) splashOverkill(u, overkill, attacker);
            int gold = u.type.goldReward();
            int xp = u.type.xpReward();
            if (attacker.isPlayer || localVersus) {
                // De moeilijkheid bepaalt hoeveel goud en xp de speler krijgt
                gold = Math.round(gold * Difficulty.current.playerGoldMultiplier);
                xp = Math.round(xp * Difficulty.current.playerXpMultiplier);
            } else {
                gold = Math.round(gold * Difficulty.current.aiGoldMultiplier);
            }
            attacker.gold += gold;
            attacker.statGoldEarned += gold;
            attacker.xp += xp;
            if (attacker.isPlayer || localVersus) {
                floatingTexts.add(new FloatingText(u.x, Drawing.WATER_Y + 70, "+" + gold, "gold"));
            }
        }
    }

    /**
     * Overkill: de schade die over is nadat een troep doodging, gaat als splash naar zijn
     * teamgenoten vlak ernaast (kleine aoe). Dit gebeurt maar 1 keer: splash geeft zelf geen nieuwe splash.
     */
    private void splashOverkill(Unit dead, float overkill, Team attacker) {
        Team victims = (attacker == player) ? enemy : player;
        for (Unit n : new ArrayList<>(victims.units)) {
            if (n == dead || !n.isAlive()) continue;
            if (Math.abs(n.x - dead.x) <= OVERKILL_RADIUS + n.halfWidth()) {
                if (attacker.isPlayer) {
                    floatingTexts.add(new FloatingText(n.x, Drawing.WATER_Y + 95, "-" + Math.round(overkill), "cream"));
                }
                damageUnit(n, overkill, attacker, false);
            }
        }
    }

    // ------------------------------------------------------------------
    // Random events
    // ------------------------------------------------------------------

    /** Het level (tijdperk) van het event: het hoogste tijdperk van de twee teams. */
    private void startEvent() {
        int level = Math.max(player.era, enemy.era);
        event = new RandomEvent(Math.min(level, RandomEvent.NAMES.length - 1));
        floatingTexts.add(new FloatingText(640, 560, RandomEvent.NAMES[event.type], "gold"));
        if (event.type == 0) TextureArt.startVolcano(player.era, time); // blijft staan tot het volgende tijdperk
    }

    /** Schade van een event: van niemand, dus niemand krijgt er goud of xp voor. */
    private void eventDamage(Unit u, float damage) {
        if (!u.isAlive()) return;
        u.hp -= damage;
        u.lastHitTime = time;
        floatingTexts.add(new FloatingText(u.x, Drawing.WATER_Y + 95, "-" + Math.round(damage), "cream"));
    }

    private ArrayList<Unit> allUnits() {
        ArrayList<Unit> all = new ArrayList<>();
        for (Unit u : player.units) if (u.isAlive()) all.add(u);
        for (Unit u : enemy.units) if (u.isAlive()) all.add(u);
        return all;
    }

    private void updateEvent(float dt) {
        if (event == null && tutorial != null && !tutorial.isFreePlay()) {
            return; // tutorial: tijdens de uitleg geen vulkanen, bliksem of kraken
        }
        if (event == null) {
            // Alleen als beide boten in hetzelfde tijdperk zijn
            if (player.era != enemy.era) {
                eventPending = false;   // een team is al verder: dit tijdperk geen event meer
                return;
            }
            int level = player.era;
            if (level != eventRolledLevel) {
                // beide boten zijn net samen in een nieuw tijdperk: 25% kans op een event
                eventRolledLevel = level;
                eventPending = GameApp.random(0f, 1f) < RandomEvent.CHANCE_PER_ERA;
                eventStartXpPlayer = player.xp;
                eventStartXpEnemy = enemy.xp;
                eventProgressTarget = GameApp.random(RandomEvent.XP_MIN, RandomEvent.XP_MAX);
                eventTimeTarget = time + GameApp.random(RandomEvent.LAST_ERA_MIN, RandomEvent.LAST_ERA_MAX);
            }
            if (eventPending) {
                boolean now;
                Era era = player.getEra();
                if (era.isLast()) {
                    now = time >= eventTimeTarget;
                } else {
                    // hoe ver het verste team is op weg naar het volgende tijdperk (0 = net begonnen, 1 = kan evolueren)
                    float p1 = (player.xp - eventStartXpPlayer) / Math.max(1, era.xpToEvolve - eventStartXpPlayer);
                    float p2 = (enemy.xp - eventStartXpEnemy) / Math.max(1, era.xpToEvolve - eventStartXpEnemy);
                    now = Math.max(p1, p2) >= eventProgressTarget;
                }
                if (now) {
                    eventPending = false;
                    startEvent();
                }
            }
            return;
        }
        RandomEvent e = event;
        e.time += dt;
        switch (e.type) {
            case 0 -> { // vulkaan: vuurballen landen een voor een
                for (int i = 0; i < RandomEvent.FIREBALLS; i++) {
                    if (!e.landed[i] && e.time >= RandomEvent.landTime(i)) {
                        e.landed[i] = true;
                        // een grote plons over de hele explosie (5e getal = hoe groot)
                        impacts.add(new float[]{e.targetX[i], Drawing.WATER_Y, 0, 1, 4.5f});
                        for (Unit u : allUnits()) {
                            float dist = Math.max(0, Math.abs(u.x - e.targetX[i]) - u.halfWidth());
                            if (dist <= RandomEvent.FIREBALL_RADIUS) {
                                // aoe: vol in het midden, minder naar de rand
                                float k = dist / RandomEvent.FIREBALL_RADIUS;
                                eventDamage(u, RandomEvent.FIREBALL_DAMAGE
                                        + (RandomEvent.FIREBALL_EDGE_DAMAGE - RandomEvent.FIREBALL_DAMAGE) * k);
                            }
                        }
                    }
                }
            }
            case 1 -> { // bliksem: een willekeurige troep, en stroom naar troepen dichtbij
                if (!e.struck && e.time >= RandomEvent.LIGHTNING_STRIKE) {
                    e.struck = true;
                    ArrayList<Unit> all = allUnits();
                    if (!all.isEmpty()) {
                        // niet GameApp.randomInt: die crasht als min en max gelijk zijn (bij 1 troep op het water)
                        Unit target = all.get((int) (Math.random() * all.size()));
                        e.x = target.x;
                        // De stroom springt steeds door naar troepen die dicht bij een troep met stroom staan,
                        // dus zolang de troepen dicht bij elkaar staan gaat het door. Het maakt niet uit van wie
                        // de troepen zijn: de stroom springt ook van jouw troepen naar die van de vijand (en terug).
                        ArrayList<Unit> shocked = new ArrayList<>();
                        shocked.add(target);
                        for (int k = 0; k < shocked.size(); k++) {
                            Unit from = shocked.get(k);
                            for (Unit u : all) {
                                if (shocked.contains(u)) continue;
                                float gap = Math.abs(u.x - from.x) - u.halfWidth() - from.halfWidth();
                                if (gap <= RandomEvent.LIGHTNING_CHAIN_GAP) {
                                    shocked.add(u);
                                    e.chain.add(new float[]{from.x, u.x});
                                }
                            }
                        }
                        for (Unit u : shocked) {
                            eventDamage(u, u == target ? RandomEvent.LIGHTNING_DAMAGE : RandomEvent.LIGHTNING_CHAIN_DAMAGE);
                        }
                    }
                    impacts.add(new float[]{e.x, Drawing.WATER_Y, 0, 0});
                }
            }
            case 2 -> { // kraken: kiest 8 willekeurige troepen en trekt ze onder water
                if (e.grabbed.isEmpty() && !e.struck) {
                    ArrayList<Unit> all = allUnits();
                    java.util.Collections.shuffle(all);
                    for (int i = 0; i < Math.min(RandomEvent.KRAKEN_GRABS, all.size()); i++) {
                        e.grabbed.add(all.get(i));
                        e.grabX.add(all.get(i).x);
                    }
                    if (e.grabbed.isEmpty()) e.struck = true;
                }
                if (!e.struck) {
                    // de tentakels volgen de troepen tot ze ze vast hebben
                    for (int i = 0; i < e.grabbed.size(); i++) {
                        Unit u = e.grabbed.get(i);
                        if (u != null && u.isAlive()) e.grabX.set(i, u.x);
                    }
                }
                if (!e.struck && e.time >= RandomEvent.KRAKEN_GRAB) {
                    // vast! de troepen gaan uit het gevecht en hangen nu aan de tentakels
                    e.struck = true;
                    for (int i = 0; i < e.grabbed.size(); i++) {
                        Unit u = e.grabbed.get(i);
                        boolean mine = player.units.contains(u);
                        if (u == null || !u.isAlive() || !(mine || enemy.units.contains(u))) {
                            e.grabbed.set(i, null);
                            e.grabbedPlayer.add(false);
                            continue;
                        }
                        (mine ? player : enemy).units.remove(u);
                        e.grabbedPlayer.add(mine);
                        impacts.add(new float[]{u.x, Drawing.WATER_Y, 0, 0});
                    }
                }
                if (e.struck && e.time >= RandomEvent.KRAKEN_PULL && !e.landed[0]) {
                    e.landed[0] = true; // plons als ze onder water verdwijnen
                    for (int i = 0; i < e.grabX.size(); i++) impacts.add(new float[]{e.grabX.get(i), Drawing.WATER_Y, 0, 0});
                }
            }
            case 3 -> { // nuke: alles op het water is weg
                if (!e.struck && e.time >= RandomEvent.NUKE_FALL) {
                    e.struck = true;
                    for (Unit u : allUnits()) {
                        u.hp = 0;
                        u.lastHitTime = time;
                    }
                    player.swimmers.clear();
                    enemy.swimmers.clear();
                    player.queue.clear();
                    enemy.queue.clear();
                    TextureArt.nukeDancers(player.era, time); // de dansers op het eiland vallen dood neer
                }
            }
            default -> { // alien: schiet steeds een laser recht naar beneden
                for (float[] b : e.beams) b[1] += dt;
                e.beams.removeIf(b -> b[1] > RandomEvent.ALIEN_BEAM_TIME);
                if (e.alienFiring()) {
                    e.shotTimer -= dt;
                    if (e.shotTimer <= 0) {
                        e.shotTimer = RandomEvent.ALIEN_SHOT_INTERVAL;
                        float bx = e.ufoX(); // recht naar beneden uit het groene licht onder de ufo
                        e.beams.add(new float[]{bx, 0});
                        impacts.add(new float[]{bx, Drawing.WATER_Y, 0, 0});
                        for (Unit u : allUnits()) {
                            if (Math.abs(u.x - bx) <= RandomEvent.ALIEN_BEAM_RADIUS + u.halfWidth()) {
                                eventDamage(u, u.hp); // de alienlaser doodt in 1 keer
                            }
                        }
                    }
                }
            }
        }
        if (e.time >= e.duration()) event = null;
    }

    /** Schade aan een base. Als de hp op 0 komt is het spel afgelopen. */
    private void damageBase(Team team, float damage) {
        if (gameOver) {
            return;
        }
        float hpLost = Math.min(Math.max(team.baseHp, 0), damage * BASE_DAMAGE_MULTIPLIER);
        Team attacker = (team == player) ? enemy : player;
        attacker.statBaseDamage += hpLost;
        if (tutorial != null && !tutorial.isFreePlay()) {
            // Tutorial: tijdens de uitleg gaat een schip nooit onder de helft
            team.baseHp = Math.max(team.baseMaxHp * 0.5f, team.baseHp - damage * BASE_DAMAGE_MULTIPLIER);
            return;
        }
        team.baseHp -= damage * BASE_DAMAGE_MULTIPLIER;
        if (team.baseHp <= 0 && sandbox()) {
            // Sandbox: niemand verliest, de base wordt weer helemaal hersteld
            team.baseHp = team.baseMaxHp;
            floatingTexts.add(new FloatingText(team.baseCenterX() + team.dir * 120, 520, "Base repaired (sandbox)", "cream"));
            return;
        }
        if (team.baseHp <= 0) {
            team.baseHp = 0;
            gameOver = true;
            endTime = time;
            playerWon = !team.isPlayer;
        }
    }

    // ==================================================================
    // MUZIEK
    // ==================================================================

    /** Speelt de muziek van een tijdperk, als het bestand bestaat (bijv. src/main/resources/audio/era0.mp3). */
    private void playEraMusic(int era) {
        if (era == musicEra) {
            return;
        }
        musicEra = era;
        GameApp.stopAllMusic();
        String name = "era" + era;
        String file = Era.ERAS[era].musicFile;
        try {
            if (!GameApp.hasMusic(name) && GameApp.fileExists(file)) {
                GameApp.addMusic(name, file);
            }
            if (GameApp.hasMusic(name)) {
                GameApp.playMusic(name, true, 0.5f);
            }
        } catch (Exception e) {
            GameApp.log("Kon muziek niet afspelen: " + file);
        }
    }

    // ==================================================================
    // 3. TEKENEN
    // ==================================================================
    private void draw() {
        Era era = player.getEra(); // de achtergrond hoort bij het tijdperk van de speler
        boolean futureEra = player.era == 4;
        GameApp.clearScreen(era.skyColor);

        GameApp.startSpriteRendering();
        TextureArt.background(player.era);
        if (futureEra) TextureArt.futureAirBattle(futureAirBattle);
        TextureArt.volcano(player.era, time); // achter het eiland
        TextureArt.islandReflection(player.era, time);
        GameApp.endSpriteRendering();
        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        Drawing.drawIslandWaterUnderlay(player.era, time);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();
        GameApp.startSpriteRendering();
        TextureArt.island(player.era);
        GameApp.endSpriteRendering();

        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        Drawing.drawIslandWaterline(player.era, time);
        if (!futureEra) TextureArt.dancerShadows(player.era);
        GameApp.disableTransparency();
        Drawing.drawAmbient(player.era,time);
        if (player.era == 0) Drawing.drawCampfireIsland(640, 365, time);
        // Waterdetails achter de poppetjes, zodat ze nooit worden afgedekt.
        if (!futureEra) {
            for (int i=0;i<18;i++) {
                float wx=(i*83+time*16)%1280;
                GameApp.drawEllipseCentered(wx,180+(i%3)*13,22,2,"wave");
            }
        }
        GameApp.enableTransparency();
        if (futureEra) Drawing.drawFutureSea(time);
        for(Unit u:player.units) TextureArt.water(u,true,time,false);
        for(Unit u:enemy.units) TextureArt.water(u,false,time,false);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();
        GameApp.startSpriteRendering();
        if (!futureEra) TextureArt.dancers(player.era, time);
        TextureArt.base(enemy,time);
        TextureArt.base(player,time);
        // Palen voor de masten/zeilen, maar achter de rand van de romp en de schilden
        drawTurretPosts(enemy);
        drawTurretPosts(player);
        for (AbilityCannon c : cannons) TextureArt.bigCannonBody(c, time);
        TextureArt.boatFront(enemy,time);
        TextureArt.boatFront(player,time);
        drawTurretPlatforms(enemy);
        drawTurretPlatforms(player);
        GameApp.endSpriteRendering();
        GameApp.startShapeRenderingFilled();
        drawEmptySlotMarkers(enemy);
        drawEmptySlotMarkers(player);
        GameApp.endShapeRendering();
        GameApp.startSpriteRendering();
        float bob = TextureArt.baseBob(time);
        for (Turret t : enemy.turrets) if(t!=null) TextureArt.turret(t, enemy, bob, time);
        for (Turret t : player.turrets) if(t!=null) TextureArt.turret(t, player, bob, time);
        for (Unit u : sinking) TextureArt.sinking(u,time);
        for (Unit u : enemy.units) TextureArt.unit(u,false,time);
        for (Unit u : player.units) TextureArt.unit(u,true,time);
        for (Projectile p : projectiles) if(p.textureEra>=0) TextureArt.projectile(p);
        for(Faller f:fallers) TextureArt.faller(f,time);
        for (Swimmer sw : enemy.swimmers) TextureArt.swimmer(sw, false, time);
        for (Swimmer sw : player.swimmers) TextureArt.swimmer(sw, true, time);
        for(AbilityRaft raft:rafts) TextureArt.raft(raft,time);
        for(AbilityShot shot:abilityShots) TextureArt.special(shot);
        for(AbilityHammer h:hammers) TextureArt.hammer(h);
        for(AbilityCannon c:cannons) TextureArt.bigCannon(c, time);
        for(AbilityTorpedo t:torpedoes) TextureArt.torpedo(t);
        for(AbilityLaser l:lasers) TextureArt.laser(l);
        if (event != null) TextureArt.randomEvent(event, time);
        for(float[] hit:impacts) TextureArt.impact(hit);
        GameApp.endSpriteRendering();
        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        for(Unit u:player.units) TextureArt.water(u,true,time,true);
        for(Unit u:enemy.units) TextureArt.water(u,false,time,true);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();
        GameApp.startShapeRenderingFilled();
        for (Unit u : enemy.units) drawUnitHp(u,false);
        for (Unit u : player.units) drawUnitHp(u,true);
        for (Swimmer sw : enemy.swimmers) Drawing.drawSwimmer(sw, false, time);
        for (Swimmer sw : player.swimmers) Drawing.drawSwimmer(sw, true, time);

        for (Faller f : fallers) if(f.splashed) Drawing.drawFaller(f, time);
        for (Projectile p : projectiles) if(p.textureEra<0) Drawing.drawProjectile(p);

        GameApp.enableTransparency();
        drawHudShapes();
        if (tutorial != null) {
            tutorial.drawShapes(time, tutorialArrowTip(tutorial.arrow()), hud);
        }
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        // --- Tekst ---
        GameApp.startSpriteRendering();
        TextureArt.gold();
        drawHudText();
        if (tutorial != null) {
            tutorial.drawText();
        }
        for (FloatingText t : floatingTexts) {
            GameApp.drawTextCentered("medium", t.text, t.x, t.y, t.color);
        }
        GameApp.endSpriteRendering();

        if (tutorialCompleted()) {
            drawTutorialComplete();
        } else if (gameOver) {
            drawGameOver();
        } else if (paused) {
            drawPauseMenu();
        }
    }

    /**
     * Waar de tutorial-pijl naar wijst: {x, y, 1 = pijl naar links / 0 = pijl naar beneden}.
     * null = geen pijl.
     */
    private float[] tutorialArrowTip(int target) {
        float top = BTN_Y + BTN_H + 6; // net boven de knoppen onderin
        switch (target) {
            case Tutorial.GOLD: return new float[]{750, 677, 1};
            case Tutorial.UNIT: return new float[]{UNIT_BTN_X[0] + UNIT_BTN_W / 2, top, 0};
            case Tutorial.TURRET: return new float[]{TURRET_BTN_X + TURRET_BTN_W / 2, top, 0};
            case Tutorial.UPGRADE: return new float[]{UPGRADE_BTN_X + UPGRADE_BTN_W / 2, top, 0};
            case Tutorial.ABILITY: return new float[]{ABILITY_BTN_X + ABILITY_BTN_W / 2, top, 0};
            case Tutorial.EVOLVE: return new float[]{EVOLVE_BTN_X + EVOLVE_BTN_W / 2, top, 0};
            default: return null;
        }
    }

    private void drawUnitHp(Unit u, boolean playerTeam) {
        if(u.hp>=u.type.maxHp) return;
        float w=u.type.size*u.visualScale+6;
        float y=TextureArt.unitTop(u)+3; // vlak boven het plaatje van de troep
        hud.bar(u.x - w / 2, y, w, 5, u.hp / u.type.maxHp, playerTeam ? Tone.FRIEND : Tone.FOE);
    }

    /** Palen van de turretplekken: staan in de boot (achter de rand) en deinen mee. */
    private void drawTurretPosts(Team team) {
        if (team.era == 4) return;
        float bob = TextureArt.baseBob(time);
        float deck = TextureArt.postBottomY(team.era) + bob;
        for (int i = 0; i < team.turretSlots; i++) {
            float cx = team.turrets[i] != null ? team.turrets[i].x : team.turretSlotX(i);
            float cy = team.turrets[i] != null ? team.turrets[i].y : team.turretSlotY(i);
            TextureArt.turretPost(cx, deck, cy - 6 + bob, 14, team.era, team.isPlayer);
        }
    }

    /** Platforms bovenop de palen, waar de turrets op staan. */
    private void drawTurretPlatforms(Team team) {
        if (team.era == 4) return;
        for (int i = 0; i < team.turretSlots; i++) {
            float cx = team.turrets[i] != null ? team.turrets[i].x : team.turretSlotX(i);
            float cy = team.turrets[i] != null ? team.turrets[i].y : team.turretSlotY(i);
            TextureArt.turretPlatform(cx, cy - 14 + TextureArt.baseBob(time), 70, 14, team.era, team.isPlayer);
        }
    }

    /** Het plusje op een lege turretplek. */
    private void drawEmptySlotMarkers(Team team) {
        for (int i = 0; i < team.turretSlots; i++) {
            if (team.turrets[i] == null) {
                float cx = TextureArt.mountX(team, team.turretSlotX(i));
                float cy = TextureArt.mountY(team, team.turretSlotY(i)) + TextureArt.baseBob(time);
                GameApp.drawRect(cx - 2, cy + 6, 4, 14, Tone.ACCENT.key);
                GameApp.drawRect(cx - 7, cy + 11, 14, 4, Tone.ACCENT.key);
            }
        }
    }

    private void drawHudShapes() {
        // Bovenin: hp-balken en goud
        hud.bar(20, 650, 320, 26, player.baseHp / player.baseMaxHp, Tone.FRIEND);
        hud.bar(940, 650, 320, 26, enemy.baseHp / enemy.baseMaxHp, Tone.FOE);
        if (localVersus) hud.panel(924, 481, 336, 160, 4, 12, 9, Tone.TRACK);

        hud.panel(536, 652, 208, 50, 4, 14, 12, Tone.FACE);


        Era era = player.getEra();
        float xpFraction = era.isLast() ? 1 : (float) player.xp / era.xpToEvolve;
        hud.bar(490, 606, 300, 18, xpFraction, Tone.PROGRESS);
        hud.rail(Drawing.WORLD_WIDTH, Drawing.HUD_HEIGHT);

        for (int i = 0; i < 3; i++) {
            boolean canBuy = isFree(player) || player.gold >= era.units[i].cost;
            drawButtonShape(i, canBuy ? State.NORMAL : State.DISABLED);
        }
        boolean canTurret = player.freeTurretSlot() >= 0 && (isFree(player) || player.gold >= era.turret.cost);
        drawButtonShape(HUD_TURRET, canTurret ? State.NORMAL : State.DISABLED);
        boolean canUpgrade = player.canUpgradeShip() && (isFree(player) || player.gold >= player.shipUpgradeCost());
        drawButtonShape(HUD_UPGRADE, canUpgrade ? State.NORMAL : State.DISABLED);
        drawButtonShape(HUD_ABILITY, player.abilityCooldown <= 0 ? State.READY : State.DISABLED);
        if (player.abilityCooldown > 0) {
            // Balkje dat laat zien hoe lang je nog moet wachten
            float f = 1 - player.abilityCooldown / Team.ABILITY_COOLDOWN;
            GameApp.drawRect(ABILITY_BTN_X + 10, BTN_Y + 8 + hudDy(HUD_ABILITY), (ABILITY_BTN_W - 20) * f, 6, Tone.ACCENT.key);
        }
        drawButtonShape(HUD_EVOLVE, canEvolveNow(player) ? State.READY : State.DISABLED);
        drawButtonShape(HUD_PAUSE, paused ? State.SELECTED : State.NORMAL);
        // pauze-icoontje (twee streepjes)
        float pauseDy = hudDy(HUD_PAUSE);
        GameApp.drawRect(PAUSE_BTN_X + PAUSE_BTN_W - 34, BTN_Y + BTN_H - 30 + pauseDy, 6, 18, Tone.INK.key);
        GameApp.drawRect(PAUSE_BTN_X + PAUSE_BTN_W - 24, BTN_Y + BTN_H - 30 + pauseDy, 6, 18, Tone.INK.key);

        if (sandbox()) {
            drawSandboxShapes();
        }
        Turret sel = selectedTurretOrNull();
        if (sel != null) {
            float x = sellBtnX(sel), y = sellBtnY(sel);
            float mountX = TextureArt.mountX(player, sel.x);
            float top = player.era == 4 ? y - 8 : sel.y + 46;
            GameApp.drawRect(mountX - 2, top, 4, y - top, Tone.ACCENT.key);
            hud.button(x, y, SELL_BTN_W, SELL_BTN_H, 3, 11, 9, State.SELECTED, sellPress(sel));
        }
    }

    /** De aangeklikte turret van de speler, of null. */
    private Turret selectedTurretOrNull() {
        if (selectedTurret < 0 || selectedTurret >= player.turretSlots || gameOver || paused) {
            return null;
        }
        return player.turrets[selectedTurret];
    }

    /** De knoppen van het sandbox-paneel. */
    private void drawSandboxShapes() {
        boolean room = enemy.units.size() + enemy.queue.size() < Team.MAX_UNITS;
        for (int i = 0; i < SB_BUTTONS; i++) {
            State state = sandboxState(i, room);
            hud.button(sandboxBtnX(i), SB_BTN_Y, SB_BTN_W, SB_BTN_H, 3, 10, 8, state, sandboxPress(i));
        }
    }

    /** Korte tekst met de schade van de special van dit tijdperk, voor op de knop. */
    private static String abilityDamageText(int era) {
        return switch (era) {
            case 0 -> (int) Swimmer.DAMAGE + " dmg per hit";
            case 1 -> (int) AbilityHammer.FIRST_HIT_DAMAGE + " dmg, then less";
            case 2 -> (int) AbilityCannon.EDGE_DAMAGE + "-" + (int) AbilityCannon.CENTER_DAMAGE + " dmg";
            case 3 -> AbilityTorpedo.COUNT + "x " + (int) AbilityTorpedo.DAMAGE + " dmg";
            case 4 -> "removes half hp";
            default -> "";
        };
    }

    private State sandboxState(int button, boolean room) {
        return switch (button) {
            case 0, 1, 2 -> room ? State.NORMAL : State.DISABLED;
            case 3 -> State.READY;
            case 4 -> aiEnabled ? State.NORMAL : State.SELECTED;
            case 6 -> event == null ? State.READY : State.DISABLED;
            case 7 -> !aiEnabled && enemy.canUpgradeShip() ? State.READY : State.DISABLED;
            case 8 -> !aiEnabled && enemy.freeTurretSlot() >= 0 ? State.READY : State.DISABLED;
            default -> State.NORMAL;
        };
    }

    private void drawButtonShape(int button, State state) {
        hudStates[button] = state;
        hud.button(hudBtnX(button), BTN_Y, hudBtnW(button), BTN_H, 4, 14, 11, state, hudPress(button));
    }

    private String buttonInk(int button) {
        return (hudStates[button] == State.DISABLED ? Tone.SOFT : Tone.INK).key;
    }

    // ------------------------------------------------------------------
    // Indruk-effect van de knoppen (zie ButtonPress): welke knop heeft de muis erboven?
    // ------------------------------------------------------------------
    // Knoppen in de balk onderin: 0..2 = troepen, daarna deze
    private static final int HUD_TURRET = 3, HUD_UPGRADE = 4, HUD_ABILITY = 5, HUD_EVOLVE = 6, HUD_PAUSE = 7;

    private static float hudBtnX(int button) {
        return switch (button) {
            case HUD_TURRET -> TURRET_BTN_X;
            case HUD_UPGRADE -> UPGRADE_BTN_X;
            case HUD_ABILITY -> ABILITY_BTN_X;
            case HUD_EVOLVE -> EVOLVE_BTN_X;
            case HUD_PAUSE -> PAUSE_BTN_X;
            default -> UNIT_BTN_X[button];
        };
    }

    private static float hudBtnW(int button) {
        return switch (button) {
            case HUD_TURRET -> TURRET_BTN_W;
            case HUD_UPGRADE -> UPGRADE_BTN_W;
            case HUD_ABILITY -> ABILITY_BTN_W;
            case HUD_EVOLVE -> EVOLVE_BTN_W;
            case HUD_PAUSE -> PAUSE_BTN_W;
            default -> UNIT_BTN_W;
        };
    }

    private boolean mouseOver(float x, float y, float w, float h) {
        return GameApp.pointInRect(getMouseX(), getMouseY(), x, y, w, h);
    }

    /** Knoppen onderin: alleen tijdens het spelen (de pauzeknop ook tijdens de pauze). */
    private float hudPress(int button) {
        boolean usable = !gameOver && (!paused || button == HUD_PAUSE);
        boolean hover = usable && mouseOver(hudBtnX(button), BTN_Y, hudBtnW(button), BTN_H);
        boolean disabled = hudStates[button] == State.DISABLED;
        return ButtonPress.amount("hud-" + button, hover, !disabled && clickHeld(hover)) * (disabled ? .45f : 1);
    }

    private static boolean clickHeld(boolean hovered) {
        return hovered && Gdx.input.isButtonPressed(Input.Buttons.LEFT);
    }

    /** Hoeveel tekst en icoontjes op een knop onderin mee omlaag moeten. */
    private float hudDy(int button) {
        return ButtonPress.offsetY(hudPress(button));
    }

    private float sandboxPress(int i) {
        boolean hover = !gameOver && !paused && mouseOver(sandboxBtnX(i), SB_BTN_Y, SB_BTN_W, SB_BTN_H);
        boolean room = enemy.units.size() + enemy.queue.size() < Team.MAX_UNITS;
        boolean disabled = sandboxState(i, room) == State.DISABLED;
        return ButtonPress.amount("sandbox-" + i, hover, !disabled && clickHeld(hover)) * (disabled ? .45f : 1);
    }

    private float sellPress(Turret t) {
        boolean hover = mouseOver(sellBtnX(t), sellBtnY(t), SELL_BTN_W, SELL_BTN_H);
        return ButtonPress.amount("sell", hover, clickHeld(hover));
    }

    private float pauseMenuPress(boolean resume) {
        float y = resume ? RESUME_BTN_Y : QUIT_BTN_Y;
        boolean hover = paused && mouseOver(MENU_BTN_X, y, MENU_BTN_W, MENU_BTN_H);
        return ButtonPress.amount(resume ? "pause-resume" : "pause-quit", hover, clickHeld(hover));
    }

    /**
     * Tekent tekst gecentreerd, maar zorgt dat hij nooit breder wordt dan maxW.
     * Probeert de lettertypes van groot naar klein; past het dan nog niet, dan wordt de tekst afgekapt met "..".
     */
    static void drawFitted(String text, float cx, float y, float maxW, String color, String... fonts) {
        float scale = 1f;
        String font = fonts[fonts.length - 1];
        for (String f : fonts) {
            if (GameApp.getTextWidth(f, text) / scale <= maxW) {
                font = f;
                break;
            }
        }
        String t = text;
        while (t.length() > 1 && GameApp.getTextWidth(font, t) / scale > maxW) {
            t = t.substring(0, t.endsWith("..") ? t.length() - 3 : t.length() - 1) + "..";
        }
        GameApp.drawTextCentered(font, t, cx, y, color);
    }

    // Ruimte voor tekst in een knop: de bovenste regel deelt de knop met het sneltoets-cijfer, dus daar minder breed.
    private static float topRowW(float btnW) { return btnW - 48; }
    private static float rowW(float btnW) { return btnW - 22; }

    private void drawHudText() {
        Era era = player.getEra();
        float midY = BTN_Y + BTN_H / 2;

        // Bovenin
        hud.skyText("medium", localVersus ? "Player 1 - WASD" : "Your tribe", 20, 698, false);
        GameApp.drawTextCentered("small", (int) player.baseHp + " / " + (int) player.baseMaxHp, 180, 663, Tone.INK.key);
        String enemyLabel = (localVersus ? "Player 2 - " : "Computer - ") + enemy.getEra().name;
        float w = GameApp.getTextWidth("medium", enemyLabel);
        hud.skyText("medium", enemyLabel, 1260 - w, 698, false);
        GameApp.drawTextCentered("small", (int) enemy.baseHp + " / " + (int) enemy.baseMaxHp, 1100, 663, Tone.INK.key);

        drawFitted((int) player.gold + " gold", 666, 677, 130, Tone.INK.key, "small", "tiny", "micro", "nano");
        String xpText = era.isLast()
                ? era.name + " - final age"
                : era.name + " - XP " + player.xp + " / " + era.xpToEvolve;
        hud.skyText("small", xpText, 640, 590, true);
        if (sandbox()) {
            drawSandboxText();
        }
        Turret sel = selectedTurretOrNull();
        if (sel != null) {
            float cx = sellBtnX(sel) + SELL_BTN_W / 2, y = sellBtnY(sel) + ButtonPress.offsetY(sellPress(sel));
            int value = sellValue(sel);
            drawFitted("Sell", cx, y + SELL_BTN_H - 13, SELL_BTN_W - 14, Tone.INK.key, "tiny", "micro", "nano");
            drawFitted(value > 0 ? "+" + value + " gold" : "free", cx, y + 12, SELL_BTN_W - 14, Tone.INK.key, "small", "tiny", "micro", "nano");
        }

        if (localVersus) {
            drawSecondPlayerHud();
            drawFitted("Player 1: hold left Shift for +A, +W and +D", 640,
                    Drawing.HUD_HEIGHT + 14, 800, Tone.INK.key, "small", "tiny");
        }

        // Knoppen
        for (int i = 0; i < 3; i++) {
            UnitType t = era.units[i];
            float cx = UNIT_BTN_X[i] + UNIT_BTN_W / 2;
            float dy = hudDy(i);
            GameApp.drawTextCentered("micro", localVersus ? LEFT_UNIT_KEYS[i] : String.valueOf(i + 1), UNIT_BTN_X[i] + 12, BTN_Y + BTN_H - 12 + dy, buttonInk(i));
            drawFitted(t.name, cx, midY + 13 + dy, rowW(UNIT_BTN_W), buttonInk(i), "micro", "nano");
            drawFitted(price(t.cost), cx, midY - 4 + dy, rowW(UNIT_BTN_W), buttonInk(i), "micro", "nano");
            // hp en schade van de troep, net als bij de turretknop
            drawFitted((int) t.maxHp + " hp / " + (int) t.damage + " dmg", cx, midY - 23 + dy, rowW(UNIT_BTN_W), buttonInk(i), "micro", "nano");
        }

        float tcx = TURRET_BTN_X + TURRET_BTN_W / 2;
        float tdy = hudDy(HUD_TURRET);
        GameApp.drawTextCentered("micro", localVersus ? "S" : "4", TURRET_BTN_X + 12, BTN_Y + BTN_H - 12 + tdy, buttonInk(HUD_TURRET));
        drawFitted(era.turret.name, tcx, midY + 13 + tdy, rowW(TURRET_BTN_W), buttonInk(HUD_TURRET), "micro", "nano");
        drawFitted(player.freeTurretSlot() < 0 ? "All full" : price(era.turret.cost),
                tcx, midY - 4 + tdy, rowW(TURRET_BTN_W), buttonInk(HUD_TURRET), "micro", "nano");
        String stats = (int) era.turret.damage + " dmg / " + String.format("%.1f", era.turret.interval) + " s";
        if (era.turret.splash > 0) {
            stats += " +";
        }
        drawFitted(stats, tcx, midY - 23 + tdy, rowW(TURRET_BTN_W), buttonInk(HUD_TURRET), "micro", "nano");

        float ucx = UPGRADE_BTN_X + UPGRADE_BTN_W / 2;
        float udy = hudDy(HUD_UPGRADE);
        GameApp.drawTextCentered("micro", localVersus ? "+A" : "5", UPGRADE_BTN_X + 12, BTN_Y + BTN_H - 12 + udy, buttonInk(HUD_UPGRADE));
        drawFitted(sandbox() ? "Upgrade left ship" : "Upgrade ship", ucx, midY + 13 + udy, rowW(UPGRADE_BTN_W), buttonInk(HUD_UPGRADE), "micro", "nano");
        drawFitted(player.canUpgradeShip() ? price(player.shipUpgradeCost()) : "Max",
                ucx, midY - 4 + udy, rowW(UPGRADE_BTN_W), buttonInk(HUD_UPGRADE), "micro", "nano");
        drawFitted("Turret slots " + player.turretSlots + "/" + Team.MAX_TURRET_SLOTS,
                ucx, midY - 23 + udy, rowW(UPGRADE_BTN_W), buttonInk(HUD_UPGRADE), "micro", "nano");

        float acx = ABILITY_BTN_X + ABILITY_BTN_W / 2;
        float ady = hudDy(HUD_ABILITY);
        GameApp.drawTextCentered("micro", localVersus ? "+W" : "6", ABILITY_BTN_X + 12, BTN_Y + BTN_H - 12 + ady, buttonInk(HUD_ABILITY));
        drawFitted(era.abilityName, acx, midY + 13 + ady, rowW(ABILITY_BTN_W), buttonInk(HUD_ABILITY), "micro", "nano");
        String abilityStatus = player.abilityCooldown <= 0
                ? "READY!"
                : (int) Math.ceil(player.abilityCooldown) + " sec left";
        drawFitted(abilityStatus, acx, midY - 4 + ady, rowW(ABILITY_BTN_W), buttonInk(HUD_ABILITY), "micro", "nano");
        drawFitted(abilityDamageText(player.era), acx, midY - 23 + ady, rowW(ABILITY_BTN_W), buttonInk(HUD_ABILITY), "micro", "nano");

        float ecx = EVOLVE_BTN_X + EVOLVE_BTN_W / 2;
        float edy = hudDy(HUD_EVOLVE);
        GameApp.drawTextCentered("micro", localVersus ? "+D" : "7", EVOLVE_BTN_X + 12, BTN_Y + BTN_H - 12 + edy, buttonInk(HUD_EVOLVE));
        drawFitted("Evolve", ecx, midY + 12 + edy, topRowW(EVOLVE_BTN_W), buttonInk(HUD_EVOLVE), "small", "tiny", "micro", "nano");
        String evolveStatus;
        if (era.isLast()) {
            evolveStatus = "Max reached";
        } else if (canEvolveNow(player)) {
            evolveStatus = "READY!";
        } else {
            evolveStatus = (era.xpToEvolve - player.xp) + " XP left";
        }
        drawFitted(evolveStatus, ecx, midY - 16 + edy, rowW(EVOLVE_BTN_W), buttonInk(HUD_EVOLVE), "small", "tiny", "micro", "nano");

        // Uitleg rechtsonder
        float pcx = PAUSE_BTN_X + PAUSE_BTN_W / 2;
        float pdy = hudDy(HUD_PAUSE);
        GameApp.drawTextCentered("micro", "P", PAUSE_BTN_X + 12, BTN_Y + BTN_H - 12 + pdy, buttonInk(HUD_PAUSE));
        drawFitted(paused ? "Resume" : "Pause", pcx - 6, midY + 12 + pdy, PAUSE_BTN_W - 80, buttonInk(HUD_PAUSE), "small", "tiny", "micro", "nano");
        drawFitted(Difficulty.current.label + (localVersus ? " 1v1" : ""), pcx, midY - 14 + pdy, rowW(PAUSE_BTN_W), buttonInk(HUD_PAUSE), "tiny", "micro", "nano");
        if (!player.queue.isEmpty()) {
            hud.skyText("small", "Queue: " + player.queue.size(), 100, Drawing.HUD_HEIGHT + 14, true);
        }
    }

    /** Tekst op de knoppen van het sandbox-paneel. */
    private void drawSandboxText() {
        Era enemyEra = enemy.getEra();
        String[] keys = {"Q", "W", "E", "A", "T", "R", "V", "U", "I"};
        String[] top = {"Enemy", "Enemy", "Enemy", "Enemy", "Computer", "Reset", "Event", "Right ship", "Right turret"};
        int turretSlot = enemy.freeTurretSlot();
        String turretAction = turretSlot < 0 ? "Slots full"
                : enemy.turrets[turretSlot] == null ? "Buy free" : "Replace free";
        String[] bottom = {
                enemyEra.units[0].name,
                enemyEra.units[1].name,
                enemyEra.units[2].name,
                "Special",
                aiEnabled ? "plays itself" : "off (you)",
                "everything",
                event == null ? "random" : "busy...",
                aiEnabled ? "Turn AI off" : enemy.canUpgradeShip() ? "Upgrade free" : "Max slots",
                aiEnabled ? "Turn AI off" : turretAction,
        };
        for (int i = 0; i < SB_BUTTONS; i++) {
            float x = sandboxBtnX(i);
            float cx = x + SB_BTN_W / 2;
            float y = SB_BTN_Y + ButtonPress.offsetY(sandboxPress(i));
            GameApp.drawTextCentered("micro", keys[i], x + 13, y + 32, Tone.INK.key);
            drawFitted(top[i], cx + 4, y + 32, SB_BTN_W - 42, Tone.INK.key, "tiny", "micro", "nano");
            drawFitted(bottom[i], cx, y + 14, SB_BTN_W - 22, Tone.INK.key, "tiny", "micro", "nano");
        }
        hud.skyText("tiny", "SANDBOX - everything is free and nobody can sink", 640, SB_BTN_Y - 12, true);
    }

    private void drawSecondPlayerHud() {
        Era era = enemy.getEra();
        String xp = era.isLast() ? "Final age" : "XP " + enemy.xp + "/" + era.xpToEvolve;
        drawFitted((int) enemy.gold + " gold  |  " + xp + "  |  Queue " + enemy.queue.size(),
                1092, 624, 308, Tone.ACCENT.key, "small", "tiny");
        for (int i = 0; i < RIGHT_UNIT_KEYS.length; i++) {
            UnitType unit = era.units[i];
            drawFitted(RIGHT_UNIT_KEYS[i] + ": " + unit.name + " (" + unit.cost + ")",
                    1092, 605 - 17 * i, 308, Tone.INK.key, "tiny", "micro");
        }
        String turret = enemy.freeTurretSlot() < 0 ? "All full" : era.turret.cost + " gold";
        drawFitted("Down: Turret (" + turret + ")", 1092, 554, 308, Tone.INK.key, "tiny", "micro");

        String upgrade = enemy.canUpgradeShip() ? enemy.shipUpgradeCost() + " gold" : "Max";
        String cooldown = enemy.abilityCooldown <= 0 ? "ready" : (int) Math.ceil(enemy.abilityCooldown) + " s";
        drawFitted("Hold right Shift for:", 1092, 534, 308, Tone.ACCENT.key, "tiny", "micro");
        drawFitted("Left: Ship (" + upgrade + ")  |  Up: Special (" + cooldown + ")",
                1092, 516, 308, Tone.INK.key, "tiny", "micro");
        drawFitted("Right: Evolve", 1092, 499, 308, Tone.INK.key, "tiny", "micro");
    }

    private void drawPauseMenu() {
        GameApp.enableTransparency();
        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(0, Drawing.HUD_HEIGHT, Drawing.WORLD_WIDTH, Drawing.WORLD_HEIGHT - Drawing.HUD_HEIGHT, Tone.OVERLAY.key);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        hud.button(MENU_BTN_X - 4, RESUME_BTN_Y - 4, MENU_BTN_W + 8, MENU_BTN_H + 8, 4, 16, 13,
                State.READY, pauseMenuPress(true));
        hud.button(MENU_BTN_X - 4, QUIT_BTN_Y - 4, MENU_BTN_W + 8, MENU_BTN_H + 8, 4, 16, 13,
                State.NORMAL, pauseMenuPress(false));
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        GameApp.startSpriteRendering();
        GameApp.drawTextCentered("big", "PAUSED", 640, 480, Tone.INK.key);
        drawFitted("Resume", 640, RESUME_BTN_Y + MENU_BTN_H / 2 + ButtonPress.offsetY(pauseMenuPress(true)),
                MENU_BTN_W - 24, Tone.INK.key, "medium", "small", "tiny");
        drawFitted("Main menu", 640, QUIT_BTN_Y + MENU_BTN_H / 2 + ButtonPress.offsetY(pauseMenuPress(false)),
                MENU_BTN_W - 24, Tone.INK.key, "medium", "small", "tiny");
        drawFitted("Press P or ESC to keep playing", 640, 200, 900, Tone.INK.key, "small", "tiny");
        GameApp.endSpriteRendering();
    }

    // Scherm als de tutorial gehaald is
    private static final float TUTORIAL_BTN_W = 320, TUTORIAL_BTN_H = 70;
    private static final float TUTORIAL_BTN_X = 640 - TUTORIAL_BTN_W / 2, TUTORIAL_BTN_Y = 250;

    /** De tutorial is gehaald na de 9 uitlegstappen: dan stopt het spel en komt het eindscherm. */
    private boolean tutorialCompleted() {
        return tutorial != null && tutorial.isFreePlay();
    }

    private void drawTutorialComplete() {
        GameApp.enableTransparency();
        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(0, 0, Drawing.WORLD_WIDTH, Drawing.WORLD_HEIGHT, Tone.OVERLAY.key);
        // paneel
        hud.panel(330, 200, 620, 380, 6, 24, 20, Tone.RAIL);
        // knop (licht op en wordt ingedrukt als de muis erboven is)
        boolean hover = mouseOver(TUTORIAL_BTN_X, TUTORIAL_BTN_Y, TUTORIAL_BTN_W, TUTORIAL_BTN_H);
        float press = ButtonPress.amount("tutorial-done", hover, clickHeld(hover));
        hud.button(TUTORIAL_BTN_X - 4, TUTORIAL_BTN_Y - 4, TUTORIAL_BTN_W + 8, TUTORIAL_BTN_H + 8, 4, 18, 15,
                hover ? State.READY : State.NORMAL, press);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        GameApp.startSpriteRendering();
        drawFitted("You completed the tutorial!", 640, 500, 580, Tone.GOLD.key, "big", "medium", "small");
        drawFitted("Now you know everything to win a real battle.", 640, 420, 560, Tone.INK.key, "medium", "small", "tiny");
        drawFitted("Try Singleplayer or challenge a friend in 1v1!", 640, 380, 560, Tone.INK.key, "small", "tiny");
        drawFitted("Back to main menu", 640, TUTORIAL_BTN_Y + TUTORIAL_BTN_H / 2 + ButtonPress.offsetY(press), TUTORIAL_BTN_W - 30,
                Tone.INK.key, "medium", "small", "tiny");
        drawFitted("ENTER = main menu", 640, 225, 560, Tone.INK.key, "tiny", "micro");
        GameApp.endSpriteRendering();
    }

    private void drawGameOver() {
        GameApp.enableTransparency();
        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(0, 0, Drawing.WORLD_WIDTH, Drawing.WORLD_HEIGHT, Tone.OVERLAY.key);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        GameApp.startSpriteRendering();
        String title = localVersus ? "PLAYER " + (playerWon ? "1" : "2") + " WINS!"
                : playerWon ? "VICTORY!" : "DEFEAT!";
        String message = localVersus ? "Player " + (playerWon ? "2" : "1") + "'s base has sunk."
                : playerWon ? "The Grey tribe has sunk!" : "Your base has sunk...";
        drawFitted(title, 640, 610, 1200, localVersus || playerWon ? Tone.GOLD.key : Tone.ALERT.key, "big", "medium");
        drawFitted(message, 640, 540, 1200, Tone.INK.key, "medium", "small");
        drawFitted("ENTER = play again    ESC = menu", 640, 130, 1200, Tone.INK.key, "medium", "small");
        GameApp.endSpriteRendering();

        drawStatsPanel();
    }

    // Statistieken-paneel op het eindscherm
    private static final float STATS_TOP = 500;      // bovenkant van het paneel
    private static final float STATS_ROW_H = 62;     // hoogte van een rij
    private static final float STATS_HEADER_H = 40;  // hoogte van de rij "Speler 1 | Speler 2"

    /**
     * Statistieken op het eindscherm: tijd (alleen als je wint), schade aan het schip en goud.
     * Bij twee spelers staan er twee kolommen met een lijn ertussen.
     */
    private void drawStatsPanel() {
        boolean showTime = localVersus || playerWon; // verloren = geen tijd
        float w = localVersus ? 760 : 620;
        float x = 640 - w / 2;
        float h = 30 + (showTime ? STATS_ROW_H : 0) + (localVersus ? STATS_HEADER_H : 0) + 3 * STATS_ROW_H;
        float y = STATS_TOP - h;

        // Midden (y) van elke rij, van boven naar beneden
        float cursor = STATS_TOP - 15;
        float timeY = cursor - STATS_ROW_H / 2;
        if (showTime) cursor -= STATS_ROW_H;
        float headerY = cursor - STATS_HEADER_H / 2;
        if (localVersus) cursor -= STATS_HEADER_H;
        float[] rowY = new float[3];
        for (int i = 0; i < 3; i++) {
            rowY[i] = cursor - STATS_ROW_H / 2 - i * STATS_ROW_H;
        }

        // Kolommen voor de getallen
        float col1 = localVersus ? x + w - 235 : x + w - 120; // speler 1 (of jij)
        float col2 = x + w - 85;                                // speler 2
        float divider = (col1 + col2) / 2;

        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        hud.panel(x, y, w, h, 5, 18, 14, Tone.RAIL);
        // horizontale lijnen tussen de rijen
        if (showTime) {
            GameApp.drawRect(x + 24, timeY - STATS_ROW_H / 2 - 1, w - 48, 2, Tone.METAL.key);
        }
        if (localVersus) {
            GameApp.drawRect(x + 24, headerY - STATS_HEADER_H / 2 - 1, w - 48, 2, Tone.METAL.key);
        }
        for (int i = 0; i < 2; i++) {
            GameApp.drawRect(x + 24, rowY[i] - STATS_ROW_H / 2 - 1, w - 48, 2, Tone.METAL.key);
        }
        // verticale lijn tussen speler 1 en speler 2
        if (localVersus) {
            float lineTop = headerY + STATS_HEADER_H / 2;
            float lineBottom = rowY[2] - STATS_ROW_H / 2 + 8;
            GameApp.drawRect(divider - 2, lineBottom, 4, lineTop - lineBottom, Tone.METAL.key);
        }
        GameApp.endShapeRendering();
        GameApp.disableTransparency();

        GameApp.startSpriteRendering();
        float labelX = x + 30;
        if (showTime) {
            GameApp.drawTextVerticallyCentered("small", localVersus ? "Match length" : "Enemy defeated in", labelX, timeY, Tone.INK.key);
            GameApp.drawTextCentered("medium", formatTime(endTime), localVersus ? divider : col1, timeY, Tone.INK.key);
        }
        if (localVersus) {
            GameApp.drawTextCentered("small", "Player 1", col1, headerY, Tone.INK.key);
            GameApp.drawTextCentered("small", "Player 2", col2, headerY, Tone.INK.key);
        }
        String[] labels = {"Damage to enemy ship", "Gold earned", "Gold spent"};
        for (int i = 0; i < 3; i++) {
            GameApp.drawTextVerticallyCentered("small", labels[i], labelX, rowY[i], Tone.INK.key);
        }
        drawStatValues(player, col1, rowY);
        if (localVersus) {
            drawStatValues(enemy, col2, rowY);
        }
        GameApp.endSpriteRendering();
    }

    /** De drie getallen (schade, verdiend, uitgegeven) van een team onder elkaar. */
    private void drawStatValues(Team team, float x, float[] rowY) {
        GameApp.drawTextCentered("medium", String.valueOf(Math.round(team.statBaseDamage)), x, rowY[0], Tone.INK.key);
        GameApp.drawTextCentered("medium", String.valueOf(Math.round(team.statGoldEarned)), x, rowY[1], Tone.GOLD.key);
        GameApp.drawTextCentered("medium", String.valueOf(Math.round(team.statGoldSpent)), x, rowY[2], Tone.GOLD.key);
    }

    /** Seconden als minuten:seconden, bijvoorbeeld 462 -> "7:42". */
    private static String formatTime(float seconds) {
        int total = Math.round(seconds);
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }
}
