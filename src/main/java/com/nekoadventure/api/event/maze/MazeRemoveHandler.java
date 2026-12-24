package com.nekoadventure.api.event.maze;

import com.nekoadventure.api.tool.mazeApart.MazeBlockToolManager;
import com.nekoadventure.api.tool.mazeApart.MazeDataManager;
import com.nekoadventure.api.tool.mazeApart.MazePosNBTCompound;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.dimension.DimensionType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class MazeRemoveHandler {
    private static final int APPLY_TICK = 60;
    private static final int BOSS_AREA_RADIUS = 32;

    /** 注册迷宫自动清理逻辑：对任意命名空间的 is_maze 迷宫维度生效 */
    public static void register() {
        registerInternal(MazeBlockToolManager::isMazeDimension);
    }

    /** 注册指定标签的迷宫自动清理逻辑 */
    public static void register(TagKey<DimensionType> mazeTag) {
        registerInternal(world -> MazeBlockToolManager.isMazeDimension(world, mazeTag));
    }

    private static void registerInternal(Predicate<ServerWorld> isMazeWorld) {
        //每个维度的倒计时单独存放，避免多个迷宫维度之间互相覆盖计时数据
        Map<Identifier, Integer> ticks = new ConcurrentHashMap<>();
        ServerTickEvents.START_WORLD_TICK.register((ServerWorld world) -> {
            if (!isMazeWorld.test(world)) {return;}
            Identifier dimensionId = world.getRegistryKey().getValue();

            List<ServerPlayerEntity> allPlayers = new ArrayList<>(
                    world.getServer().getPlayerManager().getPlayerList());
            MazeDataManager mazeDataManager = MazeDataManager.get(world);
            List<MazePosNBTCompound> mazeData = new ArrayList<>();
            if (mazeDataManager != null) {
                mazeData = mazeDataManager.getRoomData();
            }
            if (mazeData.isEmpty()) {
                ticks.remove(dimensionId);
                return;
            }

            if (world.getPlayers().isEmpty()) {
                int tick = ticks.getOrDefault(dimensionId, 0);
                if (tick <= APPLY_TICK) {
                    tick++;
                }
                ticks.put(dimensionId, tick);
                if (tick == 1) {
                    Identifier worldId = world.getRegistryKey().getValue();
                    Text message = Text.of("§e正在清除迷宫 [" + worldId + "] 中，请勿退出游戏");
                    allPlayers.forEach(e -> e.sendMessage(message, false));
                } else if (tick == 5) {
                    mazeData.forEach(room -> clearRoomEntities(world, room.roomCenter(), mazeDataManager.getMazeRange(), mazeDataManager.getMazeHeight()));
                    removeBossEntity(world, new BlockPos(0, 0, 0));
                } else if (tick > APPLY_TICK) {
                    removeAllMaze(world, allPlayers);
                    removeBossRoom(world, new BlockPos(0, 2, 0));
                    mazeDataManager.clearAllData();
                    ticks.remove(dimensionId);
                }
            } else {
                ticks.remove(dimensionId);
            }
        });
    }

    //这个是玩家在迷宫里面四了的方法
    public static void removeAllMaze(ServerWorld world, List<ServerPlayerEntity> allPlayers) {
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        if (mazeDataManager != null) {
            int roomRange = mazeDataManager.getMazeRange() + 1;
            int roomHeight = mazeDataManager.getMazeHeight();
            List<MazePosNBTCompound> mazeData = mazeDataManager.getRoomData();
            if (!mazeData.isEmpty()) {
                Set<Long> forcedByUs = forceLoadRoomChunks(world, mazeData, roomRange);
                try {
                    for (MazePosNBTCompound mazePosNBTCompound : mazeData) {
                        BlockPos center = mazePosNBTCompound.roomCenter();
                        clearRoom(world, center, roomHeight, roomRange);
                    }
                } finally {
                    releaseForcedChunks(world, forcedByUs);
                }
                for (ServerPlayerEntity player : allPlayers) {
                    player.sendMessage(Text.literal("§e已移除迷宫"), false);
                }
            }
            mazeDataManager.resetMazeVisited();
        }
    }

    //这个是去下一层用的方法
    public static void removeAllMaze(ServerWorld world, List<MazePosNBTCompound> mazeData, List<ServerPlayerEntity> allPlayers) {
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        if (mazeDataManager != null) {
            int roomRange = mazeDataManager.getMazeRange() + 1;
            int roomHeight = mazeDataManager.getMazeHeight();
            for (ServerPlayerEntity player : allPlayers) {
                player.sendMessage(Text.literal("§a正在移除迷宫中，请勿退出游戏"), false);
            }
            Set<Long> forcedByUs = forceLoadRoomChunks(world, mazeData, roomRange);
            try {
                for (MazePosNBTCompound mazePosNBTCompound : mazeData) {
                    BlockPos center = mazePosNBTCompound.roomCenter();
                    clearRoom(world, center, roomHeight, roomRange);
                }
            } finally {
                releaseForcedChunks(world, forcedByUs);
            }
            if (mazeDataManager.getLevelData() > 1) {
                removeBossEntity(world, new BlockPos(0, 0, 0));
                removeBossRoom(world, new BlockPos(0, 2, 0));
            }
            mazeDataManager.clearRoomData();
            for (ServerPlayerEntity player : allPlayers) {
                player.sendMessage(Text.literal("§a已移除迷宫"), false);
            }
        }
    }

    //这个是实际开始清除房间的方法
    private static void clearRoomEntities(ServerWorld world, BlockPos center, int roomRange, int roomHeight) {
        int startX = center.getX() - roomRange;
        int endX = center.getX() + roomRange;

        int startY = center.getY();

        int endY = center.getY() + roomHeight;
        int startZ = center.getZ() - roomRange;
        int endZ = center.getZ() + roomRange;
        startY = Math.max(startY, world.getBottomY());
        endY = Math.min(endY, world.getTopY() - 1);

        Box box = new Box(
                startX, startY, startZ,
                endX, endY, endZ
        );
        Set<Long> forcedByUs = new HashSet<>();
        forceLoadChunks(world, startX - 6, startZ - 6, endX + 6, endZ + 6, forcedByUs);
        try {
            List<Entity> entities = world.getEntitiesByClass(
                    Entity.class,
                    box.expand(6, 6, 6),
                    entity -> entity.isAlive() && !(entity instanceof PlayerEntity)
            );
            for (Entity entity : entities) {
                entity.kill();
            }
        } finally {
            releaseForcedChunks(world, forcedByUs);
        }
    }

    private static void clearRoom(ServerWorld world, BlockPos center, int roomHeight, int roomRange) {
        int startX = center.getX() - roomRange;
        int endX = center.getX() + roomRange;
        int startY = center.getY() - 1;
        int endY = center.getY() + roomHeight;
        int startZ = center.getZ() - roomRange;
        int endZ = center.getZ() + roomRange;
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                for (int z = startZ; z <= endZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState blockState = world.getBlockState(pos);
                    if (!blockState.isAir()) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
    }

    private static Set<Long> forceLoadRoomChunks(ServerWorld world, List<MazePosNBTCompound> mazeData, int roomRange) {
        Set<Long> forcedByUs = new HashSet<>();
        for (MazePosNBTCompound room : mazeData) {
            BlockPos center = room.roomCenter();
            forceLoadChunks(world,
                    center.getX() - roomRange, center.getZ() - roomRange,
                    center.getX() + roomRange, center.getZ() + roomRange,
                    forcedByUs);
        }
        return forcedByUs;
    }

    private static void forceLoadChunks(ServerWorld world, int minX, int minZ, int maxX, int maxZ, Set<Long> forcedByUs) {
        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                long chunkKey = ChunkPos.toLong(chunkX, chunkZ);
                if (forcedByUs.contains(chunkKey) || world.getForcedChunks().contains(chunkKey)) {
                    continue;
                }
                world.setChunkForced(chunkX, chunkZ, true);
                world.getChunk(chunkX, chunkZ);
                forcedByUs.add(chunkKey);
            }
        }
    }

    private static void releaseForcedChunks(ServerWorld world, Set<Long> forcedByUs) {
        for (long chunkKey : forcedByUs) {
            world.setChunkForced(ChunkPos.getPackedX(chunkKey), ChunkPos.getPackedZ(chunkKey), false);
        }
        forcedByUs.clear();
    }

    private static void removeBossEntity(ServerWorld world, BlockPos center) {
        if (world.isClient) return;
        int minX = center.getX() - BOSS_AREA_RADIUS;
        int maxX = center.getX() + BOSS_AREA_RADIUS;
        int minY = center.getY();
        int maxY = center.getY() + 48;
        int minZ = center.getZ() - BOSS_AREA_RADIUS;
        int maxZ = center.getZ() + BOSS_AREA_RADIUS;
        minY = Math.max(minY, world.getBottomY());
        Box box = new Box(
                minX - 1, minY, minZ - 1,
                maxX + 1.0, maxY + 1.0, maxZ + 1.0
        );
        Set<Long> forcedByUs = new HashSet<>();
        forceLoadChunks(world, minX - 16, minZ - 16, maxX + 16, maxZ + 16, forcedByUs);
        try {
            List<LivingEntity> entities = world.getEntitiesByClass(
                    LivingEntity.class,
                    box.expand(16, 16, 16),
                    entity -> entity.isAlive() && !(entity instanceof PlayerEntity)
            );
            for (Entity entity : entities) {
                entity.kill();
            }
        } finally {
            releaseForcedChunks(world, forcedByUs);
        }
    }

    private static void removeBossRoom(ServerWorld world, BlockPos center) {
        if (world.isClient) return;
        int minX = center.getX() - BOSS_AREA_RADIUS;
        int maxX = center.getX() + BOSS_AREA_RADIUS;
        int minY = center.getY() - 1;
        int maxY = center.getY() + 48;
        int minZ = center.getZ() - BOSS_AREA_RADIUS;
        int maxZ = center.getZ() + BOSS_AREA_RADIUS;
        Set<Long> forcedByUs = new HashSet<>();
        forceLoadChunks(world, minX, minZ, maxX, maxZ, forcedByUs);
        try {
            for (int x = minX; x <= maxX; x++) {
                for (int y = maxY; y >= minY; y--) {
                    for (int z = minZ; z <= maxZ; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState blockState = world.getBlockState(pos);
                        if (y == minY) {
                            if (blockState.equals(Blocks.BEDROCK.getDefaultState())) {
                                world.setBlockState(pos, Blocks.AIR.getDefaultState());
                            }
                            continue;
                        }
                        if (!blockState.isAir()) {
                            world.setBlockState(pos, Blocks.AIR.getDefaultState());
                        }
                    }
                }
            }
        } finally {
            releaseForcedChunks(world, forcedByUs);
        }
    }
}
