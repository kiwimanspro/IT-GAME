package nl.saxion.game.cavemannavy;

/** Een troep die op het water vaart en vecht. */
public class Unit {
    public final float visualScale = 0.94f + (float)Math.random()*0.12f;
    public boolean moving;
    public final UnitType type;
    public final int era;      // in welk tijdperk deze troep gemaakt is (voor het uiterlijk)
    public float x;            // midden van de troep
    public float hp;
    public float attackTimer;  // tijd tot de volgende aanval
    public float bobTime;      // voor het dobberen op de golven
    public boolean attacking;  // is de troep nu aan het vechten? (voor de animatie)

    public Unit(UnitType type, int era, float x) {
        this.type = type;
        this.era = era;
        this.x = x;
        this.hp = type.maxHp;
        this.attackTimer = 0;
        this.bobTime = (float) (Math.random() * 10); // zodat niet alle troepen tegelijk dobberen
    }

    public boolean isAlive() {
        return hp > 0;
    }

    /** Halve breedte inclusief bootje, zodat bootjes niet over elkaar heen varen. */
    public float halfWidth() {
        return type.size * 0.74f * visualScale;
    }

    /** De voorkant van de troep, in de richting waarin hij vaart (dir = +1 of -1). */
    public float front(int dir) {
        return x + dir * halfWidth();
    }

    /** De achterkant van de troep. */
    public float back(int dir) {
        return x - dir * halfWidth();
    }
}
