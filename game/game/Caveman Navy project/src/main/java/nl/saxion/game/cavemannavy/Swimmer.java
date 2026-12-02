package nl.saxion.game.cavemannavy;

/**
 * Een holbewoner die zwemt nadat het Overvol Vlotje kapot is gegaan.
 * Hij valt vijandelijke troepen in de buurt aan, maar zwemt nooit naar het vijandelijke schip.
 * Na een tijdje is hij moe en zwemt hij terug (verdwijnt).
 */
public class Swimmer {
    public static final float MAX_HP = 40;
    public static final float DAMAGE = 10;
    public static final float ATTACK_INTERVAL = 1.0f;
    public static final float SPEED = 45;
    public static final float LIFETIME = 15;
    public static final float REACH = 34;             // afstand waarop hij kan meppen
    public static final float KEEP_AWAY_FROM_SHIP = 250; // komt nooit dichter bij het vijandelijke schip

    public float x;
    public float hp = MAX_HP;
    public float attackTimer = 0;
    public float life = LIFETIME;
    public final float bob = (float) (Math.random() * 10);
    public boolean attacking = false;

    public Swimmer(float x) {
        this.x = x;
    }

    public boolean isAlive() {
        return hp > 0 && life > 0;
    }
}
