package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.util.Misc;
import java.awt.Color;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

/**
 * Runs the Peregrine's wings. They fold while she dives (ship system or travel drive) and spread again afterwards.
 * The eight missiles you see are the ones she has: a rail is empty once its missile has gone, and fills again from a hatch in the spine while the wings are folded.
 */
public class PeregrineWings implements EveryFrameWeaponEffectPlugin {
    private static final int POSE = 16;          // wing pictures: 0 spread, POSE folded
    private static final int SLIDE = 4;          // pictures of a missile coming out of its hatch, after the POSE + 1 on the rail; the next one is an empty rail
    public static final int RAILS = 8;           // rails 1 to 4 port, 5 to 8 starboard, root to tip
    private static final int[] ORDER = {0, 4, 1, 5, 2, 6, 3, 7};      // rail of each barrel of the weapon
    private static final float FOLD = 0.38f, SPREAD = 0.5f;           // seconds
    private static final float NEXT = 0.16f, LOAD = 0.24f;            // seconds between two pairs, and for one missile to slide out

    private ShipAPI ship;
    private WeaponAPI rack, burn;
    private final WeaponAPI[] rail = new WeaponAPI[RAILS];
    private final float[] on = {1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f};      // 1 on its rail, -1 gone, in between: sliding out
    private float pose = -1f, wait = 0f, glow = 0f, flicker = 0f;

    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (ship == null) find(weapon);
        if (engine == null || engine.isPaused() || amount <= 0f || ship == null) return;
        boolean alive = ship.isAlive() && !ship.isHulk();
        ShipSystemAPI system = ship.getSystem(), travel = ship.getTravelDrive();
        boolean diving = alive && system != null && (system.isChargeup() || system.isStateActive());
        boolean arriving = alive && travel != null && travel.isActive();
        if (pose < 0f) pose = arriving ? 1f : 0f;

        // ---- wings
        boolean sliding = false;
        for (int i = 0; i < RAILS; i++) sliding |= on[i] >= 0f && on[i] < 1f;
        float before = pose;
        if (alive) pose = diving || arriving || sliding && pose >= 1f ? Math.min(1f, pose + amount / FOLD) : Math.max(0f, pose - amount / SPREAD);
        if (before < 1f && pose >= 1f) Global.getSoundPlayer().playSound("hit_solid", 0.7f, 0.3f, ship.getLocation(), ship.getVelocity());
        if (before > 0f && pose <= 0f) Global.getSoundPlayer().playSound("hit_solid", 1.1f, 0.25f, ship.getLocation(), ship.getVelocity());
        int k = Math.round(pose * pose * (3f - 2f * pose) * POSE);
        frame(weapon, k);

        // ---- missiles: one pair after another, root to tip
        if (alive && pose >= 1f) {
            wait -= amount;
            if (diving && wait <= 0f) {
                for (int n = 0; n < RAILS; n += 2) {
                    int a = ORDER[n], b = ORDER[n + 1];
                    if (on[a] >= 0f && on[b] >= 0f) continue;
                    if (on[a] < 0f) on[a] = 0f;
                    if (on[b] < 0f) on[b] = 0f;
                    wait = NEXT;
                    Global.getSoundPlayer().playSound("hit_solid", 1.8f, 0.12f, ship.getLocation(), ship.getVelocity());
                    break;
                }
            }
            for (int i = 0; i < RAILS; i++) if (on[i] >= 0f) on[i] = Math.min(1f, on[i] + amount / LOAD);
        }
        int ready = 0;
        for (int i = 0; i < RAILS; i++) {
            if (on[i] >= 1f) ready++;
            frame(rail[i], on[i] < 0f ? POSE + SLIDE + 1 : on[i] >= 1f ? k : POSE + 1 + Math.min(SLIDE - 1, (int) (on[i] * SLIDE)));
        }
        if (rack != null) {
            if (rack.getMaxAmmo() != RAILS) rack.setMaxAmmo(RAILS);
            if (rack.getAmmo() != ready && !rack.isInBurst()) rack.setAmmo(ready);
            if (k > 0) rack.setForceNoFireOneFrame(true);
        }

        // ---- the bells run hot in a dive
        float want = diving || arriving ? 1f : 0f;
        glow += Math.max(-amount / 0.9f, Math.min(amount / 0.25f, want - glow));
        flicker += amount * 37f;
        if (burn != null && burn.getAnimation() != null) {
            burn.getAnimation().setFrame(glow > 0.02f ? 1 : 0);
            burn.getAnimation().setAlphaMult(Math.max(0f, Math.min(1f, glow * (0.92f + 0.08f * (float) Math.sin(flicker)))));
        }
    }

    /** Called by the missile in the frame it leaves. */
    public void fired(DamagingProjectileAPI shot, CombatEngineAPI engine) {
        if (ship == null || rack == null) return;
        // which rail: the nearest one that still shows a missile
        Vector2f d = Vector2f.sub(shot.getLocation(), ship.getLocation(), new Vector2f());
        d = Misc.rotateAroundOrigin(d, -ship.getFacing());
        List<Vector2f> seats = rack.getSpec().getHardpointFireOffsets();
        Vector2f slot = rack.getSlot().getLocation();
        int best = -1;
        float least = Float.MAX_VALUE;
        for (int n = 0; n < RAILS && n < seats.size(); n++) {
            if (on[ORDER[n]] < 1f) continue;
            Vector2f seat = (Vector2f) seats.get(n);       // the game's compiler needs the cast
            float x = slot.x + seat.x - d.x, y = slot.y + seat.y - d.y, q = x * x + y * y;
            if (q < least) {
                least = q;
                best = ORDER[n];
            }
        }
        if (best >= 0) on[best] = -1f;

        // flame against the wing, and smoke rolling off behind it
        Vector2f back = Misc.getUnitVectorAtDegreeAngle(ship.getFacing() + 180f);
        Vector2f vel = ship.getVelocity();
        Vector2f tail = sum(shot.getLocation(), back, 9f);
        engine.addSmoothParticle(tail, vel, 62f, 1f, 0.12f, new Color(255, 190, 110, 255));
        engine.addHitParticle(tail, vel, 28f, 1f, 0.16f, new Color(255, 240, 215, 255));
        for (int n = 0; n < 6; n++) {
            Vector2f a = Misc.getUnitVectorAtDegreeAngle(ship.getFacing() + 180f + (float) Math.random() * 44f - 22f);
            engine.addHitParticle(tail, sum(vel, a, 70f + (float) Math.random() * 150f), 3f + (float) Math.random() * 4f, 0.9f, 0.14f + (float) Math.random() * 0.2f, new Color(255, 170, 80, 255));
        }
        for (int n = 0; n < 2; n++) {
            Vector2f a = Misc.getUnitVectorAtDegreeAngle(ship.getFacing() + 180f + (float) Math.random() * 30f - 15f);
            engine.addNebulaSmokeParticle(sum(tail, a, 6f * n), sum(vel, a, 26f + (float) Math.random() * 30f), 9f + (float) Math.random() * 5f, 2.2f, 0.1f, 0.25f, 0.8f + (float) Math.random() * 0.5f, new Color(165, 155, 142, 105));
        }
    }

    private static void frame(WeaponAPI w, int n) {
        if (w != null && w.getAnimation() != null) w.getAnimation().setFrame(n);
    }

    private static Vector2f sum(Vector2f a, Vector2f direction, float distance) {
        return new Vector2f(a.x + direction.x * distance, a.y + direction.y * distance);
    }

    private void find(WeaponAPI weapon) {
        ship = weapon.getShip();
        if (ship == null) return;
        for (WeaponAPI w : ship.getAllWeapons()) {
            if (w.getSlot() == null) continue;
            String id = w.getSlot().getId();
            if (id.equals("RACK")) rack = w;
            if (id.equals("BURN")) burn = w;
            if (id.startsWith("MISS")) rail[Integer.parseInt(id.substring(4)) - 1] = w;
        }
    }
}
