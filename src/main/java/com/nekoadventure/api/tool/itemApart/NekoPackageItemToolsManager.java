package com.nekoadventure.api.tool.itemApart;

import com.nekoadventure.api.item.other.AbstractNekoPackageItem;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

//纸箱的对应方法类
public final class NekoPackageItemToolsManager {

    //这个方法是检测纸盒是否在对应位置的统一调度
    public static boolean isCanUseNekoPackage(PlayerEntity player){
        ItemStack nekoPackageStack =getNekoPackage(player);
        return nekoPackageStack.getItem() instanceof AbstractNekoPackageItem;
    }
    //这个方法是用来获取纸盒的统一调度
    public static ItemStack getNekoPackage(PlayerEntity player) {
        return player.getOffHandStack();
    }

    //给纸盒记录所属迷宫世界的id（带命名空间）
    public static void setBelongMaze(ItemStack stack, Identifier mazeId) {
        stack.getOrCreateNbt().putString(NekoPackageItem.BELONG_MAZE_KEY, mazeId.toString());
    }

    public static @Nullable Identifier getBelongMaze(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) {
            return null;
        }
        String mazeId = nbt.getString(NekoPackageItem.BELONG_MAZE_KEY);
        if (mazeId.isEmpty()) {
            return null;
        }
        return Identifier.tryParse(mazeId);
    }

    //这个方法是创建记录当前迷宫id的纸盒
    public static ItemStack createMazePackage(Identifier mazeId) {
        ItemStack stack = new ItemStack(ModItems.NEKO_PACKAGE);
        setBelongMaze(stack, mazeId);
        return stack;
    }

    //检测纸箱是否完成冷却
    public static boolean isUnFinishedNekoPackageCooldown(PlayerEntity player) {
        Item nekoPackageStack = getNekoPackage(player).getItem();
        return player.getItemCooldownManager().isCoolingDown(nekoPackageStack);
    }
}
