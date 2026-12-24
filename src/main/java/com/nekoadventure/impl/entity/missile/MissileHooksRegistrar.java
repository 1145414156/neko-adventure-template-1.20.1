package com.nekoadventure.impl.entity.missile;

import com.nekoadventure.api.entity.missile.MissileHooks;
import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import net.minecraft.entity.player.PlayerEntity;

import java.util.List;

/**
 * 把主模组专属的弹幕行为（纸盒攻击道具的附加效果、子弹偏转）通过 API 钩子接入弹幕基类，
 * 避免 API 层直接引用 impl 层。
 */
public final class MissileHooksRegistrar {

    private static boolean registered;

    private MissileHooksRegistrar() {
    }

    public static synchronized void ensureRegistered() {
        if (registered) {
            return;
        }
        registered = true;
        AttackTypes.ensureBuiltinRegistered();

        MissileHooks.registerServerTickEffect(missile -> {
            if (missile instanceof MissileEntity implMissile && missile.getOwner() instanceof PlayerEntity player) {
                NekoPackageItem.applyOffAttackTypeItem(player, implMissile, player.getYaw());
            }
        });

        MissileHooks.setBulletYawProvider((missile, player) -> {
            if (!(missile instanceof MissileEntity)) {
                return null;
            }
            if (!NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                return null;
            }
            List<AbstractNekoItem> attackItems = NekoPackageItem.getNekoItems(
                    NekoPackageItemToolsManager.getNekoPackage(player), true, 0);
            int count = 0;
            float addYaw = missile.getInitialYaw();
            int alive = missile.age - 1;
            for (int l = attackItems.size() - 1; l >= 0; l--) {
                AbstractNekoItem attackItem = attackItems.get(l);
                if (attackItem.getCalculateYaw(alive, missile.getTime()) != 114514) {
                    addYaw += (attackItem.getCalculateYaw(alive, missile.getTime()));
                    count++;
                    if (count >= 3) {
                        return addYaw;
                    }
                }
            }
            return null;
        });
    }
}
