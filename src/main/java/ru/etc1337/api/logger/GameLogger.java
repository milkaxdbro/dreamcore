package ru.etc1337.api.logger;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import ru.etc1337.Client;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.logger.events.EventDeath;

public class GameLogger implements QuickImports {

    @EventHandler
    public void onUpdate(EventUpdate eventUpdate) {
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity livingEntity) {
                if (livingEntity.isDead() && livingEntity.deathTime < 1) {
                    new EventDeath(livingEntity).call();
                }
            }
        }
    }
}
