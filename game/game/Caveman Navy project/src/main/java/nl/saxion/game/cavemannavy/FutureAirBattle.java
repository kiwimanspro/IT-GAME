package nl.saxion.game.cavemannavy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import java.util.Random;

/** Een decoratief luchtgevecht met vaste pools, los van de troepen en projectielen. */
final class FutureAirBattle {
    private static final float SKY_FLOOR = 452;
    private static final float SKY_CEILING = 574;
    private static final float EDGE = 85;
    private static final Color CYAN = new Color(.29f, .8f, 1, 1);
    private static final Color RED = new Color(1, .3f, .4f, 1);
    private final Random random = new Random();
    private final Craft[] craft = new Craft[6];
    private final Bolt[] bolts = new Bolt[12];

    FutureAirBattle() {
        for (int i = 0; i < craft.length; i++) craft[i] = new Craft(i % 2 == 0 ? 1 : -1);
        for (int i = 0; i < bolts.length; i++) bolts[i] = new Bolt();
        reset();
    }

    void reset() {
        for (int i = 0; i < craft.length; i++) {
            startPass(craft[i], .13f + i * .125f);
            steer(craft[i], 0);
        }
        for (Bolt bolt : bolts) bolt.target = null;
    }

    private float between(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }

    private void startPass(Craft ship, float proportion) {
        ship.duration = between(10, 21);
        ship.age = ship.duration * proportion;
        ship.altitude = between(480, 546);
        ship.phase = between(0, MathUtils.PI2);
        ship.width = between(37, 69);
        ship.amplitude = between(10, 25);
        ship.dodge = ship.dodgeTarget = ship.pitch = 0;
        ship.cooldown = between(.22f, 2.8f);
    }

    private void steer(Craft ship, float dt) {
        float oldX = ship.x;
        float oldY = ship.y;
        ship.age += dt;
        if (ship.age >= ship.duration) {
            startPass(ship, 0);
            dt = 0; // De sprong buiten beeld telt niet als snelheid.
        }
        float p = ship.age / ship.duration;
        float timing = p + .062f * MathUtils.sin(MathUtils.PI2 * p);
        ship.x = Drawing.WORLD_WIDTH / 2 + ship.dir * ((Drawing.WORLD_WIDTH + EDGE * 2) * (timing - .5f));
        ship.dodgeTarget *= (float)Math.exp(-2.2f * dt);
        ship.dodge = MathUtils.lerp(ship.dodge, ship.dodgeTarget, 1 - (float)Math.exp(-8 * dt));
        ship.y = MathUtils.clamp(ship.altitude + ship.amplitude * MathUtils.sin(p * MathUtils.PI2 * 1.65f + ship.phase)
                + 6 * MathUtils.sin(p * MathUtils.PI2 * 2.4f + ship.phase * .65f) + ship.dodge, SKY_FLOOR, SKY_CEILING);
        ship.vx = dt > 0 ? (ship.x - oldX) / dt : ship.dir * Drawing.WORLD_WIDTH / ship.duration;
        ship.vy = dt > 0 ? (ship.y - oldY) / dt : 0;
        float targetPitch = MathUtils.clamp(MathUtils.atan2(ship.vy, Math.abs(ship.vx)), -.26f, .26f);
        ship.pitch = MathUtils.lerp(ship.pitch, targetPitch, Math.min(1, dt * 6));
    }

    void update(float dt) {
        for (Craft ship : craft) steer(ship, dt);
        for (Bolt bolt : bolts) {
            if (bolt.target == null) continue;
            float age = bolt.age += dt;
            if (age >= bolt.travel && !bolt.arrived) {
                bolt.arrived = true;
                float dx = bolt.endX - bolt.target.x, dy = bolt.endY - bolt.target.y;
                bolt.hit = Math.abs(dx) < bolt.target.width * .38f && Math.abs(dy) < 12;
            }
            if (age > bolt.travel + (bolt.hit ? .34f : 0)) bolt.target = null;
        }
        for (Craft ship : craft) {
            ship.cooldown -= dt;
            if (ship.cooldown > 0 || ship.x < 40 || ship.x > Drawing.WORLD_WIDTH - 40) continue;
            ship.cooldown = .23f;
            Craft target = null;
            float best = 505;
            for (Craft opponent : craft) {
                float dx = (opponent.x - ship.x) * ship.dir;
                float dy = Math.abs(opponent.y - ship.y);
                if (ship.dir == opponent.dir || dx < 92 || dy > 68 || dx + dy * 2 >= best) continue;
                target = opponent;
                best = dx + dy * 2;
            }
            if (target == null) continue;
            for (Bolt bolt : bolts) {
                if (bolt.target != null) continue;
                fire(ship, target, bolt);
                break;
            }
        }
    }

    private void fire(Craft ship, Craft target, Bolt bolt) {
        ship.cooldown = between(1.25f, 3.9f);
        bolt.target = target;
        bolt.dir = ship.dir;
        bolt.age = 0;
        bolt.hit = false;
        bolt.arrived = false;
        bolt.startX = ship.x + ship.dir * ship.width * .47f;
        bolt.startY = ship.y + MathUtils.sin(ship.pitch) * ship.width * .44f;
        bolt.travel = MathUtils.clamp(Math.abs(target.x - bolt.startX) / (630 + Math.abs(target.vx)), .14f, .59f);
        bolt.endX = target.x + target.vx * bolt.travel + between(-9, 9);
        bolt.endY = MathUtils.clamp(target.y + target.vy * bolt.travel + between(-6, 6), SKY_FLOOR, SKY_CEILING);
        if (random.nextFloat() < .37f) {
            float direction = target.y > (SKY_FLOOR + SKY_CEILING) * .5f ? -1 : 1;
            target.dodgeTarget += direction * between(16, 29);
        }
    }

    void draw(SpriteBatch batch, TextureRegion blue, TextureRegion red) {
        for (Craft ship : craft) drawTrail(batch, ship);
        for (Bolt bolt : bolts) {
            if (bolt.target != null) drawBolt(batch, bolt);
        }
        for (Craft ship : craft) {
            TextureRegion region = ship.dir > 0 ? blue : red;
            float w = ship.width * (.91f + .09f * MathUtils.sin(ship.age / ship.duration * MathUtils.PI));
            float h = w * region.getRegionHeight() / region.getRegionWidth();
            float shade = .64f + .27f * (ship.width - 37) / 32;
            batch.setColor(shade * .87f, shade * .9f, shade, .94f);
            batch.draw(region, ship.x - w / 2, ship.y - h / 2, w / 2, h / 2,
                    w, h, ship.dir, 1, ship.pitch * ship.dir * MathUtils.radiansToDegrees);
        }
        for (Craft ship : craft) {
            float pulse = .65f + .25f * MathUtils.sin(ship.age * 14 + ship.phase);
            float x = ship.x - ship.dir * ship.width * .15f;
            float y = ship.y - ship.width * .08f;
            AlienAttackArt.tint(batch, ship.dir > 0 ? CYAN : RED, .42f * pulse);
            AlienAttackArt.bloom(batch, x, y, ship.width * .55f, ship.width * .24f);
        }
        batch.setColor(Color.WHITE);
    }

    private static void drawTrail(SpriteBatch batch, Craft ship) {
        float length = Math.abs(ship.vx) * .27f + 12;
        float x = ship.x - ship.dir * ship.width * .38f;
        float y = ship.y - ship.width * .056f - MathUtils.sin(ship.pitch) * ship.width * .38f;
        float tailX = x - ship.dir * length, tailY = y - MathUtils.sin(ship.pitch) * length;
        float pulse = .8f + .15f * MathUtils.sin(ship.age * 14 + ship.phase);
        Color color = ship.dir > 0 ? CYAN : RED;
        AlienAttackArt.tint(batch, color, .17f * pulse);
        AlienAttackArt.line(batch, tailX, tailY - 2, MathUtils.lerp(tailX, x, .59f), MathUtils.lerp(tailY, y, .59f), .85f);
        AlienAttackArt.tint(batch, color, .54f * pulse);
        AlienAttackArt.line(batch, MathUtils.lerp(tailX, x, .59f), MathUtils.lerp(tailY, y, .59f), x, y, 1.25f);
        AlienAttackArt.tint(batch, color, .48f * pulse);
        AlienAttackArt.bloom(batch, x, y, ship.width * .43f, ship.width * .2f);
    }

    private static void drawBolt(SpriteBatch batch, Bolt bolt) {
        Color color = bolt.dir > 0 ? CYAN : RED;
        if (bolt.arrived) {
            float life = (bolt.age - bolt.travel) / .34f;
            float radius = 3 + life * 15, strength = 1 - life;
            AlienAttackArt.tint(batch, color, .76f * strength);
            AlienAttackArt.bloom(batch, bolt.endX, bolt.endY, radius * 2.5f, radius * 2.5f);
            for (int i = 0; i < 4; i++) {
                float angle = i * 1.57f + bolt.endX * .023f;
                float dx = MathUtils.cos(angle) * radius, dy = MathUtils.sin(angle) * radius;
                AlienAttackArt.line(batch, bolt.endX + dx * .55f, bolt.endY + dy * .55f,
                        bolt.endX + dx, bolt.endY + dy, 1);
            }
            if (life < .22f) {
                AlienAttackArt.tint(batch, Color.WHITE, .62f * (1 - life / .22f));
                AlienAttackArt.bloom(batch, bolt.endX, bolt.endY, 8, 8);
            }
            return;
        }
        float p = bolt.age / bolt.travel, tail = Math.max(0, p - .085f / bolt.travel);
        float x = MathUtils.lerp(bolt.startX, bolt.endX, p), y = MathUtils.lerp(bolt.startY, bolt.endY, p);
        float tx = MathUtils.lerp(bolt.startX, bolt.endX, tail), ty = MathUtils.lerp(bolt.startY, bolt.endY, tail);
        AlienAttackArt.tint(batch, color, .58f);
        AlienAttackArt.line(batch, tx, ty, x, y, 2.45f);
        AlienAttackArt.bloom(batch, x, y, 9, 8);
        AlienAttackArt.tint(batch, Color.WHITE, .67f);
        AlienAttackArt.line(batch, MathUtils.lerp(tx, x, .35f), MathUtils.lerp(ty, y, .35f), x, y, .85f);
    }

    private static final class Craft {
        final int dir;
        float age, duration, altitude, phase, amplitude, width, cooldown, x, y, vx, vy, pitch, dodge, dodgeTarget;

        Craft(int dir) {
            this.dir = dir;
        }
    }

    private static final class Bolt {
        Craft target;
        float startX, startY, endX, endY, age, travel;
        int dir;
        boolean arrived, hit;
    }
}

