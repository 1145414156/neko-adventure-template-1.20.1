package com.nekoadventure.impl.block.maze;

import com.nekoadventure.api.block.maze.AbstractTPNextLevelBlock;
import com.nekoadventure.api.event.maze.AbstractPlayerFirstEnterMazeHandler;
import com.nekoadventure.impl.event.maze.PlayerFirstEnterMazeHandler;

public class TPNextLevelBlock extends AbstractTPNextLevelBlock {

    public TPNextLevelBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected AbstractPlayerFirstEnterMazeHandler createMazeHandler() {
        return PlayerFirstEnterMazeHandler.INSTANCE;
    }
}
