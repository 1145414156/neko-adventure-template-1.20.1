package com.nekoadventure.api.entity.missile.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.MissileHooks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//弹幕的运动逻辑基类，写自定义运动继承这个就行了
public abstract class AttackType {

    public abstract void executeMovement(AbstractMissileEntity entity, double range, double speed);

    /**
     * 是否完全无视方块碰撞（不判定命中，也不会被方块销毁）
     */
    public boolean canPassThroughBlocks() {
        return false;
    }

    /**
     * 撞击方块后是否不销毁弹幕（例如吸附型弹幕需要停下来继续生效）
     */
    public boolean survivesBlockCollision() {
        return false;
    }

    protected void lazyMovement(AbstractMissileEntity entity) {
        entity.setVelocity(entity.getVelocity().add(0, 0.1, 0));
        entity.setVelocity(entity.getVelocity().add(0, -0.1, 0));
    }

    protected void followOwnerMovement(AbstractMissileEntity missile) {
        if (missile.getOwner() == null) return;

        Vec3d currentOwnerPos = missile.getOwner().getPos();
        Vec3d lastOwnerPos = missile.getLastOwnerPos();

        if (lastOwnerPos != null) {
            Vec3d displacement = currentOwnerPos.subtract(lastOwnerPos);
            missile.addVelocity(displacement.x, displacement.y, displacement.z);
        }
        missile.setLastOwnerPos(currentOwnerPos);
        lazyMovement(missile);
    }

    protected void bulletMovement(AbstractMissileEntity entity, double speed) {
        if (entity.getRealOwner() instanceof PlayerEntity player) {
            //主模组（纸盒攻击道具）的偏转逻辑通过钩子注入，附属模组默认不偏转
            Float yawOverride = MissileHooks.getBulletYaw(entity, player);
            if (yawOverride != null) {
                entity.setYaw(yawOverride);
            }
        }
        Vec3d direction = Vec3d.fromPolar(entity.getPitch(), entity.getYaw()).normalize();
        Vec3d desiredVelocity = direction.multiply(speed);
        Vec3d velocityDelta = desiredVelocity.subtract(entity.getVelocity());
        entity.addVelocity(velocityDelta.x, velocityDelta.y, velocityDelta.z);
    }

    protected void gravityMovement(AbstractMissileEntity entity) {
        entity.addVelocity(0, -0.1, 0);
    }

    @Nullable
    protected LivingEntity findNearestTarget(AbstractMissileEntity entity, double range) {
        List<LivingEntity> candidates = findTargets(entity, entity.getBoundingBox().expand(range));
        LivingEntity nearest = null;
        double minSq = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double sq = entity.squaredDistanceTo(candidate);
            if (sq < minSq) {
                minSq = sq;
                nearest = candidate;
            }
        }
        return nearest;
    }

    @Nullable
    protected LivingEntity findRandomTarget(AbstractMissileEntity entity, double range) {
        List<LivingEntity> candidates = findTargets(entity, entity.getBoundingBox().expand(range));
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(entity.getWorld().getRandom().nextInt(candidates.size()));
    }

    protected List<LivingEntity> findTargets(AbstractMissileEntity entity, Box box) {
        return AttackTargetSelector.findTargets(entity, box);
    }

    protected boolean entityCollision(AbstractMissileEntity entity) {
        return entity.entityCheckCollision();
    }

    protected boolean blockCollision(AbstractMissileEntity entity) {
        return entity.blockCheckCollision();
    }
}
