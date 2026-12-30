package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import com.fs.starfarer.api.util.Misc;
import java.util.Iterator;
import org.lwjgl.util.vector.Vector2f;

/** Lights only the flank thrusters that push the way the ship is turning or sliding. On a breakaway section they follow the main hull. */
public class SideThrusters extends BaseHullMod {
    public void advanceInCombat(ShipAPI ship, float amount) {
        if (!ship.isAlive()) return;
        ShipAPI parent = ship.getParentStation();
        ShipAPI whole = parent != null && ship.getStationSlot() != null && parent.isAlive() ? parent : ship;
        ShipEngineControllerAPI helm = whole.getEngineController();
        ShipEngineControllerAPI mine = ship.getEngineController();
        if (helm == null || mine == null) return;
        boolean dead = helm.isFlamedOut() || mine.isFlamedOut();
        Vector2f bow = Misc.getUnitVectorAtDegreeAngle(whole.getFacing());
        Iterator it = mine.getShipEngines().iterator();
        while (it.hasNext()) {
            ShipEngineAPI e = (ShipEngineAPI) it.next();
            float angle = Misc.normalizeAngle(e.getEngineSlot().getAngle());
            if (e.isDisabled() || Math.abs(angle - 180f) < 45f) continue;
            boolean port = angle < 180f;
            Vector2f at = Vector2f.sub(e.getLocation(), whole.getLocation(), new Vector2f());
            boolean fore = at.x * bow.x + at.y * bow.y > 0f;
            boolean on = helm.isTurningLeft() && fore != port || helm.isTurningRight() && fore == port
                || helm.isStrafingLeft() && !port || helm.isStrafingRight() && port;
            mine.setFlameLevel(e.getEngineSlot(), on && !dead ? 1f : 0f);
        }
    }

    public String getDescriptionParam(int index, ShipAPI.HullSize hullSize) {
        return null;
    }
}
