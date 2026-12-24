package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.api.item.nekoItem.functionItem.AbstractNekoFunctionItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

public class Adrenaline extends AbstractNekoFunctionItem {
    private static final String LOW_HEALTH_KEY = "lowHealth";
    private static final String SESSION_KEY = "session";

    public Adrenaline(Settings settings) {
        super(settings);
        text = Text.of("生命低于1/2时，+0.2力量乘区，+0.5速度，+0.3射速乘区");
    }

    @Override
    public void applyTickFunction(PlayerEntity player, ItemStack stack) {
        if (player.getWorld().isClient()) return;
        if (!NekoPackageItemToolsManager.isCanUseNekoPackage(player)) return;
        NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
        boolean lowHealth = player.getHealth() <= player.getMaxHealth() / 2;
        NbtCompound nbt = stack.getOrCreateNbt();
        long session = NekoPackageDataManager.getOrCreate(player).sessionId;
        boolean stateValid = nbt.getLong(SESSION_KEY) == session;
        boolean applied = stateValid && nbt.getBoolean(LOW_HEALTH_KEY);
        if (stateValid && lowHealth == applied) return;
        if (lowHealth) {
            nekoPackage.addOtherData(player, new double[]{0, 0.5, 0, 0, 0, 0.2, 0.3});
        } else if (applied) {
            nekoPackage.addOtherData(player, new double[]{0, -0.5, 0, 0, 0, -0.2, -0.3});
        }
        nbt.putLong(SESSION_KEY, session);
        nbt.putBoolean(LOW_HEALTH_KEY, lowHealth);
        stack.setNbt(nbt);
    }
}
