package com.nekoadventure.impl.block.specialroomblock;

import com.nekoadventure.api.block.specialroomblock.AbstractShopRoomBlock;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.other.ItemBaseBlockEntity;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.other.itemApart.SpawnRandomSoulItems;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShopRoomBlock extends AbstractShopRoomBlock {
    public ShopRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected Block getItemBaseBlock() {
        return ModBlocks.ITEM_BASE_BLOCK;
    }

    @Override
    protected boolean isNekoItem(ItemStack stack) {
        return stack.getItem() instanceof AbstractNekoItem;
    }

    @Override
    protected void generateItemForBase(ServerWorld world, BlockPos basePos,
                                       int common, int uncommon, int rare, int epic) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            itemBaseBlockEntity.generateAndSaveItem(world, this, common, uncommon, rare, epic);
        }
    }

    @Override
    protected ItemStack getItemForBase(World world, BlockPos basePos) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            return itemBaseBlockEntity.getItem();
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected void setItemForBase(World world, BlockPos basePos, ItemStack stack) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            itemBaseBlockEntity.setItem(stack);
        }
    }

    @Override
    protected void setRequiredCoinsForBase(World world, BlockPos basePos, int coins) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            itemBaseBlockEntity.setRequiredCoins(coins);
        }
    }

    @Override
    protected ItemStack summonRandomSoulItem(World world) {
        return new SpawnRandomSoulItems().summonRandomSoulItem(world);
    }

    @Override
    protected ItemStack createBindingSoulSubstanceStack() {
        return ModItems.BINDING_SOUL_SUBSTANCE.getDefaultStack();
    }
}
