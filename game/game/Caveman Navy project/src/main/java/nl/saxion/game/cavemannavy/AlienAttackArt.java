package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import nl.saxion.gameapp.GameApp;

/** Korte aanvalseffecten voor de Toekomsttijd, getekend boven de bestaande sprites. */
final class AlienAttackArt {
    static final float MUZZLE_DURATION = .15f;
    private static final float SLASH_DURATION = .24f;
    private static final float SHOCKWAVE_DURATION = .32f;
    private static final Color CYAN = new Color(.22f, .84f, 1, 1);
    private static final Color RED = new Color(1, .22f, .28f, 1);
    private static Texture glow;
    private static TextureRegion core;

    private AlienAttackArt() {}

    static Texture createTexture() {
        int size = 32;
        Pixmap pixels = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        try {
            pixels.setBlending(Pixmap.Blending.None);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float distance = (float) Math.hypot(x - size / 2f, y - size / 2f);
                    float strength = Math.max(0, 1 - distance / (size / 2f));
                    pixels.drawPixel(x, y, 0xFFFFFF00 | Math.round(255 * strength * strength));
                }
            }
            glow = new Texture(pixels);
            glow.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            core = new TextureRegion(glow, size / 2, size / 2, 1, 1);
            return glow;
        } finally {
            pixels.dispose();
        }
    }

    static void slash(float x, float y, int dir, float width, float age) {
        if (age >= SLASH_DURATION) return;
        float progress = age / SLASH_DURATION;
        float head = 88 - 153 * Math.min(1, progress * 1.65f);
        float tail = Math.min(96, head + 57 * (1 - progress));
        float radius = width * (.34f + .11f * progress);
        float alpha = 1 - progress;
        var batch = GameApp.getSpriteBatch();
        Color color = dir > 0 ? CYAN : RED;

        for (int step = 0; step < 9; step++) {
            float a = MathUtils.lerp(head, tail, step / 9f);
            float b = MathUtils.lerp(head, tail, (step + 1) / 9f);
            float startX = x + dir * radius * MathUtils.cosDeg(a);
            float startY = y + radius * MathUtils.sinDeg(a);
            float endX = x + dir * radius * MathUtils.cosDeg(b);
            float endY = y + radius * MathUtils.sinDeg(b);
            float taper = 1 - step / 10f;
            tint(batch, color, alpha * taper);
            line(batch, startX, startY, endX, endY, 1 + 4 * taper);
            tint(batch, Color.WHITE, alpha * taper * .86f);
            line(batch, startX, startY, endX, endY, 1.3f);
        }
        float tipX = x + dir * radius * MathUtils.cosDeg(head);
        float tipY = y + radius * MathUtils.sinDeg(head);
        tint(batch, color, alpha * .9f);
        bloom(batch, tipX, tipY, 14, 14);
        batch.setColor(Color.WHITE);
    }

    static void muzzle(float x, float y, int dir, float age) {
        muzzle(x, y, dir, age, 0, 1);
    }

    static void muzzle(float x, float y, int dir, float age, float pitch, float scale) {
        if (age >= MUZZLE_DURATION) return;
        float progress = age / MUZZLE_DURATION;
        float power = 1 - progress;
        float dx = dir * MathUtils.cos(pitch) * scale, dy = MathUtils.sin(pitch) * scale;
        var batch = GameApp.getSpriteBatch();
        Color color = dir > 0 ? CYAN : RED;
        tint(batch, color, power);
        bloom(batch, x + dx * 4, y + dy * 4, (27 + 10 * progress) * scale, 21 * scale);
        line(batch, x, y, x + dx * (12 + 6 * progress), y + dy * (12 + 6 * progress), 4 * power);
        tint(batch, Color.WHITE, power);
        line(batch, x, y, x + dx * (7 + 4 * progress), y + dy * (7 + 4 * progress), 1.7f * power);
        line(batch, x + dx * 2 - dy * 4 * power, y + dy * 2 - dx * 4 * power,
                x + dx * 2 + dy * 4 * power, y + dy * 2 + dx * 4 * power, 1);
        batch.setColor(Color.WHITE);
    }

    static void shockwave(float x, float y, int dir, float width, float age) {
        float progress = age / SHOCKWAVE_DURATION;
        float alpha = 1 - progress;
        float radius = width * (.12f + .48f * progress);
        float center = x + dir * 13 * progress;
        var batch = GameApp.getSpriteBatch();
        Color color = dir > 0 ? CYAN : RED;
        tint(batch, color, alpha * .75f);
        bloom(batch, center, y, radius * 2.8f, 15 + progress * 8);
        for (int ripple = 0; ripple < 2; ripple++) {
            float r = radius * (ripple == 0 ? 1f : .65f);
            tint(batch, color, alpha * (ripple == 0 ? .9f : .5f));
            for (int step = 0; step < 18; step++) {
                float a = step * 20f;
                float b = a + 20;
                line(batch, center + r * MathUtils.cosDeg(a), y + r * .23f * MathUtils.sinDeg(a),
                        center + r * MathUtils.cosDeg(b), y + r * .23f * MathUtils.sinDeg(b), 1.3f + alpha);
            }
        }
        tint(batch, Color.WHITE, alpha * alpha);
        line(batch, center, y, center + dir * 9 * progress, y + 11 * alpha, 2);
        batch.setColor(Color.WHITE);
    }

    static void bolt(Projectile projectile) {
        float x = projectile.x;
        float y = projectile.y;
        float angle = MathUtils.atan2(projectile.targetY() - y, projectile.targetX() - x);
        float traveled = projectile.speed * projectile.visualAge;
        float dx = MathUtils.cos(angle);
        float dy = MathUtils.sin(angle);
        float pulse = .9f + .1f * MathUtils.sin(projectile.visualAge * 45);
        var batch = GameApp.getSpriteBatch();
        Color color = projectile.owner.isPlayer ? CYAN : RED;
        tint(batch, color, .86f);
        bloom(batch, x, y, 18 * pulse, 18 * pulse);
        float trail = Math.min(23, traveled);
        line(batch, x - dx * trail, y - dy * trail, x + dx * 4, y + dy * 4, 4 * pulse);
        tint(batch, Color.WHITE, .94f);
        float brightTrail = Math.min(13, traveled);
        line(batch, x - dx * brightTrail, y - dy * brightTrail, x + dx * 4, y + dy * 4, 1.7f * pulse);
        batch.setColor(Color.WHITE);
    }

    static void tint(SpriteBatch batch, Color color, float alpha) {
        batch.setColor(color.r, color.g, color.b, alpha);
    }

    static void bloom(SpriteBatch batch, float x, float y, float width, float height) {
        batch.draw(glow, x - width / 2, y - height / 2, width, height);
    }

    static void line(SpriteBatch batch, float x, float y, float toX, float toY, float width) {
        float dx = toX - x;
        float dy = toY - y;
        float length = (float) Math.hypot(dx, dy);
        batch.draw(core, x, y - width / 2, 0, width / 2, length, width, 1, 1,
                MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees);
    }
}
