package com.nekoadventure.block.maze;

import com.nekoadventure.block.blockentity.maze.StoredMobBlockEntity;
import com.nekoadventure.network.maze.StoredMobBlockNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class StoredMobBlock extends AbstractMazeBlock implements BlockEntityProvider {

    public StoredMobBlock(Settings settings) {
        super(settings);
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StoredMobBlockEntity(pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient &&player.isCreative()&&player instanceof ServerPlayerEntity sp
                && world.getBlockEntity(pos) instanceof StoredMobBlockEntity be) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBlockPos(pos);
            StoredMobBlockNetworking.writeEntries(buf, be.getEntries());
            ServerPlayNetworking.send(sp, StoredMobBlockNetworking.OPEN_CHANNEL, buf);
        }
        return ActionResult.SUCCESS;
    }
}