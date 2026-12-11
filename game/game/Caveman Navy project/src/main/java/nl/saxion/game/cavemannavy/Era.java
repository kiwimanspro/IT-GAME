package nl.saxion.game.cavemannavy;

/**
 * Een tijdperk. Elk tijdperk heeft eigen troepen, een eigen turret,
 * een eigen special ability, eigen kleuren (achtergrond) en eigen muziek.
 *
 * Wil je een troep sterker/zwakker maken? Pas dan hieronder de getallen aan.
 */
public class Era {
    public final String name;
    public final int xpToEvolve;        // totale xp die nodig is om naar het volgende tijdperk te gaan (-1 = laatste tijdperk)
    public final UnitType[] units;
    public final TurretType turret;
    public final String abilityName;
    public final float abilityDamage;
    public final String abilityColor;   // kleur van de projectielen van de ability
    public final String skyColor;
    public final String seaColor;
    public final String seaDarkColor;
    public final String raftColor;      // kleur van de vlotjes/bootjes onder de troepen
    public final String musicFile;      // muziekbestand in src/main/resources/audio

    public Era(String name, int xpToEvolve, UnitType[] units, TurretType turret,
               String abilityName, float abilityDamage, String abilityColor,
               String skyColor, String seaColor, String seaDarkColor, String raftColor, String musicFile) {
        this.name = name;
        this.xpToEvolve = xpToEvolve;
        this.units = units;
        this.turret = turret;
        this.abilityName = abilityName;
        this.abilityDamage = abilityDamage;
        this.abilityColor = abilityColor;
        this.skyColor = skyColor;
        this.seaColor = seaColor;
        this.seaDarkColor = seaDarkColor;
        this.raftColor = raftColor;
        this.musicFile = musicFile;
    }

    public boolean isLast() {
        return xpToEvolve < 0;
    }

    // ------------------------------------------------------------------
    // Alle tijdperken: "From log to sub"
    // UnitType(naam, soort, kosten, hp, damage, bereik, snelheid, aanvalsinterval, grootte, kleur)
    // TurretType(naam, kosten, damage, bereik, seconden tussen schoten, splash)
    //   Steenkatapult:   langzaam                (18 dmg / 2,2 s  =   8 dps)
    //   Speerwerper:     sneller, verder         (25 dmg / 1,0 s  =  25 dps, range 375)
    //   Scheepskanon:    zware kogels, raakt ook troepen ernaast (42 dmg / 1,6 s = 26 dps + splash)
    //   Raketlanceerder: heel snel en sterk      (50 dmg / 0,6 s  =  83 dps)
    // ------------------------------------------------------------------
    public static final Era[] ERAS = {
            new Era("Steentijd", 400,
                    new UnitType[]{
                            new UnitType("Holbewoner", UnitType.MELEE, 15, 55, 9, 12, 45, 1.0f, 30, "body-orange"),
                            new UnitType("Steengooier", UnitType.RANGED, 25, 40, 7, 160, 40, 1.2f, 30, "body-tan"),
                            new UnitType("Knotsreus", UnitType.TANK, 60, 100, 22, 14, 28, 1.4f, 42, "body-brown"),
                    },
                    new TurretType("Steenkatapult", 100, 18, 375, 2.2f, 0),
                    "Overvol Vlotje", 30, "stone",
                    "sky0", "sea0", "seadark0", "raft0", "audio/era0.mp3"),

            new Era("Vikingtijd", 1500,
                    new UnitType[]{
                            new UnitType("Viking", UnitType.MELEE, 40, 155, 22, 12, 48, 1.0f, 32, "body-red"),
                            new UnitType("Bijlwerper", UnitType.RANGED, 60, 135, 20, 170, 42, 1.2f, 32, "body-green"),
                            new UnitType("Berserker", UnitType.TANK, 140, 360, 45, 14, 30, 1.3f, 44, "body-darkred"),
                    },
                    new TurretType("Speerwerper", 250, 25, 375, 1.0f, 0),
                    "Thors Hamer", AbilityHammer.FIRST_HIT_DAMAGE, "hammer",
                    "sky1", "sea1", "seadark1", "raft1", "audio/era1.mp3"),

            new Era("Piratentijd", 4000,
                    new UnitType[]{
                            new UnitType("Matroos", UnitType.MELEE, 90, 280, 38, 12, 50, 1.0f, 32, "body-blue"),
                            new UnitType("Musketier", UnitType.RANGED, 130, 200, 32, 190, 44, 1.2f, 32, "body-navy"),
                            new UnitType("Kanonsloep", UnitType.TANK, 300, 650, 90, 60, 30, 1.6f, 48, "body-black"),
                    },
                    new TurretType("Scheepskanon", 600, 42, 375, 1.6f, 45),
                    "Grote Kanon", AbilityCannon.CENTER_DAMAGE, "cannonball",
                    "sky2", "sea2", "seadark2", "raft2", "audio/era2.mp3"),

            new Era("Onderzeeertijd", 7000,
                    new UnitType[]{
                            new UnitType("Duiker", UnitType.MELEE, 200, 600, 80, 12, 52, 1.0f, 32, "body-yellow"),
                            new UnitType("Torpedoboot", UnitType.RANGED, 300, 450, 110, 210, 46, 1.2f, 38, "body-steel"),
                            new UnitType("Onderzeeer", UnitType.TANK, 650, 1500, 200, 70, 32, 1.6f, 54, "body-sub"),
                    },
                    new TurretType("Raketlanceerder", 1400, 50, 375, 0.6f, 0),
                    "Torpedosalvo", AbilityTorpedo.DAMAGE, "torpedo",
                    "sky3", "sea3", "seadark3", "raft3", "audio/era3.mp3"),

            // Voorlopige toekomstera: de boten en balans kunnen later verder worden aangepast.
            new Era("Toekomsttijd", -1,
                    new UnitType[]{
                            new UnitType("Hoverduiker", UnitType.MELEE, 300, 900, 120, 12, 56, 1.0f, 34, "body-yellow"),
                            new UnitType("Raketboot", UnitType.RANGED, 450, 700, 105, 230, 50, 1.2f, 36, "body-steel"),
                            new UnitType("Hoveronderzeeer", UnitType.TANK, 950, 2700, 280, 80, 36, 1.6f, 58, "body-sub"),
                    },
                    new TurretType("Lasertoren", 2000, 48, 375, 0.5f, 0),
                    "Orbitale Laser", AbilityLaser.DAMAGE, "laser",
                    "sky4", "sea4", "seadark4", "raft4", "audio/era3.mp3"),
    };
}
