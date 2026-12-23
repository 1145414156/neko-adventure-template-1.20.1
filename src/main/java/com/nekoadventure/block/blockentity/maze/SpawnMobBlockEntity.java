package com.nekoadventure.block.blockentity.maze;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.block.ModBlocks;
import com.nekoadventure.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.block.maze.MazeRoomStageBlock;
import com.nekoadventure.block.specialroomblock.BossRoomBlock;
import com.nekoadventure.network.maze.SpawnMobBlockIdInputNetworking;
import com.nekoadventure.other.mazeApart.MazeDataManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;

//这个方块的作用有:
//1.当有玩家接近时，生成怪物/boss
//生成的办法是按照自己储存的数据或者是其他方块的储存数据生成对应怪物
public class SpawnMobBlockEntity extends AbstractMazeBlockEntity {
    /** boss 生成时搜索玩家的最大距离，需覆盖 boss 房间（96x96）对角线范围 */
    private static final double BOSS_FACE_PLAYER_RANGE = 96.0;

    private String customBossEntityId = null;

    private int roomRange;

    public SpawnMobBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.SPAWN_MOB_ENTITY_BLOCK_ENTITY, pos, state);
    }

    public void requestBossEntityIdInput(ServerPlayerEntity player) {
        SpawnMobBlockIdInputNetworking.sendOpenInput(player, pos, customBossEntityId == null ? "" : customBossEntityId);
    }

    public void applyBossEntityIdInput(ServerPlayerEntity player, String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            customBossEntityId = null;
            markDirty();
            player.sendMessage(Text.of(" 成功清除boss数据"),false);
            return;
        }
        Identifier entityId = Identifier.tryParse(trimmed);
        if (entityId == null || Registries.ENTITY_TYPE.getOrEmpty(entityId).isEmpty()) {
            customBossEntityId = null;
            markDirty();
            player.sendMessage(Text.literal(" 非法的boss数据qwq"),false);
            return;
        }
        customBossEntityId = entityId.toString();
        markDirty();
        player.sendMessage(Text.of(" 成功设置了boss的数据"+input),false);
    }

    private List<PlayerEntity> getPlayersInRange(double expand) {
        if (world == null || pos == null) return List.of();
        Box detectionBox = getBox().expand(expand);
        return world.getEntitiesByClass(
                PlayerEntity.class,
                detectionBox,
                player -> player.isAlive() && !player.isSpectator()
        );
    }

    private @NotNull Box getBox() {
        if (roomRange <= 0) {
            if (this.getWorld() != null) {
                MazeDataManager mazeDataManager = MazeDataManager.get(this.getWorld());
                if (mazeDataManager != null) {
                    roomRange = mazeDataManager.getMazeRange();
                }
            }
        }
        int range = roomRange - 1;
        double minX = pos.getX() - range + 0.5;
        double minY = pos.getY() - 2;
        double minZ = pos.getZ() - range + 0.5;
        double maxX = pos.getX() + range - 0.5;
        double maxY = pos.getY() + 16;
        double maxZ = pos.getZ() + range - 0.5;
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private Vec3d findSafeSpawnPos(ServerWorld world, Entity entity, BlockPos spawnerPos) {
        Box entityBox = entity.getBoundingBox();
        double xLen = entityBox.getXLength();
        double yLen = entityBox.getYLength();
        double zLen = entityBox.getZLength();

        double cx = spawnerPos.getX() + 0.5;
        double cz = spawnerPos.getZ() + 0.5;
        double baseY = spawnerPos.getY() + 1.0;

        int maxRadius = Math.max(3, (int) Math.ceil(Math.max(xLen, Math.max(yLen, zLen))));
        int minDy = -2;
        int maxDy = 2;

        for (int r = 0; r <= maxRadius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (r > 0 && Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    for (int dy = minDy; dy <= maxDy; dy++) {
                        double x = cx + dx;
                        double y = baseY + dy;
                        double z = cz + dz;

                        Box box = new Box(
                                x - xLen / 2.0, y, z - zLen / 2.0,
                                x + xLen / 2.0, y + yLen, z + zLen / 2.0
                        );

                        if (!world.isSpaceEmpty(null, box)) {
                            continue;
                        }
                        BlockPos below = BlockPos.ofFloored(x, y - 0.1, z);
                        if (!world.getBlockState(below).isSolidBlock(world, below)) {
                            continue;
                        }
                        return new Vec3d(x, y, z);
                    }
                }
            }
        }

        return new Vec3d(cx, baseY, cz);
    }

    private boolean spawnMobInRange() {
        World world = this.getWorld();
        if (world == null) {
            return false;
        }

        BlockPos selfPos = this.getPos();
        BlockPos belowPos = selfPos.down(1);
        BlockState belowState = world.getBlockState(belowPos);

        boolean isBossRoomBlock = belowState.isOf(ModBlocks.BOSS_ROOM_BLOCK);
        boolean isBossActive = isBossRoomBlock
                && belowState.equals(ModBlocks.BOSS_ROOM_BLOCK.getDefaultState()
                .with(BossRoomBlock.CAN_TELEPORT, false));

        int minX, maxX, minY, maxY, minZ, maxZ;
        if (isBossRoomBlock) {
            minX = selfPos.getX() - 48;
            maxX = selfPos.getX() + 48;
            minY = selfPos.getY() - 1;
            maxY = selfPos.getY() + 5;
            minZ = selfPos.getZ() - 48;
            maxZ = selfPos.getZ() + 48;
        } else {
            Box detectionBox = getBox();
            minX = (int) Math.floor(detectionBox.minX);
            maxX = (int) Math.ceil(detectionBox.maxX);
            minY = (int) Math.floor(detectionBox.minY);
            maxY = (int) Math.ceil(detectionBox.maxY);
            minZ = (int) Math.floor(detectionBox.minZ);
            maxZ = (int) Math.ceil(detectionBox.maxZ);
        }

        boolean ifSpawner = false;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos checkPos = new BlockPos(x, y, z);
                    BlockState blockState = world.getBlockState(checkPos);

                    if (!blockState.isOf(ModBlocks.STORED_MOB_BLOCK)) {
                        continue;
                    }

                    StoredMobBlockEntity storedMob = null;
                    if (!isBossActive && world.getBlockEntity(checkPos) instanceof StoredMobBlockEntity be) {
                        storedMob = be;
                    }

                    world.setBlockState(checkPos, Blocks.AIR.getDefaultState());
                    world.syncWorldEvent(2001, checkPos, Block.getRawIdFromState(blockState));

                    if (isBossActive) {
                        spawnBossAt(checkPos);
                        if (isBossRoomBlock) {
                            BossRoomBlock.setCanTeleport(world, belowPos, false);
                        }
                    } else {
                        if (storedMob != null) {
                            if (!spawnFromStoredMob(storedMob, checkPos)) {
                                NekoAdventure.LOGGER.warn(
                                        "SpawnMobBlockEntity at {}: StoredMobBlock {} 配置无效，忽略本次生成",
                                        pos, checkPos);
                            }
                        } else {
                            NekoAdventure.LOGGER.warn(
                                    "SpawnMobBlockEntity at {}: StoredMobBlock {} 没有 BlockEntity，忽略本次生成",
                                    pos, checkPos);
                        }
                    }

                    world.setBlockState(selfPos, Blocks.AIR.getDefaultState());
                    ifSpawner = true;
                }
            }
        }
        return ifSpawner;
    }

    private void spawnBossAt(BlockPos spawnerPos) {
        if (world == null) {
            return;
        }
        clearRoomItemEntity(world, spawnerPos);
        if (!spawnCustomBossEntity(spawnerPos)) {
            NekoAdventure.LOGGER.warn(
                    "SpawnMobBlockEntity at {}: boss 实体配置无效（customBossEntityId={}），忽略本次 boss 生成",
                    pos, customBossEntityId);
        }
    }

    private boolean spawnFromStoredMob(StoredMobBlockEntity storedMob, BlockPos spawnerPos) {
        if (!(world instanceof ServerWorld serverWorld)) return false;

        int floor = 1;
        MazeDataManager mazeDataManager = MazeDataManager.get(serverWorld);
        if (mazeDataManager != null) {
            floor = mazeDataManager.getLevelData();
        }

        List<StoredMobBlockEntity.MobSpawnEntry> entries = storedMob.getEntries();
        if (entries.isEmpty()) {
            NekoAdventure.LOGGER.warn(
                    "SpawnMobBlockEntity at {}: StoredMobBlock {} entries 为空",
                    pos, storedMob.getPos());
            return false;
        }

        int total = 0;
        for (var entry : entries) total += entry.probability();
        if (total <= 0) {
            NekoAdventure.LOGGER.warn(
                    "SpawnMobBlockEntity at {}: StoredMobBlock {} 总概率为 0",
                    pos, storedMob.getPos());
            return false;
        }

        int roll = serverWorld.random.nextInt(100) + 1;
        if (roll > total) {
            NekoAdventure.LOGGER.info(
                    "SpawnMobBlockEntity at {}: StoredMobBlock roll={} > total={}%，本次不生成任何怪物",
                    pos, roll, total);
            return true;
        }

        int acc = 0;
        StoredMobBlockEntity.MobSpawnEntry selected = null;
        for (var entry : entries) {
            acc += entry.probability();
            if (roll <= acc) { selected = entry; break; }
        }
        if (selected == null) {
            NekoAdventure.LOGGER.warn(
                    "SpawnMobBlockEntity at {}: StoredMobBlock {} 概率匹配失败（roll={}，total={}）",
                    pos, storedMob.getPos(), roll, total);
            return false;
        }

        int spawnedCount = 0;
        for (Map.Entry<EntityType<?>, StoredMobBlockEntity.MobData> mob : selected.mobs().entrySet()) {
            EntityType<?> type = mob.getKey();
            StoredMobBlockEntity.MobData data = mob.getValue();
            int count = data.randomCount(serverWorld.random, floor);

            for (int i = 0; i < count; i++) {
                Entity entity = type.create(serverWorld);
                if (entity == null) {
                    NekoAdventure.LOGGER.warn(
                            "SpawnMobBlockEntity at {}: 实体 {} 创建失败，跳过",
                            pos, Registries.ENTITY_TYPE.getId(type));
                    continue;
                }

                if (data.nbt() != null) {
                    try {
                        entity.readNbt(data.nbt());
                    } catch (Exception e) {
                        NekoAdventure.LOGGER.warn(
                                "SpawnMobBlockEntity at {}: 为 {} 应用 NBT 失败: {}",
                                pos, Registries.ENTITY_TYPE.getId(type), e.getMessage());
                    }
                }

                Vec3d spawnPos = findSafeSpawnPos(serverWorld, entity, spawnerPos);
                entity.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
                serverWorld.spawnEntity(entity);
                spawnedCount++;
            }
        }

        NekoAdventure.LOGGER.info(
                "SpawnMobBlockEntity at {}: 从 StoredMobBlock {} 生成族群（floor={}，roll={}，概率={}%，共 {} 只）",
                pos, storedMob.getPos(), floor, roll, selected.probability(), spawnedCount);
        return true;
    }

    private void clearRoomItemEntity(World world, BlockPos center) {
        Box box = new Box(
                center.getX() - 32, center.getY() - 24, center.getZ() - 32,
                center.getX() + 32, center.getY(),      center.getZ() + 32
        );
        List<ItemEntity> itemEntities = world.getEntitiesByClass(ItemEntity.class, box, e -> true);
        if (!itemEntities.isEmpty()) {
            for (ItemEntity item : itemEntities) {
                item.kill();
            }
            NekoAdventure.LOGGER.info("SpawnMobBlockEntity at {}: 清理了 {} 个掉落物", pos, itemEntities.size());
        }
    }

    private boolean spawnCustomBossEntity(BlockPos spawnerPos) {
        if (customBossEntityId == null || customBossEntityId.isBlank()) return false;
        if (!(world instanceof ServerWorld serverWorld)) return false;

        Identifier entityId = Identifier.tryParse(customBossEntityId);
        if (entityId == null) {
            NekoAdventure.LOGGER.warn("SpawnMobBlockEntity at {}: 自定义boss实体ID '{}' 无法解析",
                    pos, customBossEntityId);
            return false;
        }

        Optional<EntityType<?>> entityTypeOptional = Registries.ENTITY_TYPE.getOrEmpty(entityId);
        if (entityTypeOptional.isEmpty()) {
            NekoAdventure.LOGGER.warn("SpawnMobBlockEntity at {}: 注册表中不存在实体 {}", pos, entityId);
            return false;
        }

        Entity entity = entityTypeOptional.get().create(serverWorld);
        if (entity == null) {
            NekoAdventure.LOGGER.warn("SpawnMobBlockEntity at {}: 实体 {} 创建失败", pos, entityId);
            return false;
        }

        Vec3d spawnPos = findSafeSpawnPos(serverWorld, entity, spawnerPos);
        entity.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
        faceNearestPlayer(serverWorld, entity, spawnPos);
        serverWorld.spawnEntity(entity);

        NekoAdventure.LOGGER.info("SpawnMobBlockEntity at {}: 已生成自定义boss实体 {}，位置 {}",
                pos, entityId, spawnPos);
        return true;
    }

    private void faceNearestPlayer(ServerWorld serverWorld, Entity entity, Vec3d spawnPos) {
        PlayerEntity target = serverWorld.getClosestPlayer(
                spawnPos.x, spawnPos.y, spawnPos.z, BOSS_FACE_PLAYER_RANGE,
                candidate -> candidate instanceof PlayerEntity player
                        && player.isAlive() && !player.isSpectator());
        if (target == null) {
            return;
        }

        double dx = target.getX() - spawnPos.x;
        double dz = target.getZ() - spawnPos.z;
        double dy = target.getEyeY() - entity.getEyeY();
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) (-(MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));

        entity.setYaw(yaw);
        entity.setPitch(MathHelper.clamp(pitch, -60.0F, 60.0F));
        if (entity instanceof LivingEntity livingEntity) {
            livingEntity.headYaw = yaw;
            livingEntity.bodyYaw = yaw;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (customBossEntityId != null) {
            nbt.putString("CustomBossEntityId", customBossEntityId);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        customBossEntityId = nbt.contains("CustomBossEntityId", NbtCompound.STRING_TYPE)
                ? nbt.getString("CustomBossEntityId") : null;
    }

    private boolean isMazeDimension(ServerWorld world) {
        TagKey<DimensionType> isMazeTag = TagKey.of(
                RegistryKeys.DIMENSION_TYPE,
                new Identifier(NekoAdventure.MOD_ID, "is_maze")
        );
        return world.getDimensionEntry().isIn(isMazeTag);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (world.isClient) return;
        if (world instanceof ServerWorld serverWorld) {
            if (isMazeDimension(serverWorld)) {
                if (!getPlayersInRange(0).isEmpty()) {
                    if (world.getBlockState(pos.down(1)).isOf(ModBlocks.MAZE_ROOM_STAGE_BLOCK)) {
                        world.setBlockState(pos.down(1), ModBlocks.MAZE_ROOM_STAGE_BLOCK.getDefaultState()
                                .with(MazeRoomStageBlock.MAZE_STAGE, 1));
                    }
                    for (PlayerEntity player : getPlayersInRange(0)) {
                        if (!(player.isCreative() && !player.isSpectator()) && spawnMobInRange()) {
                            player.sendMessage(Text.of("开始战斗"), true);
                        }
                    }
                    List<PlayerEntity> allPlayerInRange = getPlayersInRange(3.5);
                    PlayerEntity player = world.getClosestPlayer(
                            pos.getX(), pos.getY() + 1, pos.getZ(), getBox().maxX, true);
                    allPlayerInRange.forEach(p -> {
                        if (player != null && !p.equals(player)) {
                            p.teleport(player.getX(), player.getY() + 0.1, player.getZ());
                        }
                    });
                }
            }
        }
    }
}