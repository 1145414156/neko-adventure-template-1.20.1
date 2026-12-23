package com.nekoadventure.api.block.maze;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractStoredMobBlock extends Block implements BlockEntityProvider {

    public AbstractStoredMobBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    // ===================== 子类必须提供的实现 =====================

    /** 创建这个方块对应的 BlockEntity */
    @Override
    public abstract @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state);

    /**
     * 打开配置界面。
     * 调用时已保证：服务端、创造模式、ServerPlayerEntity、该位置 BlockEntity 非 null。
     */
    protected abstract void openConfigScreen(ServerPlayerEntity player, BlockPos pos, BlockEntity blockEntity);

    // ===================== 公共流程 =====================

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (!player.isCreative()) {
            return ActionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.SUCCESS;
        }
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity != null) {
            openConfigScreen(serverPlayer, pos, blockEntity);
        }
        return ActionResult.SUCCESS;
    }
}