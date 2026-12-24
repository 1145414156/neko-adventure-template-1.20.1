package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.util.math.Vec3d;

public class BrimstoneAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        entity.setVelocity(Vec3d.ZERO);
        followOwnerMovement(entity);
    }
}
