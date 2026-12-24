package com.nekoadventure.impl.event.item;

import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

//这里是所有受伤类道具的统一触发入口，玩家受伤时调用纸盒内道具的受伤效果
public class NekoPackageDamagedHandler {
    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof PlayerEntity player)) {
                return true;
            }
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                if (NekoPackageItem.applyFunction(NekoPackageItemToolsManager.getNekoPackage(player), player, 2)) {
                    player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_BIG_FALL,
                            SoundCategory.PLAYERS, 1.0F, 0.9F);
                    return false;
                }
            }
            return true;
        });
    }
}
