package com.nekoadventure.api.block.maze;

import com.nekoadventure.api.event.maze.AbstractPlayerFirstEnterMazeHandler;
import com.nekoadventure.api.event.maze.MazeRemoveHandler;
import com.nekoadventure.api.screenfx.ScreenBlackEffectPacket;
import com.nekoadventure.api.tool.mazeapart.MazeBlockToolManager;
import com.nekoadventure.api.tool.mazeapart.MazeBuilder;
import com.nekoadventure.api.tool.mazeapart.MazeDataManager;
import com.nekoadventure.api.tool.mazeapart.MazePosNBTCompound;
import com.nekoadventure.api.tool.mazeapart.MazeStructureBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTPNextLevelBlock extends Block {

    public AbstractTPNextLevelBlock(Settings settings) {
        super(settings);
    }

    /** 创建迷宫加载处理器（提供构建器与结构方块处理钩子） */
    protected abstract AbstractPlayerFirstEnterMazeHandler createMazeHandler();

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        apply(player, world);
        return ActionResult.SUCCESS;
    }

    private void apply(PlayerEntity player, World world) {
        if (!world.isClient) {
            if (world instanceof ServerWorld serverWorld) {
                if (!MazeBlockToolManager.isMazeDimension(serverWorld)) {return;}
                MinecraftServer server = world.getServer();
                if (server == null) {return;}
                //只处理当前迷宫维度的玩家，避免跨维度强制传送
                List<ServerPlayerEntity> allPlayers = new ArrayList<>(serverWorld.getPlayers());
                AbstractPlayerFirstEnterMazeHandler mazeHandler = createMazeHandler();
                MazeBuilder mazeBuilder = mazeHandler.createMazeBuilder();
                MazeDataManager mazeDataManager = MazeDataManager.get(world);

                if (mazeDataManager != null) {
                    player.teleport(mazeDataManager.getLevelData() * 10000, 100, 0);
                    mazeDataManager.addLevelData();
                    List<MazePosNBTCompound> mazeData = mazeDataManager.getRoomData();
                    MazeRemoveHandler.removeAllMaze(serverWorld, mazeData, allPlayers);
                }

                if (!mazeBuilder.placeMaze(serverWorld)) {
                    ServerWorld overworld = server.getWorld(World.OVERWORLD);
                    if (overworld != null) {
                        allPlayers = new ArrayList<>(serverWorld.getPlayers());
                        for (ServerPlayerEntity serverPlayer : allPlayers) {
                            BlockPos spawnPos = overworld.getSpawnPos();
                            serverPlayer.teleport(
                                    overworld,
                                    spawnPos.getX(),
                                    spawnPos.getY(),
                                    spawnPos.getZ(),
                                    player.getYaw(),
                                    player.getPitch()
                            );

                        }
                        if (mazeDataManager != null) {
                            mazeDataManager.clearAllData();
                        }
                        allPlayers.forEach(serverPlayer -> serverPlayer.sendMessage(Text.of("玩家" + player.getName().getString() + "已通关地牢"), false));
                    }
                } else {
                    Identifier dimensionId = serverWorld.getRegistryKey().getValue();
                    MazeStructureBuilder builder = mazeHandler.createMazeStructureBuilder();
                    allPlayers.forEach(serverPlayer -> {
                        serverPlayer.sendMessage(Text.literal("§e正在加载迷宫中，请勿退出游戏"), false);
                        ScreenBlackEffectPacket.send(serverPlayer, true);
                    });
                    List<ServerPlayerEntity> finalAllPlayers = allPlayers;
                    /*这里因为这个方块本身并没有tick方法所以借用了AbstractPlayerFirstEnterMazeHandler那里的计时器（人话：我偷懒了）
                      去AbstractPlayerFirstEnterMazeHandler类就可以知道全部过程了
                    */
                    mazeHandler.startInfectionScan(serverWorld, dimensionId, () -> {
                        AbstractPlayerFirstEnterMazeHandler.scheduleTask(dimensionId, 60, () -> {
                            if (!builder.placeAllSpecialRoom(serverWorld)) {
                                mazeHandler.abortMazeLoad(serverWorld, finalAllPlayers, "特殊房间放置失败（死胡同不足）");
                                return;
                            }
                            AbstractPlayerFirstEnterMazeHandler.scheduleTask(dimensionId, 20, () -> {
                                MazeDataManager data = MazeDataManager.get(world);
                                List<MazePosNBTCompound> initialRoomData = new ArrayList<>();
                                if (data != null) {
                                    initialRoomData = data.getInitialData();
                                    builder.recalculateRoomLight(world, initialRoomData, data.getMazeHeight());
                                }
                                builder.resendRoomChunks(world, initialRoomData);

                                builder.clearRoomItemEntity(world);
                                if (mazeDataManager != null) {
                                    mazeDataManager.clearInitialData();
                                    finalAllPlayers.forEach(serverPlayer ->
                                    {
                                        serverPlayer.sendMessage(Text.literal("§e加载迷宫成功"), false);
                                        ScreenBlackEffectPacket.send(serverPlayer, false);
                                    });
                                }
                            });
                        });
                    });
                }
            }
        }
    }
}
