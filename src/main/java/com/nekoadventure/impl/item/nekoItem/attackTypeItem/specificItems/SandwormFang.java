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

public class SandwormFang extends AbstractNekoSpecificItem {
    private static final String STATE_KEY = "strengthState";
    private static final int MAX_STRENGTH_STATE = 1000;
    private static final int STRENGTH_PER_HIT_STATE = 50;

    public SandwormFang(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier, boolean isSpecific) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier, isSpecific);
    }

    @Override
    public void applySpecificItem(PlayerEntity player, LivingEntity target, ItemStack stack) {
        if (player.getWorld().isClient) return;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackageItem = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            NbtCompound nbt = stack.getOrCreateNbt();
            int current = nbt.getInt(STATE_KEY);
            int gained = Math.min(STRENGTH_PER_HIT_STATE, MAX_STRENGTH_STATE - current);
            if (gained <= 0) return;
            nbt.putInt(STATE_KEY, current + gained);
            stack.setNbt(nbt);
            nekoPackageItem.addTickData(player, new double[]{0, 0, gained / 100.0, 0, 0, 0, 0});
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("    造成伤害时，增加自身0.5\"力量\"(上限为10)");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
        }
    }

    @Override
    public void calculateOnTick(PlayerEntity player, ItemStack stack) {
        if (player.getWorld().isClient) return;
        NbtCompound nbt = stack.getOrCreateNbt();
        int current = nbt.getInt(STATE_KEY);
        if (current <= 0) return;
        nbt.putInt(STATE_KEY, Math.max(current - 1, 0));
        stack.setNbt(nbt);
    }
}
