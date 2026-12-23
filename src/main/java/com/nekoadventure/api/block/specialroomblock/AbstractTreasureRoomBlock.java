package com.nekoadventure.api.block.specialroomblock;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

//通过硬编码来随机生成物品底座和物品(其他的是检测物品底座后生成物品)
public abstract class AbstractTreasureRoomBlock extends AbstractRoomBlock {
    private final Random RANDOM = new Random();

    public AbstractTreasureRoomBlock(Settings settings) {
        super(settings);
        setItemProbabilities(48, 30, 17, 5);
    }

    /** 获取物品底座状态，independence 表示底座是否为独立底座 */
    protected abstract BlockState getItemBaseBlockState(boolean independence);

    /** 在指定物品底座上生成并保存一个道具 */
    protected abstract void generateItemForBase(ServerWorld world, BlockPos basePos,
                                                int common, int uncommon, int rare, int epic);

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {
        World world=player.getWorld();
        if (!world.isClient) {
            int randomRoomType=RANDOM.nextInt(100)+1;
            if (randomRoomType<=96){
                placeOneBase(world, pos);
            }
            else if (randomRoomType<=98){
                placeTwoChooseBase(world, pos);
            }
            else if (randomRoomType==99){
                placeMoreChooseBase(world, pos);
            }
            else {
                placeTwoBase(world, pos);
            }
        }
    }

    private void placeOneBase(World world, BlockPos pos) {
        BlockState item_base_block = getItemBaseBlockState(false);
        world.setBlockState(pos.up(1), item_base_block);
        generateItemForBase(world, pos.up(1));
    }
    private void placeTwoChooseBase(World world, BlockPos pos) {
        BlockState item_base_block = getItemBaseBlockState(false);
        BlockPos blockPos=pos.add(3,1,0);
        BlockPos blockPos1=pos.add(-3,1,0);
        world.setBlockState(blockPos, item_base_block);
        world.setBlockState(blockPos1, item_base_block);
        generateItemForBase(world, blockPos);
        generateItemForBase(world, blockPos1);
    }
    private void placeMoreChooseBase(World world, BlockPos pos) {
        BlockState item_base_block = getItemBaseBlockState(false);
        BlockPos blockPos=pos.add(3,1,3);
        BlockPos blockPos1=pos.add(3,1,-3);
        BlockPos blockPos2=pos.add(-3,1,3);
        BlockPos blockPos3=pos.add(-3,1,-3);
        world.setBlockState(blockPos, item_base_block,3);
        world.setBlockState(blockPos1, item_base_block,3);
        world.setBlockState(blockPos2, item_base_block,3);
        world.setBlockState(blockPos3, item_base_block,3);
        generateItemForBase(world, blockPos);
        generateItemForBase(world, blockPos1);
        generateItemForBase(world, blockPos2);
        generateItemForBase(world, blockPos3);
    }
    private void placeTwoBase(World world, BlockPos pos) {
        BlockState item_base_block = getItemBaseBlockState(true);
        BlockPos blockPos=pos.add(3,1,0);
        BlockPos blockPos1=pos.add(-3,1,0);
        world.setBlockState(blockPos, item_base_block);
        world.setBlockState(blockPos1, item_base_block);
        generateItemForBase(world, blockPos);
        generateItemForBase(world, blockPos1);
    }

    private void generateItemForBase(World world, BlockPos basePos) {
        if (world instanceof ServerWorld serverWorld) {
            int[] probabilities = getItemProbabilities();
            generateItemForBase(serverWorld, basePos,
                    probabilities[0], probabilities[1], probabilities[2], probabilities[3]);
        }
    }
}
