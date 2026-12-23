package com.nekoadventure.impl.other.mazeapart;

import com.nekoadventure.api.tool.mazeapart.MazeBuilder;
import com.nekoadventure.impl.block.ModBlocks;
import net.minecraft.block.Block;

public class MazeBuilderImpl extends MazeBuilder {

    @Override
    protected Block getStartRoomBlock() {
        return ModBlocks.START_ROOM_BLOCK;
    }

    @Override
    protected Block getMazeBlock() {
        return ModBlocks.MAZE_BLOCK;
    }
}
