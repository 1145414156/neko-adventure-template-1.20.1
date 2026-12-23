package com.nekoadventure.api.block.blockentity.maze;

import com.nekoadventure.api.block.maze.AbstractGateBlock;
import com.nekoadventure.api.tool.mazeapart.ClearRoomIssueRewardManager;
import com.nekoadventure.api.tool.mazeapart.MazeDataManager;
import com.nekoadventure.api.tool.mazeapart.MazeBlockToolManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;


//虽然说写了个抽象类吧，但是实际上可以直接用我主类里面的具体类MazeBlock，因为那东西就是给这个系统定制的(=w=)
public abstract class AbstractMazeBlockEntity extends BlockEntity implements BlockEntityTicker {

    private String customBlockId = null;

    public AbstractMazeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 进入房间时施加给玩家的药水效果 */
    protected abstract List<StatusEffect> getCurseEffects();

    /** 房间阶段方块状态（stage = 1 战斗中，stage = 2 已完成） */
    protected abstract BlockState getRoomStageState(int stage);

    /** 初等检测成功后替换的方块 */
    protected abstract Block getMazeStructureBlock();

    /** 创建清理房间后的奖励发放管理器 */
    protected abstract ClearRoomIssueRewardManager createRewardManager();

    @Override
    public void tick(World world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (world.isClient) return;
        if (world instanceof ServerWorld serverWorld) {
            //为迷宫维度
            if (isMazeDimension(serverWorld)) {
                //检测处于正确的房间状态
                manageErrorStateRoom(world, pos);
                //检测玩家并给予效果
                givePlayerEffectInRange(world);
                //清除错误的房间
                removeErrorMaze(world, pos);

                // 将初等合法的房间上方方块转换成子类规定的方块
                if (world.getBlockState(pos.up(1)).getBlock().equals(Blocks.BEDROCK)) {
                    world.setBlockState(pos.up(1), getMazeStructureBlock().getDefaultState());
                }

                // 奖励发放
                if (!hasMonstersInRange() && world.getBlockState(pos.up(2)).getBlock().equals(Blocks.AIR)) {
                    if (world.getBlockState(pos.up(1)).equals(getRoomStageState(1))) {
                        //发奖励
                        giveRewardForPlayers(world, pos);
                        //清墙皮(最外层的基岩)
                        removeBedrockForWorld(world, pos.up(1));
                    }
                }
            }
            else {
                removeErrorMaze(world, pos);
            }
        }
    }

    protected void givePlayerEffectInRange(World world) {
        if (!hasMonstersInRange()) return;
        List<PlayerEntity> players = world.getEntitiesByClass(
                PlayerEntity.class,
                createDetectionBox(),
                player -> player.isAlive() && !player.isSpectator()
        );
        List<StatusEffect> effects = getCurseEffects();
        for (PlayerEntity player : players) {
            if (player.isCreative() || player.isSpectator()) continue;
            for (StatusEffect effect : effects) {
                player.addStatusEffect(new StatusEffectInstance(effect, 5, 1, true, false));
            }
        }
    }

    protected void manageErrorStateRoom(World world, BlockPos pos) {
        List<PlayerEntity> players = world.getEntitiesByClass(
                PlayerEntity.class,
                createDetectionBox(),
                player -> player.isAlive() && !player.isSpectator()
        );
        if (players.isEmpty() && hasMonstersInRange()
                && world.getBlockState(pos.up(1)).equals(getRoomStageState(1))) {
            List<LivingEntity> entities = world.getEntitiesByClass(
                    LivingEntity.class,
                    createDetectionBox(),
                    entity -> entity.isAlive() && !(entity instanceof PlayerEntity)
            );
            for (LivingEntity entity : entities) {
                entity.kill();
            }
            world.setBlockState(pos.up(1), getRoomStageState(2));
            world.setBlockState(pos, Blocks.BEDROCK.getDefaultState());
        }
    }

    protected void giveRewardForPlayers(World world, BlockPos pos) {
        List<PlayerEntity> players = world.getEntitiesByClass(
                PlayerEntity.class,
                createDetectionBox(),
                player -> player.isAlive() && !player.isSpectator()
        );
        if (!players.isEmpty()) {
            List<StatusEffect> effects = getCurseEffects();
            for (PlayerEntity player : players) {
                for (StatusEffect effect : effects) {
                    player.removeStatusEffect(effect);
                }
                player.sendMessage(Text.of("房间清理完成！"), true);
                player.getWorld().playSound(null, player.getBlockPos(),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS, 1.0F, 1.0F);
                applyReward(player, world);
            }
        }
        world.setBlockState(pos.up(1), getRoomStageState(2));
        world.setBlockState(pos, Blocks.BEDROCK.getDefaultState());
    }

    /** 默认奖励发放；子类可覆写为不同奖励逻辑 */
    protected void applyReward(PlayerEntity player, World world) {
        createRewardManager().apply(player, world);
    }

    // ===================== 原有方法保持不变 =====================

    protected boolean hasMonstersInRange() {
        Box detectionBox = createDetectionBox();
        if (world != null) {
            List<HostileEntity> monsters = world.getEntitiesByClass(
                    HostileEntity.class,
                    detectionBox,
                    monster -> monster.isAlive() && !monster.isRemoved()
            );
            return !monsters.isEmpty();
        }
        return false;
    }

    protected Box createDetectionBox() {
        if (pos == null) return new Box(0, 0, 0, 0, 0, 0);
        int range = detectRoomDistance(world) - 1;
        double minX = pos.getX() - range - 1;
        double minY = pos.getY() - 3;
        double minZ = pos.getZ() - range - 1;
        double maxX = pos.getX() + range + 1;
        double maxY = pos.getY() + 15;
        double maxZ = pos.getZ() + range + 1;
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    protected int detectRoomDistance(World world) {
        if (world != null) {
            MazeDataManager mazeDataManager = MazeDataManager.get(world);
            if (mazeDataManager != null) {
                return mazeDataManager.getMazeRange();
            }
        }
        return 0;
    }

    protected void removeErrorMaze(World world, BlockPos pos) {
        int detectRange = detectRoomDistance(world);
        if (world instanceof ServerWorld serverWorld) {
            if (MazeBlockToolManager.isMazeDimension(serverWorld)) {
                if (detectMazeBlockAround(world, pos)) {
                    for (int c = detectRange; c >= -detectRange; c--) {
                        for (int d = detectRange; d >= -detectRange; d--) {
                            for (int e = 15; e >= 0; e--) {
                                world.setBlockState(new BlockPos(pos.getX() + c, pos.getY() + e, pos.getZ() + d), Blocks.AIR.getDefaultState());
                            }
                        }
                    }
                }
            } else {
                for (int c = detectRange + 1; c >= -detectRange - 1; c--) {
                    for (int d = detectRange + 1; d >= -detectRange - 1; d--) {
                        for (int e = 15; e >= 0; e--) {
                            world.setBlockState(new BlockPos(pos.getX() + c, pos.getY() + e, pos.getZ() + d), Blocks.AIR.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    protected boolean detectMazeBlockAround(World world, BlockPos pos) {
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (!(b == 0 && a == 0)) {
                    if (!world.getBlockState(new BlockPos(pos.getX() + a, pos.getY(), pos.getZ() + b)).equals(Blocks.BEDROCK.getDefaultState())) {
                        return false;
                    }
                }
            }
        }
        return world.getBlockState(pos.up(1)).isAir();
    }

    protected void removeBedrockForWorld(World world, BlockPos center) {
        int range = detectRoomDistance(world);
        if (range <= 0) return;
        int ceilingY = getCeilingHeight(world, center);
        Direction[] directions = {
                Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH
        };
        for (Direction direction : directions) {
            BlockPos gatePos = center.add(
                    direction.getOffsetX() * range, 0, direction.getOffsetZ() * range
            );
            if (world.getBlockState(gatePos).getBlock() instanceof AbstractGateBlock) {
                removeBedrockOnWall(world, center, direction, range, ceilingY);
            }
        }
    }

    private void removeBedrockOnWall(World world, BlockPos center, Direction direction, int range, int ceilingY) {
        int dx = direction.getOffsetX();
        int dz = direction.getOffsetZ();
        BlockPos gatePos = center.add(dx * range, 0, dz * range);
        BlockState sourceState = getCustomSourceState();
        if (sourceState == null) {
            System.out.println("read NBT fail");
            BlockPos sourcePos = gatePos.add(-dx, 5, -dz);
            sourceState = world.getBlockState(sourcePos);
            if (sourceState.isAir()) {
                sourcePos = gatePos.add(-dx * 2, 5, -dz * 2);
                sourceState = world.getBlockState(sourcePos);
                if (sourceState.isAir()) return;
            }
        }
        BlockPos innerPos = gatePos.add(-dx, 0, -dz);
        Direction leftDirection = direction.rotateYCounterclockwise();
        Direction rightDirection = direction.rotateYClockwise();
        BlockPos[] positionsToReplace = {
                innerPos.add(leftDirection.getOffsetX(), 0, leftDirection.getOffsetZ()),
                innerPos,
                innerPos.add(rightDirection.getOffsetX(), getCeilingHeight(world, center), rightDirection.getOffsetZ())
        };
        for (BlockPos pos : positionsToReplace) {
            BlockState currentState = world.getBlockState(pos);
            if (currentState.equals(Blocks.BEDROCK.getDefaultState())) {
                world.setBlockState(pos, sourceState);
            }
        }
        int fixedX = dx != 0 ? dx * range : 0;
        int fixedZ = dz != 0 ? dz * range : 0;
        for (int y = 0; y <= ceilingY - 1; y++) {
            for (int offset = -range + 1; offset <= range - 1; offset++) {
                BlockPos wallPos;
                if (dx != 0) {
                    wallPos = center.add(fixedX, y, offset);
                } else {
                    wallPos = center.add(offset, y, fixedZ);
                }
                BlockState currentState = world.getBlockState(wallPos);
                if (y > 0 && y < 5 && Math.abs(offset) <= 1) {
                    world.setBlockState(wallPos, Blocks.AIR.getDefaultState());
                } else if (!currentState.isAir()) {
                    world.setBlockState(wallPos, currentState.isOf(Blocks.BARRIER)
                            ? Blocks.AIR.getDefaultState()
                            : sourceState);
                }
            }
        }
    }

    private int getCeilingHeight(World world, BlockPos center) {
        int maxHeight = 64;
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        if (mazeDataManager != null) {
            maxHeight = mazeDataManager.getMazeHeight();
            if (maxHeight > 0) return maxHeight - 1;
        }
        for (int y = 0; y < maxHeight; y++) {
            BlockPos checkPos = center.add(0, y, 0);
            if (world.getBlockState(checkPos).getBlock() == Blocks.BEDROCK) {
                return y;
            }
        }
        return 1;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (customBlockId != null) {
            nbt.putString("CustomBlockId", customBlockId);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        customBlockId = nbt.contains("CustomBlockId", NbtCompound.STRING_TYPE) ? nbt.getString("CustomBlockId") : null;
    }

    private BlockState getCustomSourceState() {
        if (customBlockId == null || customBlockId.isBlank()) return null;
        Identifier blockId = Identifier.tryParse(customBlockId);
        if (blockId == null) return null;
        return Registries.BLOCK.getOrEmpty(blockId).map(Block::getDefaultState).orElse(null);
    }

    protected boolean isMazeDimension(ServerWorld serverWorld) {
        return MazeBlockToolManager.isMazeDimension(serverWorld);
    }
}