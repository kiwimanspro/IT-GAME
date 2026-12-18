package nl.saxion.game.cavemannavy;

import nl.saxion.gameapp.GameApp;
import nl.saxion.game.cavemannavy.HudTheme.Tone;

/**
 * De tutorial: een rustig potje in de Steentijd waarin de game stap voor stap wordt uitgelegd.
 *
 * Bovenin staat een uitlegvak met een pijl naar de knop waar het om gaat. Je gaat pas door
 * naar de volgende stap als je gedaan hebt wat er staat (of op SPATIE/klik drukt bij uitleg).
 * De computer doet niks tijdens de uitleg. Na de 9 stappen is de tutorial gehaald en komt het eindscherm.
 */
public class Tutorial {

    // Waar de pijl naar wijst
    public static final int NONE = 0, GOLD = 1, UNIT = 2, TURRET = 3, UPGRADE = 4, ABILITY = 5, EVOLVE = 6;

    // De stappen
    private static final int WELCOME = 0, GOLD_INFO = 1, BUY_UNIT = 2, FIGHT = 3, BUY_TURRET = 4,
            UPGRADE_SHIP = 5, USE_ABILITY = 6, EVOLVE_ERA = 7, YOUR_TURN = 8, FREE_PLAY = 9;
    private static final int STEP_COUNT = 9;

    private static final String[] TITLES = {
            "Welcome to Caveman Navy!",
            "Gold",
            "Buying troops",
            "The battle",
            "Turrets",
            "Upgrading your ship",
            "Special",
            "Evolving",
            "All done!",
    };
    // {unit} en {special} worden vervangen door de echte namen
    private static final String[][] LINES = {
            {"Sink the enemy ship before the enemy sinks yours.",
                    "Your tribe is on the left, the computer is on the right."},
            {"This is your gold. You slowly earn gold over time,",
                    "and extra gold for every enemy you defeat."},
            {"Buy a {unit} with the button below or press 1.",
                    "Troops sail to the enemy on their own and attack."},
            {"An enemy is coming! Your troop fights on its own.",
                    "Defeated enemies give you gold and XP."},
            {"Buy a turret (key 4). It automatically shoots enemies that come close.",
                    "Tip: click on your turret to sell it for half of its price."},
            {"Upgrade your ship (key 5) to get an extra turret slot.",
                    "You can have up to 3 turrets at the same time."},
            {"A group of enemies is coming! Use your special: {special} (key 6).",
                    "After that you have to wait a while before you can use it again."},
            {"You have enough XP! Evolve to the next era (key 7).",
                    "You get stronger troops, better turrets and a new ship."},
            {"Now you know everything you need to sink the enemy ship.",
                    "Click or press SPACE to finish the tutorial."},
    };
    private static final int[] ARROWS = {NONE, GOLD, UNIT, NONE, TURRET, UPGRADE, ABILITY, EVOLVE, NONE};

    // Het uitlegvak bovenin
    public static final float BOX_X = 290, BOX_Y = 438, BOX_W = 700, BOX_H = 132;

    private final Team player;
    private final Team enemy;
    private int step = WELCOME;
    private float stepTime = 0;   // hoe lang deze stap al bezig is
    private float doneTime = -1;  // wanneer de actie van deze stap gedaan is (-1 = nog niet)

    public Tutorial(Team player, Team enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    /** Na de laatste uitleg: gewoon verder spelen (de computer doet weer mee). */
    public boolean isFreePlay() {
        return step >= FREE_PLAY;
    }

    /** Waar de pijl nu naar moet wijzen. */
    public int arrow() {
        return isFreePlay() ? NONE : ARROWS[step];
    }

    /** Bij deze stappen ga je door met klikken of SPATIE. */
    private boolean clickToContinue() {
        return step == WELCOME || step == GOLD_INFO || step == YOUR_TURN;
    }

    /** SPATIE, ENTER of een klik op het uitlegvak. */
    public void continuePressed() {
        if (clickToContinue()) {
            nextStep();
        }
    }

    /** Elke frame: kijken of de stap klaar is, en zorgen dat je genoeg goud hebt. */
    public void update(float dt) {
        if (isFreePlay()) {
            return;
        }
        stepTime += dt;
        Era era = player.getEra();

        switch (step) {
            case BUY_UNIT:
                topUpGold(era.units[0].cost);
                if (!player.units.isEmpty() || !player.queue.isEmpty()) nextStep();
                break;
            case FIGHT:
                // Klaar als de vijandelijke troep verslagen is (of na 30 seconden)
                boolean enemyGone = enemy.units.isEmpty() && enemy.queue.isEmpty();
                if ((stepTime > 1.5f && enemyGone) || stepTime > 30) nextStep();
                break;
            case BUY_TURRET:
                topUpGold(era.turret.cost);
                if (hasTurret()) nextStep();
                break;
            case UPGRADE_SHIP:
                if (player.canUpgradeShip()) topUpGold(player.shipUpgradeCost());
                if (player.turretSlots >= 2) nextStep();
                break;
            case USE_ABILITY:
                // Even laten zien wat de special doet voordat de volgende stap komt
                if (player.abilityCooldown > 0 && doneTime < 0) doneTime = stepTime;
                if (doneTime >= 0 && stepTime - doneTime > 3) nextStep();
                break;
            case EVOLVE_ERA:
                if (player.era >= 1) nextStep();
                break;
            default:
                break;
        }
    }

    private void nextStep() {
        step++;
        stepTime = 0;
        doneTime = -1;

        // Dingen die aan het begin van een stap gebeuren
        if (step == FIGHT) {
            spawnEnemy(0);
        } else if (step == USE_ABILITY) {
            player.abilityCooldown = 0;
            spawnEnemy(0);
            spawnEnemy(1);
            spawnEnemy(0);
        } else if (step == EVOLVE_ERA) {
            player.xp = Math.max(player.xp, player.getEra().xpToEvolve);
        } else if (step == FREE_PLAY) {
            // De computer heeft tijdens de uitleg goud gespaard; dat zou oneerlijk zijn
            enemy.gold = 100;
        }
    }

    private void spawnEnemy(int index) {
        if (enemy.units.size() + enemy.queue.size() < Team.MAX_UNITS) {
            enemy.queue.add(new Unit(enemy.getEra().units[index], enemy.era, enemy.spawnX()));
        }
    }

    private void topUpGold(int cost) {
        if (player.gold < cost) {
            player.gold = cost;
        }
    }

    private boolean hasTurret() {
        for (Turret t : player.turrets) {
            if (t != null) return true;
        }
        return false;
    }

    // ==================================================================
    // TEKENEN
    // ==================================================================

    /** Het uitlegvak en de pijl (vormen). tip = punt van de pijl, of null als er geen pijl is. */
    public void drawShapes(float time, float[] tip, HudTheme hud) {
        if (isFreePlay()) {
            return;
        }
        hud.panel(BOX_X, BOX_Y, BOX_W, BOX_H, 5, 18, 14, Tone.TRACK);
        if (tip != null) {
            drawArrow(tip[0], tip[1], tip[2] > 0, time);
        }
    }

    /** Een gouden pijl die een beetje heen en weer beweegt. Naar beneden, of naar links. */
    private static void drawArrow(float tipX, float tipY, boolean pointLeft, float time) {
        float bob = (float) Math.sin(time * 6) * 6;
        if (pointLeft) {
            float x = tipX + 4 + bob;
            Drawing.triangle(x - 4, tipY, x + 30, tipY + 24, x + 30, tipY - 24, Tone.EDGE.key);
            GameApp.drawRect(x + 26, tipY - 11, 54, 22, Tone.EDGE.key);
            Drawing.triangle(x + 3, tipY, x + 27, tipY + 17, x + 27, tipY - 17, Tone.ACCENT.key);
            GameApp.drawRect(x + 26, tipY - 7, 50, 14, Tone.ACCENT.key);
        } else {
            float y = tipY + 4 + Math.abs(bob);
            Drawing.triangle(tipX, y - 4, tipX - 24, y + 30, tipX + 24, y + 30, Tone.EDGE.key);
            GameApp.drawRect(tipX - 11, y + 26, 22, 54, Tone.EDGE.key);
            Drawing.triangle(tipX, y + 3, tipX - 17, y + 27, tipX + 17, y + 27, Tone.ACCENT.key);
            GameApp.drawRect(tipX - 7, y + 26, 14, 50, Tone.ACCENT.key);
        }
    }

    /** De tekst in het uitlegvak. */
    public void drawText() {
        if (isFreePlay()) {
            return;
        }
        float cx = BOX_X + BOX_W / 2;
        float maxW = BOX_W - 40;
        GameApp.drawTextCentered("tiny", "Step " + (step + 1) + " of " + STEP_COUNT,
                BOX_X + BOX_W - 60, BOX_Y + BOX_H - 20, Tone.GOLD.key);
        GameScreen.drawFitted(TITLES[step], cx, BOX_Y + BOX_H - 30, maxW - 120, Tone.ACCENT.key, "medium", "small");
        String[] lines = LINES[step];
        for (int i = 0; i < lines.length; i++) {
            GameScreen.drawFitted(fill(lines[i]), cx, BOX_Y + BOX_H - 64 - i * 25, maxW, Tone.INK.key, "small", "tiny", "micro");
        }
        String hint;
        if (clickToContinue()) hint = "Click here or press SPACE to continue";
        else if (step == FIGHT) hint = "Wait until the enemy is defeated";
        else if (step == USE_ABILITY && doneTime >= 0) hint = "Well done!";
        else hint = "Do what it says to continue  |  ESC = pause";
        GameScreen.drawFitted(hint, cx, BOX_Y + 16, maxW, Tone.GOLD.key, "tiny", "micro");
    }

    /** Vult de echte namen in. */
    private String fill(String line) {
        Era era = player.getEra();
        return line.replace("{unit}", era.units[0].name).replace("{special}", era.abilityName);
    }
}
