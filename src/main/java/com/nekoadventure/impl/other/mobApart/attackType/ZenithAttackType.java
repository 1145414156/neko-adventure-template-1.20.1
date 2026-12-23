package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.impl.entity.missile.MissileEntity;

public class ZenithAttackType extends EllipseAttackType {
    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        ellipsoidMovement(entity, range, entity.getInitialPitch());
        followOwnerMovement(entity);
    }
}
