package com.nekoadventure.impl.other.mobApart.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackTargetSelector;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class SingularityAttackType extends AttackType {
    @Override
    public boolean survivesBlockCollision() {
        return true;
    }

    @Override
    public void executeMovement(AbstractMissileEntity entity, double range, double speed) {
        if (blockCollision(entity) || entityCollision(entity)) {
            entity.setVelocity(Vec3d.ZERO);
            entity.setAttackType(AttackTypes.SINGULARITY_HOLD);
            singularPull(entity, range);
            return;
        }
        singularPull(entity, range);
        bulletMovement(entity, entity.getSpeed());
    }

    protected static void singularPull(AbstractMissileEntity entity, double range) {
        if (range <= 0) {
            return;
        }
        Vec3d center = entity.getBoundingBox().getCenter();
        List<LivingEntity> targets = AttackTargetSelector.findTargets(
                entity, entity.getBoundingBox().expand(Math.min(8, range)));
        for (LivingEntity target : targets) {
            Vec3d diff = center.subtract(target.getBoundingBox().getCenter());
            double distance = diff.length();
            if (distance < 0.01) {
                continue;
            }
            double strength = 0.04 + 0.15 * (1.0 - Math.min(distance / range, 1.0));
            Vec3d pull = diff.multiply(strength / distance);
            target.addVelocity(pull.x, pull.y, pull.z);
            target.velocityModified = true;
        }
    }
}
