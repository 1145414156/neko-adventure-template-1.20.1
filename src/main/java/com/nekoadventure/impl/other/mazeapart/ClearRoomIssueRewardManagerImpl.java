package com.nekoadventure.impl.other.mazeapart;

import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.api.tool.mazeApart.ClearRoomIssueRewardManager;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.api.item.soulItem.AbstractSoulItem;
import com.nekoadventure.api.tool.itemApart.SpawnRandomNekoItems;
import com.nekoadventure.api.tool.itemApart.SpawnRandomSoulItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ClearRoomIssueRewardManagerImpl extends ClearRoomIssueRewardManager {

    private final SpawnRandomNekoItems spawnRandomNekoItems = new SpawnRandomNekoItems();

    @Override
    protected boolean isSoulItem(ItemStack stack) {
        return stack.getItem() instanceof AbstractSoulItem;
    }

    @Override
    protected void chargeSoulItem(ItemStack stack, int amount) {
        if (stack.getItem() instanceof AbstractSoulItem soulItem) {
            soulItem.addCharged(stack, amount);
        }
    }

    @Override
    protected boolean hasBatteryInNekoPackage(PlayerEntity player) {
        if (!NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            return false;
        }
        ItemStack packageStack = NekoPackageItemToolsManager.getNekoPackage(player);
        if (!(packageStack.getItem() instanceof NekoPackageItem nekoPackage)) {
            return false;
        }
        return nekoPackage.isHaveNekoItem(packageStack, ModItems.BATTERY);
    }

    @Override
    protected ItemStack createBindingSoulSubstanceStack() {
        return ModItems.BINDING_SOUL_SUBSTANCE.getDefaultStack();
    }

    @Override
    protected ItemStack createCoinStack() {
        return ModItems.COIN.getDefaultStack();
    }

    @Override
    protected ItemStack summonRandomSoulItem(World world) {
        return new SpawnRandomSoulItems().summonRandomSoulItem(world);
    }

    @Override
    protected void rewardRandomAllPoolItem(ServerWorld world, PlayerEntity player) {
        ItemStack reward = spawnRandomNekoItems.summonRandomItemFromPool(
                world,
                null,
                spawnRandomNekoItems.ALL_POOL_PROBABILITIES_HEIGHT[0],
                spawnRandomNekoItems.ALL_POOL_PROBABILITIES_HEIGHT[1],
                spawnRandomNekoItems.ALL_POOL_PROBABILITIES_HEIGHT[2],
                spawnRandomNekoItems.ALL_POOL_PROBABILITIES_HEIGHT[3]);
        if (player != null && reward != null && !reward.isEmpty()) {
            player.giveItemStack(reward);
        }
    }
}
