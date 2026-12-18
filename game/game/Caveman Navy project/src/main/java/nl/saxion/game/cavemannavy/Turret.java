package nl.saxion.game.cavemannavy;

/** Een toren op de base die automatisch op de voorste vijand schiet. */
public class Turret {
    public final TurretType type;
    public final int era;
    public float x;           // kan veranderen als het schip evolueert
    public float y;
    public float timer;
    float lastAttackTime = Float.NEGATIVE_INFINITY;
    float barrelPitch; // Alleen voor de draaiende loop van de lasertoren.
    public int paid = 0;      // hoeveel goud ervoor betaald is (verkopen geeft de helft terug)

    public Turret(TurretType type, int era, float x, float y) {
        this.type = type;
        this.era = era;
        this.x = x;
        this.y = y;
        this.timer = 0;
    }
}
