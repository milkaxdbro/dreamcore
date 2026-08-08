package ru.etc1337.mixins;

import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.api.events.impl.input.EventInput;
import ru.etc1337.api.interfaces.QuickImports;

@Mixin(Mouse.class)
public class MouseMixin implements QuickImports {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onKey(long windowPointer, int button, int action, int mods, CallbackInfo ci) {
        if (mc.currentScreen != null || windowPointer != window.getHandle()) return;
        new EventInput(button, button, action == GLFW.GLFW_RELEASE).call();
    }
}
