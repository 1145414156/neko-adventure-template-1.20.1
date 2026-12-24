package com.nekoadventure.api.block.specialroomblock;

import com.nekoadventure.api.tool.mazeApart.MazeDataManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRoomBlock extends Block {
    /** 房间道具生成概率：{普通, 少见, 稀有, 史诗}，总和需为100，子类可修改或重写获取方法 */
    protected int[] itemProbabilities = {40, 35, 17, 8};
    /** 房间范围（用于扫描房间内的物品底座），首次使用时从迷宫数据读取 */
    protected int roomRange;

    public AbstractRoomBlock(Settings settings) {
        super(settings);
    }

    public abstract void placeOn(BlockPos pos, LivingEntity player);

    /** 获取房间道具生成概率，子类可重写以自定义 */
    protected int[] getItemProbabilities() {
        return itemProbabilities;
    }

    /** 重新设置房间道具生成概率 */
    protected void setItemProbabilities(int common, int uncommon, int rare, int epic) {
        this.itemProbabilities = new int[]{common, uncommon, rare, epic};
    }

    /** 房间扫描用的物品底座方块；不使用物品底座的房间无需重写（返回 null） */
    protected Block getItemBaseBlock() {
        return null;
    }

    /** 扫描房间范围内的物品底座方块 */
    protected List<BlockPos> scanItemBase(World world, BlockPos center) {
        if (world == null) return new ArrayList<>();
        Block itemBaseBlock = getItemBaseBlock();
        if (itemBaseBlock == null) return new ArrayList<>();
        if (roomRange <= 0) {
            MazeDataManager mazeDataManager = MazeDataManager.get(world);
            if (mazeDataManager != null) {
                roomRange = mazeDataManager.getMazeRange();
            }
        }
        int roomDistance = roomRange;
        Box roomBox = new Box(
                center.getX() + roomDistance,
                center.getY() + 15,
                center.getZ() + roomDistance,
                center.getX() - roomDistance, center.getY(),
                center.getZ() - roomDistance
        );

        List<BlockPos> itemBases = new ArrayList<>();
        for (int x = (int) roomBox.minX; x <= (int) roomBox.maxX; x++) {
            for (int y = (int) roomBox.minY; y <= (int) roomBox.maxY; y++) {
                for (int z = (int) roomBox.minZ; z <= (int) roomBox.maxZ; z++) {
                    BlockPos checkPos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(checkPos);
                    if (state.getBlock() == itemBaseBlock) {
                        itemBases.add(checkPos);
                    }
                }
            }
        }
        return itemBases;
    }
}
