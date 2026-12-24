package com.nekoadventure.impl.item.nekoItem.attackTypeItem.specificItems;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.item.nekoItem.attacktypeItem.AbstractNekoSpecificItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BrokenCrown extends AbstractNekoSpecificItem {
    private static final String LAST_TRIGGER_KEY = "lastTriggerTime";


    public BrokenCrown(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier, boolean isSpecific) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier, isSpecific);
    }

    @Override
    public void applySpecificItem(PlayerEntity player, LivingEntity target, ItemStack stack) {
        if (player.getWorld().isClient()) return;
        if (!NekoPackageItemToolsManager.isCanUseNekoPackage(player)) return;
        NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
        NbtCompound nbt = stack.getOrCreateNbt();
        long now = player.getWorld().getTime();
        if (now - nbt.getLong(LAST_TRIGGER_KEY) >= 100) {
            nekoPackage.addTickData(player, new double[]{0, 0, 0, 0, 0, 0.5, 0.5});
            nbt.putLong(LAST_TRIGGER_KEY, now);
            stack.setNbt(nbt);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("造成伤害时，增加自身0.5力量乘区与0.5射速乘区(每5秒触发一次)");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
        }
    }
}
