package ru.etc1337.client.modules.impl.combat;

import lombok.Getter;
import lombok.Setter;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.joml.Vector2f;
import ru.etc1337.api.events.impl.game.*;
import ru.etc1337.api.settings.impl.BooleanSetting;
import ru.etc1337.api.settings.impl.ModeSetting;
import ru.etc1337.api.settings.impl.MultiModeSetting;
import ru.etc1337.api.settings.impl.SliderSetting;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.api.util.game.TimerUtility;
import ru.etc1337.api.util.math.MathUtility;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;
import ru.etc1337.client.modules.impl.combat.aura.TargetFinder;

import ru.etc1337.client.modules.impl.combat.aura.rotation.*;
import ru.etc1337.client.modules.impl.combat.aura.rotation.api.AuraHelper;
import ru.etc1337.client.modules.impl.combat.aura.rotation.api.Rotation;

@ModuleInfo(name = "Aura", category = ModuleCategory.COMBAT)
public class Aura extends Module {
    @Getter
    private LivingEntity target;
    @Getter
    @Setter
    private Vector2f rotationVector = new Vector2f(0, 0);

    public final ModeSetting rotation = new ModeSetting("Rotation", this, "Grim Simple", "Snap");

    // Main Settings
    private final MultiModeSetting targetType = new MultiModeSetting("Targets", this,
            "Players",
            "Mobs",
            "Animals",
            "Friends");

    public final ModeSetting sprint = new ModeSetting("Sprint Reset", this, "Default", "Rage");

    //private final ModeSetting moveFix = new ModeSetting("Коррекция", this, "Нет", "Свободная", "Сфокусированная", "Полная");

    @Getter
    private final SliderSetting maxDistance = new SliderSetting("Дистанция", this,
            3.05F, 2.5F, 6.0F, 0.01F);
    @Getter
    private final SliderSetting maxPreDistance = new SliderSetting("Дистанция наводки", this,
            0.3F, 0.0F, 6, 0.1F);

    private final BooleanSetting breakShield = new BooleanSetting("Ломать Щит", this);

    public final BooleanSetting onlyCriticals = new BooleanSetting("Бить критами", this);
    public final BooleanSetting spaceOnly = new BooleanSetting("Умные криты", this).setVisible(() -> onlyCriticals.isEnabled());

    private float snapTicks;
    private boolean hasResetRotation = true;
    private boolean hasTarget = false;
    public boolean lookingAtTarget = false;
    public boolean isFalling = false;


    @Getter
    private final Rotation simpleRotation = new SimpleRotation();

    @EventHandler
    public void onTick(EventTick eventTick) {
        if (mc.player == null || mc.world == null) {
            isFalling = false;
            return;
        }
        isFalling = AuraHelper.INSTANCE.isValidFallState();
    }

    @EventHandler
    public void onUpdate(EventUpdate eventTick) {
        target = updateTarget();
        if (target != null) {
            updateAttack();
            hasResetRotation = false;
            hasTarget = true;
        } else {
            if (!hasResetRotation) {
                this.rotationVector = new Vector2f(mc.player.getYaw(), mc.player.getPitch());
                lookingAtTarget = false;
                hasResetRotation = true;
            }
            hasTarget = false;
        }
    }

    @EventHandler
    public void onTrace(EventTrace e) {
        if (target != null && mc.player != null && mc.world != null) {
            e.setYaw(rotationVector.x);
            e.setPitch(rotationVector.y);
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMotion(EventMotion e) {
        if (target != null && mc.player != null && mc.world != null) {
            e.setYaw(rotationVector.x);
            e.setPitch(rotationVector.y);
        }
    }

    @EventHandler
    public void onRotationVector(EventRotationVector e) {
        if (target != null && mc.player != null && mc.world != null) {
            e.setYaw(rotationVector.x);
            e.setPitch(rotationVector.y);
        }
    }

    @EventHandler
    public void onJump(EventJump e) {
        if (target != null && mc.player != null && mc.world != null) {
            e.setYaw(rotationVector.x);
        }
    }

    private void updateAttack() {
        final AuraHelper auraHelper = AuraHelper.INSTANCE;
        boolean isFalling = auraHelper.canHit(onlyCriticals.isEnabled(), spaceOnly.isEnabled(), this.isFalling);
        boolean isElytraFlying = mc.player.isGliding();

        if (rotation.is(1) && !isElytraFlying) {
            if (isFalling) {
                attackTarget(auraHelper);
                snapTicks = 2;
            }

            if (snapTicks > 0 && this.target.distanceTo(mc.player) < this.getMaxDistance()) {
                updateRotations(false);
                snapTicks--;
            } else {
                this.rotationVector = new Vector2f(mc.player.getYaw(), mc.player.getPitch());
            }
        } else if (!rotation.is(1) || isElytraFlying) {
            if (isFalling) {
                attackTarget(auraHelper);
            }
            updateRotations(false);
        }
    }


    private void updateRotations(boolean eventTick) {
        rotation().update(target);

        rotationVector = rotation().rotation;


        lookingAtTarget = true;
    }

    private Rotation rotation() {
        return simpleRotation;
    }

    private boolean canHit(AuraHelper auraHelper) {
        if (!lookingAtTarget) return false;
        if (!distanceCheck()) return false;
        return auraHelper.preHit(target, sprint.is(0) ? AuraHelper.SprintReset.LEGIT : AuraHelper.SprintReset.PACKET, breakShield.isEnabled());
    }

    public boolean distanceCheck() {
        if (target == null) return false;

        if (target.distanceTo(mc.player) > getMaxDistance()) {
            return false;
        }
        return true;
    }

    private void attackTarget(AuraHelper auraHelper) {
        if (!canHit(auraHelper)) return;
        updateRotations(true);
        auraHelper.upHitCooldown();

        mc.interactionManager.attackEntity(mc.player, this.target);
        mc.player.swingHand(Hand.MAIN_HAND);
        auraHelper.postHit();
        rotation().attacked();
    }

    private float getPreDistance() {
        return maxPreDistance.getValue();
    }

    private LivingEntity updateTarget() {
        TargetFinder.EntityFilter filter = new TargetFinder.EntityFilter(targetType);
        if (mc.world != null) TargetFinder.searchTargets(mc.world.getEntities(), getMaxDistance() + this.getPreDistance());
        TargetFinder.validateTarget(filter::isValid);
        return TargetFinder.currentTarget;
    }

    public float getMaxDistance() {
        return maxDistance.getValue();
    }

    @Override
    public void onEnable() {
        lookingAtTarget = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        lookingAtTarget = false;
        isFalling = false;

        TargetFinder.releaseTarget();
        target = null;

        super.onDisable();
    }

}