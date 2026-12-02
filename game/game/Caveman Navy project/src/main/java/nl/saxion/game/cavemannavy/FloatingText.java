package nl.saxion.game.cavemannavy;

/** Tekstje dat omhoog zweeft, bijvoorbeeld "+20" als je goud verdient. */
public class FloatingText {
    public float x;
    public float y;
    public final String text;
    public final String color;
    public float life = 1.2f;

    public FloatingText(float x, float y, String text, String color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }
}
