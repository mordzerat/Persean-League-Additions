package data.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class TriHullFrame extends BaseHullMod {
    public static final int OUTER_HULLS = 2;
    public static final float SPEED_LOSS = 0.10f;
    public static final float TURN_LOSS = 0.20f;
    private static final String KEY = "pl_triumvirate_lost";

    public void advanceInCombat(ShipAPI ship, float amount) {
        if (!ship.isAlive()) return;
        int live = 0;
        java.util.Iterator it = ship.getChildModulesCopy().iterator();
        while (it.hasNext()) {
            ShipAPI module = (ShipAPI) it.next();
            if (module.isAlive() && module.getStationSlot() != null) live++;
        }
        int lost = Math.max(0, OUTER_HULLS - live);
        MutableShipStatsAPI stats = ship.getMutableStats();
        if (lost == 0) {
            stats.getMaxSpeed().unmodify(KEY);
            stats.getAcceleration().unmodify(KEY);
            stats.getDeceleration().unmodify(KEY);
            stats.getMaxTurnRate().unmodify(KEY);
            stats.getTurnAcceleration().unmodify(KEY);
            return;
        }
        float turn = 1f - TURN_LOSS * lost;
        stats.getMaxSpeed().modifyMult(KEY, 1f - SPEED_LOSS * lost);
        stats.getAcceleration().modifyMult(KEY, turn);
        stats.getDeceleration().modifyMult(KEY, turn);
        stats.getMaxTurnRate().modifyMult(KEY, turn);
        stats.getTurnAcceleration().modifyMult(KEY, turn);
        if (ship == Global.getCombatEngine().getPlayerShip()) {
            Global.getCombatEngine().maintainStatusForPlayerShip(KEY, "graphics/hullmods/detach_always.png",
                "Tri-Hull Frame", lost == 1 ? "one outer hull lost" : "both outer hulls lost", true);
        }
    }

    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return Math.round(SPEED_LOSS * 100f) + "%";
        if (index == 1) return Math.round(TURN_LOSS * 100f) + "%";
        return null;
    }
}
