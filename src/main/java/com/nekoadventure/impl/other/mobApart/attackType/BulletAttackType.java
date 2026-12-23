package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.impl.entity.missile.MissileEntity;

public class BulletAttackType extends AttackType {
    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        bulletMovement(entity, speed);
    }
}
