package com.nekoadventure.impl.other.mazeapart;

import com.nekoadventure.api.tool.mazeapart.MazeStructureBuilder;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.api.block.specialroomblock.AbstractRoomBlock;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.item.soulItem.AbstractSoulItem;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MazeStructureBuilderImpl extends MazeStructureBuilder {

    @Override
    protected Block getGateBlock() {
        return ModBlocks.GATE_BLOCK;
    }

    @Override
    protected void placeRoomBlockOn(World world, BlockPos center) {
        if (world.getBlockState(center).getBlock() instanceof AbstractRoomBlock roomBlock) {
            roomBlock.placeOn(center,world.getPlayers().stream().findFirst().orElse(null));
        }
    }

    @Override
    protected boolean isCoin(ItemStack stack) {
        return stack.getItem() == ModItems.COIN;
    }

    @Override
    protected boolean isSoulItem(ItemStack stack) {
        return stack.getItem() instanceof AbstractSoulItem;
    }

    @Override
    protected boolean isNekoItem(ItemStack stack) {
        return stack.getItem() instanceof AbstractNekoItem;
    }
}
