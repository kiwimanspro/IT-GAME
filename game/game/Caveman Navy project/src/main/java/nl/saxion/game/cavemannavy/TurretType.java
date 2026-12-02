package nl.saxion.game.cavemannavy;

/** De blauwdruk van een turret (toren) die je op je base kunt zetten. */
public class TurretType {
    public final String name;
    public final int cost;
    public final float damage;
    public final float range;
    public final float interval; // seconden tussen twee schoten
    public final float splash;   // >0: raakt ook troepen binnen deze afstand van het doel (bijv. kanonskogel)

    public TurretType(String name, int cost, float damage, float range, float interval, float splash) {
        this.name = name;
        this.cost = cost;
        this.damage = damage;
        this.range = range;
        this.interval = interval;
        this.splash = splash;
    }

    /** Schade per seconde, handig om turrets te vergelijken. */
    public float dps() {
        return damage / interval;
    }
}
