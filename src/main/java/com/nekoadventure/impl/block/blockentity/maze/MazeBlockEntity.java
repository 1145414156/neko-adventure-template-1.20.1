package com.nekoadventure.impl.block.blockentity.maze;

import com.nekoadventure.api.block.blockentity.maze.AbstractMazeBlockEntity;
import com.nekoadventure.api.tool.mazeapart.ClearRoomIssueRewardManager;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.impl.block.maze.MazeRoomStageBlock;
import com.nekoadventure.impl.effect.ModStatusEffects;
import com.nekoadventure.impl.other.mazeapart.ClearRoomIssueRewardManagerImpl;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class MazeBlockEntity extends AbstractMazeBlockEntity {

    public MazeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.MAZE_BLOCK, pos, state);
    }

    @Override
    protected List<StatusEffect> getCurseEffects() {
        return List.of(ModStatusEffects.MAZE_CURSE, ModStatusEffects.BOSS_FIGHT);
    }

    @Override
    protected BlockState getRoomStageState(int stage) {
        return ModBlocks.MAZE_ROOM_STAGE_BLOCK.getDefaultState()
                .with(MazeRoomStageBlock.MAZE_STAGE, stage);
    }

    @Override
    protected Block getMazeStructureBlock() {
        return ModBlocks.MAZE_STRUCTURE_BLOCK;
    }

    @Override
    protected ClearRoomIssueRewardManager createRewardManager() {
        return new ClearRoomIssueRewardManagerImpl();
    }
}