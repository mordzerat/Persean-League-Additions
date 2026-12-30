// Runs the Girandole's wheel script with a simulated ship: does an AI captain use Fast Missile Racks when it should, and only then?
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import data.scripts.weapons.MissileWheel;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;
import org.lwjgl.util.vector.Vector2f;

class WheelCheck {
    static boolean ai, ready, frigate, venting;
    static int ammo, side;
    static float cooldown, flux, x, y;
    static int used;

    static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (self, method, args) -> {
            Object o = handler.apply(method.getName(), args);
            Class<?> r = method.getReturnType();
            return o != null ? o : r == boolean.class ? (Object) false : r == float.class ? (Object) 0f : r == int.class ? (Object) 0 : null;
        }));
    }

    static void expect(boolean wanted, String when) {
        used = 0;
        FluxTrackerAPI tracker = mock(FluxTrackerAPI.class, (k, a) -> k.equals("isOverloadedOrVenting") ? venting : null);
        ShipAIPlugin pilot = mock(ShipAIPlugin.class, (k, a) -> null);
        ShipSystemAPI racks = mock(ShipSystemAPI.class, (k, a) -> switch (k) {
            case "getId" -> "fastmissileracks";
            case "canBeActivated" -> ready;
            case "getFluxPerUse" -> 3750f;
            default -> null;
        });
        WeaponAPI launcher = mock(WeaponAPI.class, (k, a) -> switch (k) {
            case "getId" -> "pl_girandole_launcher";
            case "getAmmo" -> ammo;
            case "getCooldownRemaining" -> cooldown;
            case "getRange" -> 2500f;
            default -> null;
        });
        ShipAPI ship = mock(ShipAPI.class, (k, a) -> switch (k) {
            case "getAllWeapons" -> List.of(launcher);
            case "getShipAI" -> ai ? pilot : null;
            case "getSystem" -> racks;
            case "getFluxTracker" -> tracker;
            case "isAlive" -> true;
            case "getCurrFlux" -> flux * 15000f;
            case "getMaxFlux" -> 15000f;
            case "getLocation" -> new Vector2f();
            case "useSystem" -> { used++; yield null; }
            default -> null;
        });
        ShipAPI enemy = mock(ShipAPI.class, (k, a) -> switch (k) {
            case "isAlive" -> true;
            case "isFrigate" -> frigate;
            case "getOwner" -> side;
            case "getLocation" -> new Vector2f(x, y);
            default -> null;
        });
        AnimationAPI picture = mock(AnimationAPI.class, (k, a) -> null);
        WeaponAPI wheel = mock(WeaponAPI.class, (k, a) -> k.equals("getShip") ? ship : k.equals("getAnimation") ? picture : null);
        CombatEngineAPI engine = mock(CombatEngineAPI.class, (k, a) -> k.equals("getShips") ? List.of(ship, enemy) : null);
        MissileWheel script = new MissileWheel();
        for (int i = 0; i < 30; i++) script.advance(1 / 60f, engine, wheel);
        if (used != (wanted ? 1 : 0)) throw new AssertionError(when + ": used " + used + " times");
        reset();
    }

    static void reset() { ai = ready = true; frigate = venting = false; ammo = 4; side = 1; cooldown = 8f; flux = 0.3f; x = 1500; y = 200; }

    public static void main(String[] args) {
        Global.setSettings(mock(SettingsAPI.class, (k, a) -> {
            if (k.equals("getColor")) return java.awt.Color.WHITE;
            if (!k.equals("getAngleInDegreesFast")) return null;
            Vector2f from = a.length > 1 ? (Vector2f) a[0] : new Vector2f(), to = (Vector2f) a[a.length - 1];
            return (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
        }));
        reset();
        expect(true, "second salvo loaded, cruiser ahead");
        flux = 0.5f; expect(true, "half flux");
        flux = 0.6f; expect(false, "flux too high to pay for it");
        ai = false; expect(false, "player at the helm");
        ready = false; expect(false, "no charges");
        venting = true; expect(false, "venting");
        ammo = 0; expect(false, "wheel empty");
        cooldown = 1f; expect(false, "launcher nearly ready anyway");
        frigate = true; expect(false, "only a frigate");
        side = 0; expect(false, "only a friend");
        x = -1500; expect(false, "enemy astern");
        x = 3000; expect(false, "enemy out of range");
        System.out.println("PASS Girandole AI uses Fast Missile Racks in 2 of 12 situations, as intended");
    }
}
