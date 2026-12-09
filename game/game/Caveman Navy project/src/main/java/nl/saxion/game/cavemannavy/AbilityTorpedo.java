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
    public static final float WIDTH = 54;              // hoe groot de torpedo getekend wordt (zonder spoor)
    public static final float BUBBLE_INTERVAL = 0.035f;
    public static final float BUBBLE_LIFE = 0.7f;

    public float x;
    public final float y;          // waterlijn: de torpedo ligt half onder water
    public final int dir;
    public final Team owner;
    public float delay;            // wacht nog even voordat hij vertrekt
    public boolean exploded = false;
    public float explosionTime = 0;
    public boolean done = false;
    public float bubbleTimer = 0;
    // bubbels achter de torpedo: {x, y, leeftijd, grootte, wiebel}
    public final java.util.ArrayList<float[]> bubbles = new java.util.ArrayList<>();

    /** Waar de staart van de torpedo is (daar komen de bubbels vandaan). */
    public float tailX() {
        return x - dir * WIDTH * 0.8f;
    }

    /** Bubbels laten stijgen, wiebelen en verdwijnen; nieuwe bubbels maken zolang de torpedo vaart. */
    public void updateBubbles(float dt, boolean moving) {
        for (float[] b : bubbles) {
            b[2] += dt;
            b[1] += 14 * dt;                                     // langzaam omhoog
            b[0] += (float) Math.sin(b[2] * 12 + b[4]) * 18 * dt; // heen en weer wiebelen
        }
        bubbles.removeIf(b -> b[2] > BUBBLE_LIFE);
        if (!moving) return;
        bubbleTimer -= dt;
        while (bubbleTimer <= 0) {
            bubbleTimer += BUBBLE_INTERVAL;
            float bx = tailX() - dir * (float) Math.random() * 8;
            float by = y - 8 + (float) Math.random() * 10;
            float size = 5 + (float) Math.random() * 7;
            bubbles.add(new float[]{bx, by, 0, size, (float) (Math.random() * 6.28)});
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
