package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;

/** Stoop: the wings fold, the ship leaps, and the rails are loaded again. The wings themselves are run by PeregrineWings. */
public class PeregrineStoop extends BaseShipSystemScript {
    public static final float SPEED = 140f;

    public void apply(MutableShipStatsAPI stats, String id, State state, float level) {
        if (state == State.OUT) {
            stats.getMaxSpeed().unmodify(id);            // back to normal speed while the wings open
            stats.getDeceleration().modifyPercent(id, 200f);
        } else {
            stats.getMaxSpeed().modifyFlat(id, SPEED * level);
            stats.getAcceleration().modifyFlat(id, 320f * level);
            stats.getDeceleration().modifyPercent(id, 200f * level);
            stats.getTurnAcceleration().modifyPercent(id, 150f * level);
            stats.getMaxTurnRate().modifyFlat(id, 18f * level);
        }
        if (!(stats.getEntity() instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) stats.getEntity();
        ShipEngineControllerAPI engines = ship.getEngineController();
        if (engines == null) return;
        engines.extendFlame(this, 1.4f * level, 0.35f * level, 0.6f * level);
        // she dives forward unless the player steers her another way
        if (state != State.OUT && ship.getAI() == null && Global.getCombatEngine() != null && ship == Global.getCombatEngine().getPlayerShip()
                && !engines.isAcceleratingBackwards() && !engines.isStrafingLeft() && !engines.isStrafingRight() && !engines.isDecelerating()) {
            ship.giveCommand(ShipCommand.ACCELERATE, null, 0);
        }
    }

    public void unapply(MutableShipStatsAPI stats, String id) {
        stats.getMaxSpeed().unmodify(id);
        stats.getAcceleration().unmodify(id);
        stats.getDeceleration().unmodify(id);
        stats.getTurnAcceleration().unmodify(id);
        stats.getMaxTurnRate().unmodify(id);
    }

    /** The wings cannot fold while missiles are leaving them. */
    public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
        for (WeaponAPI w : ship.getAllWeapons()) {
            if (w.getSlot() != null && w.getSlot().getId().equals("RACK") && w.isInBurst()) return false;
        }
        return true;
    }

    public StatusData getStatusData(int index, State state, float level) {
        if (index == 0) return new StatusData("+" + (int) (SPEED * (state == State.OUT ? 0f : level)) + " top speed", false);
        if (index == 1) return new StatusData("wings folded, rails reloading", false);
        return null;
    }
}
