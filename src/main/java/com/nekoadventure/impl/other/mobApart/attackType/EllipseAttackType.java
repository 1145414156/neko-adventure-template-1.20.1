package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.util.math.Vec3d;

public class EllipseAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        ellipsoidMovement(entity, range, 0.0f);
    }

    protected void ellipsoidMovement(AbstractMissileEntity entity, double range, float trackPitch) {
        int time = entity.getTime();
        int t = entity.age - 1;
        double a = range / 2.0;
        double b = 3;
        double omega = 2 * Math.PI / time;
        boolean isLeft = entity.getFlag() < 11;
        double lateralSign = isLeft ? -1.0 : 1.0;
        float baseYaw = entity.getInitialYaw();
        double bYRad = Math.toRadians(baseYaw);
        double pRad = Math.toRadians(trackPitch);
        Vec3d forward = new Vec3d(-Math.sin(bYRad) * Math.cos(pRad), -Math.sin(pRad),
                Math.cos(bYRad) * Math.cos(pRad));
        Vec3d right = new Vec3d(-Math.cos(bYRad), 0, -Math.sin(bYRad));
        double theta = omega * t;
        double thetaNext = omega * (t + 1);
        Vec3d step = forward.multiply(-a * (Math.cos(thetaNext) - Math.cos(theta)))
                .add(right.multiply(b * lateralSign * (Math.sin(thetaNext) - Math.sin(theta))));

        Vec3d currentVelocity = entity.getVelocity();
        entity.addVelocity(
                step.x - currentVelocity.x,
                step.y - currentVelocity.y,
                step.z - currentVelocity.z
        );
        Vec3d tangent = forward.multiply(a * Math.sin(theta) * omega)
                .add(right.multiply(b * lateralSign * Math.cos(theta) * omega));
        float displayYaw = (float) Math.toDegrees(Math.atan2(-tangent.x, tangent.z));
        entity.setYaw(displayYaw);
    }
}
