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
    public static final float TRAIL_INTERVAL = 0.07f;  // zo vaak laat de torpedo een stukje spoor achter
    public static final float TRAIL_LIFE = 0.9f;       // zo lang doet een stukje spoor erover om te verdwijnen

    public float x;
    public final float y;          // waterlijn: de torpedo ligt half onder water
    public final int dir;
    public final Team owner;
    public float delay;            // wacht nog even voordat hij vertrekt
    public boolean exploded = false;
    public float explosionTime = 0;
    public boolean done = false;
    public float trailTimer = 0;
    // achtergelaten stukjes spoor: {x van de achterkant van de torpedo, waterlijn, leeftijd}
    public final java.util.ArrayList<float[]> trail = new java.util.ArrayList<>();

    /** Achterkant van de torpedo (waar het spoor begint). */
    public float backX() {
        return x - dir * WIDTH * 0.3f - dir * WIDTH / 2;
    }

    /** Laat de stukjes spoor ouder worden en verdwijnen, en laat nieuwe achter zolang de torpedo vaart. */
    public void updateTrail(float dt, boolean moving) {
        for (float[] p : trail) p[2] += dt;
        trail.removeIf(p -> p[2] > TRAIL_LIFE);
        if (!moving) return;
        trailTimer -= dt;
        if (trailTimer <= 0) {
            trailTimer = TRAIL_INTERVAL;
            trail.add(new float[]{backX(), y, 0});
        }
    }

    public AbilityTorpedo(float x, float y, int dir, Team owner, float delay) {
        this.x = x;
        this.y = y;
        this.dir = dir;
        this.owner = owner;
        this.delay = delay;
    }
}
