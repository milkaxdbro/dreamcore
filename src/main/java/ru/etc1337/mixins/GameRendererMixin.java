package ru.etc1337.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.etc1337.Client;
import ru.etc1337.api.events.impl.render.EventRender3D;
import ru.etc1337.api.util.render.ProjectionUtility;
import ru.etc1337.client.modules.impl.visuals.AspectRatio;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Final
    @Shadow private MinecraftClient client;

    @Shadow
    private float zoom;

    @Shadow
    private float zoomX;

    @Shadow
    private float zoomY;

    @Shadow
    private float viewDistance;

    @Inject(method = "getBasicProjectionMatrix", at = @At("TAIL"), cancellable = true)
    public void getBasicProjectionMatrixHook(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        AspectRatio aspectRatio = Client.getInstance().getModuleManager().get(AspectRatio.class);
        if (!aspectRatio.isEnabled()) return;

        Matrix4f projectionMatrix = new Matrix4f().setPerspective(
                fovDegrees * (float) Math.PI / 180.0f,
                aspectRatio.getSliderSetting().getValue(),
                0.05f,
                viewDistance * 4.0f // getFarPlaneDistance calc
        );

        if (zoom != 1.0f) {
            Matrix4f zoomMatrix = new Matrix4f();
            zoomMatrix.translate(zoomX, -zoomY, 0.0f);
            zoomMatrix.scale(zoom, zoom, 1.0f);
            zoomMatrix.mul(projectionMatrix);
            cir.setReturnValue(zoomMatrix);
        } else {
            cir.setReturnValue(projectionMatrix);
        }
    }

    @Inject(method = "renderWorld", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode = Opcodes.GETFIELD, ordinal = 0))
    public void hookWorldRender(RenderTickCounter tickCounter, CallbackInfo ci, @Local(ordinal = 2) Matrix4f matrix4f) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.multiplyPositionMatrix(matrix4f);
        matrixStack.translate(client.getEntityRenderDispatcher().camera.getPos().negate());

        ProjectionUtility.lastProjMat = RenderSystem.getProjectionMatrix();
        ProjectionUtility.lastWorldSpaceMatrix = matrixStack.peek();

        new EventRender3D(matrixStack, tickCounter.getTickDelta(false)).call();
    }
}
