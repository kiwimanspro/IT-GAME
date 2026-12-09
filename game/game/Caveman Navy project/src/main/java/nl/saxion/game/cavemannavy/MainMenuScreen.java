package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.Input;
import nl.saxion.gameapp.GameApp;
import nl.saxion.gameapp.screens.ScalableGameScreen;

/** Het startscherm met het logo en de keuze voor Easy, Normal, Hard of Sandbox. */
public class MainMenuScreen extends ScalableGameScreen {
    private static final float BTN_W = 210;
    private static final float BTN_H = 90;
    private static final float BTN_Y = 300;
    private static final float[] BTN_X = {190, 420, 650, 880};

    private float time = 0;
    private final Team logoRaft = new Team(true, 30, 180); // alleen om het vlot te tekenen

    public MainMenuScreen() {
        super(1280, 720);
    }

    @Override
    public void show() {
        Colors.load();
        TextureArt.load();
        GameApp.addFont("menu-big", "fonts/basic.ttf", 90);
        GameApp.addFont("menu-medium", "fonts/basic.ttf", 30);
        GameApp.addFont("menu-medium-s", "fonts/basic.ttf", 24);
        GameApp.addFont("menu-small", "fonts/basic.ttf", 18);
        GameApp.addFont("menu-tiny", "fonts/basic.ttf", 14);
    }

    private void startGame(Difficulty difficulty) {
        Difficulty.current = difficulty;
        GameApp.switchScreen("GameScreen");
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        time += delta;
        WindowControls.update();

        // ESC = spel afsluiten
        if (GameApp.isKeyJustPressed(Input.Keys.ESCAPE)) {
            WindowControls.quit();
            return;
        }
        Difficulty[] options = Difficulty.values();

        // Kiezen met toetsen 1, 2, 3, 4 (of ENTER = Normal)
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_1)) { startGame(Difficulty.EASY); return; }
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_2) || GameApp.isKeyJustPressed(Input.Keys.ENTER)) { startGame(Difficulty.NORMAL); return; }
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_3)) { startGame(Difficulty.HARD); return; }
        if (GameApp.isKeyJustPressed(Input.Keys.NUM_4)) { startGame(Difficulty.SANDBOX); return; }

        // Of klikken op een knop
        float mx = getMouseX();
        float my = getMouseY();
        int hover = -1;
        for (int i = 0; i < options.length; i++) {
            if (GameApp.pointInRect(mx, my, BTN_X[i], BTN_Y, BTN_W, BTN_H)) {
                hover = i;
            }
        }
        if (hover >= 0 && GameApp.isButtonJustPressed(Input.Buttons.LEFT)) {
            startGame(options[hover]);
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
        String[] colors = {"hp-green", "button-gold", "hp-red", "xp-blue"};
        for (int i = 0; i < options.length; i++) {
            float lift = (i == hover) ? 6 : 0;
            GameApp.drawRoundedRect(BTN_X[i] - 5, BTN_Y - 5 + lift, BTN_W + 10, BTN_H + 10, 20, "outline");
            GameApp.drawRoundedRect(BTN_X[i], BTN_Y + lift, BTN_W, BTN_H, 16, i == hover ? colors[i] : "button");
        }
        GameApp.endShapeRendering();

        GameApp.startSpriteRendering();
        GameApp.drawTextCentered("menu-big", "CAVEMAN NAVY", 640, 590, "outline");
        GameScreen.drawFitted("FROM LOG TO SUB", 640, 483, 360, "cream", "menu-medium", "menu-medium-s", "menu-small");
        GameApp.drawTextCentered("menu-medium", "Kies je moeilijkheid", 640, 420, "outline");
        for (int i = 0; i < options.length; i++) {
            float lift = (i == hover) ? 6 : 0;
            float cx = BTN_X[i] + BTN_W / 2;
            GameScreen.drawFitted((i + 1) + ". " + options[i].label, cx, BTN_Y + BTN_H / 2 + lift, BTN_W - 24, "text-dark",
                    "menu-medium", "menu-medium-s", "menu-small");
        }
        GameScreen.drawFitted("Klik op een moeilijkheid of druk op 1, 2, 3 of 4", 640, 72, 1240, "cream",
                "menu-medium", "menu-medium-s", "menu-small");
        GameScreen.drawFitted("Troepen 1-3, turret 4, schip 5, special 6, evolueren 7, pauze P  |  F11 = volledig scherm, ESC = afsluiten",
                640, 34, 1240, "button-gold", "menu-small", "menu-tiny");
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
