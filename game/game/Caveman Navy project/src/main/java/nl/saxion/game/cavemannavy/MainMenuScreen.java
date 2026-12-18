package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

/** Het startscherm voor de keuze van moeilijkheid en spelmodus. */
public class MainMenuScreen extends ScalableGameScreen {
    private static final float BTN_W = 210;
    private static final float BTN_H = 90;
    private static final float BTN_Y = 300;
    private static final float[] DIFFICULTY_X = {190, 420, 650, 880, 535}; // laatste = Terug
    private static final float[] MODE_X = {305, 535, 765};
    private static final float BACK_Y = 222;
    private static final float BACK_H = 44;
    private static final int BACK = 4;
    private static final int[] OPTION_KEYS = {
            Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3, Input.Keys.NUM_4
    };
    private static final Difficulty[] DIFFICULTIES = Difficulty.values();
    private static final String[] MODE_LABELS = {"1. Singleplayer", "2. 1v1", "3. Tutorial"};
    private static final String[] MODE_HOVER_COLORS = {"hp-green", "button-gold", "xp-blue"};
    private static final String[] HOVER_COLORS = {"hp-green", "button-gold", "hp-red", "xp-blue"};

    // Eerst kies je Singleplayer of 1v1; pas bij Singleplayer kies je daarna de moeilijkheid
    private boolean choosingDifficulty;

    private float time = 0;
    private final Team logoRaft = new Team(true, 30, 180); // alleen om het vlot te tekenen

    public MainMenuScreen() {
        super(1280, 720);
    }

    @Override
    public void show() {
        choosingDifficulty = false;
        Colors.load();
        TextureArt.load();
        GameApp.addFont("menu-big", "fonts/basic.ttf", 90);
        GameApp.addFont("menu-medium", "fonts/basic.ttf", 30);
        GameApp.addFont("menu-medium-s", "fonts/basic.ttf", 24);
        GameApp.addFont("menu-small", "fonts/basic.ttf", 18);
        GameApp.addFont("menu-tiny", "fonts/basic.ttf", 14);
    }

    private void startGame(Difficulty difficulty, boolean localVersus) {
        startGame(difficulty, localVersus, false);
    }

    private void startGame(Difficulty difficulty, boolean localVersus, boolean tutorial) {
        Difficulty.current = difficulty;
        GameScreen.localVersus = localVersus;
        GameScreen.tutorialMode = tutorial;
        GameApp.switchScreen("GameScreen");
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        time += delta;
        WindowControls.update();

        boolean choosingMode = !choosingDifficulty;
        float[] buttonX = choosingMode ? MODE_X : DIFFICULTY_X;
        float mx = getMouseX();
        float my = getMouseY();
        int hover = -1;
        int choice = -1;
        boolean clicked = GameApp.isButtonJustPressed(Input.Buttons.LEFT);
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = !choosingMode && i == BACK;
            float y = backButton ? BACK_Y : BTN_Y;
            float height = backButton ? BACK_H : BTN_H;
            boolean over = GameApp.pointInRect(mx, my, buttonX[i], y, BTN_W, height);
            if (over) hover = i;
            if ((over && clicked) || (!backButton && GameApp.isKeyJustPressed(OPTION_KEYS[i]))) {
                choice = i;
            }
        }

        if (GameApp.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (choosingDifficulty) choosingDifficulty = false;
            else WindowControls.quit();
            return;
        }
        if (choice < 0 && GameApp.isKeyJustPressed(Input.Keys.ENTER)) {
            choice = choosingMode ? 0 : Difficulty.NORMAL.ordinal();
        }
        if (choice >= 0) {
            if (choosingMode) {
                if (choice == 0) choosingDifficulty = true;            // Singleplayer: nu de moeilijkheid kiezen
                else if (choice == 1) startGame(Difficulty.NORMAL, true); // 1v1: meteen spelen
                else startGame(Difficulty.EASY, false, true);           // Tutorial: uitleg + demo-potje op Easy
            } else if (choice == BACK) {
                choosingDifficulty = false;
            } else {
                startGame(DIFFICULTIES[choice], false);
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
            boolean backButton = !choosingMode && i == BACK;
            float y = backButton ? BACK_Y : BTN_Y;
            float height = backButton ? BACK_H : BTN_H;
            String fill = i != hover ? "button"
                    : choosingMode ? MODE_HOVER_COLORS[i] : HOVER_COLORS[backButton ? 1 : i];
            ButtonPress.draw(buttonX[i] - 5, y - 5, BTN_W + 10, height + 10, 5, 20, 16, "outline", fill,
                    press(choosingMode, i, i == hover));
        }
        GameApp.endShapeRendering();

        GameApp.startSpriteRendering();
        GameApp.drawTextCentered("menu-big", "CAVEMAN NAVY", 640, 590, "outline");
        GameScreen.drawFitted("FROM LOG TO SUB", 640, 483, 360, "cream", "menu-medium", "menu-medium-s", "menu-small");
        String heading = choosingMode ? "Choose your game mode" : "Choose your difficulty";
        GameApp.drawTextCentered("menu-medium", heading, 640, 420, "outline");
        String[] labels = new String[buttonX.length];
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = !choosingMode && i == BACK;
            labels[i] = choosingMode ? MODE_LABELS[i] : backButton ? "Back" : (i + 1) + ". " + DIFFICULTIES[i].label;
        }
        // Alle knoppen in hetzelfde lettertype: het grootste waarin elke tekst past
        String labelFont = "menu-small";
        for (String font : new String[]{"menu-medium", "menu-medium-s"}) {
            boolean fits = true;
            for (String label : labels) {
                if (GameApp.getTextWidth(font, label) > BTN_W - 24) fits = false;
            }
            if (fits) {
                labelFont = font;
                break;
            }
        }
        for (int i = 0; i < buttonX.length; i++) {
            boolean backButton = !choosingMode && i == BACK;
            float centerY = backButton ? BACK_Y + BACK_H / 2 : BTN_Y + BTN_H / 2;
            float dy = ButtonPress.offsetY(press(choosingMode, i, i == hover));
            GameScreen.drawFitted(labels[i], buttonX[i] + BTN_W / 2, centerY + dy, BTN_W - 24, "text-dark", labelFont);
        }
        String hint = choosingMode ? "Singleplayer against the computer  |  1v1 on one keyboard  |  Tutorial: learn the game"
                : "Click a difficulty or press 1, 2, 3 or 4";
        String controls = choosingMode ? "1v1: player 1 WASD, player 2 arrow keys  |  F11 = fullscreen, ESC = quit"
                : "Troops 1-3, turret 4, ship 5, special 6, evolve 7, pause P  |  ESC = back";
        GameScreen.drawFitted(hint, 640, 72, 1240, "cream", "menu-medium", "menu-medium-s", "menu-small");
        GameScreen.drawFitted(controls, 640, 34, 1240, "button-gold", "menu-small", "menu-tiny");
        GameApp.endSpriteRendering();
    }

    /** Indruk-effect van menuknop i (de keuze-schermen hebben elk hun eigen knoppen). */
    private static float press(boolean choosingMode, int i, boolean hovered) {
        return ButtonPress.amount((choosingMode ? "menu-mode-" : "menu-difficulty-") + i, hovered);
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
