package com.nekoadventure.other.mobApart.attackType;

import com.nekoadventure.entity.missile.MissileEntity;
import net.minecraft.util.math.Vec3d;

public class SingularityHoldAttackType extends AttackType {
    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        entity.setVelocity(Vec3d.ZERO);
        SingularityAttackType.singularPull(entity, range);
    }
}
