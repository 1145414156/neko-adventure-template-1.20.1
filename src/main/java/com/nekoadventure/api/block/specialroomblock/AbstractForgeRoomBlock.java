package com.nekoadventure.api.block.specialroomblock;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

public abstract class AbstractForgeRoomBlock extends AbstractRoomBlock {
    public AbstractForgeRoomBlock(Settings settings) {
        super(settings);
    }

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {

    }
}
