package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.api.item.soulItem.AbstractSoulItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class AttackSoul extends AbstractSoulItem {
    public AttackSoul(Settings settings, int maxCharge) {
        super(settings, maxCharge);
        text= Text.of("使用时，立刻触发一次攻击道具主攻击(如果条件允许)");
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)){
            NekoPackageItem.applyMainAttackTypeItem(player);
            return true;
        }
        // 副手没有攻击道具时无法生效，不消耗魂石
        return false;
    }
}
