package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.util.math.Vec3d;

public class SingularityHoldAttackType extends AttackType {
    @Override
    public boolean canPassThroughBlocks() {
        return true;
    }

    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        entity.setVelocity(Vec3d.ZERO);
        SingularityAttackType.singularPull(entity, range);
    }
}
