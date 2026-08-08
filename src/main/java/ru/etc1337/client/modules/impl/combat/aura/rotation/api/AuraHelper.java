package ru.etc1337.client.modules.impl.combat.aura.rotation.api;

import lombok.Getter;
import lombok.Setter;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.BlockPos;
import ru.etc1337.Client;
import ru.etc1337.api.events.impl.game.EventTick;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.api.util.game.PlayerUtility;
import ru.etc1337.api.util.game.TimerUtility;
import ru.etc1337.client.modules.impl.combat.Aura;
import ru.etc1337.client.modules.impl.movement.AutoSprint;

@Getter @Setter
public class AuraHelper implements QuickImports {
    public static AuraHelper INSTANCE;

    Aura killAura = Client.getInstance().getModuleManager().get(Aura.class);
    AutoSprint autoSprint = Client.getInstance().getModuleManager().get(AutoSprint.class);

    private final TimerUtility hitCooldown = new TimerUtility();
    private final TimerUtility legitSprintTimer = new TimerUtility();

    @Getter
    private boolean wasSprinting = false;
    private SprintReset sprintReset;

    public AuraHelper() {
        INSTANCE = this;
    }

    @EventHandler
    public void onTick(EventTick eventTick) {
        if (!killAura.sprint.is(0)) {
            autoSprint.setAuraStop(true);
            return;
        }

        LivingEntity target = killAura.getTarget();

        if (target == null || !killAura.isEnabled() || !killAura.onlyCriticals.isEnabled() || !killAura.lookingAtTarget || !killAura.distanceCheck() || target.hurtTime > 1) {
            autoSprint.setAuraStop(true);
            return;
        }

        double verticalDistance = -1;
        BlockPos playerPos = mc.player.getBlockPos();

        for (int i = 0; i <= mc.player.getBlockY(); i++) {
            BlockPos checkPos = playerPos.down(i);
            BlockState state = mc.world.getBlockState(checkPos);

            if (!state.isAir() && state.isSolid()) {
                verticalDistance = mc.player.getY() - (checkPos.getY() + 1);
                break;
            }
        }

        boolean cancel = shouldCancelCrit();
        boolean cond = cancel ? verticalDistance > 0 : verticalDistance >= 0; // useless если честно, разницы заметной почти нет
        boolean shouldCancel = (cond || cancel ||
                (killAura.spaceOnly.isEnabled() && !mc.options.jumpKey.isPressed() && mc.player.isOnGround()))
                && mc.player.getAttackCooldownProgress(0.5f) >= 0.8f;

        if (shouldCancel) {
            autoSprint.setAuraStop(false);
            mc.player.setSprinting(false);
        } else {
            autoSprint.setAuraStop(true);
        }
    }
    public boolean shouldCancelCrit() {
        if (mc.player == null) return false;
        return mc.player.isSubmergedInWater()
                || mc.player.isInLava()
                || PlayerUtility.isCollide(Blocks.COBWEB) || PlayerUtility.isCollide(Blocks.SWEET_BERRY_BUSH)
                || mc.player.isClimbing()
                || mc.player.getAbilities().flying
                || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                || mc.player.hasStatusEffect(StatusEffects.LEVITATION)
                || mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING);
    }

    public boolean isValidFallState() {
        return mc.player.fallDistance > getFallDistance();
    }

    private boolean isAttackReady() {
        float attackStrength = mc.player.getAttackCooldownProgress(0.5F);
        float attackDelay = 0.9F;
        return attackStrength > attackDelay;
    }

    private float getFallDistance() {
        return 0;
    }

    public boolean canHit(boolean onlyCrit, boolean onlySpace, boolean isCrit) {
        if (!isAttackReady()) return false;
        if (shouldCancelCrit()) return true;
        if (onlySpace && !mc.options.jumpKey.isPressed() && mc.player.isOnGround()) return true;

        return !onlyCrit || isCrit;
    }



    private boolean tryBreakShield(LivingEntity entity) {
/*        if (entity instanceof PlayerEntity player && player.isHandActive() && player.getActiveItemStack().getItem() instanceof ShieldItem) {
            Optional<Integer> axeSlot = findAxeInInventory();
            if (axeSlot.isPresent()) {
                int axeIndex = axeSlot.get();
                mc.player.connection.sendPacket(new CHeldItemChangePacket(axeIndex));
                mc.playerController.attackEntity(mc.player, player);
                mc.player.connection.sendPacket(new CAnimateHandPacket(Hand.MAIN_HAND));
                mc.player.connection.sendPacket(new CHeldItemChangePacket(mc.player.inventory.currentItem));
                return true;
            }
        }*/
        return false;
    }

    public void upHitCooldown() {
        hitCooldown.reset();
    }

    public boolean preHit(LivingEntity entity, SprintReset sprintReset, boolean breakShield) {
        if (breakShield && tryBreakShield(entity)) {
            upHitCooldown();
            return false;
        }

        if (entity.hurtTime > 0) return false; // не уверен в этой строчке (hurtTime)

        this.sprintReset = sprintReset;

        if (mc.player.isSprinting()) {
            if (this.sprintReset.equals(SprintReset.LEGIT)) {
                wasSprinting = mc.player.isSprinting();
                return false;
            }

            if (this.sprintReset.equals(SprintReset.PACKET)) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.player.setSprinting(false);
                wasSprinting = true;
            }
        }

        return true;
    }

    public boolean postHit() {
        if (wasSprinting) {
            if (sprintReset == SprintReset.PACKET) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));

                mc.player.setSprinting(true);
            }
            wasSprinting = false;
        }


        return true;
    }

    public enum SprintReset {
        NONE,
        PACKET,
        LEGIT
    }
}