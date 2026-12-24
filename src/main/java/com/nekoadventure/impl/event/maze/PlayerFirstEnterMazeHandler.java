package com.nekoadventure.impl.event.maze;

import com.nekoadventure.api.event.maze.AbstractPlayerFirstEnterMazeHandler;
import com.nekoadventure.api.tool.mazeApart.MazeBuilder;
import com.nekoadventure.api.tool.mazeApart.MazeStructureBuilder;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.maze.MazeStructureBlock;
import com.nekoadventure.impl.other.mazeapart.MazeBuilderImpl;
import com.nekoadventure.impl.other.mazeapart.MazeStructureBuilderImpl;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 本模组对迷宫首次进入处理器的实现：提供具体的方块、构建器与结构方块处理逻辑 */
public class PlayerFirstEnterMazeHandler extends AbstractPlayerFirstEnterMazeHandler {

    public static final PlayerFirstEnterMazeHandler INSTANCE = new PlayerFirstEnterMazeHandler();

    @Override
    public MazeBuilder createMazeBuilder() {
        return new MazeBuilderImpl();
    }

    @Override
    public MazeStructureBuilder createMazeStructureBuilder() {
        return new MazeStructureBuilderImpl();
    }

    @Override
    protected Block getMazeBlock() {
        return ModBlocks.MAZE_BLOCK;
    }

    @Override
    protected Block getMazeStructureBlock() {
        return ModBlocks.MAZE_STRUCTURE_BLOCK;
    }

    @Override
    protected void applyMazeStructureBlock(World world, BlockPos pos) {
        if (world.getBlockState(pos).getBlock() instanceof MazeStructureBlock mazeStructureBlock) {
            mazeStructureBlock.apply(world, pos);
        }
    }
}
