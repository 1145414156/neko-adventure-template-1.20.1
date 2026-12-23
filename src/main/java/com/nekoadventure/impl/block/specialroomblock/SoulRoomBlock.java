package com.nekoadventure.impl.block.specialroomblock;

import com.nekoadventure.api.block.specialroomblock.AbstractSoulRoomBlock;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.other.ItemBaseBlockEntity;
import com.nekoadventure.impl.other.itemApart.SpawnRandomSoulItems;
import net.minecraft.block.Block;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class SoulRoomBlock extends AbstractSoulRoomBlock {
    public SoulRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected Block getItemBaseBlock() {
        return ModBlocks.ITEM_BASE_BLOCK;
    }

    @Override
    protected void placeSoulItemOnBase(ServerWorld world, BlockPos basePos) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            SpawnRandomSoulItems randomSoulItems = new SpawnRandomSoulItems();
            itemBaseBlockEntity.setItem(randomSoulItems.summonRandomSoulItem(world));
        }
    }
}
