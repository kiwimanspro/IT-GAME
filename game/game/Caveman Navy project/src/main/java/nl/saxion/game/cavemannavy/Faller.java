package nl.saxion.game.cavemannavy;

/** Een holbewoner die van het Overvol Vlotje in het water valt. */
public class Faller {
    public float x;
    public float y;
    public float vx;
    public float vy;
    public final boolean isPlayer;
    public boolean splashed = false;
    public float splashTime = 0;

    public Faller(float x, float y, float vx, float vy, boolean isPlayer) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.isPlayer = isPlayer;
    }
}
