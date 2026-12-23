package com.nekoadventure.impl.mixin.itemApart;

import com.nekoadventure.impl.effect.ModStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.MilkBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


//在获得迷宫诅咒和boss战
@Mixin(MilkBucketItem.class)
public class MixinMilkBucketItem {
    @Redirect(method = "finishUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;clearStatusEffects()Z"))
    private boolean disableClearStatusEffects(LivingEntity user) {
        return !user.hasStatusEffect(ModStatusEffects.MAZE_CURSE)&&!user.hasStatusEffect(ModStatusEffects.BOSS_FIGHT);
    }
}
