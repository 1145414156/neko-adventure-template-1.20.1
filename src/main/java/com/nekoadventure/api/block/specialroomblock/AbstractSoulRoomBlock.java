package com.nekoadventure.api.block.specialroomblock;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public abstract class AbstractSoulRoomBlock extends AbstractRoomBlock {
    public AbstractSoulRoomBlock(Settings settings) {
        super(settings);
    }

    /** 在指定物品底座上随机生成并存放一个魂石 */
    protected abstract void placeSoulItemOnBase(ServerWorld world, BlockPos basePos);

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {
        List<BlockPos> itemBases = scanItemBase(player.getWorld(), pos);
        if (!(player.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        for (BlockPos base : itemBases) {
            placeSoulItemOnBase(serverWorld, base);
        }
    }
}
