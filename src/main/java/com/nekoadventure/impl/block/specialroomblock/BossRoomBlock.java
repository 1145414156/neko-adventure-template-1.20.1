package com.nekoadventure.impl.block.specialroomblock;

import com.nekoadventure.api.block.specialroomblock.AbstractBossRoomBlock;
import com.nekoadventure.impl.block.ModBlocks;
import net.minecraft.block.Block;

public class BossRoomBlock extends AbstractBossRoomBlock {
    public BossRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected Block getNextLevelBlock() {
        return ModBlocks.TP_NEXT_LEVEL_BLOCK;
    }
}
