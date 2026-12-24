package com.nekoadventure.api.tool.mazeApart;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**这个类由AI辅助完成
 * 用来专门放置地牢的（避免歧义，地牢在代码中叫做maze，一定不要把迷宫命名成maze啊）
 **/
public abstract class MazeBuilder {
    Random random=new Random();

    /** 起始房间标记方块（由 impl 层提供） */
    protected abstract Block getStartRoomBlock();

    /** 迷宫基础方块（由 impl 层提供） */
    protected abstract Block getMazeBlock();

    private int getLevelData(World world) {
        MazeDataManager data = MazeDataManager.get(world);
        if (data != null) {
            return data.getLevelData();
        }
        return 1;
    }

    public boolean placeMaze(ServerWorld world) {
        MazeDataManager data = MazeDataManager.get(world);
        int levelData = getLevelData(world);
        BlockPos placePos = new BlockPos((levelData - 1) * 10000 - random.nextInt(40) - 20, 2, random.nextInt(40) - 20);

        Identifier poolId = getPoolPath(world);

        Identifier jigsawName = new Identifier("minecraft", "start");

        Registry<StructurePool> poolRegistry = world.getRegistryManager()
                .get(RegistryKeys.TEMPLATE_POOL);

        if (!poolRegistry.containsId(poolId)) {
            System.err.println("pool not found");
            return false;
        }

        RegistryKey<StructurePool> poolKey = RegistryKey.of(RegistryKeys.TEMPLATE_POOL, poolId);
        RegistryEntry<StructurePool> poolEntry = poolRegistry.entryOf(poolKey);
        int size;
        if (getLevelData(world) % 2 == 0) {
            size = 5;
        } else {
            size = 4;
        }
        StructurePoolBasedGenerator.generate(world, poolEntry, jigsawName, size, placePos, false);
        int mazeRange = detectRoomDistanceByStructureName(world);
        BlockPos mazeCenter = findStartRoomCenter(world, placePos, mazeRange, data);
        if (mazeCenter == null) {
            mazeCenter = placePos;
            NekoAdventureConstants.LOGGER.error("maze block not found");
        } else {
            NekoAdventureConstants.LOGGER.info("find maze center success in{}", mazeCenter);
        }
        if (data != null) {
            data.setMazeRange(mazeRange);
            data.setMazeCenter(mazeCenter);
            NekoAdventureConstants.LOGGER.info("write maze base data success");
        }
        BlockPos teleportCenter = mazeCenter;
        world.getPlayers().forEach(player -> player.teleport(teleportCenter.getX(), placePos.getY() + 2, teleportCenter.getZ()));
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        if (mazeDataManager != null) {
            mazeDataManager.setMazeVisited(true);
        }
        NekoAdventureConstants.LOGGER.info("place base maze successful");
        return true;
    }

    //返回房间中心(标记方块所在位置)：maze_block上方1格就是转换后的maze_structure_block(力大砖飞了属于是)
    // (没招毕竟我的世界原版生成结构随机我找不到具体位置就算要去找也得去改无敌多的代码(起码目前的我是这样))
    private BlockPos findStartRoomCenter(ServerWorld world, BlockPos placePos, int mazeRange,MazeDataManager data) {
        int horizontal = mazeRange * 2;
        for (int dy = 48; dy >=-3; dy--) {
            for (int dx = -horizontal; dx <= horizontal; dx++) {
                for (int dz = -horizontal; dz <= horizontal; dz++) {
                    BlockPos checkPos = placePos.add(dx, dy, dz);
                    if (world.getBlockState(checkPos).getBlock()==getStartRoomBlock()){
                        NekoAdventureConstants.LOGGER.info("find start room in{}", checkPos+",checking room height");
                        for (int ay=1;ay<=48;ay++){
                            if (world.getBlockState(checkPos.down(ay)).getBlock() == getMazeBlock()) {
                                data.setMazeHeight(ay+2);
                                return checkPos.down(ay-1);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public int detectRoomDistanceByStructureName(World world) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return 32;
        }
        RegistryKey<World> worldKey = world.getRegistryKey();
        String dimensionPath = worldKey.getValue().getPath();
        String structurePath = dimensionPath + "/level/1-2/start_room/start1";
        //结构文件夹的命名空间不固定，按优先级跨命名空间查找
        Identifier structureId = MazeBlockToolManager.findStructureId(serverWorld, structurePath);
        if (structureId == null) {
            NekoAdventureConstants.LOGGER.error("detect room distance by structure failed, structure not found: {}", structurePath);
            return 8;
        }
        StructureTemplateManager templateManager = serverWorld.getStructureTemplateManager();
        Optional<StructureTemplate> optional = templateManager.getTemplate(structureId);
        if (optional.isEmpty()) {
            NekoAdventureConstants.LOGGER.error("detect room distance by structure failed, structure not found: {}", structureId);
            return 8;
        }
        Vec3i size = optional.get().getSize();
        int width = Math.min(size.getX(), size.getZ());
        if (width <= 1) {
            NekoAdventureConstants.LOGGER.info("detect room distance by structure failed, structure too short: {}", structureId);
            return 8;
        }
        return (width - 1) / 2;
    }

    private Identifier getPoolPath(World world) {
        int levelData = getLevelData(world);
        String dimensionPath = world.getRegistryKey().getValue().getPath();
        String levelPath;
        //偶
        if (levelData % 2 == 0) {
            levelPath = (levelData - 1) + "-" + levelData;
        }
        //奇
        else {
            levelPath = levelData + "-" + (levelData + 1);
        }
        String poolPath = dimensionPath + "/level/" + levelPath + "/start_room/setting";
        if (world instanceof ServerWorld serverWorld) {
            //模板池的命名空间同样不固定，遍历所有模板池按路径匹配
            Registry<StructurePool> poolRegistry = serverWorld.getRegistryManager().get(RegistryKeys.TEMPLATE_POOL);
            List<Identifier> candidates = new ArrayList<>();
            for (RegistryKey<StructurePool> poolKey : poolRegistry.getKeys()) {
                Identifier poolId = poolKey.getValue();
                if (poolId.getPath().equals(poolPath)) {
                    candidates.add(poolId);
                }
            }
            if (!candidates.isEmpty()) {
                candidates.sort(Comparator.comparing(Identifier::getNamespace, MazeBlockToolManager.namespacePriority(serverWorld)));
                return candidates.get(0);
            }
        }
        //找不到时返回维度命名空间下的路径，由调用方 containsId 检查并报错
        return new Identifier(world.getRegistryKey().getValue().getNamespace(), poolPath);
    }
}
