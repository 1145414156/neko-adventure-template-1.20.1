package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.impl.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//弹幕的运动逻辑基类，写自定义运动继承这个就行了
public abstract class AttackType {

    public abstract void executeMovement(MissileEntity entity, double range, double speed);
    protected void lazyMovement(MissileEntity entity) {
        entity.setVelocity(entity.getVelocity().add(0, 0.1, 0));
        entity.setVelocity(entity.getVelocity().add(0, -0.1, 0));
    }

    protected void followOwnerMovement(MissileEntity missile) {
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

    protected void bulletMovement(MissileEntity entity, double speed) {
        if (entity.getRealOwner() instanceof PlayerEntity player) {
            float initialYaw = entity.getInitialYaw();
            if (NekoPackageItem.isCanUseNekoPackage(player)) {
                List<AbstractNekoItem> attackItems = NekoPackageItem.getNekoItems(NekoPackageItem.getNekoPackage(player),
                        true, 0);
                int count = 0;
                float addYaw = initialYaw;
                int alive = entity.age - 1;
                for (int l = attackItems.size() - 1; l >= 0; l--) {
                    AbstractNekoItem attackItem = attackItems.get(l);
                    if (attackItem.getCalculateYaw(alive, entity.getTime()) != 114514) {
                        addYaw += (attackItem.getCalculateYaw(alive, entity.getTime()));
                        count++;
                        if (count >= 3) {
                            entity.setYaw(addYaw);
                            break;
                        }
                    }
                }

            }
        }
        Vec3d direction = Vec3d.fromPolar(entity.getPitch(), entity.getYaw()).normalize();
        Vec3d desiredVelocity = direction.multiply(speed);
        Vec3d velocityDelta = desiredVelocity.subtract(entity.getVelocity());
        entity.addVelocity(velocityDelta.x, velocityDelta.y, velocityDelta.z);
    }

    protected void gravityMovement(MissileEntity entity) {
        entity.addVelocity(0, -0.1, 0);
    }
    @Nullable
    protected LivingEntity findNearestTarget(MissileEntity entity, double range) {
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
    protected LivingEntity findRandomTarget(MissileEntity entity, double range) {
        List<LivingEntity> candidates = findTargets(entity, entity.getBoundingBox().expand(range));
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(entity.getWorld().getRandom().nextInt(candidates.size()));
    }
    protected List<LivingEntity> findTargets(MissileEntity entity, Box box) {
        return AttackTargetSelector.findTargets(entity, box);
    }

    protected boolean entityCollision(MissileEntity entity) {
        return entity.entityCheckCollision();
    }

    protected boolean blockCollision(MissileEntity entity) {
        return entity.blockCheckCollision();
    }
}
