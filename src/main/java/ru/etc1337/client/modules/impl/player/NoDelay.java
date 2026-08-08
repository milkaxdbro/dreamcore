package ru.etc1337.client.modules.impl.player;

import meteordevelopment.orbit.EventHandler;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.settings.impl.MultiModeSetting;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@ModuleInfo(name = "No Delay", category = ModuleCategory.PLAYER)
public class NoDelay extends Module {
    public final MultiModeSetting remove = new MultiModeSetting("nodelay.removedelay", this, "nodelay.removedelay.jump", "nodelay.removedelay.place", "nodelay.removedelay.break");

    @EventHandler
    public void onUpdate(EventUpdate eventUpdate) {
        if (remove.get(0).isEnabled()) {
            mc.player.jumpingCooldown = 0;
        }
        if (remove.get(1).isEnabled()) {
            mc.itemUseCooldown = 0;
        }
        if (remove.get(2).isEnabled()) {
            mc.interactionManager.blockBreakingCooldown = 0;
        }
    }
}
