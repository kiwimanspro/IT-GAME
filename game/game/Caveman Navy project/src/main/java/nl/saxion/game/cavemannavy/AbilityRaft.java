package nl.saxion.game.cavemannavy;

/**
 * Special ability van de Steentijd: het Overvol Vlotje.
 * Een piepklein vlotje met een toren van holbewoners op elkaars schouders vaart naar de vijand,
 * gooit onderweg stenen en af en toe valt er eentje in het water.
 * Als het vlotje de vijandelijke base bereikt, botst het ertegenaan.
 */
public class AbilityRaft {
    // Aantal holbewoners per rij, van onder naar boven (5 + 4 + 3 + 2 + 1 = 15)
    public static final int[] ROWS = {5, 4, 3, 2, 1};
    public static final float RIDER_SPACING = 15; // afstand tussen holbewoners naast elkaar
    public static final float ROW_HEIGHT = 19;    // hoe hoog de volgende rij staat
    public static final float RIDER_SCALE = 0.8f;

    public float x;
    public final int dir;
    public final Team owner;
    public final float speed = 150;
    public float throwTimer = 0.4f;
    public float fallTimer = 1.0f;
    public boolean done = false;
    public final boolean[] present; // welke holbewoners er nog op staan

    public AbilityRaft(float x, int dir, Team owner) {
        this.x = x;
        this.dir = dir;
        this.owner = owner;
        int total = 0;
        for (int r : ROWS) {
            total += r;
        }
        present = new boolean[total];
        java.util.Arrays.fill(present, true);
    }

    /** In welke rij (0 = onderste) holbewoner i staat. */
    public static int rowOf(int index) {
        int i = index;
        for (int r = 0; r < ROWS.length; r++) {
            if (i < ROWS[r]) {
                return r;
            }
            i -= ROWS[r];
        }
        return ROWS.length - 1;
    }

    /** De plek van holbewoner i ten opzichte van het midden van het vlot. */
    public static float riderOffsetX(int index) {
        int i = index;
        for (int r = 0; r < ROWS.length; r++) {
            if (i < ROWS[r]) {
                return (i - (ROWS[r] - 1) / 2f) * RIDER_SPACING;
            }
            i -= ROWS[r];
        }
        return 0;
    }

    public static float riderFootY(int index) {
        return Drawing.RAFT_Y + 6 + rowOf(index) * ROW_HEIGHT;
    }

    public int ridersLeft() {
        int n = 0;
        for (boolean p : present) {
            if (p) n++;
        }
        return n;
    }
}
