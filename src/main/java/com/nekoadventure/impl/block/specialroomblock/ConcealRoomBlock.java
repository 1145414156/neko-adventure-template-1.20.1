package com.nekoadventure.impl.block.specialroomblock;

import com.nekoadventure.api.block.specialroomblock.AbstractConcealRoomBlock;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.other.ItemBaseBlockEntity;
import com.nekoadventure.impl.other.itemApart.SpawnRandomNekoItems;
import net.minecraft.block.Block;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class ConcealRoomBlock extends AbstractConcealRoomBlock {
    public ConcealRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected Block getItemBaseBlock() {
        return ModBlocks.ITEM_BASE_BLOCK;
    }

    @Override
    protected void generateItemForBase(ServerWorld world, BlockPos basePos,
                                       int common, int uncommon, int rare, int epic) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            SpawnRandomNekoItems randomNekoItems = new SpawnRandomNekoItems();
            itemBaseBlockEntity.setItem(randomNekoItems.summonRandomItemFromPool(
                    world, this, common, uncommon, rare, epic));
        }
    }
}
