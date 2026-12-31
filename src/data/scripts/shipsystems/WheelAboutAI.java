package data.scripts.shipsystems;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAIScript;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.util.Misc;
import java.util.Iterator;
import org.lwjgl.util.vector.Vector2f;

/** Wheels away when a warship has come too close and there is room to run. */
public class WheelAboutAI implements ShipSystemAIScript {
    private static final float CLOSE = 1200f; // hull to hull; most enemy guns reach less
    private static final float CLEAR = 900f; // room needed on the way out

    private ShipAPI ship;
    private ShipSystemAPI system;
    private ShipwideAIFlags flags;
    private CombatEngineAPI engine;
    private float wait = 0f;

    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
        this.flags = flags;
        this.engine = engine;
    }

    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        wait -= amount;
        if (wait > 0f || engine == null || engine.isPaused() || !ship.isAlive()) return;
        wait = 0.25f;
        if (ship.isRetreating() || ship.getEngineController().isFlamedOut()) return;

        ShipAPI threat = null;
        float near = CLOSE;
        Iterator it = engine.getShips().iterator();
        while (it.hasNext()) {
            ShipAPI other = (ShipAPI) it.next();
            if (!other.isAlive() || other.isFighter() || other.isFrigate() || other.isPhased() || other.getOwner() == ship.getOwner() || other.getOwner() > 1) continue;
            float gap = gap(other);
            if (gap < near) { near = gap; threat = other; }
        }
        if (threat == null) return;
        flags.setFlag(AIFlags.BACK_OFF, 1f);
        if (!system.canBeActivated()) return;
        float out = Misc.getAngleInDegrees(threat.getLocation(), ship.getLocation());
        it = engine.getShips().iterator();
        while (it.hasNext()) {
            ShipAPI other = (ShipAPI) it.next();
            if (other == ship || other == threat || other.isFighter() || other.isPhased()) continue;
            if (gap(other) < CLEAR && Misc.getAngleDiff(out, Misc.getAngleInDegrees(ship.getLocation(), other.getLocation())) < 35f) return;
        }
        ship.useSystem();
    }

    private float gap(ShipAPI other) {
        return Misc.getDistance(ship.getLocation(), other.getLocation()) - ship.getCollisionRadius() - other.getCollisionRadius();
    }
}
