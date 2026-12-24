package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class JoyeuseAttackType extends DelayAttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        super.executeMovement(entity, range, speed);
        if (entity.age - 1 < entity.getTime() / 2) {
            Entity owner = entity.getOwner();
            if (owner == null) return;
            double yawRad = Math.toRadians(owner.getYaw());
            Vec3d forwardH = new Vec3d(-Math.sin(yawRad), 0, Math.cos(yawRad));
            Vec3d rightH = new Vec3d(-forwardH.z, 0, forwardH.x);
            int flag = MathHelper.clamp(entity.getFlag(), 0, 5);
            double spacing = 1.0;
            Vec3d center = owner.getEyePos();
            double lateral = (flag - 2.5) * spacing;
            Vec3d target = center.add(rightH.multiply(lateral));
            entity.setPosition(target.x, target.y, target.z);
            entity.setYaw(owner.getYaw());
            entity.setPitch(owner.getPitch());
        }
    }
}
