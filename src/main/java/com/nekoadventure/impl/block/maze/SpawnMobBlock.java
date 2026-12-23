package com.nekoadventure.impl.block.maze;

import com.nekoadventure.api.block.maze.AbstractSpawnMobBlock;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.maze.SpawnMobBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SpawnMobBlock extends AbstractSpawnMobBlock {

    public SpawnMobBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected boolean isValidBelowBlock(BlockState belowState) {
        return belowState.getBlock().equals(ModBlocks.BOSS_ROOM_BLOCK);
    }

    @Override
    protected boolean handleUse(ServerPlayerEntity player, BlockEntity blockEntity) {
        if (blockEntity instanceof SpawnMobBlockEntity spawnMobBlockEntity) {
            spawnMobBlockEntity.requestBossEntityIdInput(player);
            return true;
        }
        return false;
    }

    @Override
    protected void tickBlockEntity(World world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (blockEntity instanceof SpawnMobBlockEntity spawnMobBlockEntity) {
            spawnMobBlockEntity.tick(world, pos, state, spawnMobBlockEntity);
        }
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SpawnMobBlockEntity(pos, state);
    }
}
