package nl.saxion.game.cavemannavy;

/**
 * Iets dat door de lucht vliegt: een steen, speer, kogel of raket.
 * Vliegt naar een vijandelijke troep (targetUnit) of naar een vijandelijke base (targetBase).
 */
public class Projectile {
    public int textureEra = -1;
    public int textureKind = 1;
    public float x;
    public float y;
    public final Unit targetUnit;
    public final Team targetBase;
    public final Team owner;
    public final float damage;
    public final float speed;
    public final String color;
    public final float radius;
    public float splash = 0;     // >0: raakt ook troepen in de buurt van het doel
    public boolean done = false;

    public Projectile(float x, float y, Unit targetUnit, Team targetBase, Team owner,
                      float damage, float speed, String color, float radius) {
        this.x = x;
        this.y = y;
        this.targetUnit = targetUnit;
        this.targetBase = targetBase;
        this.owner = owner;
        this.damage = damage;
        this.speed = speed;
        this.color = color;
        this.radius = radius;
    }
}
