package ru.etc1337.client.modules.impl.player;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.logger.events.EventDeath;
import ru.etc1337.api.translation.Translations;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@ModuleInfo(name = "Death Coords", description = "Отправляет в чат сообщение с координатами вашей смерти",category = ModuleCategory.PLAYER)
public class DeathCoords extends Module {

    @EventHandler
    public void onDeath(EventDeath eventDeath) {
        if (eventDeath.getEntity() instanceof ClientPlayerEntity clientPlayerEntity) {
            String x = "X: " + (int)clientPlayerEntity.getX();
            String y = "Y: " + (int)clientPlayerEntity.getY();
            String z = "Z: " + (int)clientPlayerEntity.getZ();
            ChatUtility.send(Translations.tr("deathcoords.message").formatted(x, y, z));
        }
    }
}
