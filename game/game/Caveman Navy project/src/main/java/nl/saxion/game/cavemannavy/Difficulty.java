package nl.saxion.game.cavemannavy;

/**
 * Moeilijkheidsgraad. Kies je in het hoofdmenu.
 *
 * Hoe moeilijker, hoe minder goud en xp de speler krijgt en hoe sterker de computer speelt.
 * Wil je een niveau makkelijker of moeilijker maken? Pas dan de getallen hieronder aan.
 */
public enum Difficulty {
    //        naam      uitleg            | speler: goud  xp    inkomen | AI: goud  inkomen  denktijd  special  turretplekken
    EASY("Easy", "Meer goud en xp", 1.3f, 1.3f, 1.3f, 0.7f, 0.75f, 1.35f, 6, 1),
    NORMAL("Normal", "Normaal goud en xp", 1.15f, 1.15f, 1.1f, 0.85f, 0.9f, 1.1f, 4, 2),
    HARD("Hard", "Minder goud, sterke AI", 0.95f, 0.95f, 0.85f, 1.0f, 1.15f, 0.85f, 3, 3),
    // Sandbox: om te testen. Troepen, turrets, upgrades, special en evolueren zijn gratis voor de speler.
    SANDBOX("Sandbox", "Alles gratis, vrij spelen", 1.15f, 1.15f, 1.1f, 0.85f, 0.9f, 1.1f, 4, 2);

    public final String label;
    public final String description;
    public final float playerGoldMultiplier;   // goud dat de speler krijgt per kill
    public final float playerXpMultiplier;     // xp die de speler krijgt per kill
    public final float playerIncomeMultiplier; // goud dat de speler vanzelf krijgt
    public final float aiGoldMultiplier;       // goud dat de computer krijgt per kill
    public final float aiIncomeMultiplier;     // goud (en passieve xp) dat de computer vanzelf krijgt
    public final float aiThinkMultiplier;      // < 1 = de computer beslist sneller
    public final int aiAbilityMinTargets;      // de computer gebruikt zijn special als jij zoveel troepen hebt
    public final int aiMaxTurretSlots;         // hoeveel turretplekken de computer maximaal koopt

    /** Sandbox-modus: alles is gratis voor de speler en je base kan niet zinken. */
    public boolean isSandbox() {
        return this == SANDBOX;
    }

    Difficulty(String label, String description, float playerGoldMultiplier, float playerXpMultiplier,
               float playerIncomeMultiplier, float aiGoldMultiplier, float aiIncomeMultiplier, float aiThinkMultiplier,
               int aiAbilityMinTargets, int aiMaxTurretSlots) {
        this.label = label;
        this.description = description;
        this.playerGoldMultiplier = playerGoldMultiplier;
        this.playerXpMultiplier = playerXpMultiplier;
        this.playerIncomeMultiplier = playerIncomeMultiplier;
        this.aiGoldMultiplier = aiGoldMultiplier;
        this.aiIncomeMultiplier = aiIncomeMultiplier;
        this.aiThinkMultiplier = aiThinkMultiplier;
        this.aiAbilityMinTargets = aiAbilityMinTargets;
        this.aiMaxTurretSlots = aiMaxTurretSlots;
    }

    /** De gekozen moeilijkheid (wordt in het menu ingesteld). */
    public static Difficulty current = NORMAL;
}
