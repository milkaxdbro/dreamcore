package ru.etc1337.client.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Vec3d;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.util.game.PlayerUtility;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@ModuleInfo(name = "No Web", category = ModuleCategory.MOVEMENT)
public class NoWeb extends Module {

    @EventHandler
    public void onUpdate(EventUpdate eventUpdate) {
        if (mc.player == null || mc.world == null) return;
        if (PlayerUtility.isCollide(Blocks.COBWEB)) {
            Vec3d velocity = mc.player.getVelocity();
            if (mc.options.jumpKey.isPressed()) {
                mc.player.setVelocity(velocity.x, 0.9, velocity.z);
            }  else if (mc.options.sneakKey.isPressed()) {
                mc.player.setVelocity(velocity.x, -0.9, velocity.z);
            } else {
                mc.player.setVelocity(velocity.x, 0, velocity.z);
            }
            PlayerUtility.setSpeed(0.21F);
        }
    }
}
