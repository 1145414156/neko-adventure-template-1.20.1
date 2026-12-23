package com.nekoadventure.impl.block.specialroomblock;

import com.nekoadventure.api.block.specialroomblock.AbstractTreasureRoomBlock;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.other.ItemBaseBlockEntity;
import com.nekoadventure.impl.block.other.ItemBaseBlock;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class TreasureRoomBlock extends AbstractTreasureRoomBlock {
    public TreasureRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected BlockState getItemBaseBlockState(boolean independence) {
        return ModBlocks.ITEM_BASE_BLOCK.getDefaultState().with(ItemBaseBlock.INDEPENDENCE, independence);
    }

    @Override
    protected void generateItemForBase(ServerWorld world, BlockPos basePos,
                                       int common, int uncommon, int rare, int epic) {
        if (world.getBlockEntity(basePos) instanceof ItemBaseBlockEntity itemBaseBlockEntity) {
            itemBaseBlockEntity.generateAndSaveItem(world, this, common, uncommon, rare, epic);
        }
    }
}
