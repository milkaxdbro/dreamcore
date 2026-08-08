package ru.etc1337.mixins;

import net.minecraft.block.*;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.etc1337.Client;
import ru.etc1337.api.events.impl.game.EventClickSlot;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.client.modules.impl.player.NoInteract;

@Mixin(value = ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin implements QuickImports {

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void interactBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> cir) {
        Block bs = mc.world.getBlockState(hitResult.getBlockPos()).getBlock();
        if (Client.getInstance().getModuleManager().get(NoInteract.class).isEnabled() && (bs == Blocks.CHEST || bs == Blocks.TRAPPED_CHEST || bs == Blocks.FURNACE || bs == Blocks.ANVIL || bs == Blocks.CRAFTING_TABLE || bs == Blocks.HOPPER || bs == Blocks.JUKEBOX || bs == Blocks.NOTE_BLOCK || bs == Blocks.ENDER_CHEST || bs == Blocks.DISPENSER || bs == Blocks.DROPPER || bs instanceof ShulkerBoxBlock || bs instanceof FenceBlock || bs instanceof FenceGateBlock || bs instanceof TrapdoorBlock)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    public void clickSlotHook(int syncId, int slotId, int button, SlotActionType actionType, PlayerEntity player, CallbackInfo ci) {
        if (mc.player == null || mc.world == null) return;
        if (new EventClickSlot(actionType, slotId, button, syncId).call().isCancelled()) ci.cancel();
    }
}
