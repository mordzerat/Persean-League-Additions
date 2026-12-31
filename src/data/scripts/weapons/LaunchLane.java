package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.FighterLaunchBayAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;

/** Lights one launch lane while a fighter is leaving through it. */
public class LaunchLane implements EveryFrameWeaponEffectPlugin {
    private FighterLaunchBayAPI bay;
    private float glow = 0f;
    private float hold = 0f;

    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        ShipAPI ship = weapon.getShip();
        if (ship == null || weapon.getAnimation() == null) return;
        if (bay == null && ship.hasLaunchBays()) {
            String id = weapon.getSlot().getId().replace("LANE", "BAY");
            for (FighterLaunchBayAPI b : ship.getLaunchBaysCopy()) {
                if (b.getWeaponSlot() != null && id.equals(b.getWeaponSlot().getId())) bay = b;
            }
        }
        hold -= amount;
        if (bay != null && bay.getWing() != null && ship.isAlive()) {
            for (ShipAPI f : bay.getWing().getWingMembers()) if (f.isLiftingOff()) hold = 0.6f;
        }
        glow = hold > 0f ? Math.min(1f, glow + amount * 5f) : Math.max(0f, glow - amount * 1.2f);
        weapon.getAnimation().setFrame(glow > 0f ? 1 : 0);
        weapon.getAnimation().setAlphaMult(glow > 0f ? glow : 1f);
    }
}
