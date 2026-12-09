package nl.saxion.game.cavemannavy;

/**
 * Special ability van de Onderzeeertijd: het Torpedosalvo.
 * De onderzeeer vuurt kort na elkaar drie torpedo's af die door het water naar de vijand razen.
 * Elke torpedo ontploft bij de eerste vijand die hij raakt: die krijgt veel schade,
 * vijanden vlak in de buurt krijgen een deel van de schade.
 */
public class AbilityTorpedo {
    public static final int COUNT = 3;                 // aantal torpedo's per salvo
    public static final float DELAY_BETWEEN = 0.3f;    // seconden tussen twee torpedo's
    public static final float DAMAGE = 600;            // schade aan de vijand die geraakt wordt (Duiker heeft 600 hp)
    public static final float SPLASH_DAMAGE = 200;     // schade aan vijanden in de buurt
    public static final float SPLASH_RADIUS = 60;
    public static final float SPEED = 430;
    public static final float EXPLOSION_TIME = 0.6f;
    public static final float WIDTH = 58;              // hoe groot de torpedo getekend wordt

    public float x;
    public final float y;          // waterlijn: de torpedo ligt half onder water
    public final int dir;
    public final Team owner;
    public float delay;            // wacht nog even voordat hij vertrekt
    public boolean exploded = false;
    public float explosionTime = 0;
    public boolean done = false;

    public AbilityTorpedo(float x, float y, int dir, Team owner, float delay) {
        this.x = x;
        this.y = y;
        this.dir = dir;
        this.owner = owner;
        this.delay = delay;
    }
}
