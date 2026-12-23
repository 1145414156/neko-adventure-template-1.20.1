package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class StrengthSoul extends AbstractSoulItem{
    public StrengthSoul(Settings settings, int maxCharge) {
        super(settings, maxCharge);
        text= Text.of("使用时，给予玩家7点\"力量\"(随时间衰减)");
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        if (NekoPackageItem.isCanUseNekoPackage(player)){
            NekoPackageItem nekoPackageItem = (NekoPackageItem) NekoPackageItem.getNekoPackage(player).getItem();
            nekoPackageItem.addTickData(player,new double[]{0,0,7,0,0,0,0});
            return true;
        }
        return false;
    }
}
