package com.nekoadventure.api.block.maze;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractSpawnMobBlock extends Block implements BlockEntityProvider {

    public static final IntProperty RANGE_MODE = IntProperty.of("range_mode", 0, 1);

    public AbstractSpawnMobBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(RANGE_MODE);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getStateManager().getDefaultState().with(RANGE_MODE, 0);
    }

    // ===================== 子类必须提供的抽象方法 =====================

    /** 方块下方必须是哪种方块才允许使用（比如 Boss 房底座） */
    protected abstract boolean isValidBelowBlock(BlockState belowState);

    /** 具体如何响应玩家的使用（比如打开输入界面） */
    protected abstract boolean handleUse(ServerPlayerEntity player, BlockEntity blockEntity);

    /** 每 tick 的具体行为 */
    protected abstract void tickBlockEntity(World world, BlockPos pos, BlockState state, BlockEntity blockEntity);

    // ===================== 公共流程 =====================

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.PASS;
        }
        if (!player.isCreative()
                || player.isSpectator()
                || !player.getStackInHand(hand).isEmpty()
                || !isValidBelowBlock(world.getBlockState(pos.down(1)))) {
            return ActionResult.PASS;
        }
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity != null && handleUse(serverPlayer, blockEntity)) {
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Nullable
    @Override
    public abstract BlockEntity createBlockEntity(BlockPos pos, BlockState state);

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) {
            return null;
        }
        return this::tickBlockEntity;
    }
}