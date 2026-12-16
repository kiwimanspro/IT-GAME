package nl.saxion.game.cavemannavy;

import java.util.HashSet;

/**
 * Special ability van de Toekomsttijd: de Orbitale Laser.
 * Een satelliet komt aanvliegen en schiet een laserstraal recht naar beneden.
 * De straal veegt van het eigen schip naar de vijand en raakt elke vijand een keer.
 */
public class AbilityLaser {
    public static final float DAMAGE_FRACTION = 0.5f; // standaard: de helft van de max hp van de vijand eraf
    private static final float ALIEN_MELEE_DAMAGE = 600;
    private static final float ALIEN_RANGED_DAMAGE = 500;
    public static final float DAMAGE = 1000;          // alleen voor de knop/het overzicht; de echte schade staat hierboven
    public static final float CHARGE_TIME = 0.6f;   // satelliet vliegt in en laadt op
    public static final float SWEEP_TIME = 2.4f;    // zo lang veegt de straal over het water
    public static final float FADE_TIME = 0.4f;     // satelliet en straal verdwijnen
    public static final float BEAM_WIDTH = 34;
    public static final float SATELLITE_Y = 590;    // hoogte van de satelliet

    public final Team owner;
    public final int dir;
    public final float startX;
    public final float endX;
    public float time = 0;
    public boolean done = false;
    public final HashSet<Unit> hit = new HashSet<>();

    public AbilityLaser(Team owner, float startX, float endX) {
        this.owner = owner;
        this.dir = owner.dir;
        this.startX = startX;
        this.endX = endX;
    }

    /** Hoeveel schade de straal doet aan deze troep. */
    public static float damageFor(Unit u) {
        if (u.era == 4) {
            if (u.type.kind == UnitType.MELEE) return ALIEN_MELEE_DAMAGE;
            if (u.type.kind == UnitType.RANGED) return ALIEN_RANGED_DAMAGE;
        }
        return u.type.maxHp * DAMAGE_FRACTION;
    }

    /** Hoe ver de straal is (0 = begin, 1 = bij de vijand). Negatief tijdens het opladen. */
    public float sweep() {
        return (time - CHARGE_TIME) / SWEEP_TIME;
    }

    /** Waar de straal nu het water raakt. */
    public float beamX() {
        float s = Math.max(0, Math.min(1, sweep()));
        return startX + (endX - startX) * s;
    }

    /** Is de straal aan het vegen (en doet hij schade)? */
    public boolean firing() {
        return sweep() >= 0 && sweep() <= 1;
    }
}
