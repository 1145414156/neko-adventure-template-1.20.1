package com.nekoadventure.api.screenfx.client;

import com.nekoadventure.api.screenfx.ScreenEffects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 客户端地面方块弹跳特效：在指定区域的表面方块上随机挑选一部分，原地上下弹跳。
 */
public class ClientFloorShakeHandler {
    private static final float RISE_SPEED = 0.5F;
    private static final int HOLD_TICKS = 5;
    private static final int MAX_BLOCKS = 1024;
    private static final int SURFACE_SEARCH_DEPTH = 3;

    private static final List<BouncingBlock> BOUNCING_BLOCKS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    private static class BouncingBlock {
        final BlockPos pos;
        final BlockState state;
        final float maxHeight;
        float offsetY;
        int holdTicks;
        boolean falling;

        BouncingBlock(BlockPos pos, BlockState state, float minHeight, float maxHeight) {
            this.pos = pos;
            this.state = state;
            float actualMin = Math.min(minHeight, maxHeight);
            float actualMax = Math.max(minHeight, maxHeight);
            this.maxHeight = actualMin + RANDOM.nextFloat() * (actualMax - actualMin);
        }
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ScreenEffects.FLOOR_SHAKE_CHANNEL,
                (client, handler, buf, responseSender) -> {
                    BlockPos center = buf.readBlockPos();
                    double innerRadius = buf.readDouble();
                    double outerRadius = buf.readDouble();
                    float minHeight = buf.readFloat();
                    float maxHeight = buf.readFloat();
                    client.execute(() -> startEffect(client, center, innerRadius, outerRadius,
                            minHeight, maxHeight));
                });
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
        WorldRenderEvents.AFTER_ENTITIES.register(ClientFloorShakeHandler::render);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> stopFloorShake());
    }

    /** 立即停止所有正在弹跳的方块 */
    public static void stopFloorShake() {
        BOUNCING_BLOCKS.clear();
    }

    private static void startEffect(MinecraftClient client, BlockPos center,
                                    double innerRadius, double outerRadius,
                                    float minHeight, float maxHeight) {
        List<BouncingBlock> blocks = new ArrayList<>();
        World world = client.world;
        if (world == null) {
            return;
        }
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
                BlockPos pos = findSurface(world, center.add(dx, 0, dz));
                if (pos == null || isBusy(pos)) {
                    continue;
                }
                blocks.add(new BouncingBlock(pos, world.getBlockState(pos), minHeight, maxHeight));
            }
        }
        Random random = new Random();
        for (int i = 0; i < blocks.size() / 4 * 3 && !blocks.isEmpty(); i++) {
            int randomIndex = random.nextInt(blocks.size());
            blocks.remove(randomIndex);
        }
        BOUNCING_BLOCKS.addAll(blocks);
        if (BOUNCING_BLOCKS.size() > MAX_BLOCKS) {
            BOUNCING_BLOCKS.subList(0, BOUNCING_BLOCKS.size() - MAX_BLOCKS).clear();
        }
    }

    private static BlockPos findSurface(World world, BlockPos start) {
        BlockPos.Mutable pos = start.mutableCopy();
        for (int i = 0; i <= SURFACE_SEARCH_DEPTH; i++) {
            BlockState state = world.getBlockState(pos);
            if (!state.isAir()
                    && state.getRenderType() != BlockRenderType.INVISIBLE
                    && state.getHardness(world, pos) >= 0) {
                return pos.toImmutable();
            }
            pos.move(Direction.DOWN);
        }
        return null;
    }

    private static boolean isBusy(BlockPos pos) {
        for (BouncingBlock rb : BOUNCING_BLOCKS) {
            if (rb.pos.equals(pos)) {
                return true;
            }
        }
        return false;
    }

    private static void tick() {
        BOUNCING_BLOCKS.removeIf(rb -> {
            if (rb.falling) {
                rb.offsetY = Math.max(0, rb.offsetY - RISE_SPEED);
                return rb.offsetY <= 0;
            }
            if (rb.offsetY < rb.maxHeight) {
                rb.offsetY = Math.min(rb.maxHeight, rb.offsetY + RISE_SPEED);
                return false;
            }
            rb.holdTicks++;
            if (rb.holdTicks > HOLD_TICKS) {
                rb.falling = true;
            }
            return false;
        });
    }

    private static void render(WorldRenderContext context) {
        if (BOUNCING_BLOCKS.isEmpty()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        World world = context.world();
        Camera camera = context.camera();
        if (world == null || camera == null) {
            return;
        }
        client.gameRenderer.getLightmapTextureManager().enable();

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate vertexConsumers = client.getBufferBuilders().getEntityVertexConsumers();

        for (BouncingBlock rb : BOUNCING_BLOCKS) {
            if (!isWithinRenderDistance(client, rb)) {
                continue;
            }
            BlockState state = world.getBlockState(rb.pos);
            if (state.isAir() || state.getRenderType() == BlockRenderType.INVISIBLE) {
                continue;
            }
            matrices.push();
            matrices.translate(
                    rb.pos.getX() - camera.getPos().x,
                    rb.pos.getY() + rb.offsetY - camera.getPos().y,
                    rb.pos.getZ() - camera.getPos().z);
            int light = WorldRenderer.getLightmapCoordinates(world, state, rb.pos.up(1));
            int skyLight = (light >> 20) & 0xF;
            int blockLight = (light >> 4) & 0xF;
            if (blockLight < 8) {
                blockLight = 8;
            }
            light = (skyLight << 20) | (blockLight << 4);

            client.getBlockRenderManager().renderBlockAsEntity(
                    state, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }

        vertexConsumers.draw();

        client.gameRenderer.getLightmapTextureManager().disable();
    }

    private static boolean isWithinRenderDistance(MinecraftClient client, BouncingBlock rb) {
        if (client.player == null) {
            return false;
        }
        double dx = client.player.getX() - rb.pos.getX();
        double dz = client.player.getZ() - rb.pos.getZ();
        return dx * dx + dz * dz < 64 * 64;
    }
}
