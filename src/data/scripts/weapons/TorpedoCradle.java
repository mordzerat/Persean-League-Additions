package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.FighterLaunchBayAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;

/** Shows the torpedo in its cradle until it has been fired. */
public class TorpedoCradle implements EveryFrameWeaponEffectPlugin {
    private WeaponAPI launcher;

    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        ShipAPI ship = weapon.getShip();
        if (ship == null || weapon.getAnimation() == null) return;
        if (launcher == null) {
            for (WeaponAPI w : ship.getAllWeapons()) if ("pl_petard_torpedo".equals(w.getId())) launcher = w;
            if (launcher == null) return;
        }
        weapon.getAnimation().setFrame(launcher.getAmmo() > 0 ? 0 : 1);
    }
}
