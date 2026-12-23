package com.nekoadventure.other.mazeApart;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.block.ModBlocks;
import com.nekoadventure.block.specialroomblock.AbstractRoomBlock;
import com.nekoadventure.block.specialroomblock.BossRoomBlock;
import com.nekoadventure.block.specialroomblock.ShopRoomBlock;
import com.nekoadventure.block.specialroomblock.TreasureRoomBlock;
import com.nekoadventure.item.ModItems;
import com.nekoadventure.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.item.soulItem.AbstractSoulItem;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.LightingProvider;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

//这个类是用来专门放置特殊房间的类（例如藏宝房和商店就在这里）
public class MazeStructureBuilder {
    public final int MIN_IMPASSE_COUNT = 3;

    private int roomRange;
    private List<MazePosNBTCompound> calculateRoomType(World world, int gateCount) {
        List<MazePosNBTCompound> impasse = new ArrayList<>();
        MazeDataManager data = MazeDataManager.get(world);
        if (data != null) {
            List<MazePosNBTCompound> allData = data.getInitialData();
            if (!allData.isEmpty()) {
                for (MazePosNBTCompound roomData : allData) {
                    if (roomData.gateCount()== gateCount) {
                        impasse.add(roomData);
                    }
                }
            }
        }
        return impasse;
    }

    //这个方法是执行放置的入口
    public void placeAllSpecialRoom(World world) {
        if (!world.isClient) {
            MazeDataManager mazeDataManager=MazeDataManager.get(world);
            if (roomRange<=0){
                if (mazeDataManager!=null){
                    roomRange=mazeDataManager.getMazeRange();
                }
            }
            int range=roomRange;
            List<MazePosNBTCompound> impasse = calculateRoomType(world, 1);
            int impasseCount;
            if (!impasse.isEmpty()) {impasseCount=impasse.size();}
            else {impasseCount=0;}
            //这个是处理当死胡同不够的时候的情况
            if (impasseCount < MIN_IMPASSE_COUNT) {
                System.err.println("Impasse count is less than "+MIN_IMPASSE_COUNT+"!");
                impasse.addAll(Stream.concat(calculateRoomType(world, 3).stream(), calculateRoomType(world, 2).stream()).toList());
                impasseCount =impasse.size();
                if (impasseCount<MIN_IMPASSE_COUNT) {
                    if (mazeDataManager != null) {
                        mazeDataManager.clearAllData();
                    }
                    throw new RuntimeException("Impasse count is less than " + MIN_IMPASSE_COUNT + "!");
                }
                else {
                    placeBaseSpecialRooms(impasse,world,range);
                }
            }
            //这个是当死胡同刚好的时候
            else if (impasseCount== MIN_IMPASSE_COUNT) {
                placeBaseSpecialRooms(impasse, world,range);
            }
            //这个是死胡同多于正常数的时候（就是正常情况）
            else {
                placeBaseSpecialRooms(impasse, world,range);
                placeMoreSpecialRooms(impasse, impasseCount - MIN_IMPASSE_COUNT,world,range);
            }
        }
    }

    //这个方法的作用是在放置完特殊房间后，立刻重新计算所有特殊房间区域的光照
    //服务端光照引擎重算完成后会主动把新的光照数据推送回所有客户端，从而消除全黑房间
    public void recalculateRoomLight(World world, List<MazePosNBTCompound> rooms,int roomHeight) {
        if (world==null)return;
        if (roomRange<=0){
            MazeDataManager mazeDataManager=MazeDataManager.get(world);
            if (mazeDataManager!=null){
                roomRange=mazeDataManager.getMazeRange();
            }
        }
        if (!(world instanceof ServerWorld serverWorld) || rooms.isEmpty()) {
            return;
        }
        LightingProvider lightingProvider = serverWorld.getChunkManager().getLightingProvider();
        for (MazePosNBTCompound room : rooms) {
            BlockPos center = room.roomCenter();
            int distance =roomRange;
            if (distance <= 0) {
                distance = 8;
            }
            //水平方向把大门和伪装墙的厚度也算进去，垂直方向按房间高度留出余量
            int margin = 3;
            int minY = Math.max(serverWorld.getBottomY() + 1, center.getY() - 4);
            int maxY = Math.min(serverWorld.getTopY() - 1, center.getY() + roomHeight);
            BlockPos minPos = new BlockPos(
                    center.getX() - distance - margin,
                    minY,
                    center.getZ() - distance - margin
            );
            BlockPos maxPos = new BlockPos(
                    center.getX() + distance + margin,
                    maxY,
                    center.getZ() + distance + margin
            );
            for (BlockPos pos : BlockPos.iterate(minPos, maxPos)) {
                lightingProvider.checkBlock(pos);
            }

            //开发辅助
            NekoAdventure.LOGGER.info("calculating room light:center: {} range: {} to {}", center, minPos, maxPos);
            //开发辅助
        }
    }

    //这个方法是在光照重算完成后，把每个房间所在区块的完整区块数据（方块+光照快照）
    public void resendRoomChunks(World world, List<MazePosNBTCompound> rooms) {
        if (world==null)return;
        if (roomRange<=0){
            MazeDataManager mazeDataManager=MazeDataManager.get(world);
            if (mazeDataManager!=null){
                roomRange=mazeDataManager.getMazeRange();
            }
        }
        if (!(world instanceof ServerWorld serverWorld) || rooms.isEmpty()) {
            return;
        }
        Set<ChunkPos> chunkPositions = new HashSet<>();
        for (MazePosNBTCompound room : rooms) {
            BlockPos center = room.roomCenter();
            int distance = roomRange;
            if (distance <= 0) {
                distance = 8;
            }
            int margin = 3;
            int minChunkX = (center.getX() - distance - margin) >> 4;
            int maxChunkX = (center.getX() + distance + margin) >> 4;
            int minChunkZ = (center.getZ() - distance - margin) >> 4;
            int maxChunkZ = (center.getZ() + distance + margin) >> 4;
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                    chunkPositions.add(new ChunkPos(chunkX, chunkZ));
                }
            }
        }

        ServerChunkManager chunkManager = serverWorld.getChunkManager();
        LightingProvider lightingProvider = chunkManager.getLightingProvider();
        for (ChunkPos chunkPos : chunkPositions) {
            WorldChunk worldChunk = chunkManager.getWorldChunk(chunkPos.x, chunkPos.z);
            if (worldChunk == null) {
                continue;
            }
            ChunkDataS2CPacket chunkDataPacket = new ChunkDataS2CPacket(worldChunk, lightingProvider, null, null);
            for (ServerPlayerEntity player : chunkManager.threadedAnvilChunkStorage.getPlayersWatchingChunk(chunkPos)) {
                player.sendChunkPacket(chunkPos, chunkDataPacket);
            }
        }
    }

    public void clearRoomItemEntity(World world) {
        MazeDataManager data = MazeDataManager.get(world);
        if (data != null) {
            List<MazePosNBTCompound> allRoom= data.getInitialData();
            for(MazePosNBTCompound roomData : allRoom) {
                int roomDistance = data.getMazeRange();
                BlockPos pos=new BlockPos(roomData.roomCenter());
                List<ItemEntity> entities= world.getEntitiesByClass(
                        ItemEntity.class,
                        new Box(pos.getX()+roomDistance,pos.getY()+roomDistance,pos.getZ()+roomDistance
                        ,pos.getX()-roomDistance,pos.getY()-roomDistance,pos.getZ()-roomDistance),
                        entity -> true

                );
                for (Entity entity : entities) {
                    entity.kill();
                }
            }
        }
    }

    private void placeBaseSpecialRooms(List<MazePosNBTCompound> roomData, World world,int roomRange) {
        //boss房
        BlockPos bossRoomCenter = roomData.get(0).roomCenter();
        placeStructure(world, bossRoomCenter, "boss_room",roomRange);
        placeGateForRoom(world, bossRoomCenter, roomRange, false);
        Block bossBlock = world.getBlockState(bossRoomCenter).getBlock();
        if (bossBlock instanceof BossRoomBlock bossRoomBlock) {
            bossRoomBlock.placeOn(bossRoomCenter, world.getPlayers().get(0));
        }

        //宝箱房
        BlockPos treasureRoomCenter = roomData.get(1).roomCenter();
        placeStructure(world, treasureRoomCenter, "treasure_room",roomRange);
        placeGateForRoom(world, treasureRoomCenter, roomRange, false);
        Block treasureBlock = world.getBlockState(treasureRoomCenter).getBlock();
        if (treasureBlock instanceof TreasureRoomBlock treasureRoomBlock) {
            treasureRoomBlock.placeOn(treasureRoomCenter, world.getPlayers().get(0));
        }

        //商店
        BlockPos shopRoomCenter = roomData.get(2).roomCenter();
        placeStructure(world, shopRoomCenter, "shop_room",roomRange);
        placeGateForRoom(world, shopRoomCenter, roomRange, false);
        Block shopBlock=world.getBlockState(shopRoomCenter).getBlock();
        if (shopBlock instanceof ShopRoomBlock shopRoomBlock){
            shopRoomBlock.placeOn(shopRoomCenter, world.getPlayers().get(0));
        }
    }

    //这个是用来额外再生成更多的特殊房间（例如隐藏房，重铸房）
    private void placeMoreSpecialRooms(List<MazePosNBTCompound> roomData, int roomCount, World world,int roomRange) {
        MazeDataManager mazeDataManager=MazeDataManager.get(world);
        int level=1;
        if (mazeDataManager != null) {
            level=mazeDataManager.getLevelData();
        }
        //第一层不会刷新其他全部特殊房间
        if (level>1) {
            record RoomConfig(java.util.function.Function<World, String> provider, int probability, List<String> roomTypes) {}

            List<RoomConfig> roomConfigs = new ArrayList<>(List.of(
                    new RoomConfig(this::placeStrangeRoomOrGambleRoom, 75, List.of("strange_room", "gamble_room")),
                    new RoomConfig(this::placeConcealRoomOrSoulRoom, 75, List.of("conceal_room", "soul_room")),
                    new RoomConfig(this::placeResetRoomOrSmeltRoom, 75, List.of("reset_room", "smelt_room")),
                    new RoomConfig(this::placeForgeRoomOrFoodRoom, 75, List.of("forge_room", "food_room")),
                    new RoomConfig(this::placeMineralRoom, 75, List.of("mineral_room"))
            ));
            roomConfigs.removeIf(config -> config.roomTypes().stream().noneMatch(type -> hasRoomStructure(world, type)));
            Collections.shuffle(roomConfigs);
            int maxRooms = Math.min(roomCount, roomConfigs.size());

            for (int i = 0; i < maxRooms; i++) {
                int roomIndex = 3 + i;
                RoomConfig config = roomConfigs.get(i);

                if (Random.create().nextInt(100) + 1 <= config.probability()) {
                    String roomType = config.provider().apply(world);
                    if (roomType == null) {
                        continue;
                    }
                    BlockPos roomPos = roomData.get(roomIndex).roomCenter();
                    placeStructure(world, roomPos, roomType, this.roomRange);
                    placeGateForRoom(world, roomPos, roomRange, roomType.equals("conceal_room"));
                    if (world.getBlockState(roomPos).getBlock() instanceof AbstractRoomBlock roomBlock){
                        roomBlock.placeOn(roomPos, world.getPlayers().get(0));
                    }
                }
            }

        }
    }

    private String placeStrangeRoomOrGambleRoom(World world){
        boolean strangeExists = hasRoomStructure(world, "strange_room");
        boolean gambleExists = hasRoomStructure(world, "gamble_room");
        if (!strangeExists && !gambleExists) {
            return null;
        }
        if (!gambleExists) {
            return "strange_room";
        }
        if (!strangeExists) {
            return "gamble_room";
        }
        String room = "strange_room";
        if (world instanceof ServerWorld serverWorld) {
            for (PlayerEntity player : serverWorld.getPlayers()) {
                int coinCount=0;
                for (ItemStack itemStack : player.getInventory().main) {
                    if (itemStack.getItem() == ModItems.COIN) {
                        coinCount += itemStack.getCount();
                    }
                }
                if (coinCount <= 10) {
                    if (Random.create().nextInt(100)+1<50-(coinCount-8)*5){
                    room = "gamble_room";
                    break;
                    }
                }
            }
        }
        return room;
    }
    private String placeConcealRoomOrSoulRoom(World world) {
        boolean concealExists = hasRoomStructure(world, "conceal_room");
        boolean soulExists = hasRoomStructure(world, "soul_room");
        if (!concealExists && !soulExists) {
            return null;
        }
        if (!soulExists) {
            return "conceal_room";
        }
        if (!concealExists) {
            return "soul_room";
        }
        String room = "conceal_room";
        boolean haveSoul =false;
        if (world instanceof ServerWorld serverWorld) {
            for (PlayerEntity player : serverWorld.getPlayers()) {
                for (ItemStack itemStack : player.getInventory().main) {
                    if (itemStack.getItem() instanceof AbstractSoulItem) {
                        if (Random.create().nextInt(100) + 1 <= 50) {
                            haveSoul =true;
                        }
                        break;
                    }
                }
            }
            if (!haveSoul){room="soul_room";}
        }
        return room;
    }
    private String placeResetRoomOrSmeltRoom(World world) {
        boolean resetExists = hasRoomStructure(world, "reset_room");
        boolean smeltExists = hasRoomStructure(world, "smelt_room");
        if (!resetExists && !smeltExists) {
            return null;
        }
        if (!smeltExists) {
            return "reset_room";
        }
        if (!resetExists) {
            return "smelt_room";
        }
        String room = "reset_room";
        if (world instanceof ServerWorld serverWorld) {
            for (PlayerEntity player : serverWorld.getPlayers()) {
                int nekoItemCount = 0;
                for (ItemStack itemStack : player.getInventory().main) {
                    if (itemStack.getItem() instanceof AbstractNekoItem) {
                        nekoItemCount += itemStack.getCount();
                    }
                }
                if (nekoItemCount > 5) {
                    room = "smelt_room";
                    break;
                }
                if (Random.create().nextInt(100) + 1 <= 50) {
                    room = "smelt_room";
                    break;
                }
            }
        }
        return room;
    }
    private String placeForgeRoomOrFoodRoom(World world) {
        boolean forgeExists = hasRoomStructure(world, "forge_room");
        boolean foodExists = hasRoomStructure(world, "food_room");
        if (!forgeExists && !foodExists) {
            return null;
        }
        if (!foodExists) {
            return "forge_room";
        }
        if (!forgeExists) {
            return "food_room";
        }
        String room = "forge_room";
        if (world instanceof ServerWorld serverWorld) {
            for (PlayerEntity player : serverWorld.getPlayers()) {
                int foodCount = 0;
                for (ItemStack itemStack : player.getInventory().main) {
                    if (!itemStack.isEmpty() && itemStack.getItem().isFood()) {
                        foodCount += itemStack.getCount();
                    }
                }
                if (foodCount > 64) {
                    if (world.random.nextBoolean()) {
                        room = "food_room";
                        break;
                    }
                }
            }
        }
        return room;
    }

    //矿场
    private String placeMineralRoom(World world) {
        if (!hasRoomStructure(world, "mineral_room")) {
            return null;
        }
        return "mineral_room";
    }

    private boolean hasRoomStructure(World world, String roomType) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return false;
        }
        Identifier path=getPath(serverWorld, roomType);
        if (path == null) {
            return false;
        }
        StructureTemplateManager structureManager = serverWorld.getStructureTemplateManager();
        return structureManager.getTemplate(path).isPresent();
    }

    public void placeStructure(World world, BlockPos pos, String roomType, int roomRange) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        Identifier structurePath = getPath(world, roomType);
        if (structurePath == null) {
            return;
        }

        StructureTemplateManager structureManager = serverWorld.getStructureTemplateManager();
        Optional<StructureTemplate> optional = structureManager.getTemplate(structurePath);
        BlockPos placePos = new BlockPos(pos.getX() - roomRange, pos.getY() - 1, pos.getZ() - roomRange);
        if (optional.isPresent()) {
            StructureTemplate template = optional.get();
            StructurePlacementData placementData = new StructurePlacementData()
                    .setMirror(BlockMirror.NONE)
                    .setRotation(BlockRotation.NONE)
                    .setPosition(placePos)
                    .setUpdateNeighbors(true)
                    .setIgnoreEntities(false)
                    .setInitializeMobs(true);
            template.place(serverWorld, placePos, placePos, placementData, Random.create(), 2);

            NekoAdventure.LOGGER.info("place special room : {} in: {}", structurePath, pos);
        }
    }

    private Identifier getPath(World world, String roomType) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return null;
        }
        MazeDataManager data = MazeDataManager.get(world);
        int level = 1;
        if (data != null) {
            level = data.getLevelData();
        }
        String roomLevelPath;
        if (level % 2 == 0) {
            roomLevelPath = (level - 1) + "-" + level;
        } else {
            roomLevelPath = level + "-" + (level + 1);
        }
        String dimensionPath = world.getRegistryKey().getValue().getPath();
        StructureTemplateManager structureManager = serverWorld.getStructureTemplateManager();
        String levelBasePath = dimensionPath + "/specific_room/" + roomType + "/" + roomLevelPath + "/";
        if (hasStructureFolder(serverWorld, levelBasePath)) {
            return tryResolveRoomTemplate(structureManager, levelBasePath, roomType);
        }
        String genericBasePath = dimensionPath + "/specific_room/" + roomType + "/";
        return tryResolveRoomTemplate(structureManager, genericBasePath, roomType);
    }
    private boolean hasStructureFolder(ServerWorld serverWorld, String folderPath) {
        String normalizedPath = folderPath.endsWith("/")
                ? folderPath.substring(0, folderPath.length() - 1)
                : folderPath;
        Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(NekoAdventure.MOD_ID);
        if (container.isPresent()) {
            for (Path root : container.get().getRootPaths()) {
                Path folder = root.resolve("data")
                        .resolve(NekoAdventure.MOD_ID)
                        .resolve("structures")
                        .resolve(normalizedPath);
                if (Files.isDirectory(folder)) {
                    return true;
                }
            }
        }
        return !serverWorld.getServer().getResourceManager().findResources(
                "structures/" + normalizedPath,
                id -> id.getNamespace().equals(NekoAdventure.MOD_ID)
                        && id.getPath().endsWith(".nbt")
        ).isEmpty();
    }
    private Identifier tryResolveRoomTemplate(StructureTemplateManager structureManager,
                                              String basePath, String roomType) {
        List<String> series = new ArrayList<>();
        for (int a = 1; ; a++) {
            String candidate = basePath + roomType + a;
            if (structureManager.getTemplate(new Identifier(NekoAdventure.MOD_ID, candidate)).isPresent()) {
                series.add(candidate);
            } else {
                break;
            }
        }
        if (!series.isEmpty()) {
            String pick = series.get(Random.create().nextInt(series.size()));
            return new Identifier(NekoAdventure.MOD_ID, pick);
        }
        String single = basePath + roomType;
        if (structureManager.getTemplate(new Identifier(NekoAdventure.MOD_ID, single)).isPresent()) {
            return new Identifier(NekoAdventure.MOD_ID, single);
        }
        return null;
    }


    //这个方法是给特殊房间放置大门的(因为有的大门会有问题)
    private void placeGateForRoom(World world, BlockPos roomCenter, int roomDistance, boolean isConcealRoom) {
        BlockState gateBlockState = ModBlocks.GATE_BLOCK.getDefaultState();
        BlockState disguiseBlockState = null;
        // 获取伪装方块材质
        if (isConcealRoom) {
            Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            for (Direction dir : dirs) {
                BlockPos checkPos = roomCenter.add(
                        dir.getOffsetX() * (roomDistance + 2), 5, dir.getOffsetZ() * (roomDistance + 2)
                );
                BlockState state = world.getBlockState(checkPos);
                if (!state.isAir() && !state.isOf(ModBlocks.GATE_BLOCK)) {
                    disguiseBlockState = state;
                    break;
                }
            }
            if (disguiseBlockState == null) {
                disguiseBlockState = Blocks.STONE.getDefaultState();
            }
        }

        BlockPos[] directions = {
                new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0),
                new BlockPos(0, 0, 1), new BlockPos(0, 0, -1)
        };

        for (BlockPos dir : directions) {
            int dx = dir.getX(), dz = dir.getZ();
            if (world.getBlockState(roomCenter.add(dx * roomDistance, 0, dz * roomDistance)).isAir()) {
                continue;
            }

            int tz = -dx;
            BlockPos gatePos = roomCenter.add(dx * (roomDistance + 1), 0, dz * (roomDistance + 1));
            BlockPos disguisePos = roomCenter.add(dx * (roomDistance + 2), 0, dz * (roomDistance + 2));
            for (int y = 0; y < 1; y++) {
                for (int w = -1; w <= 1; w++) {
                    world.setBlockState(gatePos.add(dz * w, y, tz * w), gateBlockState);
                }
            }

            // 如果是隐藏房，放置伪装墙并检查支撑
            if (isConcealRoom) {
                for (int y = 0; y <= 5; y++) {
                    for (int w = -1; w <= 1; w++) {
                        world.setBlockState(disguisePos.add(dz * w, y, tz * w), disguiseBlockState);
                    }
                }

                boolean hasSupport = true;
                for (int w = -1; w <= 1; w++) {
                    BlockPos below = disguisePos.add(dz * w, -1, tz * w);
                    if (!world.getBlockState(below).isSolidBlock(world, below)) {
                        hasSupport = false;
                        break;
                    }
                }
                if (!hasSupport) {
                    for (int y = 0; y <= 5; y++) {
                        for (int w = -1; w <= 1; w++) {
                            world.setBlockState(disguisePos.add(dz * w, y, tz * w), Blocks.AIR.getDefaultState());
                        }
                    }
                }
            }
        }
    }
}