package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;

/** Tells the wings which missile has gone. */
public class PeregrineMissile implements OnFireEffectPlugin {
    public void onFire(DamagingProjectileAPI projectile, WeaponAPI weapon, CombatEngineAPI engine) {
        if (weapon == null || weapon.getShip() == null) return;
        for (WeaponAPI w : weapon.getShip().getAllWeapons()) {
            if (w.getEffectPlugin() instanceof PeregrineWings) {
                ((PeregrineWings) w.getEffectPlugin()).fired(projectile, engine);
                return;
            }
        }
    }
}
