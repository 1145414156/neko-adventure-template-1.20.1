package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.api.item.nekoItem.functionItem.AbstractNekoFunctionItem;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

public class LunchBox extends AbstractNekoFunctionItem {
    private static final String FOOD_COUNT_KEY = "foodCount";
    private static final String SESSION_KEY = "session";

    public LunchBox(Settings settings) {
        super(settings);
        text= Text.of("猫咪纸盒内每拥有一个\"食物类\"道具，额外+2.0生命");
    }

    @Override
    public void applyTickFunction(PlayerEntity player, ItemStack stack) {
        if (player.getWorld().isClient()) return;
        if (!NekoPackageItemToolsManager.isCanUseNekoPackage(player)) return;
        NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
        int haveFoodItem = NekoPackageItem.getNekoItems(NekoPackageItemToolsManager.getNekoPackage(player), true, 0).stream()
                .filter(Item::isFood)
                .toList()
                .size();
        NbtCompound nbt = stack.getOrCreateNbt();
        long session = NekoPackageDataManager.getOrCreate(player).sessionId;
        boolean stateValid = nbt.getLong(SESSION_KEY) == session;
        int lastFoodItem = stateValid ? nbt.getInt(FOOD_COUNT_KEY) : 0;
        if (stateValid && haveFoodItem == lastFoodItem) return;
        if (haveFoodItem != lastFoodItem) {
            nekoPackage.addOtherData(player, new double[]{(haveFoodItem - lastFoodItem) * 2, 0, 0, 0, 0, 0, 0});
        }
        nbt.putLong(SESSION_KEY, session);
        nbt.putInt(FOOD_COUNT_KEY, haveFoodItem);
        stack.setNbt(nbt);
    }
}
