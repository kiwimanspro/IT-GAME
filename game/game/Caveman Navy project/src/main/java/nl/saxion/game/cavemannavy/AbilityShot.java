package nl.saxion.game.cavemannavy;

/** Eén projectiel van een special ability. Valt uit de lucht en raakt alles in de buurt. */
public class AbilityShot {
    public float x;
    public float y;
    public final float speed;
    public final float damage;
    public final Team owner;
    public final String color;
    public boolean done = false;

    public AbilityShot(float x, float y, float speed, float damage, Team owner, String color) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.damage = damage;
        this.owner = owner;
        this.color = color;
    }
}
