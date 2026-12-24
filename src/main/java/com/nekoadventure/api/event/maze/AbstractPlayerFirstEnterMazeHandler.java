package com.nekoadventure.api.event.maze;

import com.nekoadventure.api.screenfx.ScreenBlackEffectPacket;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.api.tool.mazeApart.MazeBlockToolManager;
import com.nekoadventure.api.tool.mazeApart.MazeBuilder;
import com.nekoadventure.api.tool.mazeApart.MazeDataManager;
import com.nekoadventure.api.tool.mazeApart.MazePosNBTCompound;
import com.nekoadventure.api.tool.mazeApart.MazeStructureBuilder;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 玩家第一次进入 tag=is_maze 的维度时自动生成迷宫的总入口（API 抽象层）。
 * 具体方块、构建器与结构方块处理逻辑由 impl 层子类提供。
 * 该类同时为迷宫相关的延迟任务提供统一计时器。
 */
public abstract class AbstractPlayerFirstEnterMazeHandler {
    private static final Map<Identifier, Integer> delayedTasks = new ConcurrentHashMap<>();
    private static final Map<Identifier, Runnable> delayedActions = new ConcurrentHashMap<>();
    private static final int INFECTION_SCAN_INTERVAL = 10;
    private static final int MAX_INFECTION_SCAN_ROUNDS = 15;

    // ===================== 子类必须提供的实现 =====================

    /** 创建基础迷宫构建器（由 impl 层提供具体方块） */
    public abstract MazeBuilder createMazeBuilder();

    /** 创建特殊房间构建器（由 impl 层提供具体方块与房间逻辑） */
    public abstract MazeStructureBuilder createMazeStructureBuilder();

    /** 迷宫基础方块（感染扩散时用于判断房间地基） */
    protected abstract Block getMazeBlock();

    /** 迷宫结构方块（感染扩散时替换成的方块） */
    protected abstract Block getMazeStructureBlock();

    /**
     * 如果 pos 处是迷宫结构方块，则执行其初始化逻辑并返回 true
     */
    protected abstract void applyMazeStructureBlock(World world, BlockPos pos);

    // ===================== 可选重写 =====================

    /**
     * 获取本处理器监听的迷宫维度标签。
     * 默认只监听主模组的 neko-adventure:is_maze，附属模组创建自定义的 <namespace>:is_maze 标签时
     * 主模组不会自动生成（由附属模组自行实现迷宫生成系统）；
     * 附属模组如需让主模组的生成流程处理自己的维度标签，可重写此方法返回自己的标签。
     */
    protected TagKey<DimensionType> getMazeDimensionTag() {
        return MazeBlockToolManager.DEFAULT_MAZE_TAG;
    }

    // ===================== 延迟任务数据 =====================

    /** 为指定维度安排一个延迟任务（同一维度同时只保留一个任务） */
    public static void scheduleTask(Identifier dimensionId, int delayTicks, Runnable action) {
        delayedTasks.put(dimensionId, delayTicks);
        delayedActions.put(dimensionId, action);
    }

    public void register() {
        ServerTickEvents.START_WORLD_TICK.register(this::tickWorld);
        //服务端停止时清空静态延迟任务，避免残留任务影响下次启动的世界
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            delayedTasks.clear();
            delayedActions.clear();
        });
    }

    private void tickWorld(ServerWorld world) {
        if (!MazeBlockToolManager.isMazeDimension(world, getMazeDimensionTag())) return;
        Identifier dimensionId = world.getRegistryKey().getValue();
        if (delayedTasks.containsKey(dimensionId)) {
            int remaining = delayedTasks.get(dimensionId) - 1;
            if (remaining <= 0) {
                Runnable action = delayedActions.remove(dimensionId);
                delayedTasks.remove(dimensionId);
                if (action != null) {
                    try {
                        action.run();
                    } catch (Exception e) {
                        NekoAdventureConstants.LOGGER.error("maze delayed task failed: dimension={}", dimensionId, e);
                        restoreBlackScreen(world);
                    }
                }
            } else {
                delayedTasks.put(dimensionId, remaining);
            }
            return;
        }

        if (!world.getPlayers().isEmpty()) {
            MazeDataManager mazeDataManager = MazeDataManager.get(world);
            if (mazeDataManager != null && !mazeDataManager.isMazeVisited() && mazeDataManager.getRoomData().isEmpty()) {
                //只影响当前迷宫维度的玩家，避免把其他维度玩家拉入黑屏
                List<ServerPlayerEntity> affectedPlayers = new ArrayList<>(world.getPlayers());
                for (ServerPlayerEntity player : affectedPlayers) {
                    player.sendMessage(Text.literal("§e正在加载迷宫中，请勿退出游戏"), false);
                    ScreenBlackEffectPacket.send(player, true);
                }

                boolean placed;
                try {
                    placed = createMazeBuilder().placeMaze(world);
                } catch (Exception e) {
                    NekoAdventureConstants.LOGGER.error("place maze threw exception: dimension={}", dimensionId, e);
                    placed = false;
                }
                if (!placed) {
                    abortMazeLoad(world, affectedPlayers, "基础迷宫生成失败");
                    return;
                }
                //visited 只在基础迷宫生成成功后才持久化
                mazeDataManager.setMazeVisited(true);

                MazeStructureBuilder builder = createMazeStructureBuilder();
                //收敛式感染扫描：反复扩散直到无新增房间且区块全部就绪
                startInfectionScan(world, dimensionId, () -> {
                    scheduleTask(dimensionId, 60, () -> {
                        if (!builder.placeAllSpecialRoom(world)) {
                            abortMazeLoad(world, affectedPlayers, "特殊房间放置失败（死胡同不足）");
                            return;
                        }
                        scheduleTask(dimensionId, 20, () -> {
                            try {
                                MazeDataManager data = MazeDataManager.get(world);
                                List<MazePosNBTCompound> initialRoomData = new ArrayList<>();
                                if (data != null) {
                                    initialRoomData = data.getInitialData();
                                    builder.recalculateRoomLight(world, initialRoomData, data.getMazeHeight());
                                }
                                /*这些是AI写的
                                作用是:计算，处理全部的房间以及对应的区块光照，防止出现影响游玩体验的情况
                                */
                                builder.resendRoomChunks(world, initialRoomData);

                                builder.clearRoomItemEntity(world);
                            } catch (Exception e) {
                                NekoAdventureConstants.LOGGER.error("maze finish stage failed: dimension={}", dimensionId, e);
                            } finally {
                                //无论成功与否都清理 initialData 并解除黑屏
                                MazeDataManager data = MazeDataManager.get(world);
                                if (data != null) {
                                    data.clearInitialData();
                                }
                                for (ServerPlayerEntity player : affectedPlayers) {
                                    if (player.isRemoved()) continue;
                                    player.sendMessage(Text.literal("§e加载迷宫完成"), false);
                                    ScreenBlackEffectPacket.send(player, false);
                                }
                            }
                        });
                    });
                });
            }
        }
    }

    /**
     * 迷宫加载失败时的统一回滚：把迷宫维度内的玩家送回主世界出生点，
     * 清理半成品迷宫方块并清空迷宫数据（含 visited 标记），最后解除黑屏状态。
     * 调用方在检测到生成失败时调用，避免抛异常导致服务端 tick 崩溃或玩家永久黑屏。
     */
    public void abortMazeLoad(ServerWorld world, List<ServerPlayerEntity> affectedPlayers, String reason) {
        Identifier dimensionId = world.getRegistryKey().getValue();
        NekoAdventureConstants.LOGGER.error("maze load aborted: dimension={}, reason={}", dimensionId, reason);
        MinecraftServer server = world.getServer();
        ServerWorld overworld = server.getWorld(World.OVERWORLD);
        if (overworld != null) {
            BlockPos spawnPos = overworld.getSpawnPos();
            for (ServerPlayerEntity player : new ArrayList<>(world.getPlayers())) {
                player.teleport(overworld, spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), player.getYaw(), player.getPitch());
            }
        }
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        if (mazeDataManager != null) {
            if (!mazeDataManager.getRoomData().isEmpty()) {
                //先把玩家送走再清方块，避免玩家站在被清空的房间上方掉落
                MazeRemoveHandler.removeAllMaze(world, List.of());
            }
            mazeDataManager.clearAllData();
        }
        for (ServerPlayerEntity player : affectedPlayers) {
            if (player.isRemoved()) continue;
            player.sendMessage(Text.literal("§c迷宫生成失败，已返回主世界出生点"), false);
            ScreenBlackEffectPacket.send(player, false);
        }
    }

    private static void restoreBlackScreen(ServerWorld world) {
        for (ServerPlayerEntity player : new ArrayList<>(world.getPlayers())) {
            ScreenBlackEffectPacket.send(player, false);
        }
    }

    public void getMazeStructureBlockAndApply(ServerWorld world) {
        MazeDataManager data = MazeDataManager.get(world);
        if (data == null || data.getMazeCenter() == null) {
            NekoAdventureConstants.LOGGER.error("center not found");
            return;
        }
        BlockPos center = data.getMazeCenter().mazeCenter();
        for (int dy = -2; dy <= 2; dy++) {
            BlockPos checkPos = center.up(dy);
            applyMazeStructureBlock(world, checkPos);
        }
    }

    /**
     * 收敛式感染扫描：反复对"已记录房间"的四个方向尝试感染扩散，
     * 直到某一轮既没有新房间、也没有未就绪的区块为止，然后执行onConverged进入后续流程。
     * 用于替代原先只调用一次getMazeStructureBlockAndApply的写法：感染依赖方块实体的tick转换(本人早期开发知识存量不足导致的漏洞)，
     * 一次性计算可能会因转换/加载时机而随机漏掉房间，因而采用这种反复进行的操作
     * 作用为:上传在MazeBuilder创造的迷宫的全部房间数据并且打上对应的房间类型
     * 写这么长一串希望之后再看这些方法的时候不会感觉到疑惑了（为什么blockEntity和这里连续写了两个功能差不多的东西）
     */
    public void startInfectionScan(ServerWorld world, Identifier dimensionId, Runnable onConverged) {
        scheduleTask(dimensionId, 30, () -> infectionScanRound(world, dimensionId, onConverged, 1));
    }

    private void infectionScanRound(ServerWorld world, Identifier dimensionId, Runnable onConverged, int round) {
        getMazeStructureBlockAndApply(world);
        MazeDataManager data = MazeDataManager.get(world);
        int before = data != null ? data.getRoomData().size() : 0;
        int roomRange = data != null ? data.getMazeRange() : 0;
        boolean pendingChunk = infectRecordedRooms(world, data, roomRange);
        int after = data != null ? data.getRoomData().size() : 0;
        boolean changed = after > before;
        NekoAdventureConstants.LOGGER.info("infect scan round{}：room count {} -> {}，chunk?={}", round, before, after, pendingChunk);

        boolean needRetry = changed || pendingChunk || after == 0;
        if (needRetry && round < MAX_INFECTION_SCAN_ROUNDS) {
            scheduleTask(dimensionId, INFECTION_SCAN_INTERVAL, () -> infectionScanRound(world, dimensionId, onConverged, round + 1));
            return;
        }
        if (after == 0) {
            NekoAdventureConstants.LOGGER.error("infect error：room center block not found,checking room spawn!");
        } else if (needRetry) {
            NekoAdventureConstants.LOGGER.error("infect round out bound:" + MAX_INFECTION_SCAN_ROUNDS + "，skip to special room spawning");
        }
        onConverged.run();
    }

    //对全部已记录房间的四个方向尝试感染扩散；返回是否仍存在未加载的区块(需要下一轮重试)
    private boolean infectRecordedRooms(ServerWorld world, MazeDataManager data, int roomRange) {
        if (data == null || roomRange <= 0) {
            NekoAdventureConstants.LOGGER.info("感染扫描跳过：data={}，roomRange={}", data != null, roomRange);
            return false;
        }
        int offset = roomRange * 2 + 1;
        boolean pendingChunk = false;
        for (MazePosNBTCompound room : data.getRoomData()) {
            BlockPos center = room.roomCenter();
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos neighborPos = center.offset(dir, offset);
                ChunkPos neighborChunk = new ChunkPos(neighborPos);
                if (!world.getChunkManager().isChunkLoaded(neighborChunk.x, neighborChunk.z)) {
                    pendingChunk = true;
                    continue;
                }
                BlockState neighborState = world.getBlockState(neighborPos);
                if (neighborState.isOf(Blocks.BEDROCK) && world.getBlockState(neighborPos.down()).isOf(getMazeBlock())) {
                    world.setBlockState(neighborPos, getMazeStructureBlock().getDefaultState());
                }
                applyMazeStructureBlock(world, neighborPos);
            }
        }
        return pendingChunk;
    }
}
