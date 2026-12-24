package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.api.item.soulItem.AbstractSoulItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class InstanceHealthSoul extends AbstractSoulItem {
    public InstanceHealthSoul(Settings settings, int maxCharge) {
        super(settings,maxCharge);
        text=Text.of("使用时，回复全部生命值");
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        // 满血时没有可回复的生命值，不消耗魂石
        if (player.getHealth() >= player.getMaxHealth()) {
            return false;
        }
        player.heal(player.getMaxHealth()-player.getHealth());
        return true;
    }

}
