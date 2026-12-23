package com.nekoadventure.api.block.specialroomblock;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public abstract class AbstractConcealRoomBlock extends AbstractRoomBlock {
    public AbstractConcealRoomBlock(Settings settings) {
        super(settings);
        setItemProbabilities(35, 30, 20, 15);
    }

    /** 在指定物品底座上按概率生成并存放一个道具 */
    protected abstract void generateItemForBase(ServerWorld world, BlockPos basePos,
                                                int common, int uncommon, int rare, int epic);

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {
        List<BlockPos> itemBases=scanItemBase(player.getWorld(),pos);
        putSoulItem(itemBases,player.getWorld());
    }

    private void putSoulItem(List<BlockPos> itemBases,World world){
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        int[] probabilities = getItemProbabilities();
        for (BlockPos pos : itemBases) {
            generateItemForBase(serverWorld, pos,
                    probabilities[0], probabilities[1], probabilities[2], probabilities[3]);
        }
    }
}
