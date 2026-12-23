package com.nekoadventure.impl.block.blockentity.maze;

import com.nekoadventure.api.block.blockentity.maze.AbstractSpawnMobBlockEntity;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.impl.block.maze.MazeRoomStageBlock;
import com.nekoadventure.impl.block.specialroomblock.BossRoomBlock;
import com.nekoadventure.impl.network.maze.SpawnMobBlockIdInputNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.*;

//这个方块的作用有:
//1.当有玩家接近时，生成怪物/boss
//生成的办法是按照自己储存的数据或者是其他方块的储存数据生成对应怪物
public class SpawnMobBlockEntity extends AbstractSpawnMobBlockEntity {

    public SpawnMobBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.SPAWN_MOB_ENTITY_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected boolean isBossRoomBlock(BlockState state) {
        return state.isOf(ModBlocks.BOSS_ROOM_BLOCK);
    }

    @Override
    protected boolean isBossActiveRoom(BlockState state) {
        return state.isOf(ModBlocks.BOSS_ROOM_BLOCK)
                && !state.get(BossRoomBlock.CAN_TELEPORT);
    }

    @Override
    protected void setBossRoomCanTeleport(World world, BlockPos pos, boolean canTeleport) {
        BossRoomBlock.setCanTeleport(world, pos, canTeleport);
    }

    @Override
    protected boolean isStoredMobBlock(BlockState state) {
        return state.isOf(ModBlocks.STORED_MOB_BLOCK);
    }

    @Override
    protected boolean isRoomStageBlock(BlockState state) {
        return state.isOf(ModBlocks.MAZE_ROOM_STAGE_BLOCK);
    }

    @Override
    protected BlockState getRoomStageState(int stage) {
        return ModBlocks.MAZE_ROOM_STAGE_BLOCK.getDefaultState()
                .with(MazeRoomStageBlock.MAZE_STAGE, stage);
    }

    @Override
    protected @Nullable List<StoredMobSpawnEntry> readMobEntries(BlockPos storedMobPos) {
        if (world == null) return null;
        if (!(world.getBlockEntity(storedMobPos) instanceof StoredMobBlockEntity be)) {
            return null;
        }

        List<StoredMobSpawnEntry> result = new ArrayList<>();
        for (StoredMobBlockEntity.MobSpawnEntry entry : be.getEntries()) {
            Map<EntityType<?>, MobSpawnSpec> mobs = new HashMap<>();
            for (Map.Entry<EntityType<?>, StoredMobBlockEntity.MobData> e : entry.mobs().entrySet()) {
                StoredMobBlockEntity.MobData data = e.getValue();
                mobs.put(e.getKey(), new MobSpawnSpec() {
                    @Override
                    public int randomCount(Random random, int floor) {
                        return data.randomCount(random, floor);
                    }

                    @Override
                    public @Nullable NbtCompound nbt() {
                        return data.nbt();
                    }
                });
            }
            result.add(new StoredMobSpawnEntry(entry.probability(), mobs));
        }
        return result;
    }

    @Override
    protected void sendBossEntityIdInputScreen(ServerPlayerEntity player, BlockPos pos, String currentId) {
        SpawnMobBlockIdInputNetworking.sendOpenInput(player, pos, currentId);
    }
}