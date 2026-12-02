package nl.saxion.game.cavemannavy;

/**
 * De "blauwdruk" van een troep: alle vaste waarden zoals kosten, hp en damage.
 * Elke troep op het veld (Unit) verwijst naar een UnitType.
 */
public class UnitType {
    public static final int MELEE = 0;   // vecht van dichtbij
    public static final int RANGED = 1;  // schiet/gooit van afstand
    public static final int TANK = 2;    // groot en sterk, maar traag

    public final String name;
    public final int kind;
    public final int cost;
    public final float maxHp;
    public final float damage;
    public final float range;          // afstand waarop de troep kan aanvallen
    public final float speed;          // pixels per seconde
    public final float attackInterval; // seconden tussen twee aanvallen
    public final float size;           // breedte van de troep in pixels
    public final String color;         // kleur van het lichaam (voor de speler)

    public UnitType(String name, int kind, int cost, float maxHp, float damage, float range,
                    float speed, float attackInterval, float size, String color) {
        this.name = name;
        this.kind = kind;
        this.cost = cost;
        this.maxHp = maxHp;
        this.damage = damage;
        this.range = range;
        this.speed = speed;
        this.attackInterval = attackInterval;
        this.size = size;
        this.color = color;
    }

    /** Hoeveel goud je krijgt als je deze troep doodt. */
    public int goldReward() {
        return Math.round(cost * 0.8f);
    }

    /** Hoeveel xp je krijgt als je deze troep doodt. */
    public int xpReward() {
        return cost;
    }
}
