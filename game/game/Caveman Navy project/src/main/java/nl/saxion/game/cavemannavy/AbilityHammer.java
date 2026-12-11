package nl.saxion.game.cavemannavy;

import java.util.HashSet;

/**
 * Special ability van de Vikingtijd: Thors Hamer.
 * De hamer vliegt draaiend over het water naar de vijand en komt daarna als een boemerang terug.
 * Elke vijand wordt heen een keer en terug een keer geraakt. De eerste klap is het hardst
 * (genoeg om een Berserker te doden), en elke volgende vijand krijgt minder schade.
 */
public class AbilityHammer {
    public static final float FIRST_HIT_DAMAGE = 400;  // Berserker heeft 360 hp
    public static final float DAMAGE_FALLOFF = 0.65f;  // elke volgende klap doet 35% minder
    public static final float MIN_DAMAGE = 25;
    public static final float SPEED = 520;
    public static final float SPIN_SPEED = 900;        // graden per seconde
    public static final float HEIGHT = Drawing.WATER_Y + 32;

    public float x;
    public final float startX;
    public final float turnX;    // hier keert de hamer om
    public final int dir;
    public final Team owner;
    public boolean returning = false;
    public boolean done = false;
    public float rotation = 0;
    public float nextDamage = FIRST_HIT_DAMAGE;
    public final HashSet<Unit> hit = new HashSet<>();

    public AbilityHammer(float startX, float turnX, int dir, Team owner) {
        this.x = startX;
        this.startX = startX;
        this.turnX = turnX;
        this.dir = dir;
        this.owner = owner;
    }

    /** Geeft de schade voor de volgende klap en maakt de klap daarna zwakker. */
    public float takeHitDamage() {
        float damage = nextDamage;
        nextDamage = Math.max(MIN_DAMAGE, nextDamage * DAMAGE_FALLOFF);
        return damage;
    }
}
