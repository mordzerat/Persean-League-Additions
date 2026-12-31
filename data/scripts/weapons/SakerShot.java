package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.util.Iterator;

/** Tells the machinery that a gun has gone off. */
public class SakerShot implements OnFireEffectPlugin {
    public void onFire(DamagingProjectileAPI shot, WeaponAPI weapon, CombatEngineAPI engine) {
        if (weapon == null || weapon.getShip() == null) return;
        Iterator it = weapon.getShip().getAllWeapons().iterator();
        while (it.hasNext()) {
            WeaponAPI w = (WeaponAPI) it.next();
            if (w.getEffectPlugin() instanceof SakerWorks) {
                ((SakerWorks) w.getEffectPlugin()).fired(weapon.getSlot().getId().equals("GUN SLUG"), shot, engine);
                return;
            }
        }
    }
}
