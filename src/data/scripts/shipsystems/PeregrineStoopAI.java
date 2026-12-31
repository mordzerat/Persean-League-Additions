package data.scripts.shipsystems;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAIScript;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.util.vector.Vector2f;

/** Dives to reload, to close on a target, or to get out. A full rack with a target in front of it is fired first. */
public class PeregrineStoopAI implements ShipSystemAIScript {
    private static final float REACH = 1300f;    // inside this the rack is worth firing
    private final IntervalUtil tick = new IntervalUtil(0.2f, 0.3f);
    private ShipAPI ship;
    private ShipSystemAPI system;
    private ShipwideAIFlags flags;
    private WeaponAPI rack;

    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
        this.flags = flags;
        for (WeaponAPI w : ship.getAllWeapons()) if (w.getSlot() != null && w.getSlot().getId().equals("RACK")) rack = w;
    }

    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        tick.advance(amount);
        if (!tick.intervalElapsed() || system == null || system.isActive() || system.getCooldownRemaining() > 0f || !system.canBeActivated()) return;
        if (ship.getFluxTracker().isOverloadedOrVenting()) return;
        int left = rack == null ? 0 : rack.getAmmo();
        float range = target == null ? Float.MAX_VALUE : Misc.getDistance(ship.getLocation(), target.getLocation()) - target.getCollisionRadius();
        boolean danger = flags.hasFlag(AIFlags.BACKING_OFF) || flags.hasFlag(AIFlags.RUN_QUICKLY) || flags.hasFlag(AIFlags.NEEDS_HELP) || flags.hasFlag(AIFlags.IN_CRITICAL_DPS_DANGER);
        boolean chase = target != null && range > REACH + 200f && Math.abs(Misc.getAngleDiff(ship.getFacing(), Misc.getAngleInDegrees(ship.getLocation(), target.getLocation()))) < 30f;
        if (left <= 2 || danger || left < RAILS && range > REACH || chase) ship.useSystem();
    }

    private static final int RAILS = 8;          // as in PeregrineWings
}
