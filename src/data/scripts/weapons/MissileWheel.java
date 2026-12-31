package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.FighterLaunchBayAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.util.Misc;
import java.util.Iterator;

/** Turns the missile wheel and shows which cells are loaded. A salvo uses the four forward cells; the wheel then swings the other four forward.
 * Also uses Fast Missile Racks for AI captains: the stock AI weighs missiles by ordnance points, and this built-in launcher costs none. */
public class MissileWheel implements EveryFrameWeaponEffectPlugin {
    private static final float IDLE_SPEED = 60f; // degrees per second
    private static final float MAX_FLUX = 0.8f; // of capacity, after paying for the system
    private static final float AHEAD = 35f; // degrees either side of the bow
    private static final float HALF_CELL = 22.5f; // at rest one cell points straight ahead
    private WeaponAPI launcher;
    private final boolean[] loaded = {true, true};
    private int forward = 0; // which set of four cells faces the bow
    private float turn = -HALF_CELL; // clockwise, 0 when the first set is lined up to fire
    private float lined = 0f; // turn at which the forward set is lined up
    private int last = -1;
    private boolean spent = false;
    private float wait = 0f;

    /** The first four are away and the other four are loaded: bring them round now if a target worth a salvo is ahead and the flux allows it. */
    private void hurry(float amount, CombatEngineAPI engine, ShipAPI ship) {
        wait -= amount;
        if (wait > 0f || ship.getShipAI() == null || !ship.isAlive()) return;
        wait = 0.25f;
        ShipSystemAPI racks = ship.getSystem();
        if (racks == null || !"fastmissileracks".equals(racks.getId()) || !racks.canBeActivated()) return;
        if (launcher.isInBurst() || launcher.isDisabled() || launcher.getAmmo() < 4 || launcher.getCooldownRemaining() < 3f) return;
        if (ship.getFluxTracker().isOverloadedOrVenting()) return;
        if (ship.getCurrFlux() + racks.getFluxPerUse() > ship.getMaxFlux() * MAX_FLUX) return;
        Iterator it = engine.getShips().iterator();
        while (it.hasNext()) {
            ShipAPI enemy = (ShipAPI) it.next();
            if (!enemy.isAlive() || enemy.isFighter() || enemy.isFrigate() || enemy.isPhased()) continue;
            if (enemy.getOwner() == ship.getOwner() || enemy.getOwner() > 1) continue;
            if (Misc.getDistance(ship.getLocation(), enemy.getLocation()) > launcher.getRange()) continue;
            if (Misc.getAngleDiff(ship.getFacing(), Misc.getAngleInDegrees(ship.getLocation(), enemy.getLocation())) > AHEAD) continue;
            ship.useSystem();
            wait = 1f;
            return;
        }
    }

    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        ShipAPI ship = weapon.getShip();
        if (ship == null || weapon.getAnimation() == null) return;
        if (launcher == null) {
            for (WeaponAPI w : ship.getAllWeapons()) if ("pl_girandole_launcher".equals(w.getId())) launcher = w;
            if (launcher == null) return;
        }
        hurry(amount, engine, ship);
        int ammo = launcher.getAmmo();
        if (last < 0) last = ammo;
        if (ammo < last) {
            loaded[forward] = false;
            spent = true;
        }
        if (ammo > last && ammo < 8) loaded[loaded[forward] ? 1 - forward : forward] = true;
        last = ammo;
        if (ammo >= 8) {
            loaded[0] = true;
            loaded[1] = true;
        }

        boolean firing = launcher.getChargeLevel() > 0f && launcher.getCooldownRemaining() <= 0f || launcher.isInBurst();
        if (!firing && ammo % 4 == 0 && spent && loaded[1 - forward]) {
            spent = false;
            forward = 1 - forward;
            lined += 180f;
        }
        float goal = ammo >= 8 && !firing && launcher.getCooldownRemaining() <= 0f ? lined - HALF_CELL : lined;
        float left = goal - turn;
        float speed = IDLE_SPEED;
        if (firing) speed = Math.max(speed, Math.abs(left) / Math.max(amount, 0.5f * (1f - launcher.getChargeLevel())));
        float step = speed * amount;
        turn = Math.abs(left) <= step ? goal : turn + Math.signum(left) * step;
        if (turn > 720f) {
            turn -= 360f;
            lined -= 360f;
        }

        weapon.setCurrAngle(ship.getFacing() - turn);
        weapon.getAnimation().setFrame((loaded[0] ? 0 : 1) + (loaded[1] ? 0 : 2));
    }
}
