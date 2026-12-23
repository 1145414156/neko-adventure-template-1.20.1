package com.nekoadventure.impl.block.maze;

import com.nekoadventure.api.block.maze.AbstractStoredMobBlock;
import com.nekoadventure.impl.block.blockentity.maze.StoredMobBlockEntity;
import com.nekoadventure.impl.network.maze.StoredMobBlockNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class StoredMobBlock extends AbstractStoredMobBlock {

    public StoredMobBlock(Settings settings) {
        super(settings);
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StoredMobBlockEntity(pos, state);
    }

    @Override
    protected void openConfigScreen(ServerPlayerEntity player, BlockPos pos, BlockEntity blockEntity) {
        if (!(blockEntity instanceof StoredMobBlockEntity be)) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        StoredMobBlockNetworking.writeEntries(buf, be.getEntries());
        ServerPlayNetworking.send(player, StoredMobBlockNetworking.OPEN_CHANNEL, buf);
    }
}