package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

/** Het startscherm voor de keuze van moeilijkheid en spelmodus. */
public class MainMenuScreen extends ScalableGameScreen {
    private static final float BTN_W = 210;
    private static final float BTN_H = 90;
    private static final float BTN_Y = 300;
    private static final float[] DIFFICULTY_X = {190, 420, 650, 880};
    private static final float[] MODE_X = {420, 650, 535};
    private static final float BACK_Y = 222;
    private static final float BACK_H = 44;
    private static final int BACK = 2;
    private static final int[] OPTION_KEYS = {
            Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3, Input.Keys.NUM_4
    };
    private static final Difficulty[] DIFFICULTIES = Difficulty.values();
    private static final String[] MODE_LABELS = {"1. Solo", "2. 1v1", "Terug"};
    private static final String[] HOVER_COLORS = {"hp-green", "button-gold", "hp-red", "xp-blue"};

    private Difficulty selectedDifficulty;

    private float time = 0;
    private final Team logoRaft = new Team(true, 30, 180); // alleen om het vlot te tekenen

    public MainMenuScreen() {
        super(1280, 720);
    }

    @Override
    public void show() {
        selectedDifficulty = null;
        Colors.load();
        TextureArt.load();
        GameApp.addFont("menu-big", "fonts/basic.ttf", 90);
        GameApp.addFont("menu-medium", "fonts/basic.ttf", 30);
        GameApp.addFont("menu-medium-s", "fonts/basic.ttf", 24);
        GameApp.addFont("menu-small", "fonts/basic.ttf", 18);
        GameApp.addFont("menu-tiny", "fonts/basic.ttf", 14);
    }

    private void startGame(Difficulty difficulty, boolean localVersus) {
        Difficulty.current = difficulty;
        GameScreen.localVersus = localVersus;
        GameApp.switchScreen("GameScreen");
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        time += delta;
        WindowControls.update();

        boolean choosingMode = selectedDifficulty != null;
        float[] buttonX = choosingMode ? MODE_X : DIFFICULTY_X;
        float mx = getMouseX();
        float my = getMouseY();
        int hover = -1;
        int choice = -1;
        boolean clicked = GameApp.isButtonJustPressed(Input.Buttons.LEFT);
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = choosingMode && i == BACK;
            float y = backButton ? BACK_Y : BTN_Y;
            float height = backButton ? BACK_H : BTN_H;
            boolean over = GameApp.pointInRect(mx, my, buttonX[i], y, BTN_W, height);
            if (over) hover = i;
            if ((over && clicked) || (!backButton && GameApp.isKeyJustPressed(OPTION_KEYS[i]))) {
                choice = i;
            }
        }

        if (GameApp.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (choosingMode) selectedDifficulty = null;
            else WindowControls.quit();
            return;
        }
        if (choice < 0 && GameApp.isKeyJustPressed(Input.Keys.ENTER)) {
            choice = choosingMode ? 0 : Difficulty.NORMAL.ordinal();
        }
        if (choice >= 0) {
            if (choosingMode) {
                if (choice == BACK) selectedDifficulty = null;
                else startGame(selectedDifficulty, choice == 1);
            } else if (DIFFICULTIES[choice].isSandbox()) {
                startGame(Difficulty.SANDBOX, false);
            } else {
                selectedDifficulty = DIFFICULTIES[choice];
            }
            return;
        }

        GameApp.clearScreen("sky0");

        GameApp.startSpriteRendering();
        TextureArt.background(0);
        TextureArt.islandReflection(0, time);
        GameApp.endSpriteRendering();
        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        Drawing.drawIslandWaterUnderlay(0, time);
        GameApp.endShapeRendering();
        GameApp.disableTransparency();
        GameApp.startSpriteRendering();
        TextureArt.island(0);
        TextureArt.base(logoRaft,time);
        GameApp.endSpriteRendering();
        GameApp.startShapeRenderingFilled();
        GameApp.enableTransparency();
        Drawing.drawIslandWaterline(0, time);
        TextureArt.dancerShadows(0);
        GameApp.disableTransparency();
        Drawing.drawAmbient(0,time);
        Drawing.drawCampfireIsland(640,365,time);
        GameApp.endShapeRendering();

        // De dansers horen bij het eiland op de achtergrond: eerst zij, daarna pas het menu eroverheen
        GameApp.startSpriteRendering();
        TextureArt.dancers(0, time);
        GameApp.endSpriteRendering();

        GameApp.startShapeRenderingFilled();
        GameApp.drawRect(0, 0, Drawing.WORLD_WIDTH, Drawing.HUD_HEIGHT, "panel");
        GameApp.drawRect(0, Drawing.HUD_HEIGHT - 6, Drawing.WORLD_WIDTH, 6, "panel-dark");
        GameApp.drawRoundedRect(440, 458, 400, 50, 25, "outline");
        GameApp.drawRoundedRect(444, 462, 392, 42, 21, "body-navy");
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = choosingMode && i == BACK;
            float lift = i == hover ? 6 : 0;
            float y = (backButton ? BACK_Y : BTN_Y) + lift;
            float height = backButton ? BACK_H : BTN_H;
            String fill = i == hover ? HOVER_COLORS[backButton ? 1 : i] : "button";
            GameApp.drawRoundedRect(buttonX[i] - 5, y - 5, BTN_W + 10, height + 10, 20, "outline");
            GameApp.drawRoundedRect(buttonX[i], y, BTN_W, height, 16, fill);
        }
        GameApp.endShapeRendering();

        GameApp.startSpriteRendering();
        GameApp.drawTextCentered("menu-big", "CAVEMAN NAVY", 640, 590, "outline");
        GameScreen.drawFitted("FROM LOG TO SUB", 640, 483, 360, "cream", "menu-medium", "menu-medium-s", "menu-small");
        String heading = choosingMode ? selectedDifficulty.label + " - Kies je spelmodus" : "Kies je moeilijkheid";
        GameApp.drawTextCentered("menu-medium", heading, 640, 420, "outline");
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = choosingMode && i == BACK;
            float lift = i == hover ? 6 : 0;
            float centerY = backButton ? BACK_Y + BACK_H / 2 : BTN_Y + BTN_H / 2;
            String label = choosingMode ? MODE_LABELS[i] : (i + 1) + ". " + DIFFICULTIES[i].label;
            GameScreen.drawFitted(label, buttonX[i] + BTN_W / 2, centerY + lift, BTN_W - 24, "text-dark",
                    "menu-medium", "menu-medium-s", "menu-small");
        }
        String hint = choosingMode ? "Solo tegen de computer  |  1v1 op één toetsenbord"
                : "Klik op een moeilijkheid of druk op 1, 2, 3 of 4";
        String controls = choosingMode ? "Speler 1: WASD  |  Speler 2: pijltjes  |  ESC = terug"
                : "Troepen 1-3, turret 4, schip 5, special 6, evolueren 7, pauze P  |  F11 = volledig scherm, ESC = afsluiten";
        GameScreen.drawFitted(hint, 640, 72, 1240, "cream", "menu-medium", "menu-medium-s", "menu-small");
        GameScreen.drawFitted(controls, 640, 34, 1240, "button-gold", "menu-small", "menu-tiny");
        GameApp.endSpriteRendering();
    }

    @Override
    public void hide() {
        GameApp.disposeFont("menu-big");
        GameApp.disposeFont("menu-medium");
        GameApp.disposeFont("menu-medium-s");
        GameApp.disposeFont("menu-small");
        GameApp.disposeFont("menu-tiny");
    }
}
