package nl.saxion.game.cavemannavy;

import java.util.ArrayList;

/**
 * Random event: gebeurt af en toe vanzelf en raakt troepen van BEIDE kanten.
 * Welk event het is hangt af van het tijdperk (level):
 *  0 Steentijd      - een vulkaan komt achter het eiland uit de zee en schiet 3 vuurballen;
 *                    de vulkaan blijft staan tot het volgende tijdperk
 *  1 Vikingtijd     - bliksem van Thor: raakt een troep, de stroom springt door naar elke troep
 *                    die dicht bij een troep met stroom staat (zo ver als de rij reikt)
 *  2 Piratentijd    - de kraken komt ergens boven en pakt 8 willekeurige troepen
 *  3 Onderzeeertijd - nuke: het hele bord wordt leeggeveegd
 *  4 Toekomsttijd   - een alien met een ufo schiet 15 seconden lasers naar beneden: elke laser doodt in 1 keer
 */
public class RandomEvent {
    public static final String[] NAMES = {
            "VOLCANO ERUPTION!", "THOR'S LIGHTNING!", "THE KRAKEN!", "NUKE!", "ALIEN ATTACK!"
    };

    // 25% kans op een event zodra BEIDE boten in hetzelfde tijdperk zijn. Als het gebeurt, dan op een
    // willekeurig moment terwijl ze nog allebei in dat tijdperk zitten: als het team dat het verst is
    // tussen 10% en 60% van zijn weg naar het volgende tijdperk zit (dus niet vlak voor het evolueren).
    public static final float CHANCE_PER_ERA = 0.25f;
    public static final float XP_MIN = 0.10f, XP_MAX = 0.60f;
    // In het laatste tijdperk kun je niet evolueren: dan op een willekeurig moment (seconden)
    public static final float LAST_ERA_MIN = 30, LAST_ERA_MAX = 180;

    // Vulkaan
    public static final int FIREBALLS = 3;
    public static final float VOLCANO_RISE = 1.5f;     // zo lang duurt het voordat de vulkaan boven water staat
    public static final float FIREBALL_DELAY = 0.5f;   // tijd tussen het wegschieten van twee vuurballen
    public static final float FIRST_LANDING = 0.9f;    // pas als de 3e vuurbal weg is, landt (zoveel later) de 1e
    public static final float LANDING_DELAY = 0.35f;   // tijd tussen het landen van twee vuurballen
    public static final float FIREBALL_DAMAGE = 90;    // midden van de inslag
    public static final float FIREBALL_EDGE_DAMAGE = 45; // rand van de explosie
    public static final float FIREBALL_RADIUS = 130;     // grote aoe
    public static final float FIREBALL_SIZE = 163;       // hoe groot de vuurbal getekend wordt (25% groter dan 130)

    // Bliksem
    public static final float LIGHTNING_STRIKE = 0.6f; // moment van inslaan
    public static final float LIGHTNING_SHOW = 0.5f;   // zo lang zie je de schicht
    public static final float LIGHTNING_DAMAGE = 140;
    public static final float LIGHTNING_CHAIN_DAMAGE = 70;
    public static final float LIGHTNING_CHAIN_GAP = 70;   // max ruimte tussen twee troepen (rand tot rand)

    // Kraken
    public static final int KRAKEN_GRABS = 8;
    public static final float KRAKEN_GRAB = 0.9f;      // tentakels hebben de troepen vast
    public static final float KRAKEN_LIFT = 1.4f;      // troepen worden even omhoog getild
    public static final float KRAKEN_PULL = 2.5f;      // en daarna onder water getrokken
    public static final float KRAKEN_TIME = 3.6f;

    // Nuke
    public static final float NUKE_FALL = 1.8f;   // alarm + bom die valt, daarna de ontploffing
    public static final float NUKE_TIME = 8f;     // flits, schokgolf, waterkolom, paddenstoelwolk die oplost

    // Alien
    public static final float ALIEN_ENTER = 1.5f;
    public static final float ALIEN_ATTACK = 15f;
    public static final float ALIEN_SHOT_INTERVAL = 0.7f;
    public static final float ALIEN_BEAM_TIME = 0.35f;
    public static final float ALIEN_BEAM_RADIUS = 35;

    public final int type;
    public float time = 0;
    public boolean done = false;
    public float x;                                     // kraken: waar de kop bovenkomt; bliksem: inslag
    public final float[] targetX = new float[FIREBALLS]; // vulkaan: waar de vuurballen landen
    public final boolean[] landed = new boolean[FIREBALLS];
    public boolean struck = false;                       // bliksem / kraken / nuke al uitgevoerd
    public final ArrayList<float[]> chain = new ArrayList<>();  // bliksem: sprongen van de stroom {van x, naar x}
    public final ArrayList<Unit> grabbed = new ArrayList<>();   // kraken: gepakte troepen
    public final ArrayList<Float> grabX = new ArrayList<>();
    public final ArrayList<Boolean> grabbedPlayer = new ArrayList<>(); // van wie de gepakte troep was
    public float shotTimer = 0;                          // alien
    public final ArrayList<float[]> beams = new ArrayList<>();  // alien: {x, leeftijd}

    public RandomEvent(int type) {
        this.type = type;
        for (int i = 0; i < FIREBALLS; i++) {
            targetX[i] = (float) (220 + Math.random() * 840);
        }
        x = (float) (260 + Math.random() * 760);
    }

    public float duration() {
        return switch (type) {
            case 0 -> landTime(FIREBALLS - 1) + 0.8f;
            case 1 -> LIGHTNING_STRIKE + LIGHTNING_SHOW + 0.4f;
            case 2 -> KRAKEN_TIME;
            case 3 -> NUKE_TIME;
            default -> ALIEN_ENTER * 2 + ALIEN_ATTACK;
        };
    }

    /** Moment dat vuurbal i uit de vulkaan schiet. */
    public static float launchTime(int i) {
        return VOLCANO_RISE + i * FIREBALL_DELAY;
    }

    /** Moment dat vuurbal i in het water landt: pas nadat de laatste vuurbal de vulkaan verlaten heeft. */
    public static float landTime(int i) {
        return launchTime(FIREBALLS - 1) + FIRST_LANDING + i * LANDING_DELAY;
    }

    /** Waar de ufo nu is (x). */
    public float ufoX() {
        return 640 + 400 * (float) Math.sin(time * 0.45f);
    }

    /** Waar de ufo nu is (y, onderkant): komt van boven het scherm, hangt, en vliegt weer weg. */
    public float ufoY() {
        float hover = 500 + 10 * (float) Math.sin(time * 2.2f);
        float in = Math.min(1, time / ALIEN_ENTER);
        float out = Math.max(0, (time - ALIEN_ENTER - ALIEN_ATTACK) / ALIEN_ENTER);
        return hover + (1 - in) * (1 - in) * 320 + out * out * 320;
    }

    /** Hoogte van het groene licht onder de ufo (waar de lasers uit komen). */
    public float ufoLightY() {
        return ufoY() + 12;
    }

    public boolean alienFiring() {
        return type == 4 && time > ALIEN_ENTER && time < ALIEN_ENTER + ALIEN_ATTACK;
    }
}
