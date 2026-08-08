package ru.etc1337.client.modules.impl.combat.aura.rotation.api;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2f;
import ru.etc1337.api.events.Event;
import ru.etc1337.api.interfaces.QuickImports;

@Getter @Setter
public abstract class Rotation implements QuickImports {
    public Vector2f rotation = new Vector2f(0, 0);

    public abstract void update(LivingEntity target);

    public static double getGcd() {
        double sensitivity = mc.options.getMouseSensitivity().getValue();
        double value = sensitivity * 0.6 + 0.2;
        double result = Math.pow(value, 1.5F) * 0.8;
        return result * 0.15D;
    }


    public Vec3d getTargetVector(LivingEntity target) {
        return target.getPos();
    }

    public static Vector2f correctRotation(float yaw, float pitch) {
        if ((yaw == -90 && pitch == 90) || yaw == -180) return new Vector2f(mc.player.getYaw(), mc.player.getPitch());

        float gcd = (float) getGcd();
        yaw -= yaw % gcd;
        pitch -= pitch % gcd;

        return new Vector2f(yaw, pitch);
    }

    public void attacked() { }
}
