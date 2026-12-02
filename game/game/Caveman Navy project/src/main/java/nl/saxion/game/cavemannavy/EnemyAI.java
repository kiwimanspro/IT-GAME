package nl.saxion.game.cavemannavy;

import nl.saxion.gameapp.GameApp;

/**
 * De computer-tegenstander. Neemt elke paar seconden een beslissing:
 * een troep spawnen, een turret kopen, de special ability gebruiken of evolueren.
 */
public class EnemyAI {
    private float decisionTimer = 3; // de AI wacht even voordat hij begint
    private float passiveXp = 0;

    public void update(float dt, Team ai, Team player, GameScreen game) {
        Difficulty diff = Difficulty.current;
        // De AI krijgt een beetje xp vanzelf, zodat hij ook evolueert als hij aan het verliezen is
        passiveXp += dt * 2 * (ai.era + 1) * diff.aiIncomeMultiplier;
        if (passiveXp >= 1) {
            ai.xp += (int) passiveXp;
            passiveXp -= (int) passiveXp;
        }

        if (ai.canEvolve()) {
            game.evolve(ai);
        }

        // Special ability gebruiken als de speler veel troepen heeft
        if (ai.abilityCooldown <= 0 && player.units.size() >= diff.aiAbilityMinTargets) {
            game.useAbility(ai);
        }

        decisionTimer -= dt;
        if (decisionTimer > 0) {
            return;
        }
        decisionTimer = (GameApp.random(1.4f, 3.2f) - ai.era * 0.15f) * diff.aiThinkMultiplier;

        Era era = ai.getEra();

        // Soms het schip upgraden voor een extra turretplek (hoeveel plekken hangt af van de moeilijkheid)
        if (ai.turretSlots < diff.aiMaxTurretSlots && ai.gold >= ai.shipUpgradeCost() + 100
                && GameApp.random(0, 1) < 0.25f) {
            game.upgradeShip(ai);
            return;
        }

        // Soms een turret kopen (op een lege plek of ter vervanging van een oude)
        if (ai.freeTurretSlot() >= 0 && ai.gold >= era.turret.cost + 30 && GameApp.random(0, 1) < 0.35f) {
            game.buyTurret(ai);
            return;
        }

        // Troepen kiezen: meestal een goedkope, soms een sterke.
        // Heeft de AI veel goud? Dan koopt hij er meerdere tegelijk.
        int wave = 1 + (int) (ai.gold / (era.units[2].cost * 2));
        wave = Math.min(wave, 4);
        for (int i = 0; i < wave; i++) {
            float r = GameApp.random(0, 1);
            int index = r < 0.45f ? 0 : (r < 0.75f ? 1 : 2);
            if (ai.gold >= era.units[index].cost) {
                game.buyUnit(ai, index);
            } else if (GameApp.random(0, 1) < 0.5f && ai.gold >= era.units[0].cost) {
                game.buyUnit(ai, 0);
            }
            // anders: sparen voor iets duurders
        }
    }
}
