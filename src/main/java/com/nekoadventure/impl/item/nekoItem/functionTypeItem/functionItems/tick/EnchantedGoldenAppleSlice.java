package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.AbstractNekoFunctionItem;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class EnchantedGoldenAppleSlice extends AbstractNekoFunctionItem {
    public EnchantedGoldenAppleSlice(Settings settings) {
        super(settings);
        text= Text.of("自身获得生命恢复1效果");
    }

    @Override
    public void applyTickFunction(PlayerEntity player) {
        if (player.getWorld().isClient()) return;
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.REGENERATION,
                20,
                0,
                true,
                false,
                false
        ));
    }
}
