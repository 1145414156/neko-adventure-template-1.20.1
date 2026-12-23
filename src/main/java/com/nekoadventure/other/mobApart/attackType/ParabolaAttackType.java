package com.nekoadventure.other.mobApart.attackType;

import com.nekoadventure.entity.missile.MissileEntity;

public class ParabolaAttackType extends AttackType {
    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        bulletMovement(entity, speed);
        gravityMovement(entity);
    }
}
