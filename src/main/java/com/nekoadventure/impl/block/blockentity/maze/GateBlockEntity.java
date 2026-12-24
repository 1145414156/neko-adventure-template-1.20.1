package com.nekoadventure.impl.block.blockentity.maze;

import com.nekoadventure.api.block.blockentity.maze.AbstractGateBlockEntity;
import com.nekoadventure.api.tool.mazeApart.MazeBlockToolManager;
import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.impl.effect.ModStatusEffects;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GateBlockEntity extends AbstractGateBlockEntity {

    public GateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.GATE_BLOCK,pos,state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state, AbstractGateBlockEntity blockEntity) {
        if (world.isClient) return;
        if (world instanceof ServerWorld serverWorld) {
            if (MazeBlockToolManager.isMazeDimension(serverWorld)) {
                placeGate(world, pos);
                resolveUselessGate(world, pos);
            }
        }
    }

    @Override
    protected boolean isHaveEffect(PlayerEntity player) {
        return player.hasStatusEffect(ModStatusEffects.MAZE_CURSE)||player.hasStatusEffect(ModStatusEffects.BOSS_FIGHT);
    }

}
