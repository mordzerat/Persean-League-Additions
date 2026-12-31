package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseCombatLayeredRenderingPlugin;
import com.fs.starfarer.api.combat.CombatEngineLayers;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.util.EnumSet;
import org.lwjgl.util.vector.Vector2f;

/** One spent case, tumbling out from under the drum. Drawn below the ship. */
public class SakerCasing extends BaseCombatLayeredRenderingPlugin {
    private static final float LIFE = 2.6f, FADE = 0.8f;
    private final Vector2f at, velocity;
    private float angle, age = 0f;
    private final float spin;
    private SpriteAPI sprite;

    public SakerCasing(Vector2f at, Vector2f velocity, float facing, float side) {
        super(CombatEngineLayers.BELOW_SHIPS_LAYER);
        this.at = at;
        this.velocity = velocity;
        this.angle = facing - 90f + side * 12f;
        this.spin = side * (260f + (float) Math.random() * 240f);
    }

    public void advance(float amount) {
        if (Global.getCombatEngine().isPaused()) return;
        age += amount;
        at.x += velocity.x * amount;
        at.y += velocity.y * amount;
        angle += spin * amount;
        if (entity != null) entity.getLocation().set(at);
    }

    public boolean isExpired() {
        return age >= LIFE;
    }

    public float getRenderRadius() {
        return 40f;
    }

    public EnumSet<CombatEngineLayers> getActiveLayers() {
        return EnumSet.of(CombatEngineLayers.BELOW_SHIPS_LAYER);
    }

    public void render(CombatEngineLayers layer, ViewportAPI viewport) {
        if (sprite == null) sprite = Global.getSettings().getSprite("pl_additions", "casing");
        sprite.setAngle(angle);
        sprite.setAlphaMult(viewport.getAlphaMult() * Math.min(1f, (LIFE - age) / FADE));
        sprite.renderAtCenter(at.x, at.y);
    }
}
