package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.api.item.nekoItem.functionItem.AbstractNekoFunctionItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Objects;

public class Deceleration extends AbstractNekoFunctionItem {


    public Deceleration(Settings settings) {
        super(settings);
        text=Text.of("发射的弹幕持续获得向后方的加速度");
    }

    @Override
    public void applyTickFunction(PlayerEntity player) {
        if (player.getWorld().isClient()) return;
        double range = 4;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackageItem = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range = nekoPackageItem.getAttackRange(player);
        }
        double maxSpeed = 3.0;
        double accelPerTick = -0.2;
        List<MissileEntity> missileEntities = player.getWorld().getEntitiesByClass(
                MissileEntity.class,
                player.getBoundingBox().expand(range),
                e -> e.getOwner()!=null
                        && Objects.equals(e.getRealOwner(), player)
                        && e.getAttackType()!=null
                        && e.getAttackType() != AttackTypes.BRIMSTONE
                        && e.getAttackType() != AttackTypes.ZENITH
        );

        if (!missileEntities.isEmpty()) {
            for (MissileEntity missile : missileEntities) {
                Vec3d vel = missile.getVelocity();
                double speed = vel.length();
                if (speed < 1.0E-6 || speed >= maxSpeed) {
                    continue;
                }
                missile.addVelocity(vel.normalize().multiply(accelPerTick));
                missile.velocityModified = true;
            }
        }
    }
}
