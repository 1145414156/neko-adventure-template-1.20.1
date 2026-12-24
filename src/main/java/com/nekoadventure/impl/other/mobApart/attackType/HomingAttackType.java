package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.entity.LivingEntity;

public class HomingAttackType extends AttackType {
    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        LivingEntity nearest = findNearestTarget(entity, 8);
        if (nearest != null) {
            entity.teleport(nearest.getX(), nearest.getY(), nearest.getZ());
        }
        lazyMovement(entity);
    }
}
