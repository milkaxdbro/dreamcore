package ru.etc1337.mixins;

import net.minecraft.client.Keyboard;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.api.events.impl.input.EventInput;
import ru.etc1337.api.interfaces.QuickImports;

@Mixin(Keyboard.class)
public class KeyboardMixin implements QuickImports {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (mc.currentScreen != null || windowPointer != window.getHandle()) return;
        if (action == GLFW.GLFW_PRESS) {
            new EventInput(key, scanCode, false).call();
        } else if (action == GLFW.GLFW_RELEASE) {
            new EventInput(key, scanCode, true).call();
        }
    }
}
