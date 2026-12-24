package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.api.item.soulItem.AbstractSoulItem;
import com.nekoadventure.impl.block.blockentity.other.ItemBaseBlockEntity;
import com.nekoadventure.impl.block.other.ItemBaseBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DiscountSoul extends AbstractSoulItem {

    private static final int SEARCH_RANGE = 5;

    public DiscountSoul(Settings settings, int maxCharge) {
        super(settings, maxCharge);
        text = Text.of("使用时，将最近的\"道具底座\"的价格减半");
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        if (world.isClient) {
            return false;
        }
        ItemBaseBlockEntity nearest = findNearestItemBase(world, player);
        if (nearest == null) {
            return false;
        }
        int oldPrice = nearest.getRequiredCoins();
        if (oldPrice <= 0) {
            return false;
        }
        nearest.setRequiredCoins(oldPrice / 2);
        nearest.markDirty();
        if (world instanceof ServerWorld serverWorld) {
            BlockPos pos = nearest.getPos();
            serverWorld.updateListeners(pos, nearest.getCachedState(), nearest.getCachedState(), 3);
        }
        return true;
    }

    private ItemBaseBlockEntity findNearestItemBase(World world, PlayerEntity player) {
        BlockPos center = player.getBlockPos();
        ItemBaseBlockEntity nearest = null;
        double nearestDistSq = Double.MAX_VALUE;

        for (int i = -SEARCH_RANGE; i <= SEARCH_RANGE; i++) {
            for (int j = -SEARCH_RANGE; j <= SEARCH_RANGE; j++) {
                for (int k = -SEARCH_RANGE; k <= SEARCH_RANGE; k++) {
                    BlockPos pos = center.add(i, j, k);

                    BlockState state = world.getBlockState(pos);
                    if (!(state.getBlock() instanceof ItemBaseBlock)) {
                        continue;
                    }
                    BlockEntity be = world.getBlockEntity(pos);
                    if (!(be instanceof ItemBaseBlockEntity itemBase)) {
                        continue;
                    }
                    if (itemBase.getRequiredCoins() <= 0) {
                        continue;
                    }
                    double distSq = center.getSquaredDistance(pos);
                    if (distSq < nearestDistSq) {
                        nearestDistSq = distSq;
                        nearest = itemBase;
                    }
                }
            }
        }
        return nearest;
    }
}