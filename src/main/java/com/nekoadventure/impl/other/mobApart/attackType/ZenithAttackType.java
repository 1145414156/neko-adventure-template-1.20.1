package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;

public class ZenithAttackType extends EllipseAttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        ellipsoidMovement(entity, range, entity.getInitialPitch());
        followOwnerMovement(entity);
    }
}
