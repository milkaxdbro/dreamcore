package ru.etc1337.mixins;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.Client;
import ru.etc1337.client.modules.impl.visuals.WorldVisuals;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldPropertiesMixin  {

    @Shadow private long timeOfDay;

    @Inject(method = "setTimeOfDay", at = @At("HEAD"), cancellable = true)
    public void setTimeOfDayHook(long timeOfDay, CallbackInfo ci) {
        WorldVisuals visuals = Client.getInstance().getModuleManager().get(WorldVisuals.class);
        if (visuals.isEnabled() && visuals.modes.get(1).isEnabled()) {
            this.timeOfDay = (long) (visuals.time.getValue());
            ci.cancel();
        }
    }
}
