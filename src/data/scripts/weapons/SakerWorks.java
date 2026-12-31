package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.util.Misc;
import java.awt.Color;
import java.util.Iterator;
import org.lwjgl.util.vector.Vector2f;

/**
 * Runs the Saker's machinery. Two guns hang on one rocking beam: the recoil of one drives the other forward, so they can only fire in turn.
 * The same script turns the shell drums, heats the barrels, lets the gun heat show through the waist and throws the spent cases.
 */
public class SakerWorks implements EveryFrameWeaponEffectPlugin {
    public static final float CYCLE = 2.4f;      // seconds between two shots of one gun, as in weapon_data.csv
    public static final float CHARGE = 0.3f;     // of which this long is spent charging
    private static final int HALF = 16;          // beam pictures to each side of level
    private static final int DRUM = 12;          // drum pictures: 0 all rounds in place, 1 the round at the gun is gone, then the roll that brings the next
    private static final float SPENT = 0.3f;     // seconds the empty slot stays at the gun
    private static final float ROLL = 0.75f;     // seconds the drum takes to bring up the next round
    private static final float SLAM = 0.13f, BOUNCE = 0.16f, SWING = 0.7f;

    private ShipAPI ship;
    private WeaponAPI slug, shell, drum1, drum2, heat1, heat2, waist, vents;
    private float beam = 0f, from = 0f, time = 0f, length = SWING, hold = 0f;
    private int side = 0;                        // 1: the port gun is forward and may fire, -1: the starboard gun
    private boolean slam = false, bounced = true;
    private final float[] turn = {9f, 9f}, heat = {0f, 0f};
    private float glow = 0f, pulse = 0f;

    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (ship == null) find(weapon);
        if (engine == null || engine.isPaused() || amount <= 0f || ship == null) return;
        boolean alive = ship.isAlive() && !ship.isHulk();
        float rate = Math.max(0.25f, ship.getMutableStats().getBallisticRoFMult().getModifiedValue());

        // ---- beam and barrels
        if (alive && side == 0) swing(1, SWING, false);
        if (alive && hold <= 0f && time >= length && dead(gun(side)) && !dead(gun(-side))) swing(-side, SWING, false);   // a wrecked gun does not hold up the other
        time += amount;
        float t = Math.min(1f, time / length);
        if (slam) {
            beam = from + (side - from) * (1f - (1f - t) * (1f - t) * (1f - t));
            if (t >= 1f) {
                if (!bounced) {
                    bounced = true;
                    Global.getSoundPlayer().playSound("hit_solid", 0.55f, 0.35f, ship.getLocation(), ship.getVelocity());
                }
                float b = Math.min(1f, (time - length) / BOUNCE);
                beam = side * (1f - 0.14f * (float) Math.sin(b * Math.PI) * (1f - b * 0.5f));
            }
        } else if (side != 0) {
            beam = from + (side - from) * t * t * (3f - 2f * t);
        }
        hold -= amount * rate;
        hold(slug, side != 1 || time < length || hold > 0f);
        hold(shell, side != -1 || time < length || hold > 0f);
        int k = Math.round(Math.abs(beam) * HALF);
        int works = beam < 0f && k > 0 ? HALF + k : k;
        frame(weapon, works);

        // ---- drums: one shell for every shot
        for (int i = 0; i < 2; i++) {
            float before = turn[i];
            turn[i] = Math.min(9f, before + amount * rate);
            float q = Math.max(0f, Math.min(1f, (turn[i] - SPENT) / ROLL));
            frame(i == 0 ? drum1 : drum2, before >= 9f || q >= 1f ? 0 : 1 + Math.min(DRUM - 2, Math.round(q * q * (3f - 2f * q) * (DRUM - 1))));
            if (before < SPENT + ROLL * 0.6f && turn[i] >= SPENT + ROLL * 0.6f) eject(i == 0, engine);
            heat[i] = Math.max(0f, heat[i] - amount * (0.10f + 0.22f * heat[i]));
            glow(i == 0 ? heat1 : heat2, works + 1, heat[i]);
        }

        // ---- gun heat showing through the open waist and the vents of the yoke: it climbs with flux and flares when the ship vents
        float want = 0f;
        boolean venting = alive && ship.getFluxTracker().isVenting();
        if (alive) {
            boolean feeding = ship.getSystem() != null && ship.getSystem().isActive();
            want = venting ? 1f : Math.max(feeding ? 0.65f : 0f, Math.min(0.85f, Math.max(0f, ship.getFluxLevel() - 0.12f) * 1.15f));
        }
        glow += Math.max(-amount / 1.8f, Math.min(amount / 0.6f, want - glow));
        pulse += amount * (venting ? 14f : 5f);
        float level = glow * (0.94f + 0.06f * (float) Math.sin(pulse));
        glow(waist, works + 1, level);
        glow(vents, 1, level);
    }

    /** Called by the shell itself in the frame it leaves the muzzle. */
    public void fired(boolean port, DamagingProjectileAPI shot, CombatEngineAPI engine) {
        if (ship == null) return;
        int i = port ? 0 : 1;
        float rate = Math.max(0.25f, ship.getMutableStats().getBallisticRoFMult().getModifiedValue());
        swing(port ? -1 : 1, SLAM / Math.max(1f, rate * 0.75f), true);
        hold = CYCLE / 2f - CHARGE;
        turn[i] = 0f;
        heat[i] = Math.min(1f, heat[i] + 0.42f);

        float facing = ship.getFacing();
        Vector2f bow = Misc.getUnitVectorAtDegreeAngle(facing);
        Vector2f out = Misc.getUnitVectorAtDegreeAngle(facing + (port ? 90f : -90f));
        Vector2f vel = ship.getVelocity();
        vel.x -= bow.x * 4f;                     // the ship feels it
        vel.y -= bow.y * 4f;

        // muzzle: a flash, and a jet from each side of the brake
        Vector2f muzzle = shot.getLocation();
        Color flash = port ? new Color(255, 232, 170, 255) : new Color(255, 160, 80, 255);
        engine.addSmoothParticle(muzzle, vel, 130f, 1f, 0.10f, flash);
        engine.addHitParticle(muzzle, vel, 60f, 1f, 0.14f, new Color(255, 245, 225, 255));
        for (int s = -1; s <= 1; s += 2) {
            for (int n = 0; n < 9; n++) {
                Vector2f d = Misc.getUnitVectorAtDegreeAngle(facing + s * (62f + (float) Math.random() * 36f));
                float speed = 50f + (float) Math.random() * 190f;
                engine.addHitParticle(muzzle, sum(vel, d, speed), 4f + (float) Math.random() * 5f, 0.9f, 0.12f + (float) Math.random() * 0.22f, flash);
            }
            Vector2f d = Misc.getUnitVectorAtDegreeAngle(facing + s * 78f);
            engine.addNebulaSmokeParticle(muzzle, sum(vel, d, 34f), 13f, 2.2f, 0.1f, 0.3f, 0.9f, new Color(150, 142, 130, 110));
        }
        // breech: smoke blown out of the open waist
        WeaponAPI drum = port ? drum1 : drum2;
        if (drum == null) return;
        Vector2f breech = sum(drum.getLocation(), out, -17f);
        for (int n = 0; n < 3; n++) {
            engine.addNebulaSmokeParticle(sum(breech, bow, (float) Math.random() * 16f - 6f), sum(vel, out, 14f + (float) Math.random() * 22f), 8f + (float) Math.random() * 6f, 2f, 0.15f, 0.25f, 0.8f + (float) Math.random() * 0.5f, new Color(170, 160, 145, 90));
        }
    }

    /** The empty case drops out under the drum on the outboard side, while the drum rolls. */
    private void eject(boolean port, CombatEngineAPI engine) {
        WeaponAPI drum = port ? drum1 : drum2;
        if (drum == null || ship.isHulk()) return;
        Vector2f bow = Misc.getUnitVectorAtDegreeAngle(ship.getFacing());
        Vector2f out = Misc.getUnitVectorAtDegreeAngle(ship.getFacing() + (port ? 90f : -90f));
        engine.addLayeredRenderingPlugin(new SakerCasing(sum(drum.getLocation(), out, 4f), sum(sum(ship.getVelocity(), out, 52f + (float) Math.random() * 22f), bow, -14f + (float) Math.random() * 14f), ship.getFacing(), port ? 1f : -1f));
    }

    private void swing(int to, float seconds, boolean hard) {
        from = beam;
        side = to;
        time = 0f;
        length = seconds;
        slam = hard;
        bounced = !hard;
    }

    private WeaponAPI gun(int s) {
        return s > 0 ? slug : shell;
    }

    private static boolean dead(WeaponAPI w) {
        return w == null || w.isDisabled() || w.isPermanentlyDisabled();
    }

    private static void hold(WeaponAPI w, boolean on) {
        if (w != null && on) w.setForceNoFireOneFrame(true);
    }

    private static void frame(WeaponAPI w, int n) {
        if (w != null && w.getAnimation() != null) w.getAnimation().setFrame(n);
    }

    private static void glow(WeaponAPI w, int n, float level) {
        if (w == null || w.getAnimation() == null) return;
        w.getAnimation().setFrame(level > 0.02f ? n : 0);
        w.getAnimation().setAlphaMult(Math.max(0f, Math.min(1f, level)));
    }

    private static Vector2f sum(Vector2f a, Vector2f direction, float distance) {
        return new Vector2f(a.x + direction.x * distance, a.y + direction.y * distance);
    }

    private void find(WeaponAPI weapon) {
        ship = weapon.getShip();
        if (ship == null) return;
        Iterator it = ship.getAllWeapons().iterator();
        while (it.hasNext()) {
            WeaponAPI w = (WeaponAPI) it.next();
            String id = w.getSlot().getId();
            if (id.equals("GUN SLUG")) slug = w;
            else if (id.equals("GUN SHELL")) shell = w;
            else if (id.equals("DRUM1")) drum1 = w;
            else if (id.equals("DRUM2")) drum2 = w;
            else if (id.equals("WAIST")) waist = w;
            else if (id.equals("VENTS")) vents = w;
            else if (id.equals("HEAT1")) heat1 = w;
            else if (id.equals("HEAT2")) heat2 = w;
        }
    }
}
