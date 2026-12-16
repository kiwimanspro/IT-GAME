package nl.saxion.game;

import nl.saxion.game.cavemannavy.GameScreen;
import nl.saxion.game.cavemannavy.MainMenuScreen;
import nl.saxion.gameapp.GameApp;

public class Main {
    public static void main(String[] args) {
        // Mac: de game moet met -XstartOnFirstThread draaien; zo nodig start hij zichzelf opnieuw op
        if (StartupHelper.startNewJvmIfRequired(args)) {
            return;
        }

        // Schermen toevoegen
        GameApp.addScreen("MainMenuScreen", new MainMenuScreen());
        GameApp.addScreen("GameScreen", new GameScreen());

        // Game loop starten en het hoofdmenu tonen.
        // "true" = volledig scherm. Met F11 wissel je tussen volledig scherm en een venster.
        GameApp.start("Caveman navy", 1280, 720, 60, true, Boolean.getBoolean("navy.preview") ? "GameScreen" : "MainMenuScreen");
    }
}
