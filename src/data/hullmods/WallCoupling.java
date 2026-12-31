package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.StatBonus;

public class WallCoupling extends BaseHullMod {
    private static final String KEY = "pl_alcazar_link";

    public void advanceInCombat(ShipAPI ship, float amount) {
        ShipAPI parent = ship.getParentStation();
        if (parent == null || ship.getStationSlot() == null || !ship.isAlive() || !parent.isAlive()) {
            ship.getMutableStats().getBallisticWeaponRangeBonus().unmodify(KEY);
            ship.getMutableStats().getEnergyWeaponRangeBonus().unmodify(KEY);
            return;
        }
        share(ship.getMutableStats().getBallisticWeaponRangeBonus(), parent.getMutableStats().getBallisticWeaponRangeBonus());
        share(ship.getMutableStats().getEnergyWeaponRangeBonus(), parent.getMutableStats().getEnergyWeaponRangeBonus());

        if (parent.getSystem() != null && parent.getSystem().isActive()) ship.setHoldFireOneFrame(true);

        ShipEngineControllerAPI helm = parent.getEngineController();
        if (helm.isAccelerating()) ship.giveCommand(ShipCommand.ACCELERATE, null, 0);
        if (helm.isAcceleratingBackwards()) ship.giveCommand(ShipCommand.ACCELERATE_BACKWARDS, null, 0);
        if (helm.isDecelerating()) ship.giveCommand(ShipCommand.DECELERATE, null, 0);
        if (helm.isStrafingLeft()) ship.giveCommand(ShipCommand.STRAFE_LEFT, null, 0);
        if (helm.isStrafingRight()) ship.giveCommand(ShipCommand.STRAFE_RIGHT, null, 0);
    }

    private void share(StatBonus mine, StatBonus theirs) {
        mine.unmodify(KEY);
        float extra = theirs.getPercentMod() - mine.getPercentMod();
        if (extra > 0f) mine.modifyPercent(KEY, extra);
    }

    public String getDescriptionParam(int index, HullSize hullSize) {
        return null;
    }
}
