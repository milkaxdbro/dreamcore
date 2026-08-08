package ru.etc1337.client.modules.impl.player;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import ru.etc1337.api.events.impl.game.EventReceivePacket;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@ModuleInfo(name = "SRP Spoofer", description = "Не загружает ресурпак сервера", category = ModuleCategory.PLAYER)
public class SRPSpoofer extends Module {

    @EventHandler
    public void onReceive(EventReceivePacket eventReceivePacket) {
        if (eventReceivePacket.getPacket() instanceof ResourcePackSendS2CPacket ) {
            mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(mc.player.getUuid(), ResourcePackStatusC2SPacket.Status.ACCEPTED));
            mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(mc.player.getUuid(), ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED));
            eventReceivePacket.setCancelled(true);
        }
    }
}
