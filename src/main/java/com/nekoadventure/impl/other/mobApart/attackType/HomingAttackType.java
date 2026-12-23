package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.impl.entity.missile.MissileEntity;
import net.minecraft.entity.LivingEntity;

public class HomingAttackType extends AttackType {
    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        LivingEntity nearest = findNearestTarget(entity, 8);
        if (nearest != null) {
            entity.teleport(nearest.getX(), nearest.getY(), nearest.getZ());
        }
        lazyMovement(entity);
    }
}
