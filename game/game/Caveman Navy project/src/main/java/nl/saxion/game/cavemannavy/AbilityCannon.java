package nl.saxion.game.cavemannavy;

/**
 * Special ability van de Piratentijd: het Grote Kanon.
 * Er verschijnt een groot kanon op het schip dat een exploderende kanonskogel afvuurt.
 * Waar de kogel landt komt een explosie die alle vijanden in de buurt raakt (AOE):
 * hoe dichter bij het midden, hoe meer schade.
 */
public class AbilityCannon {
    public static final float CENTER_DAMAGE = 500;   // midden van de explosie
    public static final float EDGE_DAMAGE = 150;     // aan de rand van de explosie
    public static final float RADIUS = 140;          // hoe groot de explosie is
    public static final float APPEAR_TIME = 0.45f;   // kanon verschijnt, daarna vuren
    public static final float FLIGHT_TIME = 1.0f;    // hoe lang de kogel onderweg is
    public static final float ARC_HEIGHT = 230;      // hoe hoog de boog van de kogel is
    public static final float EXPLOSION_TIME = 0.6f;

    public final Team owner;
    public final int dir;
    public final float cannonX;    // waar het kanon op het schip staat
    public final float targetX;    // waar de kogel landt
    public float time = 0;         // tijd sinds het begin van de ability
    public boolean exploded = false;
    public boolean done = false;

    public AbilityCannon(Team owner, float cannonX, float targetX) {
        this.owner = owner;
        this.dir = owner.dir;
        this.cannonX = cannonX;
        this.targetX = targetX;
    }

    /** Hoe ver de kogel is (0 = net afgevuurd, 1 = geland). Negatief = nog niet afgevuurd. */
    public float flight() {
        return (time - APPEAR_TIME) / FLIGHT_TIME;
    }

    /** Tijd sinds de explosie, of negatief als hij nog niet ontploft is. */
    public float explosionTime() {
        return time - APPEAR_TIME - FLIGHT_TIME;
    }

    /** Schade voor een troep op deze afstand van het midden van de explosie. */
    public static float damageAt(float distance) {
        float f = Math.min(1, distance / RADIUS);
        return CENTER_DAMAGE - (CENTER_DAMAGE - EDGE_DAMAGE) * f;
    }
}
