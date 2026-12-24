package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;

public class GravityAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        gravityMovement(entity);
    }
}
