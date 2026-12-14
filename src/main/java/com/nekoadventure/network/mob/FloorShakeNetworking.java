package com.nekoadventure.network.mob;

import com.nekoadventure.NekoAdventure;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class FloorShakeNetworking {

    public static final Identifier CHANNEL = new Identifier(NekoAdventure.MOD_ID, "floor_rotate");

    public static final float DEFAULT_MIN_HEIGHT = 0.8F;
    public static final float DEFAULT_MAX_HEIGHT = 2.0F;


    public static void sendToPlayer(ServerPlayerEntity player, BlockPos center, double radius,
                                    float minHeight, float maxHeight) {
        sendToPlayer(player, center, 0.0, radius, minHeight, maxHeight);
    }

    public static void sendToPlayer(ServerPlayerEntity player, BlockPos center,
                                    double innerRadius, double outerRadius,
                                    float minHeight, float maxHeight) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(center);
        buf.writeDouble(innerRadius);
        buf.writeDouble(outerRadius);
        buf.writeFloat(minHeight);
        buf.writeFloat(maxHeight);
        ServerPlayNetworking.send(player, CHANNEL, buf);
    }


    public static void sendToAll(ServerWorld world, BlockPos center, double radius) {
        sendToAll(world, center, 0.0, radius, false, DEFAULT_MIN_HEIGHT, DEFAULT_MAX_HEIGHT);
    }

    public static void sendToAll(ServerWorld world, BlockPos center, double radius,
                                 float minHeight, float maxHeight) {
        sendToAll(world, center, 0.0, radius, false, minHeight, maxHeight);
    }

    public static void sendToAll(ServerWorld world, BlockPos center, double radius,
                                 boolean destroyBlocks, float minHeight, float maxHeight) {
        sendToAll(world, center, 0.0, radius, destroyBlocks, minHeight, maxHeight);
    }
    public static void sendToAll(ServerWorld world, BlockPos center,
                                 double innerRadius, double outerRadius,
                                 float minHeight, float maxHeight) {
        sendToAll(world, center, innerRadius, outerRadius, false, minHeight, maxHeight);
    }
    public static void sendToAll(ServerWorld world, BlockPos center,
                                 double innerRadius, double outerRadius,
                                 boolean destroyBlocks, float minHeight, float maxHeight) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            sendToPlayer(player, center, innerRadius, outerRadius, minHeight, maxHeight);
        }

        if (destroyBlocks) {
            destroyFloorBlocks(world, center, innerRadius, outerRadius);
        }
    }


    private static void destroyFloorBlocks(ServerWorld world, BlockPos center,
                                           double innerRadius, double outerRadius) {
        int r = (int) Math.ceil(outerRadius);
        double innerSq = innerRadius * innerRadius;
        double outerSq = outerRadius * outerRadius;

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;

                if (distSq > outerSq) {
                    continue;
                }
                if (innerSq > 0 && distSq < innerSq) {
                    continue;
                }

                BlockPos pos = center.add(dx, 0, dz);
                BlockState state = world.getBlockState(pos);
                if (state.isAir() || state.getHardness(world, pos) < 0) {
                    continue;
                }
                world.breakBlock(pos, false);
            }
        }
    }
}