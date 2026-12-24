package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.util.math.Vec3d;

public class BoomerangAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        int aliveDuration = entity.age - 1;
        int maxDistanceDuration = (int) (range / speed / 2);
        double progress = (double) aliveDuration / maxDistanceDuration;
        double speedMultiplier = 1.0 - progress;
        Vec3d direction = Vec3d.fromPolar(entity.getPitch(), entity.getYaw()).normalize();
        double currentSpeed = speed * speedMultiplier;
        Vec3d targetVelocity = direction.multiply(currentSpeed);
        Vec3d currentVelocity = entity.getVelocity();
        Vec3d velocityDelta = targetVelocity.subtract(currentVelocity);
        entity.addVelocity(velocityDelta.x, velocityDelta.y, velocityDelta.z);
    }
}
