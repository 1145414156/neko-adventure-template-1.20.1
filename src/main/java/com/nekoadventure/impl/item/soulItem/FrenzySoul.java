package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.api.item.soulItem.AbstractSoulItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class FrenzySoul extends AbstractSoulItem {
    public FrenzySoul(Settings settings, int maxCharge) {
        super(settings, maxCharge);
        text= Text.of("使用时，自身+3\"力量\"+3\"射速\"(随时间衰减)");
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)){
            NekoPackageItem nekoPackageItem = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            nekoPackageItem.addTickData(player,new double[]{0,0,3,3,0,0,0});
            return true;
        }
        // 副手没有攻击道具时无法生效，不消耗魂石
        return false;
    }
}
