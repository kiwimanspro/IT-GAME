package nl.saxion.game.cavemannavy;

import java.util.ArrayList;

/**
 * Eén kant van het gevecht: de speler of de computer (AI).
 * Houdt de base, het geld, de xp, het tijdperk en de troepen bij.
 */
public class Team {
    public static final float START_BASE_HP = 800;
    public static final float ABILITY_COOLDOWN = 45; // seconden

    public final boolean isPlayer;
    public final int dir;           // +1 = vaart naar rechts (speler), -1 = vaart naar links (AI)
    public final float baseLeft;
    public final float baseRight;

    public float baseHp = START_BASE_HP;
    public float baseMaxHp = START_BASE_HP;
    public float gold = 100;
    public int xp = 0;
    public int era = 0;
    public float abilityCooldown = 0;

    // Statistieken voor het eindscherm
    public float statBaseDamage = 0;  // schade die dit team aan het vijandelijke schip heeft gedaan
    public float statGoldEarned = 0;  // al het goud dat binnenkwam (vanzelf, verslagen troepen, verkochte turrets)
    public float statGoldSpent = 0;   // al het goud dat is uitgegeven (troepen, turrets, schip-upgrades)

    // Turrets: je begint met 1 plek, met een schip-upgrade krijg je er meer (max 3)
    public static final int MAX_TURRET_SLOTS = 3;
    public static final int[] SLOT_UPGRADE_COST = {0, 300, 800}; // prijs om plek 2 en plek 3 vrij te spelen
    // Plek op het schip: afstand vanaf de achterkant (per tijdperk) en hoogte boven het water.
    // Bij de Vikingboot staan de palen precies achter de drie schilden.
    private static final float[][] SLOT_OFFSET = {
            {40, 112, 76},
            {37, 98, 69},
            {40, 112, 76},
            {40, 158, 76},   // onderzeeer: rechter paal voorbij de toren, zodat de turret de toren niet bedekt
            {38, 112, 76},   // toekomstschip: palen achter de brede dekrand
    };
    // Hoogte van de turrets boven het water, per tijdperk: altijd 1 laag, 1 in het midden en 1 hoog.
    // De hoogste staat zo hoog dat hij niet tegen de turrets eronder aan komt.
    // Onderzeeer: palen half zo lang, maar de turrets blijven boven de reling, de toren en de masten.
    // Toekomstschip: de middelste turret staat boven de vlag.
    private static final float[][] SLOT_HEIGHT = {
            {145, 120, 212},
            {145, 120, 200},
            {145, 120, 216},
            {55, 77, 137},
            {105, 175, 262},
    };
    public int turretSlots = 1;
    public final Turret[] turrets = new Turret[MAX_TURRET_SLOTS];

    // Holbewoners die van een kapot Overvol Vlotje in het water zijn gevallen
    public final ArrayList<Swimmer> swimmers = new ArrayList<>();

    // Index 0 = de voorste troep (die het eerst gespawnd is)
    public final ArrayList<Unit> units = new ArrayList<>();
    // Troepen die al betaald zijn maar wachten tot er plek is om te spawnen
    public final ArrayList<Unit> queue = new ArrayList<>();
    public static final int MAX_UNITS = 14;

    public Team(boolean isPlayer, float baseLeft, float baseRight) {
        this.isPlayer = isPlayer;
        this.dir = isPlayer ? 1 : -1;
        this.baseLeft = baseLeft;
        this.baseRight = baseRight;
    }

    public Era getEra() {
        return Era.ERAS[era];
    }

    /** De kant van de base waar de vijand tegenaan komt. */
    public float baseFrontX() {
        return isPlayer ? baseRight : baseLeft;
    }

    public float baseCenterX() {
        return (baseLeft + baseRight) / 2f;
    }

    /** Waar nieuwe troepen verschijnen. */
    public float spawnX() {
        return baseFrontX() - dir * 10;
    }

    /** De voorste levende troep, of null als er geen troepen zijn. */
    public Unit frontUnit() {
        for (Unit u : units) {
            if (u.isAlive()) {
                return u;
            }
        }
        return null;
    }

    public boolean canEvolve() {
        return !getEra().isLast() && xp >= getEra().xpToEvolve;
    }

    /** Naar het volgende tijdperk: de base wordt ook sterker. */
    public void evolve() {
        if (!canEvolve()) {
            return;
        }
        era++;
        // Bestaande turrets verhuizen mee naar de plekken van het nieuwe schip
        for (int i = 0; i < turretSlots; i++) {
            if (turrets[i] != null) {
                turrets[i].x = turretSlotX(i);
                turrets[i].y = turretSlotY(i);
            }
        }
        baseMaxHp += 300;
        baseHp += 300;
        abilityCooldown = 0;
    }

    // ------------------------------------------------------------------
    // Turrets en schip-upgrades
    // ------------------------------------------------------------------
    public boolean canUpgradeShip() {
        return turretSlots < MAX_TURRET_SLOTS;
    }

    public int shipUpgradeCost() {
        return canUpgradeShip() ? SLOT_UPGRADE_COST[turretSlots] : 0;
    }

    /**
     * Op welke plek een nieuwe turret komt: eerst een lege plek,
     * anders de plek met de oudste turret (uit een vorig tijdperk). -1 = alles vol en up-to-date.
     */
    public int freeTurretSlot() {
        for (int i = 0; i < turretSlots; i++) {
            if (turrets[i] == null) {
                return i;
            }
        }
        int oldest = -1;
        for (int i = 0; i < turretSlots; i++) {
            if (turrets[i].era < era && (oldest == -1 || turrets[i].era < turrets[oldest].era)) {
                oldest = i;
            }
        }
        return oldest;
    }

    public float turretSlotX(int slot) {
        return isPlayer ? baseLeft + SLOT_OFFSET[era][slot] : baseRight - SLOT_OFFSET[era][slot];
    }

    public float turretSlotY(int slot) {
        return Drawing.WATER_Y + SLOT_HEIGHT[era][slot];
    }
}
