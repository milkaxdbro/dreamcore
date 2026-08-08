package ru.etc1337.mixins;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.api.events.impl.game.EventMessage;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    public void triggerChatMessageEvent(String content, CallbackInfo ci) {
        EventMessage event = new EventMessage(content).call();

        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}