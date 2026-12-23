package com.nekoadventure.impl.item.nekoItem.attackTypeItem.specificItems;

import com.nekoadventure.impl.client.ShiftKeyHelper;
import com.nekoadventure.impl.item.nekoItem.attackTypeItem.AbstractNekoSpecificItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BrokenMask extends AbstractNekoSpecificItem {

    public BrokenMask(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier, boolean isSpecific) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier, isSpecific);
    }

    @Override
    public void applySpecificItem(PlayerEntity player, LivingEntity target) {
        float extraDamage = player.getMaxHealth() * 0.2f;
        target.damage(player.getDamageSources().mobAttack(player), extraDamage);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("造成伤害时，对目标额外造成自身最大生命值*0.1的伤害");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
        }
    }
}
