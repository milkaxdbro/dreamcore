package ru.etc1337.mixins;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.api.events.impl.render.EventRender2D;
import ru.etc1337.api.interfaces.QuickImports;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin implements QuickImports {

    @Inject(method = "render", at = @At("RETURN"))
    public void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        blur.setup();
        new EventRender2D(context, tickCounter.getTickDelta(false)).call();
    }
}
