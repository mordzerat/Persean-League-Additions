package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.util.Misc;
import java.util.Iterator;
import org.lwjgl.util.vector.Vector2f;

/** Swings the ship round on its side thrusters, then runs on the main drives. The player steers; for the AI the script does. */
public class WheelAboutStats extends BaseShipSystemScript {
    private static final float SPEED = 75f;
    private static final float TURN = 60f; // degrees per second on top of the ship's own rate
    private static final float SPIN = 160f; // degrees per second, every second
    private static final float PUSH = 150f; // speed gained per second on the way out
    private static final float GUNS = 7.2f; // the turntable falls a little behind in a full swing

    public void apply(MutableShipStatsAPI stats, String id, State state, float level) {
        if (!(stats.getEntity() instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) stats.getEntity();
        CombatEngineAPI engine = Global.getCombatEngine();
        boolean running = state == State.IN || state == State.ACTIVE;
        if (running || state == State.OUT) {
            if (running) stats.getMaxSpeed().modifyFlat(id, SPEED); else stats.getMaxSpeed().unmodify(id);
            stats.getAcceleration().modifyFlat(id, running ? 80f : 0f);
            stats.getDeceleration().modifyFlat(id, 60f);
            stats.getMaxTurnRate().modifyFlat(id, TURN);
            stats.getTurnAcceleration().modifyFlat(id, SPIN);
            stats.getWeaponTurnRateBonus().modifyMult(id, GUNS);
        } else {
            unapply(stats, id);
        }
        if (engine == null || engine.isPaused() || !ship.isAlive()) return;
        float dt = engine.getElapsedInLastFrame();
        if ((running || state == State.OUT) && ship.getShipAI() != null && !ship.getEngineController().isFlamedOut()) steer(ship, engine, running, dt);
        thrusters(ship);
    }

    /** Away from the nearest warship while the drives burn, then back toward it. */
    private void steer(ShipAPI ship, CombatEngineAPI engine, boolean away, float dt) {
        ShipAPI enemy = null;
        float best = Float.MAX_VALUE;
        Iterator it = engine.getShips().iterator();
        while (it.hasNext()) {
            ShipAPI other = (ShipAPI) it.next();
            if (!other.isAlive() || other.isFighter() || other.getOwner() == ship.getOwner() || other.getOwner() > 1) continue;
            float d = Misc.getDistance(ship.getLocation(), other.getLocation());
            if (d < best) { best = d; enemy = other; }
        }
        if (enemy == null) return;
        // she shows her stern when she runs, so the shield has to stay on the enemy while she swings
        if (ship.getShield() != null && ship.getShield().isOn()) ship.getShield().forceFacing(Misc.getAngleInDegrees(ship.getShield().getLocation(), enemy.getLocation()));
        float heading = away ? Misc.getAngleInDegrees(enemy.getLocation(), ship.getLocation()) : Misc.getAngleInDegrees(ship.getLocation(), enemy.getLocation());
        float diff = Misc.normalizeAngle(heading - ship.getFacing());
        if (diff > 180f) diff -= 360f;
        ship.blockCommandForOneFrame(ShipCommand.TURN_LEFT);
        ship.blockCommandForOneFrame(ShipCommand.TURN_RIGHT);
        float rate = ship.getMutableStats().getMaxTurnRate().getModifiedValue();
        float want = Math.max(-rate, Math.min(rate, diff * 2.5f));
        float change = want - ship.getAngularVelocity();
        float most = ship.getMutableStats().getTurnAcceleration().getModifiedValue() * dt;
        ship.setAngularVelocity(ship.getAngularVelocity() + Math.max(-most, Math.min(most, change)));
        if (!away) return;

        ship.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
        ship.blockCommandForOneFrame(ShipCommand.DECELERATE);
        ship.blockCommandForOneFrame(ShipCommand.STRAFE_LEFT);
        ship.blockCommandForOneFrame(ShipCommand.STRAFE_RIGHT);
        if (Math.abs(diff) > 70f) {
            ship.blockCommandForOneFrame(ShipCommand.ACCELERATE);
            return;
        }
        ship.getEngineController().forceShowAccelerating();
        Vector2f bow = Misc.getUnitVectorAtDegreeAngle(ship.getFacing());
        Vector2f v = ship.getVelocity();
        float along = v.x * bow.x + v.y * bow.y;
        float add = Math.min(PUSH * dt, ship.getMaxSpeed() - along);
        if (add > 0f) v.set(v.x + bow.x * add, v.y + bow.y * add);
    }

    /** Lights only the side thrusters that push the way the ship is turning or sliding. */
    private void thrusters(ShipAPI ship) {
        ShipEngineControllerAPI drives = ship.getEngineController();
        float spin = ship.getAngularVelocity();
        boolean left = drives.isTurningLeft() || spin > 20f;
        boolean right = drives.isTurningRight() || spin < -20f;
        Iterator it = drives.getShipEngines().iterator();
        while (it.hasNext()) {
            ShipEngineAPI e = (ShipEngineAPI) it.next();
            float angle = Misc.normalizeAngle(e.getEngineSlot().getAngle());
            if (e.isDisabled() || Math.abs(angle - 180f) < 45f) continue;
            boolean port = angle < 180f;
            Vector2f at = Vector2f.sub(e.getLocation(), ship.getLocation(), new Vector2f());
            Vector2f bow = Misc.getUnitVectorAtDegreeAngle(ship.getFacing());
            boolean fore = at.x * bow.x + at.y * bow.y > 0f;
            boolean on = left && fore != port || right && fore == port || drives.isStrafingLeft() && !port || drives.isStrafingRight() && port;
            drives.setFlameLevel(e.getEngineSlot(), on ? 1f : 0f);
        }
    }

    public void unapply(MutableShipStatsAPI stats, String id) {
        stats.getMaxSpeed().unmodify(id);
        stats.getAcceleration().unmodify(id);
        stats.getDeceleration().unmodify(id);
        stats.getMaxTurnRate().unmodify(id);
        stats.getTurnAcceleration().unmodify(id);
        stats.getWeaponTurnRateBonus().unmodify(id);
    }

    public StatusData getStatusData(int index, State state, float level) {
        if (state == State.IDLE || state == State.COOLDOWN) return null;
        if (index == 0) return new StatusData("side thrusters at full power", false);
        if (index == 1) return new StatusData("+" + (int) SPEED + " top speed", false);
        return null;
    }
}
