package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;

/** The port barrel fires kinetic shells, the starboard barrel high-explosive ones. */
public class TwinShells implements OnFireEffectPlugin {
    public void onFire(DamagingProjectileAPI shell, WeaponAPI weapon, CombatEngineAPI engine) {
        double angle = Math.toRadians(weapon.getCurrAngle());
        float x = shell.getLocation().x - weapon.getLocation().x;
        float y = shell.getLocation().y - weapon.getLocation().y;
        boolean port = Math.cos(angle) * y - Math.sin(angle) * x > 0d;
        shell.getDamage().setType(port ? DamageType.KINETIC : DamageType.HIGH_EXPLOSIVE);
    }
}
