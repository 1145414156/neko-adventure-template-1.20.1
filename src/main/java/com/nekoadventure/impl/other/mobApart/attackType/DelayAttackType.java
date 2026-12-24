package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class DelayAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        lazyMovement(entity);
        int aliveDuration = entity.age - 1;
        int halfTime = entity.getTime() / 2;
        if (aliveDuration == halfTime) {
            if (entity.getOwner() != null) {
                LivingEntity markedEntity = findNearestTarget(entity, range);
                entity.setMarkedEntity(markedEntity);
                if (markedEntity != null) {
                    Vec3d direction = markedEntity.getEyePos().subtract(entity.getPos()).normalize();
                    double yaw = Math.toDegrees(Math.atan2(-direction.x, direction.z));
                    double pitch = Math.toDegrees(Math.atan2(-direction.y,
                            Math.sqrt(direction.x * direction.x + direction.z * direction.z)));
                    entity.setYaw((float) yaw);
                    entity.setPitch((float) pitch);
                } else {
                    entity.remove(Entity.RemovalReason.DISCARDED);
                }
            }
        } else if (aliveDuration >= halfTime + 1) {
            LivingEntity markedEntity = entity.getMarkedEntity();
            if (markedEntity != null) {
                Vec3d direction = Vec3d.fromPolar(entity.getPitch(), entity.getYaw()).normalize();
                Vec3d desiredVelocity = direction.multiply(speed * 2.5);
                Vec3d velocityDelta = desiredVelocity.subtract(entity.getVelocity());
                entity.addVelocity(velocityDelta.x, velocityDelta.y, velocityDelta.z);
            }
        }
    }
}
