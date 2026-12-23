package com.nekoadventure.impl.block.blockentity.maze;

import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import com.nekoadventure.api.block.blockentity.maze.AbstractStoredMobBlockEntity;

public class StoredMobBlockEntity extends AbstractStoredMobBlockEntity {

    public StoredMobBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.STORED_MOB_BLOCK_ENTITY, pos, state);
    }
}