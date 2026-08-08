package ru.etc1337.mixins;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.etc1337.api.events.impl.game.EventJump;
import ru.etc1337.api.events.impl.game.EventRotationVector;
import ru.etc1337.api.interfaces.QuickImports;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements QuickImports {

    @Shadow protected abstract float getJumpVelocity();

    @Redirect(method = "calcGlidingVelocity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getPitch()F"))
    private float modifySlidingPitch(LivingEntity instance) {
        if (instance == mc.player) {
            EventRotationVector event = new EventRotationVector(instance.getYaw(), instance.getPitch()).call();
            return event.getPitch();
        }
        return instance.getPitch();
    }

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void onJump(CallbackInfo ci) {
        if ((Object) this == mc.player) {

            float f = this.getJumpVelocity();
            float rotationYaw = mc.player.getYaw();

            EventJump event = new EventJump(f, rotationYaw).call();
            f = event.getMotion();
            rotationYaw = event.getYaw();

            if (event.isCancelled()) {
                ci.cancel();
                return;
            }

            if (!(f <= 1.0E-5F)) {
                Vec3d vec3d = mc.player.getVelocity();
                mc.player.setVelocity(vec3d.x, Math.max((double)f, vec3d.y), vec3d.z);
                if (mc.player.isSprinting()) {
                    float g = rotationYaw * ((float)Math.PI / 180F);
                    mc.player.addVelocityInternal(new Vec3d((double)(-MathHelper.sin(g)) * 0.2, (double)0.0F, (double)MathHelper.cos(g) * 0.2));
                }

                mc.player.velocityDirty = true;
            }
            ci.cancel();
        }
    }
}