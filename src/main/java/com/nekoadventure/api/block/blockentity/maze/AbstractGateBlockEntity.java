package com.nekoadventure.api.block.blockentity.maze;

import com.nekoadventure.api.block.maze.AbstractGateBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import java.util.List;

//这个方块是专门用来做在获得战斗效果时，关门（生成基岩）
public abstract class AbstractGateBlockEntity extends BlockEntity implements BlockEntityTicker<AbstractGateBlockEntity> {
    public AbstractGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
    private @NotNull Box getBoxWallCouldPlace() {
        int range = 48;
        double minX = pos.getX() - range;
        double minY = pos.getY() - 3;
        double minZ = pos.getZ() - range;
        double maxX = pos.getX() + range;
        double maxY = pos.getY() + 15;
        double maxZ = pos.getZ() + range;
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private List<PlayerEntity> getPlayersInRange() {
        if (world == null || pos == null) return List.of();
        Box detectionBox = getBoxWallCouldPlace();
        return world.getEntitiesByClass(
                PlayerEntity.class,
                detectionBox,
                player -> player.isAlive() && !player.isSpectator()&&!player.isCreative()
        );
    }

    protected void placeGate(World world, BlockPos pos) {
        if (!getPlayersInRange().isEmpty()) {
            boolean haveMazeCurse=false;
            for (PlayerEntity player : getPlayersInRange()) {
                if (!player.isCreative()&&!player.isSpectator()) {
                    if (isHaveEffect(player)) {
                        haveMazeCurse=true;
                    }
                }
            }
            if (haveMazeCurse) {
                for (int i=4;i>0;i--){
                    if (world.getBlockState(new BlockPos(pos.getX(), pos.getY()+i, pos.getZ())).equals(Blocks.AIR.getDefaultState())) {
                        world.setBlockState(new BlockPos(pos.getX(), pos.getY()+i, pos.getZ()),Blocks.BEDROCK.getDefaultState());
                    }
                }
            }
            else {
                for (int i=4;i>0;i--){
                    world.setBlockState(new BlockPos(pos.getX(), pos.getY()+i, pos.getZ()),Blocks.AIR.getDefaultState());
                }
            }
        }
        else {
            for (int i=4;i>0;i--){
                if (world.getBlockState(new BlockPos(pos.getX(), pos.getY()+i, pos.getZ())).equals(Blocks.AIR.getDefaultState())) {
                    world.setBlockState(new BlockPos(pos.getX(), pos.getY()+i, pos.getZ()),Blocks.BEDROCK.getDefaultState());
                }
            }
        }
    }

    //这个方法是用来把那些无用的大门给变成墙壁
    public static void resolveUselessGate(World world, BlockPos pos){
        if (world == null || pos == null) {
            return;
        }
        if (!(world.getBlockState(pos).getBlock() instanceof AbstractGateBlock)) {
            return;
        }
        if (world.getBlockState(pos.down(1)).equals(Blocks.BEDROCK.getDefaultState())||world.getBlockState(pos.down(1)).equals(Blocks.AIR.getDefaultState())) {
            for (int a=-1;a<=1;a++){
                for (int c=-1;c<=1;c++){
                    if (world.getBlockState(new BlockPos(pos.getX()+a,pos.getY(),pos.getZ()+c)).equals(Blocks.AIR.getDefaultState())) {
                        BlockState blockState=world.getBlockState(new BlockPos(pos.getX(),pos.getY()+5,pos.getZ()));
                        for (int d=4;d>=0;d--){
                            world.setBlockState(new BlockPos(pos.getX(),pos.getY()+d,pos.getZ()),
                                    blockState);
                        }
                    }
                }
            }
        }
    }

    protected abstract boolean isHaveEffect(PlayerEntity player);
}
